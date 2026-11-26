"""
DuckDB Facade and FastAPI OLAP Dependencies.

Re-exports read-only SQL AST guards (`duckdb_sql_guard`), connection/cursor proxies
(`duckdb_proxies`), and thread-safe connection lifecycle (`duckdb_manager`), while
exposing FastAPI dependencies backed by `AppResult` and `unwrap_or_raise_http`.
"""

from __future__ import annotations


from app.core.result import unwrap_or_raise_http
from app.database.duckdb_manager import (
  DuckDBManager,
  attach_jaeb_readonly,
  duckdb_manager,
  register_duckdb_udfs,
  resolve_duckdb_connection_result,
  run_in_duckdb_thread,
)
from app.database.duckdb_proxies import (
  PooledReadOnlyDuckDBConnectionProxy,
  ReadOnlyDuckDBConnectionProxy,
  ReadOnlyDuckDBCursorProxy,
)
from app.database.duckdb_sql_guard import (
  DuckDBConnectionProtocol,
  DuckDBCursorProtocol,
  DuckDBFetchableProtocol,
  DuckDBReadableConnectionProtocol,
  DuckDBUdfConnectionProtocol,
  ensure_readonly_sql,
)
from typing import TYPE_CHECKING

if TYPE_CHECKING:
  import duckdb
  from collections.abc import Generator


def get_olap_db() -> Generator[duckdb.DuckDBPyConnection, None, None]:
  """
  FastAPI Dependency yielding a Read-Write DuckDB connection via `unwrap_or_raise_http`

  and ensuring deterministic closure after the request.

  Yields:
      duckdb.DuckDBPyConnection: Active Read-Write DuckDB connection.
  """
  with duckdb_manager.read_write_lock():
    conn = unwrap_or_raise_http(duckdb_manager.get_connection_result())
    try:
      yield conn
    finally:
      conn.close()


def get_readonly_olap_db() -> Generator[DuckDBReadableConnectionProtocol, None, None]:
  """
  FastAPI Dependency yielding a sandboxed Read-Only DuckDB connection via `unwrap_or_raise_http`

  and ensuring deterministic closure after the request.

  Yields:
      DuckDBReadableConnectionProtocol: Active Read-Only DuckDB connection.
  """
  with duckdb_manager.read_write_lock():
    conn = unwrap_or_raise_http(duckdb_manager.get_readonly_connection_result())
    try:
      yield conn
    finally:
      conn.close()


def get_readonly_olap_cursor() -> Generator[DuckDBCursorProtocol, None, None]:
  """
  FastAPI Dependency yielding a sandboxed read-only DuckDB cursor with access to both

  hospital analytics tables (`main`) and Jaeb clinical tables (`jaeb`), closing both cursor
  and connection after the request.

  Yields:
      DuckDBCursorProtocol: Active Read-Only DuckDB cursor proxy.
  """
  with duckdb_manager.readonly_cursor_scope() as cursor:
    yield cursor


__all__ = [
  "DuckDBConnectionProtocol",
  "DuckDBCursorProtocol",
  "DuckDBFetchableProtocol",
  "DuckDBManager",
  "DuckDBReadableConnectionProtocol",
  "DuckDBUdfConnectionProtocol",
  "PooledReadOnlyDuckDBConnectionProxy",
  "ReadOnlyDuckDBConnectionProxy",
  "ReadOnlyDuckDBCursorProxy",
  "attach_jaeb_readonly",
  "duckdb_manager",
  "ensure_readonly_sql",
  "get_olap_db",
  "get_readonly_olap_cursor",
  "get_readonly_olap_db",
  "register_duckdb_udfs",
  "resolve_duckdb_connection_result",
  "run_in_duckdb_thread",
]
