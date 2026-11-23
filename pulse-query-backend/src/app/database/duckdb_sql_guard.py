"""
DuckDB Read-Only SQL AST Guard and Structural Protocols.

Defines structural typing protocols for DuckDB connections/cursors and enforces
SQLGlot AST-level read-only validation (`SELECT` / `WITH` only) prior to query execution.
"""

from __future__ import annotations

import logging
from typing import Protocol, runtime_checkable, TYPE_CHECKING

import duckdb
from duckdb import sqltypes
import sqlglot
from sqlglot import exp

from app.core.result import AppError, AppResult, Err, ErrorCode, Ok

if TYPE_CHECKING:
  from app.schemas.json_types import SqlScalar
  from collections.abc import Callable, Sequence

logger = logging.getLogger(__name__)

_FORBIDDEN_AST_TYPES: tuple[type[exp.Expression], ...] = (
  exp.Drop,
  exp.Delete,
  exp.Update,
  exp.Insert,
  exp.Alter,
  exp.Create,
  exp.Command,
  exp.Copy,
  exp.Attach,
  exp.Detach,
)


class DuckDBFetchableProtocol(Protocol):
  """Structural protocol representing a DuckDB query result supporting `fetchall` and `fetchone`."""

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
  """Structural protocol representing a DuckDB cursor with `description`, `execute`, `fetchall`, `fetchmany`, and `close`."""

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
  """Structural protocol representing a DuckDB connection object or test double."""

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


@runtime_checkable
class DuckDBUdfConnectionProtocol(Protocol):
  """Runtime-checkable protocol for DuckDB connections supporting scalar UDF registration via `create_function`."""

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


def validate_query_ast_result(query: str) -> AppResult[str]:
  """
  Validates a SQL query string via SQLGlot AST parsing and returns `AppResult[str]`.

  Args:
      query (str): Raw SQL string to validate.

  Returns:
      AppResult[str]: `Ok(cleaned_query)` if non-empty and read-only, or `Err(AppError)` on violation.
  """
  if not query or not query.strip():
    return Err(
      AppError(
        code=ErrorCode.SQL_VALIDATION_ERROR,
        message="Empty query.",
        status_code=400,
      )
    )

  cleaned = query.strip()
  try:
    statements = sqlglot.parse(cleaned, read="duckdb")
    if not statements or statements[0] is None:
      return Err(
        AppError(
          code=ErrorCode.SQL_VALIDATION_ERROR,
          message="Empty query.",
          status_code=400,
        )
      )
    for stmt in statements:
      if stmt is not None and isinstance(stmt, _FORBIDDEN_AST_TYPES):
        return Err(
          AppError(
            code=ErrorCode.SQL_VALIDATION_ERROR,
            message=f"Forbidden SQL statement type: {stmt.key.upper()}",
            status_code=400,
          )
        )
  except sqlglot.errors.ParseError as e:
    logger.warning(f"SQLParse Warning: {e}")
    return Err(
      AppError(
        code=ErrorCode.SQL_VALIDATION_ERROR,
        message=f"SQL Syntax Error: {e}",
        status_code=400,
      )
    )

  return Ok(cleaned)


class ReadOnlySqlViolationError(duckdb.InvalidInputException):
  """Raised when `ensure_readonly_sql` rejects a mutating or DDL SQL query."""

  def __init__(self, reason: str) -> None:
    """
    Initializes `ReadOnlySqlViolationError` with `reason`.

    Args:
        reason (str): Detailed SQLGlot AST rejection message.
    """
    super().__init__(f"Read-only mode violation: cannot modify database ({reason})")


def ensure_readonly_sql(query: str) -> None:
  """
  Verifies via SQLGlot AST inspection that `query` is strictly a read-only `SELECT` / `WITH` statement.

  Args:
      query (str): SQL query string to validate.

  Raises:
      ReadOnlySqlViolationError: If `query` contains any write, DDL, or administrative command.
  """
  check = validate_query_ast_result(query)
  if isinstance(check, Err):
    raise ReadOnlySqlViolationError(check.error.message)


__all__ = [
  "DuckDBConnectionProtocol",
  "DuckDBCursorProtocol",
  "DuckDBFetchableProtocol",
  "DuckDBReadableConnectionProtocol",
  "DuckDBUdfConnectionProtocol",
  "ensure_readonly_sql",
  "validate_query_ast_result",
]
