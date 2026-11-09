"""
DuckDB connection management for analytics workloads.

Provides a thin wrapper for read-write and read-only connections and a FastAPI
dependency helper for OLAP access.
"""

import asyncio
from collections.abc import Callable, Generator, Sequence
import contextlib
import logging
import os
import queue
import threading
import time
from typing import ParamSpec, Protocol, TypeVar, runtime_checkable

import duckdb
import duckdb.sqltypes as sqltypes

from app.core.config import settings
from app.core.diagnostics import (
  DuckDBDiagnosticState,
  DuckDbStatusDict,
  diagnostics_registry,
  format_duckdb_error_banner,
)
from app.core.result import AppError, AppResult, Err, ErrorCode, Ok
from app.schemas.json_types import SqlScalar
from app.services.optimization.service_unit_solver import optimize_service_unit_beds_udf

logger = logging.getLogger(__name__)

P = ParamSpec("P")
T = TypeVar("T")


class DuckDBFetchableProtocol(Protocol):
  """
  Structural protocol representing a DuckDB query result supporting `fetchall` and `fetchone`.
  """

  def fetchall(self) -> list[tuple[SqlScalar, ...]]:
    """
    Fetches all rows from the query result.

    Returns:
        list[tuple[SqlScalar, ...]]: List of row tuples.
    """

  def fetchone(self) -> tuple[SqlScalar, ...] | None:
    """
    Fetches the next row from the query result.

    Returns:
        tuple[SqlScalar, ...] | None: Single row tuple or None.
    """


class DuckDBCursorProtocol(DuckDBFetchableProtocol, Protocol):
  """
  Structural protocol representing a DuckDB cursor with `description`, `execute`, `fetchall`, `fetchmany`, and `close`.
  """

  @property
  def description(self) -> Sequence[Sequence[SqlScalar | sqltypes.DuckDBPyType]] | None:
    """
    Returns cursor column metadata tuples after query execution.

    Returns:
        Sequence[Sequence[SqlScalar | sqltypes.DuckDBPyType]] | None: Column descriptors or None.
    """

  def execute(self, query: str) -> DuckDBFetchableProtocol | duckdb.DuckDBPyConnection:
    """
    Executes a SQL query string on the cursor.

    Args:
        query (str): SQL query string to execute.

    Returns:
        DuckDBFetchableProtocol | duckdb.DuckDBPyConnection: Query result object supporting `fetchall()` / `fetchone()`.
    """

  def fetchmany(self, size: int = 1) -> list[tuple[SqlScalar, ...]]:
    """
    Fetches up to `size` rows from the query result.

    Args:
        size (int): Maximum number of rows to fetch.

    Returns:
        list[tuple[SqlScalar, ...]]: Sequence of row tuples.
    """

  def close(self) -> None:
    """Closes the cursor."""


class DuckDBConnectionProtocol(Protocol):
  """
  Structural protocol representing a DuckDB connection object or test double.
  """

  def execute(self, query: str) -> DuckDBFetchableProtocol:
    """
    Executes a SQL query string and returns a cursor/result object.

    Args:
        query (str): SQL query string to execute.

    Returns:
        DuckDBFetchableProtocol: Cursor or query result object supporting `fetchall()` / `fetchone()`.
    """

  def close(self) -> None:
    """Closes the database connection."""


class DuckDBReadableConnectionProtocol(DuckDBConnectionProtocol, Protocol):
  """
  Structural protocol representing a readable DuckDB connection or read-only proxy
  supporting `.cursor()`, `.execute()`, and `.close()`.
  """

  def cursor(self) -> DuckDBCursorProtocol | duckdb.DuckDBPyConnection:
    """
    Creates and returns a DuckDB cursor bound to this connection.

    Returns:
        DuckDBCursorProtocol | duckdb.DuckDBPyConnection: Active DuckDB cursor instance.
    """


from app.services.runners.sql import validate_query_ast_result  # noqa: E402


def ensure_readonly_sql(query: str) -> None:
  """
  Verifies via SQLGlot AST inspection that `query` is strictly a read-only `SELECT` / `WITH` statement.

  Args:
      query (str): SQL query string to validate.

  Raises:
      duckdb.InvalidInputException: If `query` contains any write, DDL, or administrative command.
  """
  check = validate_query_ast_result(query)
  if isinstance(check, Err):
    raise duckdb.InvalidInputException(f"Read-only mode violation: cannot modify database ({check.error.message})")


