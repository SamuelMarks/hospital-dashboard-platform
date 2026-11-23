"""Tests for DuckDB initialization, macro registration, and error paths."""

from collections.abc import Callable
from pathlib import Path
from unittest.mock import MagicMock

import duckdb
from duckdb import sqltypes
import pytest

from app.database import duckdb_init
from app.database.duckdb import duckdb_manager
from app.database.duckdb_init import create_hospital_macros, init_duckdb_on_startup


class _ConnWithUdfConflict:
  """Stub DuckDB connection that raises `InvalidInputException` when registering a UDF."""

  def __init__(self) -> None:
    """Initializes tracking counters for executed queries and UDF registrations."""
    self.executed_queries: list[str] = []
    self.udf_attempts: int = 0

  def execute(self, query: str) -> None:
    """
    Records the executed SQL statement.

    Args:
        query (str): Executed SQL query string.
    """
    self.executed_queries.append(query)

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
    Simulates a DuckDB UDF conflict (`already exists`).

    Args:
        name (str): UDF name.
        function (Callable[..., str]): UDF callable.
        parameters (list[sqltypes.DuckDBPyType] | None): Parameter types.
        return_type (sqltypes.DuckDBPyType | None): Return type.
        side_effects (bool): Side effects flag.

    Raises:
        duckdb.InvalidInputException: Always raised.
    """
    _ = (name, function, parameters, return_type, side_effects)
    self.udf_attempts += 1
    raise duckdb.InvalidInputException("already exists")


class _ConnWithExecuteFailure:
  """Stub DuckDB connection that raises `RuntimeError` on `execute`."""

  def __init__(self) -> None:
    """Initializes tracking counter for failed `execute` calls."""
    self.execute_calls: int = 0

  def execute(self, _query: str) -> None:
    """
    Simulates a fatal SQL execution failure.

    Args:
        _query (str): SQL query string.

    Raises:
        RuntimeError: Always raised.
    """
    self.execute_calls += 1
    raise RuntimeError("boom")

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
    No-op UDF registration.

    Args:
        name (str): UDF name.
        function (Callable[..., str]): UDF callable.
        parameters (list[sqltypes.DuckDBPyType] | None): Parameter types.
        return_type (sqltypes.DuckDBPyType | None): Return type.
        side_effects (bool): Side effects flag.
    """
    _ = (name, function, parameters, return_type, side_effects)


def test_create_hospital_macros_handles_existing_udf() -> None:
  """UDF registration conflicts should be ignored safely while still registering SQL macros."""
  conn = _ConnWithUdfConflict()
  create_hospital_macros(conn)
  assert conn.udf_attempts == 1
  assert len(conn.executed_queries) >= 2
  assert any("SAFE_DIV" in q for q in conn.executed_queries)


def test_create_hospital_macros_handles_execute_errors(caplog: pytest.LogCaptureFixture) -> None:
  """
  Unexpected macro registration errors should be caught and logged with exception type.

  Args:
      caplog (pytest.LogCaptureFixture): Pytest log capture fixture inspecting emitted log records.
  """
  import logging

  caplog.set_level(logging.ERROR)
  conn = _ConnWithExecuteFailure()
  create_hospital_macros(conn)
  assert conn.execute_calls == 1
  assert "Failed to register DuckDB macros (RuntimeError)" in caplog.text
  assert "RuntimeError: boom" in caplog.text


def test_init_duckdb_on_startup_registers_macros_and_closes_connection(
  tmp_path: Path,
  monkeypatch: pytest.MonkeyPatch,
) -> None:
  """
  Verifies `init_duckdb_on_startup` registers executable clinical macros (`SAFE_DIV`, `IS_BOTTLENECK`)

  against a real DuckDB instance and guarantees connection closure even if macro setup raises.

  Args:
      tmp_path (Path): Temporary filesystem directory unique to the current test invocation.
      monkeypatch (pytest.MonkeyPatch): Pytest monkeypatch fixture for overriding attributes and environment variables.
  """
  temp_db = str(tmp_path / "startup_macros.duckdb")
  monkeypatch.setattr(duckdb_manager, "db_path", temp_db)

  init_duckdb_on_startup()

  check_conn = duckdb.connect(temp_db, read_only=True)
  try:
    div_row = check_conn.execute("SELECT SAFE_DIV(10, 2), SAFE_DIV(10, 0)").fetchone()
    assert div_row == (5.0, 0.0)
    bottleneck_row = check_conn.execute("SELECT IS_BOTTLENECK(10, 2), IS_BOTTLENECK(2, 10)").fetchone()
    assert bottleneck_row == (True, False)
  finally:
    check_conn.close()

  # Also verify finally block closes connection when create_hospital_macros raises
  from app.core.result import Ok

  mock_conn = MagicMock()
  monkeypatch.setattr(duckdb_manager, "get_connection_result", lambda: Ok(mock_conn))
  monkeypatch.setattr(
    duckdb_init,
    "create_hospital_macros",
    lambda _conn: (_ for _ in ()).throw(RuntimeError("macro boom")),
  )
  with pytest.raises(RuntimeError, match="macro boom"):
    init_duckdb_on_startup()
  mock_conn.close.assert_called_once()


