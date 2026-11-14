"""Tests for DuckDB manager error paths and dependency helper."""

from collections.abc import Callable
from pathlib import Path
from unittest.mock import MagicMock

import duckdb
import duckdb.sqltypes as sqltypes
import pytest

from app.core.result import Err, ErrorCode, Ok
from app.database.duckdb import (
  DuckDBManager,
  duckdb_manager,
  get_olap_db,
  get_readonly_olap_db,
  register_duckdb_udfs,
  run_in_duckdb_thread,
)


def test_duckdb_manager_connection_errors(monkeypatch: pytest.MonkeyPatch) -> None:
  """
  Ensure connection errors return `Err(AppError)` with `DUCKDB_STORAGE_ERROR` for read-write and read-only paths.

  Args:
      monkeypatch (pytest.MonkeyPatch): Pytest monkeypatch fixture for overriding attributes and environment variables.
  """

  def _raise(database: str = ":memory:", read_only: bool = False, config: dict[str, str] | None = None) -> None:
    """
    Simulates a DuckDB connection failure.

    Args:
        database (str): Target database path.
        read_only (bool): Read-only flag.
        config (dict[str, str] | None): Optional DuckDB configuration dictionary.

    Raises:
        RuntimeError: Always raised.
    """
    _ = (database, read_only, config)
    raise RuntimeError("boom")

  monkeypatch.setattr(duckdb, "connect", _raise)

  manager = DuckDBManager("missing.duckdb")

  rw_err = manager.get_connection_result()
  assert isinstance(rw_err, Err)
  assert rw_err.error.code == ErrorCode.DUCKDB_STORAGE_ERROR
  assert "boom" in rw_err.error.message
  assert "raw_exception" not in rw_err.error.details

  ro_err = manager.get_readonly_connection_result()
  assert isinstance(ro_err, Err)
  assert ro_err.error.code == ErrorCode.DUCKDB_STORAGE_ERROR
  assert "boom" in ro_err.error.message
  assert "raw_exception" not in ro_err.error.details

  rw_zero = manager.get_connection_result(max_retries=0)
  assert isinstance(rw_zero, Err)
  ro_zero = manager.get_readonly_connection_result(max_retries=0)
  assert isinstance(ro_zero, Err)


def test_duckdb_manager_get_connection_lock_retry(monkeypatch: pytest.MonkeyPatch) -> None:
  """
  Verify `get_connection_result` and `get_readonly_connection_result` retry on transient lock IOExceptions.

  Args:
      monkeypatch (pytest.MonkeyPatch): Pytest monkeypatch fixture for overriding attributes and environment variables.
  """
  attempts = 0
  mock_conn = MagicMock()

  def _flaky_connect(
    database: str = ":memory:",
    read_only: bool = False,
    config: dict[str, str] | None = None,
  ) -> MagicMock:
    """
    Simulate a transient DuckDB file lock IOException on the first attempt.

    Args:
        database (str): Target DuckDB database path or `:memory:` specifier.
        read_only (bool): Whether the DuckDB connection is opened in read-only mode.
        config (dict[str, str] | None): Optional DuckDB engine configuration dictionary.

    Returns:
        MagicMock: Mock DuckDB connection after transient lock contention succeeds.

    Raises:
        duckdb.IOException: Simulated `duckdb.IOException` raised intentionally to verify error handling.
    """
    _ = (database, read_only, config)
    nonlocal attempts
    attempts += 1
    if attempts < 2:
      raise duckdb.IOException("Could not set lock on file")
    return mock_conn

  monkeypatch.setattr(duckdb, "connect", _flaky_connect)
  monkeypatch.setattr("time.sleep", lambda _s: None)

  manager = DuckDBManager("locked.duckdb")
  rw_res = manager.get_connection_result(max_retries=3)
  assert isinstance(rw_res, Ok)
  assert rw_res.value is mock_conn
  assert attempts == 2

  attempts = 0
  ro_res = manager.get_readonly_connection_result(max_retries=3)
  assert isinstance(ro_res, Ok)
  assert ro_res.value is mock_conn
  assert attempts == 2

  from app.database.duckdb import ReadOnlyDuckDBConnectionProxy

  mem_manager = DuckDBManager(":memory:")
  ro_proxy_res = mem_manager.get_readonly_connection_result(max_retries=1)
  assert isinstance(ro_proxy_res, Ok)
  assert isinstance(ro_proxy_res.value, ReadOnlyDuckDBConnectionProxy)
  assert ro_proxy_res.value.inner is mock_conn

  monkeypatch.setattr(duckdb, "connect", lambda *_a, **_kw: (_ for _ in ()).throw(duckdb.IOException("Disk full")))
  disk_rw = manager.get_connection_result(max_retries=3)
  assert isinstance(disk_rw, Err)
  assert "Disk full" in disk_rw.error.message
  disk_ro = manager.get_readonly_connection_result(max_retries=3)
  assert isinstance(disk_ro, Err)
  assert "Disk full" in disk_ro.error.message


