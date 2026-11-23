"""
SQL Runner Strategy.

This module executes SQL logic against the analytical engine.
Security is primarily enforced by the Database Connection itself (Read-Only Mode).
We perform basic syntax checking but defer execution policy to DuckDB.
"""

from __future__ import annotations

import asyncio
import logging

from app.core.result import AppError, AppResult, Err, ErrorCode, Ok
from app.database.duckdb_sql_guard import (
  DuckDBCursorProtocol,
  validate_query_ast_result,
)
from app.schemas.execution import SqlRunnerPayload, SqlRunnerResultDict
from typing import TYPE_CHECKING

if TYPE_CHECKING:
  from app.schemas.json_types import JsonValue, SqlRow
  from collections.abc import Mapping

logger = logging.getLogger(__name__)


class SQLSecurityError(Exception):
  """Raised when a query violates security policies (Legacy checking)."""


def validate_query_ast(query: str) -> None:
  """
  Parses the SQL query to ensure it is valid SQL structure.

  Args:
      query (str): The raw SQL string.

  Raises:
      SQLSecurityError: If the query cannot be parsed or is empty.
  """
  res = validate_query_ast_result(query)
  if isinstance(res, Err):
    raise SQLSecurityError(res.error.message)


def execute_sql_result(cursor: DuckDBCursorProtocol, config: Mapping[str, JsonValue]) -> AppResult[SqlRunnerPayload]:
  """
  Executes a SQL query against a DuckDB cursor and returns a strongly typed `AppResult[SqlRunnerPayload]`.

  Args:
      cursor (DuckDBCursorProtocol): Active DuckDB cursor object.
      config (Mapping[str, JsonValue]): Widget configuration dictionary containing `query` and optional `max_rows`.

  Returns:
      AppResult[SqlRunnerPayload]: `Ok(SqlRunnerPayload)` on success, or `Err(AppError)` on validation/execution failure.
  """
  raw_query = config.get("query", "")
  query: str = str(raw_query).strip() if raw_query is not None else ""
  if not query:
    return Err(
      AppError(
        code=ErrorCode.SQL_VALIDATION_ERROR,
        message="Missing SQL query in widget configuration.",
        status_code=400,
      )
    )

  ast_res = validate_query_ast_result(query)
  if isinstance(ast_res, Err):
    logger.warning(f"AST Parse Warning: {ast_res.error.message}")

  try:
    logger.debug(f"Executing SQL Widget: {query}")
    cursor.execute(query)

    if cursor.description:
      columns: list[str] = [str(desc[0]) for desc in cursor.description]
      max_rows = config.get("max_rows")
      rows = (
        cursor.fetchmany(max_rows)
        if isinstance(max_rows, int) and not isinstance(max_rows, bool) and max_rows > 0
        else cursor.fetchall()
      )
      results: list[SqlRow] = [dict(zip(columns, row, strict=False)) for row in rows]
      return Ok(SqlRunnerPayload(data=results, columns=columns))
    return Ok(SqlRunnerPayload(data=[], columns=[]))
  except Exception as e:
    error_msg = f"SQL Execution Error: {e!s}"
    logger.exception("SQL Widget Error")
    return Err(
      AppError(
        code=ErrorCode.SQL_EXECUTION_ERROR,
        message=error_msg,
        status_code=400,
      )
    )


def run_sql_widget(cursor: DuckDBCursorProtocol, config: Mapping[str, JsonValue]) -> SqlRunnerResultDict:
  """
  Executes the configured SQL query against the provided DuckDB cursor.

  Args:
      cursor (DuckDBCursorProtocol): An active DuckDB cursor object (from a Read-Only connection).
      config (Mapping[str, JsonValue]): Widget configuration dictionary containing `'query'`.

  Returns:
      SqlRunnerResultDict: Dictionary containing `'data'`, `'columns'`, and `'error'`.
  """
  result = execute_sql_result(cursor, config)
  if isinstance(result, Ok):
    return {
      "data": result.value.data,
      "columns": result.value.columns,
      "error": None,
    }
  return {
    "data": [],
    "columns": [],
    "error": result.error.message,
  }


async def run_sql_widget_async(cursor: DuckDBCursorProtocol, config: Mapping[str, JsonValue]) -> SqlRunnerResultDict:
  """
  Asynchronously executes a SQL widget query in a worker thread via `asyncio.to_thread`.

  Args:
      cursor (DuckDBCursorProtocol): Active DuckDB cursor object.
      config (Mapping[str, JsonValue]): Widget configuration dictionary.

  Returns:
      SqlRunnerResultDict: Execution result dictionary containing `data`, `columns`, and `error`.
  """
  return await asyncio.to_thread(run_sql_widget, cursor, config)


__all__ = [
  "DuckDBCursorProtocol",
  "SQLSecurityError",
  "execute_sql_result",
  "run_sql_widget",
  "run_sql_widget_async",
  "validate_query_ast",
  "validate_query_ast_result",
]