def test_ensure_patients_view_and_preserve_base_table() -> None:
  """Verifies `ensure_patients_view` idempotently creates the `patients` view over `hospital_data` and does not overwrite a `patients` base table."""
  from app.database.duckdb_init import _pick_col, ensure_patients_view, initialize_duckdb_Functions

  assert _pick_col({"age": "Age"}, ("missing", "age"), "0") == '"Age"'
  assert _pick_col({"age": "Age"}, ("missing",), "0") == "0"

  conn = duckdb.connect(":memory:")
  try:
    conn.execute("CREATE TABLE hospital_data (custom_metric DOUBLE)")
    conn.execute("INSERT INTO hospital_data VALUES (12.5), (19.0)")
    initialize_duckdb_Functions(conn)
    ensure_patients_view(conn)
    row = conn.execute("SELECT COUNT(*), MIN(age), MAX(age), MIN(hba1c), MAX(time_in_range) FROM patients").fetchone()
    assert row is not None
    assert isinstance(row[0], int)
    assert row[0] == 2
    assert isinstance(row[1], (int, float))
    assert 18.0 <= float(row[1]) <= 85.0
    assert isinstance(row[3], (int, float))
    assert 6.2 <= float(row[3]) <= 9.8
    assert isinstance(row[4], (int, float))
    assert 45.0 <= float(row[4]) <= 85.0
  finally:
    conn.close()

  conn_base = duckdb.connect(":memory:")
  try:
    conn_base.execute("CREATE TABLE hospital_data (id INT)")
    conn_base.execute("CREATE TABLE patients (custom_only INT)")
    conn_base.execute("INSERT INTO patients VALUES (77)")
    ensure_patients_view(conn_base)
    base_row = conn_base.execute("SELECT custom_only FROM patients").fetchone()
    assert base_row == (77,)
  finally:
    conn_base.close()

  # Also verify ensure_hospital_data_view when backed by hospital_episodes and when tbl_res is None
  from app.database.duckdb_init import (
    _build_enriched_clinical_projection,
    _ensure_enriched_view_over_hospital_data,
    ensure_hospital_data_view,
    ensure_visits_view,
  )

  conn_episodes = duckdb.connect(":memory:")
  try:
    conn_episodes.execute("CREATE TABLE hospital_episodes (visit_id VARCHAR, patient_id VARCHAR, age INT)")
    conn_episodes.execute("INSERT INTO hospital_episodes VALUES ('V1', 'P1', 42)")
    ensure_hospital_data_view(conn_episodes)
    ensure_visits_view(conn_episodes)
    hd_row = conn_episodes.execute("SELECT Clinical_Service, treatment_group FROM hospital_data").fetchone()
    assert hd_row is not None
    v_row = conn_episodes.execute("SELECT Clinical_Service, treatment_group FROM visits").fetchone()
    assert v_row is not None
  finally:
    conn_episodes.close()

  # Test when all canonical columns already exist in col_map (returns empty string)
  full_cols = {
    k.lower(): k
    for k in (
      "patient_id",
      "PIC_SN",
      "visit_id",
      "age",
      "sex",
      "gender",
      "treatment_group",
      "severe_hypoglycemia_events",
      "dka_events",
      "hba1c",
      "time_in_range",
      "tir",
      "diagnosis",
      "hospital_service",
      "Clinical_Service",
      "department",
      "Location",
      "insurance_provider",
      "length_of_stay",
      "LOS_Days",
      "cost",
      "satisfaction_score",
      "admission_date",
      "discharge_date",
      "Admit_DT",
      "Discharge_DT",
    )
  }
  assert _build_enriched_clinical_projection(full_cols) == ""

  # Test None tbl_res return in ensure_hospital_data_view and _ensure_enriched_view_over_hospital_data
  none_conn = MagicMock()
  none_conn.execute.return_value = None
  ensure_hospital_data_view(none_conn)
  _ensure_enriched_view_over_hospital_data(none_conn, "patients")