def test_get_olap_db_yields_and_closes(monkeypatch: pytest.MonkeyPatch) -> None:
  """
  Validate `get_olap_db` unwraps `get_connection_result` via `unwrap_or_raise_http` and closes on exit.

  Args:
      monkeypatch (pytest.MonkeyPatch): Pytest monkeypatch fixture for overriding attributes and environment variables.
  """
  mock_conn = MagicMock()
  monkeypatch.setattr(duckdb_manager, "get_connection_result", lambda: Ok(mock_conn))

  gen = get_olap_db()
  conn = next(gen)
  assert conn is mock_conn

  gen.close()
  mock_conn.close.assert_called_once()


def test_get_readonly_olap_db_yields_and_closes(monkeypatch: pytest.MonkeyPatch) -> None:
  """
  Validate `get_readonly_olap_db` unwraps `get_readonly_connection_result` and closes on exit.

  Args:
      monkeypatch (pytest.MonkeyPatch): Pytest monkeypatch fixture for overriding attributes and environment variables.
  """
  mock_conn = MagicMock()
  monkeypatch.setattr(duckdb_manager, "get_readonly_connection_result", lambda: Ok(mock_conn))

  gen = get_readonly_olap_db()
  conn = next(gen)
  assert conn is mock_conn

  gen.close()
  mock_conn.close.assert_called_once()


def test_register_duckdb_udfs_handles_errors_and_non_callable() -> None:
  """Verify `register_duckdb_udfs` gracefully handles connections without `create_function` or raising errors."""

  class _ConnWithoutUdf:
    """Minimal connection double implementing `DuckDBConnectionProtocol` without `create_function`."""

    def execute(self, query: str) -> MagicMock:
      """
      No-op query execution.

      Args:
          query (str): SQL query or natural-language search query string.

      Returns:
          MagicMock: Simulated cursor or connection result returned after query execution.
      """
      _ = query
      return MagicMock()

    def close(self) -> None:
      """No-op close."""

  register_duckdb_udfs(_ConnWithoutUdf())

  called = 0

  class _FailingUdfConn:
    """Connection double implementing `DuckDBUdfConnectionProtocol` that raises on `create_function`."""

    def create_function(
      self,
      name: str,
      function: Callable[..., str],
      parameters: list[sqltypes.DuckDBPyType] | None = None,
      return_type: sqltypes.DuckDBPyType | None = None,
      *,
      side_effects: bool = False,
    ) -> None:
      """
      Raises `RuntimeError` when called.

      Args:
          name (str): Target UDF, strategy, or entity identifier string.
          function (Callable[..., str]): Python callable registered as a DuckDB scalar UDF.
          parameters (list[sqltypes.DuckDBPyType] | None):
              Optional list of DuckDB parameter SQL types for UDF registration.
          return_type (sqltypes.DuckDBPyType | None): Optional DuckDB return SQL type for UDF registration.
          side_effects (bool): Whether the registered DuckDB UDF is marked as having side effects.

      Raises:
          RuntimeError: Simulated `RuntimeError` raised intentionally to verify error handling.
      """
      nonlocal called
      _ = (name, function, parameters, return_type, side_effects)
      called += 1
      raise RuntimeError("udf conflict")

  register_duckdb_udfs(_FailingUdfConn())
  assert called == 1


