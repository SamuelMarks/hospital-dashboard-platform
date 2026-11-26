"""
DuckDB Lifecycle, Connection Pooling, UDF Registration, and `AppResult` Management.

Manages thread-safe Read-Write (ingestion/seeding) and pooled Read-Only (analytics)
DuckDB connections using pure `AppResult` error boundaries without exception-stuffing.
"""

from __future__ import annotations

import asyncio
import contextlib
import logging
import os
import queue
import threading
import time
from typing import ParamSpec, TypeVar, TYPE_CHECKING

import duckdb
from duckdb import sqltypes

from app.core.config import settings
from app.core.diagnostics import (
  DuckDBDiagnosticState,
  DuckDbStatusDict,
  diagnostics_registry,
  format_duckdb_error_banner,
)
from app.core.result import AppError, AppResult, Err, ErrorCode, Ok, unwrap_or_raise_http
from app.database.duckdb_proxies import (
  PooledReadOnlyDuckDBConnectionProxy,
  ReadOnlyDuckDBConnectionProxy,
  ReadOnlyDuckDBCursorProxy,
)
from app.services.optimization.service_unit_solver import optimize_service_unit_beds_udf
from app.database.duckdb_sql_guard import (
  DuckDBConnectionProtocol,
  DuckDBReadableConnectionProtocol,
  DuckDBUdfConnectionProtocol,
)

if TYPE_CHECKING:
  from collections.abc import Callable, Generator

logger = logging.getLogger(__name__)

P = ParamSpec("P")
T = TypeVar("T")
ConnT = TypeVar("ConnT")


def resolve_duckdb_connection_result[ConnT](conn_or_res: AppResult[ConnT] | ConnT) -> AppResult[ConnT]:
  """
  Normalizes a connection factory return value (`AppResult[ConnT]` or direct `ConnT`) into `AppResult[ConnT]`.

  Args:
      conn_or_res (AppResult[ConnT] | ConnT): Connection result or raw connection instance.

  Returns:
      AppResult[ConnT]: Normalized `Ok(conn)` or `Err(AppError)`.
  """
  if isinstance(conn_or_res, (Ok, Err)):
    return conn_or_res
  return Ok(conn_or_res)


def register_duckdb_udfs(
  conn: duckdb.DuckDBPyConnection | DuckDBUdfConnectionProtocol | DuckDBConnectionProtocol,
) -> None:
  """
  Registers Python User-Defined Functions (UDFs) on a DuckDB connection if supported.

  Because DuckDB Python UDFs are connection-scoped (unlike catalog SQL macros),
  this helper ensures `OPTIMIZE_SERVICE_UNIT_BEDS` is available on every connection.

  Args:
      conn (duckdb.DuckDBPyConnection | DuckDBUdfConnectionProtocol | DuckDBConnectionProtocol):
          Active DuckDB connection or test double.
  """
  if isinstance(conn, DuckDBUdfConnectionProtocol):
    try:
      conn.create_function(
        "OPTIMIZE_SERVICE_UNIT_BEDS",
        optimize_service_unit_beds_udf,
        parameters=[sqltypes.VARCHAR, sqltypes.VARCHAR],
        return_type=sqltypes.VARCHAR,
        side_effects=True,
      )
    except (duckdb.Error, RuntimeError, TypeError) as exc:
      logger.debug(f"Skipping DuckDB UDF registration on connection: {exc}")


def attach_jaeb_readonly(
  conn: duckdb.DuckDBPyConnection | DuckDBConnectionProtocol,
  jaeb_path: str | None = None,
  db_path: str | None = None,
) -> bool:
  """
  Attaches the external Jaeb T1D `.duckdb` database file as `jaeb (READ_ONLY)` and configures

  `SET search_path = 'main,jaeb';` on `conn` before external filesystem access is disabled.

  Args:
      conn (duckdb.DuckDBPyConnection | DuckDBConnectionProtocol): Active DuckDB connection.
      jaeb_path (str | None): Optional explicit Jaeb `.duckdb` file path; resolved via
          `settings.resolve_jaeb_duckdb_path()` when `None`.
      db_path (str | None): Optional primary database path to avoid self-attaching the same file.

  Returns:
      bool: `True` if the Jaeb database was attached (or already attached), `False` otherwise.
  """
  resolved = jaeb_path if jaeb_path is not None else settings.resolve_jaeb_duckdb_path()
  if not resolved or not os.path.isfile(resolved) or os.path.getsize(resolved) <= 0:
    return False
  target_abs = os.path.abspath(resolved)
  if db_path and db_path != ":memory:" and os.path.abspath(db_path) == target_abs:
    return False
  escaped = target_abs.replace("'", "''")
  try:
    conn.execute(f"ATTACH IF NOT EXISTS '{escaped}' AS jaeb (READ_ONLY);")
    conn.execute("SET search_path = 'main,jaeb,jaeb.main';")
  except (duckdb.Error, OSError, RuntimeError, ValueError, TypeError) as exc:
    logger.debug(f"Skipping Jaeb DuckDB read-only attach for {target_abs}: {exc}")
    return False
  else:
    return True