class ReadOnlyDuckDBCursorProxy:
  """
  Read-only cursor wrapper enforcing AST-level read-only validation before delegating to a DuckDB cursor.
  """

  def __init__(
    self,
    inner: duckdb.DuckDBPyConnection | DuckDBCursorProtocol,
    release_fn: Callable[[], None] | None = None,
  ) -> None:
    """
    Initializes the read-only cursor proxy around `inner`.

    Args:
        inner (duckdb.DuckDBPyConnection | DuckDBCursorProtocol): Underlying DuckDB cursor or connection.
        release_fn (Callable[[], None] | None): Optional cleanup callback invoked once when `.close()` is called.
    """
    self._inner = inner
    self._release_fn = release_fn
    self._closed = False

  @property
  def description(self) -> Sequence[Sequence[str | int | None]] | None:
    """Returns cursor column metadata tuples after query execution."""
    raw_desc = self._inner.description
    if raw_desc is None:
      return None
    return [(str(col[0]),) for col in raw_desc]

  def execute(self, query: str) -> "ReadOnlyDuckDBCursorProxy":
    """
    Validates that `query` is read-only and executes it on the underlying cursor.

    Args:
        query (str): SQL query string to execute.

    Returns:
        ReadOnlyDuckDBCursorProxy: Self after executing the query.
    """
    ensure_readonly_sql(query)
    self._inner.execute(query)
    return self

  def fetchall(self) -> list[tuple[SqlScalar, ...]]:
    """
    Fetches all rows from the query result.

    Returns:
        list[tuple[SqlScalar, ...]]: All fetched rows.
    """
    return self._inner.fetchall()

  def fetchone(self) -> tuple[SqlScalar, ...] | None:
    """
    Fetches the next row from the query result.

    Returns:
        tuple[SqlScalar, ...] | None: Next result row or `None` if exhausted.
    """
    return self._inner.fetchone()

  def fetchmany(self, size: int = 1) -> list[tuple[SqlScalar, ...]]:
    """
    Fetches up to `size` rows from the query result.

    Args:
        size (int): Maximum number of rows to fetch.

    Returns:
        list[tuple[SqlScalar, ...]]: Sequence of row tuples.
    """
    return self._inner.fetchmany(size)

  def close(self) -> None:
    """Closes the underlying cursor and invokes `release_fn` if present (idempotent)."""
    if not self._closed:
      self._closed = True
      try:
        self._inner.close()
      finally:
        if self._release_fn is not None:
          self._release_fn()


class ReadOnlyDuckDBConnectionProxy:
  """
  Read-only connection wrapper used for `:memory:` databases where DuckDB disallows `read_only=True`.
  Enforces `ensure_readonly_sql` on `.execute()` and `.cursor()`.
  """

  def __init__(self, inner: duckdb.DuckDBPyConnection) -> None:
    """
    Initializes the read-only connection proxy around `inner`.

    Args:
        inner (duckdb.DuckDBPyConnection): Underlying DuckDB connection.
    """
    self._inner = inner

  @property
  def inner(self) -> duckdb.DuckDBPyConnection:
    """Returns the underlying DuckDB connection."""
    return self._inner

  def cursor(self) -> ReadOnlyDuckDBCursorProxy:
    """
    Returns a `ReadOnlyDuckDBCursorProxy` wrapping a new DuckDB cursor.

    Returns:
        ReadOnlyDuckDBCursorProxy: Sandboxed read-only cursor proxy.
    """
    raw_cur = self._inner.cursor()
    return ReadOnlyDuckDBCursorProxy(raw_cur)

  def execute(self, query: str) -> ReadOnlyDuckDBCursorProxy:
    """
    Validates that `query` is read-only and executes it on the underlying connection.

    Args:
        query (str): SQL query string to execute.

    Returns:
        ReadOnlyDuckDBCursorProxy: Read-only proxy wrapping the execution result.
    """
    ensure_readonly_sql(query)
    self._inner.execute(query)
    return ReadOnlyDuckDBCursorProxy(self._inner)

  def close(self) -> None:
    """Closes the underlying connection."""
    self._inner.close()