@pytest.mark.asyncio
async def test_run_in_duckdb_thread_executes_callable() -> None:
  """Verify `run_in_duckdb_thread` offloads a synchronous function and returns its value."""
  res = await run_in_duckdb_thread(lambda a, b: a + b, 7, 8)
  assert res == 15


@pytest.mark.asyncio
async def test_get_readonly_connection_async_result_and_udf_skip() -> None:
  """Verify `get_readonly_connection_async_result` and `register_duckdb_udfs` error logging branch."""
  from app.core.result import Ok
  from app.database.duckdb import DuckDBManager, DuckDBUdfConnectionProtocol, register_duckdb_udfs

  mgr = DuckDBManager(":memory:")
  res = await mgr.get_readonly_connection_async_result()
  assert isinstance(res, Ok)
  cur = res.value.cursor()
  cur.execute("SELECT 1 UNION ALL SELECT 2")
  assert len(cur.fetchmany(1)) == 1
  cur.close()
  res.value.close()

  class FailingUdfConn(DuckDBUdfConnectionProtocol):
    """Test double that raises RuntimeError on `create_function`."""

    def create_function(
      self,
      name: str,
      function: Callable[..., str],
      parameters: list[sqltypes.DuckDBPyType] | None = None,
      return_type: sqltypes.DuckDBPyType | None = None,
      *,
      side_effects: bool = False,
    ) -> None:
      """
      Raise RuntimeError to exercise the UDF registration skip diagnostic.

      Args:
          name (str): Target UDF, strategy, or entity identifier string.
          function (Callable[..., str]): Python callable registered as a DuckDB scalar UDF.
          parameters (list[sqltypes.DuckDBPyType] | None):
              Optional list of DuckDB parameter SQL types for UDF registration.
          return_type (sqltypes.DuckDBPyType | None): Optional DuckDB return SQL type for UDF registration.
          side_effects (bool): Whether the registered DuckDB UDF is marked as having side effects.

      Raises:
          RuntimeError: Simulated `RuntimeError` raised intentionally to verify error handling.
      """
      _ = (name, function, parameters, return_type, side_effects)
      raise RuntimeError("already registered")

  register_duckdb_udfs(FailingUdfConn())