async def run_in_duckdb_thread[**P, T](func: Callable[P, T], *args: P.args, **kwargs: P.kwargs) -> T:
  """
  Executes a synchronous DuckDB operation in a background worker thread via `asyncio.to_thread`.

  Args:
      func (Callable[P, T]): Synchronous callable performing DuckDB work.
      *args (P.args): Positional arguments forwarded to `func`.
      **kwargs (P.kwargs): Keyword arguments forwarded to `func`.

  Returns:
      T: The return value of `func(*args, **kwargs)`.
  """
  return await asyncio.to_thread(func, *args, **kwargs)


class DuckDBManager:
  """Thread-safe DuckDB connection manager with Read-Only connection pooling and pure `AppResult` APIs."""

  def __init__(self, db_path: str, pool_size: int = 8) -> None:
    """
    Initializes the manager with a file path and optional read-only pool capacity.

    Args:
        db_path (str): Path to the `.duckdb` file or `:memory:`.
        pool_size (int): Maximum number of idle read-only connections retained in the pool.
    """
    self.db_path = db_path
    self.pool_size = max(0, pool_size)
    self._write_lock = threading.RLock()
    self._readonly_pool: queue.LifoQueue[DuckDBReadableConnectionProtocol] = queue.LifoQueue(
      maxsize=max(1, self.pool_size)
    )

  def close_readonly_pool(self) -> int:
    """
    Drains and closes all idle read-only connections currently held in the pool.

    Must be called before acquiring a read-write connection on file-backed DuckDB databases
    so pooled read-only handles do not conflict with write locks.

    Returns:
        int: Number of pooled connections closed.
    """
    closed_count = 0
    while True:
      try:
        conn = self._readonly_pool.get_nowait()
      except queue.Empty:
        break
      with contextlib.suppress(Exception):
        conn.close()
      closed_count += 1
    return closed_count

  def _release_readonly_connection(self, conn: DuckDBReadableConnectionProtocol) -> None:
    """
    Resets session state and returns an active read-only connection to `_readonly_pool`,

    or closes it if the pool is full or disabled.

    Args:
        conn (DuckDBReadableConnectionProtocol): Underlying read-only connection to return.
    """
    if self.pool_size <= 0:
      conn.close()
      return
    try:
      self._readonly_pool.put_nowait(conn)
    except queue.Full:
      conn.close()

  @contextlib.contextmanager
  def read_write_lock(self) -> Generator[None, None, None]:
    """
    Context manager acquiring the re-entrant DuckDB synchronization lock.

    Yields:
        None: Execution scope protected by the DuckDB lock.
    """
    with self._write_lock:
      yield

  def _record_storage_error(self, error_str: str, remediation: str) -> DuckDbStatusDict:
    """
    Records a critical DuckDB storage failure in `diagnostics_registry` and returns its serialized state.

    Args:
        error_str (str): Human-readable error message.
        remediation (str): Actionable operator remediation hint.

    Returns:
        DuckDbStatusDict: Updated diagnostic status dictionary.
    """
    nl = chr(10)
    banner = format_duckdb_error_banner(self.db_path, error_str)
    logger.error(f"{nl}{banner}")
    diagnostics_registry.duckdb_status = DuckDBDiagnosticState(
      status="error",
      path=self.db_path,
      tables={},
      total_tables=0,
      error=error_str,
    )
    diagnostics_registry.add_warning(
      code="DUCKDB_STORAGE_ERROR",
      message=error_str,
      severity="critical",
      remediation=remediation,
    )
    return diagnostics_registry.duckdb_status.to_dict()

  def validate_duckdb_storage(self) -> DuckDbStatusDict:
    """
    Validates DuckDB database file storage, checks for locks or corruption,

    and inventories registered tables and row counts.

    Returns:
        DuckDbStatusDict: Diagnostic dictionary with DuckDB status, tables, and total rows.
    """
    if self.db_path != ":memory:":
      parent_dir = os.path.dirname(os.path.abspath(self.db_path))
      if parent_dir and not os.path.exists(parent_dir):
        try:
          os.makedirs(parent_dir, exist_ok=True)
        except OSError as e:
          return self._record_storage_error(
            f"Cannot create database parent directory '{parent_dir}': {e}",
            "Ensure write permissions for the directory containing the DuckDB file.",
          )

    with self._write_lock:
      conn_res = self.get_connection_result()
      if isinstance(conn_res, Err):
        return self._record_storage_error(
          f"Failed to access DuckDB storage: {conn_res.error.message}",
          "Check if another process has locked the DuckDB file or if the database is corrupted.",
        )

      conn = conn_res.value
      try:
        raw_tables = conn.execute("SHOW TABLES").fetchall()
        tables_map: dict[str, int] = {}
        for row in raw_tables:
          table_name = str(row[0])
          safe_table = table_name.replace('"', '""')
          try:
            count_res = conn.execute(f'SELECT COUNT(*) FROM "{safe_table}"').fetchone()
            tables_map[table_name] = int(str(count_res[0])) if count_res and count_res[0] is not None else 0
          except (duckdb.Error, OSError, RuntimeError, ValueError, TypeError):
            tables_map[table_name] = -1

        resolved_jaeb = settings.resolve_jaeb_duckdb_path()
        jaeb_attached = attach_jaeb_readonly(conn, jaeb_path=resolved_jaeb, db_path=self.db_path)

        diagnostics_registry.duckdb_status = DuckDBDiagnosticState(
          status="ready",
          path=self.db_path,
          tables=tables_map,
          total_tables=len(tables_map),
          error=None,
          jaeb_duckdb_path=resolved_jaeb,
          jaeb_attached=jaeb_attached,
        )
        if not tables_map:
          diagnostics_registry.add_warning(
            code="NO_DUCKDB_TABLES",
            message="No analytics tables found in DuckDB. Auto-ingestion may be pending.",
            severity="warning",
            remediation="Run data ingestion or place CSV files in pulse-query-backend/data/.",
          )
        return diagnostics_registry.duckdb_status.to_dict()
      except (duckdb.Error, OSError, RuntimeError, ValueError, TypeError) as e:
        return self._record_storage_error(
          f"Failed to access DuckDB storage: {e}",
          "Check if another process has locked the DuckDB file or if the database is corrupted.",
        )
      finally:
        conn.close()

  def validate_duckdb_storage_result(self) -> AppResult[DuckDbStatusDict]:
    """
    Validates DuckDB storage health and returns an explicit `AppResult` wrapping the status dictionary.

    Returns:
        AppResult[DuckDbStatusDict]: `Ok(status)` when ready, or `Err(AppError)` with `DUCKDB_STORAGE_ERROR`.
    """
    status_dict = self.validate_duckdb_storage()
    if status_dict.get("status") == "error":
      raw_tables = status_dict.get("tables")
      return Err(
        AppError(
          code=ErrorCode.DUCKDB_STORAGE_ERROR,
          message=str(status_dict.get("error") or "DuckDB storage error"),
          status_code=503,
          details={
            "status": status_dict.get("status"),
            "path": status_dict.get("path"),
            "tables": dict(raw_tables) if isinstance(raw_tables, dict) else {},
            "total_tables": status_dict.get("total_tables"),
            "error": status_dict.get("error"),
          },
        )
      )
    return Ok(status_dict)

  def get_connection_result(self, max_retries: int = 5) -> AppResult[duckdb.DuckDBPyConnection]:
    """
    Opens a Read-Write DuckDB connection wrapped in `AppResult[duckdb.DuckDBPyConnection]`

    with retry backoff on transient file locks.

    Args:
        max_retries (int): Maximum retry attempts for transient file lock contention.

    Returns:
        AppResult[duckdb.DuckDBPyConnection]: `Ok(conn)` on success, or `Err(AppError)` on failure.
    """
    with self._write_lock:
      self.close_readonly_pool()
      for attempt in range(max_retries):
        try:
          conn = duckdb.connect(database=self.db_path, read_only=False)
          register_duckdb_udfs(conn)
          return Ok(conn)
        except (duckdb.IOException, duckdb.ConnectionException) as exc:
          err_lower = str(exc).lower()
          if ("lock" in err_lower or "different configuration" in err_lower) and attempt < max_retries - 1:
            logger.warning(f"DuckDB locked, retrying read-write connection ({attempt + 1}/{max_retries})...")
            time.sleep(0.05 * (attempt + 1))
            continue
          logger.exception(f"Failed to connect to DuckDB at {self.db_path}")
          return Err(
            AppError(
              code=ErrorCode.DUCKDB_STORAGE_ERROR,
              message=f"Failed to open DuckDB read-write connection: {exc}",
              status_code=503,
              details={"path": self.db_path},
            )
          )
        except (duckdb.Error, OSError, RuntimeError, ValueError, TypeError) as exc:
          logger.exception(f"Failed to connect to DuckDB at {self.db_path}")
          return Err(
            AppError(
              code=ErrorCode.DUCKDB_STORAGE_ERROR,
              message=f"Failed to open DuckDB read-write connection: {exc}",
              status_code=503,
              details={"path": self.db_path},
            )
          )
      return Err(
        AppError(
          code=ErrorCode.DUCKDB_STORAGE_ERROR,
          message=f"Failed to open DuckDB connection after {max_retries} retries.",
          status_code=503,
          details={"path": self.db_path},
        )
      )

  def get_readonly_connection_result(
    self,
    max_retries: int = 3,
    use_pool: bool = False,
  ) -> AppResult[DuckDBReadableConnectionProtocol]:
    """
    Opens a sandboxed Read-Only DuckDB connection wrapped in `AppResult[DuckDBReadableConnectionProtocol]`

    with optional connection pooling and retry backoff on transient locks.

    Args:
        max_retries (int): Maximum retry attempts for transient file lock contention.
        use_pool (bool): If True, checks out a reusable connection from `_readonly_pool` wrapped in
            `PooledReadOnlyDuckDBConnectionProxy`.

    Returns:
        AppResult[DuckDBReadableConnectionProtocol]: `Ok(conn)` on success, or `Err(AppError)` on failure.
    """
    with self._write_lock:
      if use_pool and max_retries > 0 and self.pool_size > 0:
        try:
          pooled_inner = self._readonly_pool.get_nowait()
          return Ok(PooledReadOnlyDuckDBConnectionProxy(pooled_inner, self._release_readonly_connection))
        except queue.Empty:
          pass

      for attempt in range(max_retries):
        try:
          resolved_jaeb = settings.resolve_jaeb_duckdb_path()
          if self.db_path == ":memory:":
            raw_conn = duckdb.connect(database=":memory:", read_only=False)
            attach_jaeb_readonly(raw_conn, jaeb_path=resolved_jaeb, db_path=self.db_path)
            raw_conn.execute("SET enable_external_access = false;")
            register_duckdb_udfs(raw_conn)
            mem_proxy: DuckDBReadableConnectionProtocol = ReadOnlyDuckDBConnectionProxy(raw_conn)
            return Ok(
              PooledReadOnlyDuckDBConnectionProxy(mem_proxy, self._release_readonly_connection)
              if use_pool and self.pool_size > 0
              else mem_proxy
            )
          conn = duckdb.connect(database=self.db_path, read_only=True)
          attach_jaeb_readonly(conn, jaeb_path=resolved_jaeb, db_path=self.db_path)
          conn.execute("SET enable_external_access = false;")
          register_duckdb_udfs(conn)
          return Ok(
            PooledReadOnlyDuckDBConnectionProxy(conn, self._release_readonly_connection)
            if use_pool and self.pool_size > 0
            else conn
          )
        except (duckdb.IOException, duckdb.ConnectionException) as exc:
          err_lower = str(exc).lower()
          if ("lock" in err_lower or "different configuration" in err_lower) and attempt < max_retries - 1:
            logger.warning(f"DuckDB locked, retrying readonly connection ({attempt + 1}/{max_retries})...")
            time.sleep(0.05 * (attempt + 1))
            continue
          logger.exception("Failed to open Read-Only DuckDB connection")
          return Err(
            AppError(
              code=ErrorCode.DUCKDB_STORAGE_ERROR,
              message=f"Failed to open DuckDB read-only connection: {exc}",
              status_code=503,
              details={"path": self.db_path},
            )
          )
        except (duckdb.Error, OSError, RuntimeError, ValueError, TypeError) as exc:
          logger.exception("Failed to open Read-Only DuckDB connection")
          return Err(
            AppError(
              code=ErrorCode.DUCKDB_STORAGE_ERROR,
              message=f"Failed to open DuckDB read-only connection: {exc}",
              status_code=503,
              details={"path": self.db_path},
            )
          )
      return Err(
        AppError(
          code=ErrorCode.DUCKDB_STORAGE_ERROR,
          message=f"Failed to open DuckDB connection after {max_retries} retries.",
          status_code=503,
          details={"path": self.db_path},
        )
      )

  def get_pooled_readonly_connection_result(
    self,
    max_retries: int = 3,
  ) -> AppResult[DuckDBReadableConnectionProtocol]:
    """
    Acquires a restricted Read-Only connection from the thread-safe connection pool wrapped in `AppResult`,

    opening a new connection if the pool is currently empty.

    Args:
        max_retries (int): Maximum retry attempts for transient file lock contention.

    Returns:
        AppResult[DuckDBReadableConnectionProtocol]: `Ok(pooled_proxy)` or `Err(AppError)`.
    """
    return self.get_readonly_connection_result(max_retries=max_retries, use_pool=True)

  async def get_readonly_connection_async_result(
    self,
    max_retries: int = 3,
  ) -> AppResult[DuckDBReadableConnectionProtocol]:
    """
    Asynchronously opens a sandboxed Read-Only DuckDB connection in a worker thread

    so lock-retry backoff never blocks the asyncio event loop.

    Args:
        max_retries (int): Maximum retry attempts for transient file lock contention.

    Returns:
        AppResult[DuckDBReadableConnectionProtocol]: `Ok(conn)` on success, or `Err(AppError)` on failure.
    """
    return await run_in_duckdb_thread(self.get_readonly_connection_result, max_retries)

  def get_readonly_cursor_result(
    self,
    max_retries: int = 3,
    use_pool: bool = False,
  ) -> AppResult[ReadOnlyDuckDBCursorProxy]:
    """
    Opens a read-only DuckDB connection (with attached `jaeb` clinical tables when present)

    and returns `Ok(ReadOnlyDuckDBCursorProxy)` enforcing both DuckDB `read_only=True` and
    `ensure_readonly_sql` AST inspection, automatically closing the underlying connection when
    the cursor is closed.

    Args:
        max_retries (int): Maximum retry attempts for transient file lock contention.
        use_pool (bool): If True, checks out a pooled read-only connection and returns it on close.

    Returns:
        AppResult[ReadOnlyDuckDBCursorProxy]: `Ok(cursor_proxy)` or `Err(AppError)`.
    """
    conn_res = self.get_readonly_connection_result(max_retries=max_retries, use_pool=use_pool)
    if isinstance(conn_res, Err):
      return conn_res
    conn = conn_res.value
    raw_cursor = conn.cursor()
    inner_target = raw_cursor._inner if isinstance(raw_cursor, ReadOnlyDuckDBCursorProxy) else raw_cursor
    if settings.resolve_jaeb_duckdb_path():
      inner_target.execute("SET search_path = 'main,jaeb,jaeb.main';")
    return Ok(ReadOnlyDuckDBCursorProxy(inner_target, release_fn=conn.close))

  @contextlib.contextmanager
  def readonly_cursor_scope(
    self,
    max_retries: int = 3,
    use_pool: bool = False,
  ) -> Generator[ReadOnlyDuckDBCursorProxy, None, None]:
    """
    Context manager yielding a `ReadOnlyDuckDBCursorProxy` (via `unwrap_or_raise_http`) and guaranteeing

    that both the cursor and the underlying read-only DuckDB connection are closed upon exit.

    Args:
        max_retries (int): Maximum retry attempts for transient file lock contention.
        use_pool (bool): If True, uses a pooled read-only connection.

    Yields:
        ReadOnlyDuckDBCursorProxy: Active sandboxed read-only DuckDB cursor.
    """
    with self._write_lock:
      cursor = unwrap_or_raise_http(self.get_readonly_cursor_result(max_retries=max_retries, use_pool=use_pool))
      try:
        yield cursor
      finally:
        cursor.close()


duckdb_manager = DuckDBManager(settings.DUCKDB_PATH)

__all__ = [
  "DuckDBManager",
  "attach_jaeb_readonly",
  "duckdb_manager",
  "register_duckdb_udfs",
  "resolve_duckdb_connection_result",
  "run_in_duckdb_thread",
]
