"""
DuckDB Read-Only Connection and Cursor Proxies.

Provides sandboxed read-only cursor, `:memory:` connection, and pooled connection
wrappers enforcing AST-level SQL validation and deterministic resource release.
"""

from __future__ import annotations


from app.database.duckdb_sql_guard import (
  DuckDBCursorProtocol,
  DuckDBFetchableProtocol,
  DuckDBReadableConnectionProtocol,
  ensure_readonly_sql,
)
from typing import TYPE_CHECKING

if TYPE_CHECKING:
  from app.schemas.json_types import SqlScalar
  import duckdb
  from collections.abc import Callable, Sequence


class ReadOnlyDuckDBCursorProxy:
  """Read-only cursor wrapper enforcing AST-level read-only validation before delegating to a DuckDB cursor."""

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
    """
    Returns cursor column metadata tuples after query execution.

    Returns:
        Sequence[Sequence[str | int | None]] | None: Column metadata tuples or `None` before execution.
    """
    raw_desc = self._inner.description
    if raw_desc is None:
      return None
    return [(str(col[0]),) for col in raw_desc]

  def execute(self, query: str) -> ReadOnlyDuckDBCursorProxy:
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
    """
    Returns the underlying DuckDB connection.

    Returns:
        duckdb.DuckDBPyConnection: Wrapped native DuckDB connection.
    """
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
    Validates that `query` is read-only and executes it on an isolated cursor from the underlying connection.

    Args:
        query (str): SQL query string to execute.

    Returns:
        ReadOnlyDuckDBCursorProxy: Read-only proxy wrapping the cursor execution result.
    """
    ensure_readonly_sql(query)
    raw_cur = self._inner.cursor()
    raw_cur.execute(query)
    return ReadOnlyDuckDBCursorProxy(raw_cur)

  def close(self) -> None:
    """Closes the underlying connection."""
    self._inner.close()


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
    """
    Returns the underlying read-only DuckDB connection.

    Returns:
        DuckDBReadableConnectionProtocol: Wrapped read-only DuckDB connection.
    """
    return self._inner

  def cursor(self) -> DuckDBCursorProtocol | duckdb.DuckDBPyConnection:
    """
    Returns a cursor from the underlying read-only DuckDB connection.

    Returns:
        DuckDBCursorProtocol | duckdb.DuckDBPyConnection: Cursor on the underlying connection.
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


__all__ = [
  "PooledReadOnlyDuckDBConnectionProxy",
  "ReadOnlyDuckDBConnectionProxy",
  "ReadOnlyDuckDBCursorProxy",
]