@runtime_checkable
class DuckDBUdfConnectionProtocol(Protocol):
  """
  Runtime-checkable protocol for DuckDB connections supporting scalar UDF registration via `create_function`.
  """

  def create_function(
    self,
    name: str,
    function: Callable[..., str],
    parameters: list[sqltypes.DuckDBPyType] | None = None,
    return_type: sqltypes.DuckDBPyType | None = None,
    *,
    side_effects: bool = False,
  ) -> DuckDBFetchableProtocol | None:
    """
    Registers a Python callable as a DuckDB scalar UDF.

    Args:
        name (str): SQL function identifier.
        function (Callable[..., str]): Python function implementation.
        parameters (list[sqltypes.DuckDBPyType] | None): Parameter DuckDB types.
        return_type (sqltypes.DuckDBPyType | None): Return DuckDB type.
        side_effects (bool): Whether the function has side effects.

    Returns:
        DuckDBFetchableProtocol | None: Connection or registration handle.
    """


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
    return True
  except (duckdb.Error, OSError, RuntimeError, ValueError, TypeError) as exc:
    logger.debug(f"Skipping Jaeb DuckDB read-only attach for {target_abs}: {exc}")
    return False


async def run_in_duckdb_thread(func: Callable[P, T], *args: P.args, **kwargs: P.kwargs) -> T:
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


class PooledReadOnlyDuckDBConnectionProxy:
  """
  Read-only connection proxy that returns the underlying connection back to a
  `DuckDBManager` connection pool upon `.close()` instead of destroying it.
  """

  def __init__(
    self,
    inner: DuckDBReadableConnectionProtocol,
    release_fn: Callable[[DuckDBReadableConnectionProtocol], None],
  ) -> None:
    """
    Initializes the pooled read-only connection proxy.

    Args:
        inner (DuckDBReadableConnectionProtocol): Underlying read-only DuckDB connection.
        release_fn (Callable[[DuckDBReadableConnectionProtocol], None]): Callback invoked on `.close()`.
    """
    self._inner = inner
    self._release_fn = release_fn
    self._closed = False

  @property
  def inner(self) -> DuckDBReadableConnectionProtocol:
    """Returns the underlying read-only DuckDB connection."""
    return self._inner

  def cursor(self) -> DuckDBCursorProtocol:
    """
    Returns a cursor from the underlying read-only DuckDB connection.

    Returns:
        DuckDBCursorProtocol: Cursor on the underlying connection.
    """
    return self._inner.cursor()

  def execute(self, query: str) -> DuckDBFetchableProtocol:
    """
    Executes a read-only SQL query on the underlying connection.

    Args:
        query (str): SQL query string to execute.

    Returns:
        DuckDBFetchableProtocol: Query result handle.
    """
    return self._inner.execute(query)

  def close(self) -> None:
    """Returns the underlying connection to the pool (idempotent)."""
    if not self._closed:
      self._closed = True
      self._release_fn(self._inner)