@pytest.mark.asyncio
async def test_duckdb_connection_err_propagation_across_services(
  monkeypatch: pytest.MonkeyPatch,
  tmp_path: Path,
) -> None:
  """
  Verify clean `Err(AppError)` propagation when DuckDB connection factories return `Err`

  across `analytics_service`, `export_service`, `widget_service`, `data_ingestion`,
  `execution_service`, `schema_service`, and `sql_generator`.

  Args:
      monkeypatch (pytest.MonkeyPatch): Pytest monkeypatch fixture.
      tmp_path (Path): Pytest temporary path fixture.
  """
  import uuid
  from app.core.result import AppError
  from app.models.dashboard import Dashboard, Widget
  from app.schemas.ai import SQLExecutionRequest
  from app.services import data_ingestion
  from app.services.analytics_service import analytics_service
  from app.services.dashboard.export_service import DashboardExportService
  from app.services.dashboard.widget_service import DashboardWidgetService
  from app.services.execution_service import execution_service
  from app.services.schema import SchemaService
  from app.services.sql_generator import sql_generator

  storage_err = Err(AppError(code=ErrorCode.DUCKDB_STORAGE_ERROR, message="duckdb unavailable", status_code=503))

  def _err_factory() -> Err[AppError]:
    """
    Returns `Err(AppError)` simulating DuckDB connection unavailability.

    Returns:
        Err[AppError]: Simulated storage error.
    """
    return storage_err

  # 1. AnalyticsService._fetch_census_rows_sync returns empty list on Err
  assert analytics_service._fetch_census_rows_sync(_err_factory) == []

  # 2. DashboardWidgetService.validate_sql_query_result propagates Err
  w_svc = DashboardWidgetService()
  w_val = w_svc.validate_sql_query_result("SELECT 1", conn_factory=_err_factory)
  assert isinstance(w_val, Err)
  assert w_val.error.code == ErrorCode.DUCKDB_STORAGE_ERROR

  # 3. DashboardExportService propagates Err for dashboard JSON/CSV, widget SQL, and PDF exports
  exp_svc = DashboardExportService()
  dash = Dashboard(id=uuid.uuid4(), name="Ops", owner_id=uuid.uuid4())
  sql_widget = Widget(
    id=uuid.uuid4(),
    dashboard_id=dash.id,
    title="Census",
    type="SQL",
    visualization="table",
    config={"query": "SELECT 1"},
  )
  dash.widgets = [sql_widget]

  assert isinstance(exp_svc.build_dashboard_export_content(dash, "json", conn_factory=_err_factory), Err)
  assert isinstance(exp_svc.build_widget_export_content(dash, sql_widget, "json", conn_factory=_err_factory), Err)
  assert isinstance(await exp_svc.build_dashboard_pdf_async(dash, "a@b.org", conn_factory=_err_factory), Err)

  # 4. DataIngestionService.ingest_all_csvs logs critical warning and returns [] on Err
  d_dir = Path(str(tmp_path)) / "err_data"
  d_dir.mkdir(parents=True, exist_ok=True)
  (d_dir / "hospital_data.csv").write_text("id\n1\n", encoding="utf-8")
  monkeypatch.setattr(data_ingestion, "DATA_DIR", str(d_dir))
  monkeypatch.setattr("app.services.data_ingestion.duckdb_manager.get_connection_result", _err_factory)
  assert data_ingestion.DataIngestionService.ingest_all_csvs() == []

  # 5. ExecutionService.execute_sql_batch and _execute_single_sql_sync handle Err cleanly
  batch_out = execution_service.execute_sql_batch(
    [(sql_widget, {"query": "SELECT 1"}, "k1")],
    conn_factory=_err_factory,
  )
  assert batch_out[sql_widget.id] == {"error": "Internal Database Error"}

  single_out = execution_service._execute_single_sql_sync(
    {"query": "SELECT 1"},
    lambda _cur, _cfg: {"data": [], "columns": []},
    _err_factory,
  )
  assert single_out == {"error": "duckdb unavailable"}

  # 6. SchemaService.get_schema_context_result handles Err from manager
  class _ErrSchemaMgr:
    """Stub schema manager returning `Err` from `get_readonly_connection_result`."""

    def get_readonly_connection_result(self) -> Err[AppError]:
      """
      Returns `storage_err`.

      Returns:
          Err[AppError]: Storage error result.
      """
      return storage_err

  schema_err = SchemaService(manager=_ErrSchemaMgr()).get_schema_context_result()
  assert isinstance(schema_err, Err)
  assert schema_err.error.code == ErrorCode.DATABASE_UNAVAILABLE

  # 7. SQLGeneratorService.execute_sql_preview_result handles Err from conn_factory and explicit olap_conn
  prev_res = await sql_generator.execute_sql_preview_result(
    SQLExecutionRequest(sql="SELECT 1"),
    conn_factory=_err_factory,
  )
  assert isinstance(prev_res, Ok)
  assert prev_res.value.error == "duckdb unavailable"

  preopened_res = DuckDBManager(":memory:").get_readonly_connection_result()
  assert isinstance(preopened_res, Ok)
  try:
    prev_ok = await sql_generator.execute_sql_preview_result(
      SQLExecutionRequest(sql="SELECT 1 AS v"),
      olap_conn=preopened_res.value,
    )
    assert isinstance(prev_ok, Ok)
    assert prev_ok.value.data == [{"v": 1}]
  finally:
    preopened_res.value.close()
