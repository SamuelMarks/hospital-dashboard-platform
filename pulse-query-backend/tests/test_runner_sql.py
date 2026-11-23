"""
Tests for the SQL Runner Service Integration.

Verifies query execution flow and error handling from the Database layer.
"""

from unittest.mock import MagicMock

import pytest

from app.core.result import AppError, Err, ErrorCode
from app.services.runners import sql as sql_runner
from app.services.runners.sql import run_sql_widget, run_sql_widget_async
from typing import TYPE_CHECKING

if TYPE_CHECKING:
  from app.schemas.json_types import JsonObject


def test_run_sql_widget_success() -> None:
  """Test a successful SQL SELECT query returning rows."""
  mock_cursor = MagicMock()
  mock_cursor.description = [("id", "string"), ("value", "int")]
  mock_cursor.fetchall.return_value = [("row1", 100), ("row2", 200)]

  config = {"query": "SELECT * FROM table"}
  result = run_sql_widget(mock_cursor, config)

  assert result["error"] is None
  assert len(result["data"]) == 2
  assert result["data"][0] == {"id": "row1", "value": 100}


def test_run_sql_widget_attempts_execution_on_drop() -> None:
  """Test that 'DROP TABLE' queries are attempted on the read-only cursor and DB errors are surfaced."""
  mock_cursor = MagicMock()
  mock_cursor.execute.side_effect = Exception("Catalog Error: Cannot drop table in read-only mode")

  config = {"query": "DROP TABLE critical_data;"}
  result = run_sql_widget(mock_cursor, config)

  mock_cursor.execute.assert_called()
  assert result["error"] is not None
  assert "Catalog Error" in result["error"]


def test_run_sql_widget_attempts_execution_on_update() -> None:
  """Test that 'UPDATE' queries are attempted and read-only DB errors are surfaced."""
  mock_cursor = MagicMock()
  mock_cursor.execute.side_effect = Exception("Access Error: Cannot modify")

  config = {"query": "UPDATE stats SET val = 0"}
  result = run_sql_widget(mock_cursor, config)

  mock_cursor.execute.assert_called()
  assert result["error"] is not None
  assert "Access Error" in result["error"]


def test_run_sql_widget_allows_complex_selects() -> None:
  """Test that complex SELECT queries (CTEs, Joins) are allowed."""
  mock_cursor = MagicMock()
  mock_cursor.description = [("cnt", "int")]
  mock_cursor.fetchall.return_value = [(10,)]

  valid_query = """
    WITH data AS (SELECT * FROM t)
    SELECT count(*) as cnt FROM data
    """
  config = {"query": valid_query}
  result = run_sql_widget(mock_cursor, config)

  mock_cursor.execute.assert_called_with(valid_query.strip())
  assert result["error"] is None


def test_run_sql_widget_execution_error() -> None:
  """Test that runtime errors during SQL execution are caught and returned formatted."""
  mock_cursor = MagicMock()
  mock_cursor.execute.side_effect = Exception("Database Locked")

  config = {"query": "SELECT * FROM locked_table"}
  result = run_sql_widget(mock_cursor, config)

  assert result["error"] is not None
  assert "SQL Execution Error" in result["error"]
  assert "Database Locked" in result["error"]


def test_run_sql_widget_missing_query() -> None:
  """Ensure missing SQL returns an error payload."""
  mock_cursor = MagicMock()
  config: JsonObject = {}

  result = run_sql_widget(mock_cursor, config)

  assert result["error"] is not None
  assert "Missing SQL query" in result["error"]


def test_run_sql_widget_no_result_set() -> None:
  """Queries with no cursor description should return empty data without error."""
  mock_cursor = MagicMock()
  mock_cursor.description = None

  config = {"query": "SET some_setting = 1"}
  result = run_sql_widget(mock_cursor, config)

  assert result["error"] is None
  assert result["data"] == []
  assert result["columns"] == []


def test_run_sql_widget_continues_on_validation_warning(monkeypatch: pytest.MonkeyPatch) -> None:
  """
  Validation warnings should not prevent execution.

  Args:
      monkeypatch (pytest.MonkeyPatch): Pytest monkeypatch fixture for overriding attributes and environment variables.
  """
  mock_cursor = MagicMock()
  mock_cursor.description = [("id", "int")]
  mock_cursor.fetchall.return_value = [(1,)]

  monkeypatch.setattr(
    sql_runner,
    "validate_query_ast_result",
    lambda _q: Err(AppError(code=ErrorCode.SQL_VALIDATION_ERROR, message="bad")),
  )

  result = run_sql_widget(mock_cursor, {"query": "SELECT 1"})
  assert result["error"] is None


def test_run_sql_widget_respects_max_rows() -> None:
  """Max rows should use fetchmany to limit result set."""
  mock_cursor = MagicMock()
  mock_cursor.description = [("id", "int")]
  mock_cursor.fetchmany.return_value = [(1,)]

  result = run_sql_widget(mock_cursor, {"query": "SELECT 1", "max_rows": 1})

  mock_cursor.fetchmany.assert_called_once_with(1)
  assert result["data"] == [{"id": 1}]


@pytest.mark.asyncio
async def test_run_sql_widget_async_offloads_to_thread() -> None:
  """Verify `run_sql_widget_async` executes query in a background thread and returns result."""
  mock_cursor = MagicMock()
  mock_cursor.description = [("col", "int")]
  mock_cursor.fetchall.return_value = [(99,)]

  res = await run_sql_widget_async(mock_cursor, {"query": "SELECT 99 AS col"})
  assert res["error"] is None
  assert res["data"] == [{"col": 99}]