class DuckDBManager:
  """
  Wrapper for DuckDB connection management with thread-safe Read-Only connection pooling.
  Ensures consistent configuration for accessing the analytics data.
  Provides distinction between Read-Write (Ingestion) and Read-Only (Analytics) modes.
  """

  def __init__(self, db_path: str, pool_size: int = 8) -> None:
    """
    Initialize the manager with a file path and optional read-only pool capacity.

    Args:
        db_path (str): Path to the .duckdb file.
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
    Returns an active read-only connection to `_readonly_pool`, or closes it if the pool is full or disabled.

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

  def validate_duckdb_storage(self) -> DuckDbStatusDict:
    """
    Validates DuckDB database file storage, checks for locks or corruption,
    and inventories registered tables and row counts.

    Returns:
        DuckDbStatusDict: Diagnostic dictionary with DuckDB status, tables, and total rows.
    """
    nl = chr(10)
    if self.db_path != ":memory:":
      parent_dir = os.path.dirname(os.path.abspath(self.db_path))
      if parent_dir and not os.path.exists(parent_dir):
        try:
          os.makedirs(parent_dir, exist_ok=True)
        except OSError as e:
          error_str = f"Cannot create database parent directory '{parent_dir}': {e}"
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
            remediation="Ensure write permissions for the directory containing the DuckDB file.",
          )
          return diagnostics_registry.duckdb_status.to_dict()

    try:
      with self._write_lock:
        conn = self.get_connection()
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
        finally:
          conn.close()
    except (duckdb.Error, OSError, RuntimeError, ValueError, TypeError) as e:
      error_str = str(e)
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
        message=f"Failed to access DuckDB storage: {error_str}",
        severity="critical",
        remediation="Check if another process has locked the DuckDB file or if the database is corrupted.",
      )
      return diagnostics_registry.duckdb_status.to_dict()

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
            "tables": {k: v for k, v in raw_tables.items()} if isinstance(raw_tables, dict) else {},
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
        logger.error(f"Failed to connect to DuckDB at {self.db_path}: {exc}")
        return Err(
          AppError(
            code=ErrorCode.DUCKDB_STORAGE_ERROR,
            message=f"Failed to open DuckDB read-write connection: {exc}",
            status_code=503,
            details={"raw_exception": type(exc).__name__, "raw_message": str(exc)},
          )
        )
      except (duckdb.Error, OSError, RuntimeError, ValueError, TypeError) as exc:
        logger.error(f"Failed to connect to DuckDB at {self.db_path}: {exc}")
        return Err(
          AppError(
            code=ErrorCode.DUCKDB_STORAGE_ERROR,
            message=f"Failed to open DuckDB read-write connection: {exc}",
            status_code=503,
            details={"raw_exception": type(exc).__name__, "raw_message": str(exc)},
          )
        )
    return Err(
      AppError(
        code=ErrorCode.DUCKDB_STORAGE_ERROR,
        message=f"Failed to open DuckDB connection after {max_retries} retries.",
        status_code=503,
        details={
          "raw_exception": "IOException",
          "raw_message": f"Failed to open DuckDB connection after {max_retries} retries.",
        },
      )
    )

  def get_connection(self, max_retries: int = 5) -> duckdb.DuckDBPyConnection:
    """
    Opens a standard Read-Write connection to the DuckDB file with retry backoff on transient locks.
    Used for Ingestion, Seeding, and Schema Initialization.

    Args:
        max_retries (int): Maximum retry attempts for transient file lock contention.

    Returns:
        duckdb.DuckDBPyConnection: An active database connection.

    Raises:
        Exception: If connection fails.
    """
    res = self.get_connection_result(max_retries=max_retries)
    if isinstance(res, Ok):
      return res.value
    raw_exc = str(res.error.details.get("raw_exception") or "IOException")
    raw_msg = str(res.error.details.get("raw_message") or res.error.message)
    if raw_exc == "RuntimeError":
      raise RuntimeError(raw_msg)
    raise duckdb.IOException(raw_msg)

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
        logger.error(f"Failed to open Read-Only DuckDB connection: {exc}")
        return Err(
          AppError(
            code=ErrorCode.DUCKDB_STORAGE_ERROR,
            message=f"Failed to open DuckDB read-only connection: {exc}",
            status_code=503,
            details={"raw_exception": type(exc).__name__, "raw_message": str(exc)},
          )
        )
      except (duckdb.Error, OSError, RuntimeError, ValueError, TypeError) as exc:
        logger.error(f"Failed to open Read-Only DuckDB connection: {exc}")
        return Err(
          AppError(
            code=ErrorCode.DUCKDB_STORAGE_ERROR,
            message=f"Failed to open DuckDB read-only connection: {exc}",
            status_code=503,
            details={"raw_exception": type(exc).__name__, "raw_message": str(exc)},
          )
        )
    return Err(
      AppError(
        code=ErrorCode.DUCKDB_STORAGE_ERROR,
        message=f"Failed to open DuckDB connection after {max_retries} retries.",
        status_code=503,
        details={
          "raw_exception": "IOException",
          "raw_message": f"Failed to open DuckDB connection after {max_retries} retries.",
        },
      )
    )

  def get_readonly_connection(
    self,
    max_retries: int = 3,
    use_pool: bool = False,
  ) -> DuckDBReadableConnectionProtocol:
    """
    Opens a restricted Read-Only connection (optionally backed by the thread-safe read-only connection pool)
    with retry logic for transient file locks.
    Used exclusively for Analytics Execution (User SQL Widgets & Ad-Hoc Chat SQL).

    Args:
        max_retries (int): Maximum retry attempts for transient file lock contention.
        use_pool (bool): If True, checks out a reusable connection from `_readonly_pool` wrapped in
            `PooledReadOnlyDuckDBConnectionProxy`.

    Returns:
        DuckDBReadableConnectionProtocol: A secured read-only database connection.

    Raises:
        Exception: If connection fails after retries.
    """
    res = self.get_readonly_connection_result(max_retries=max_retries, use_pool=use_pool)
    if isinstance(res, Ok):
      return res.value
    raw_exc = str(res.error.details.get("raw_exception") or "IOException")
    raw_msg = str(res.error.details.get("raw_message") or res.error.message)
    if raw_exc == "RuntimeError":
      raise RuntimeError(raw_msg)
    raise duckdb.IOException(raw_msg)

  def get_pooled_readonly_connection(self, max_retries: int = 3) -> DuckDBReadableConnectionProtocol:
    """
    Acquires a restricted Read-Only connection from the thread-safe connection pool,
    opening a new connection if the pool is currently empty.

    Args:
        max_retries (int): Maximum retry attempts for transient file lock contention.

    Returns:
        DuckDBReadableConnectionProtocol: Pooled read-only DuckDB connection proxy.
    """
    return self.get_readonly_connection(max_retries=max_retries, use_pool=True)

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

  def get_readonly_cursor(
    self,
    max_retries: int = 3,
    use_pool: bool = False,
  ) -> ReadOnlyDuckDBCursorProxy:
    """
    Opens a read-only DuckDB connection (with attached `jaeb` clinical tables when present)
    and returns a `ReadOnlyDuckDBCursorProxy` that enforces both DuckDB `read_only=True` and
    `ensure_readonly_sql` AST inspection, automatically closing the underlying connection when
    the cursor is closed.

    Args:
        max_retries (int): Maximum retry attempts for transient file lock contention.
        use_pool (bool): If True, checks out a pooled read-only connection and returns it on close.

    Returns:
        ReadOnlyDuckDBCursorProxy: Sandboxed read-only DuckDB cursor proxy.
    """
    conn = self.get_readonly_connection(max_retries=max_retries, use_pool=use_pool)
    raw_cursor = conn.cursor()
    inner_target = raw_cursor._inner if isinstance(raw_cursor, ReadOnlyDuckDBCursorProxy) else raw_cursor
    if settings.resolve_jaeb_duckdb_path():
      inner_target.execute("SET search_path = 'main,jaeb,jaeb.main';")
    return ReadOnlyDuckDBCursorProxy(inner_target, release_fn=conn.close)

  @contextlib.contextmanager
  def readonly_cursor_scope(
    self,
    max_retries: int = 3,
    use_pool: bool = False,
  ) -> Generator[ReadOnlyDuckDBCursorProxy, None, None]:
    """
    Context manager yielding a `ReadOnlyDuckDBCursorProxy` and guaranteeing that both the cursor
    and the underlying read-only DuckDB connection are closed upon exit.

    Args:
        max_retries (int): Maximum retry attempts for transient file lock contention.
        use_pool (bool): If True, uses a pooled read-only connection.

    Yields:
        ReadOnlyDuckDBCursorProxy: Active sandboxed read-only DuckDB cursor.
    """
    cursor = self.get_readonly_cursor(max_retries=max_retries, use_pool=use_pool)
    try:
      yield cursor
    finally:
      cursor.close()


# Global instance configured with settings parameters
duckdb_manager = DuckDBManager(settings.DUCKDB_PATH)


def get_olap_db() -> Generator[duckdb.DuckDBPyConnection, None, None]:
  """
  FastAPI Dependency.
  Yields a standard DuckDB connection and ensures it closes after the request.
  Useful for Admin operations or Schema introspection.

  Yields:
      duckdb.DuckDBPyConnection: Active Read-Write DuckDB connection.
  """
  conn = duckdb_manager.get_connection()
  try:
    yield conn
  finally:
    conn.close()


def get_readonly_olap_db() -> Generator[DuckDBReadableConnectionProtocol, None, None]:
  """
  FastAPI Dependency.
  Yields a sandboxed Read-Only DuckDB connection and ensures it closes after the request.

  Yields:
      DuckDBReadableConnectionProtocol: Active Read-Only DuckDB connection.
  """
  conn = duckdb_manager.get_readonly_connection()
  try:
    yield conn
  finally:
    conn.close()


def get_readonly_olap_cursor() -> Generator[DuckDBCursorProtocol, None, None]:
  """
  FastAPI Dependency.
  Yields a sandboxed read-only DuckDB cursor with access to both hospital analytics tables (`main`)
  and Jaeb clinical tables (`jaeb` from `/mnt/data/t1d`), closing both cursor and connection after the request.

  Yields:
      DuckDBCursorProtocol: Active Read-Only DuckDB cursor proxy.
  """
  with duckdb_manager.readonly_cursor_scope() as cursor:
    yield cursor
