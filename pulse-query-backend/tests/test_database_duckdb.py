"""
Tests for DuckDB Manager.

Verifies:
1. Connection creation.
2. Read-Only enforcement at the database level.
"""

from collections.abc import Generator
import os
from pathlib import Path
from unittest.mock import MagicMock

import duckdb
import pytest

from app.core.result import Err, Ok
from app.database.duckdb import DuckDBManager

# Use a temporary file for testing write locks
TEST_DB_PATH = "test_safety.duckdb"


@pytest.fixture(scope="module")
def db_manager() -> Generator[DuckDBManager, None, None]:
  """
  Create a manager and seed a table.

  Yields:
      Generator[DuckDBManager, None, None]: Configured `DuckDBManager` bound to a temporary DuckDB file.
  """
  manager = DuckDBManager(TEST_DB_PATH)

  # Seed initial data with Write Access
  conn_res = manager.get_connection_result()
  assert isinstance(conn_res, Ok)
  conn = conn_res.value
  conn.execute("CREATE TABLE IF NOT EXISTS protective_test (id INTEGER, name VARCHAR)")
  conn.execute("INSERT INTO protective_test VALUES (1, 'Safe'), (2, 'Guard')")
  conn.close()

  yield manager

  # Cleanup
  if os.path.exists(TEST_DB_PATH):
    os.remove(TEST_DB_PATH)


def test_manager_get_readonly_connection(db_manager: DuckDBManager) -> None:
  """
  Test that `get_readonly_connection_result` creates a real DuckDB connection wrapped in `Ok`.

  Args:
      db_manager (DuckDBManager): Isolated DuckDB connection manager instance under test.
  """
  conn_res = db_manager.get_readonly_connection_result()
  assert isinstance(conn_res, Ok)
  conn = conn_res.value
  assert isinstance(conn, duckdb.DuckDBPyConnection)
  conn.close()


def test_cleanup_and_isolation(db_manager: DuckDBManager) -> None:
  """
  Ensure reading works fine via `get_readonly_connection_result`.

  Args:
      db_manager (DuckDBManager): Isolated DuckDB connection manager instance under test.
  """
  conn_res = db_manager.get_readonly_connection_result()
  assert isinstance(conn_res, Ok)
  conn = conn_res.value
  res = conn.execute("SELECT count(*) FROM protective_test").fetchone()
  assert res is not None
  assert res[0] == 2
  conn.close()


def test_write_operation_on_readonly_connection_fails(db_manager: DuckDBManager) -> None:
  """
  Verify that an INSERT statement fails when using the read-only connection,

  raising a DuckDB-specific error (usually Catalog Error or Access Error).

  Args:
      db_manager (DuckDBManager): Isolated DuckDB connection manager instance under test.
  """
  conn_res = db_manager.get_readonly_connection_result()
  assert isinstance(conn_res, Ok)
  conn = conn_res.value

  with pytest.raises(Exception, match=r"(?i)(read-only|cannot modify)") as excinfo:
    conn.execute("INSERT INTO protective_test VALUES (3, 'Hacker')")

  error_str = str(excinfo.value).lower()
  assert "read-only" in error_str or "cannot modify" in error_str

  conn.close()


def test_readonly_connection_retries_on_lock(monkeypatch: pytest.MonkeyPatch) -> None:
  """
  Test that transient lock error triggers retry and succeeds on subsequent attempt.

  Args:
      monkeypatch (pytest.MonkeyPatch): Pytest monkeypatch fixture for overriding attributes and environment variables.
  """
  manager = DuckDBManager("dummy.duckdb")
  attempts = 0

  def _fake_connect(
    database: str = ":memory:",
    read_only: bool = False,
    config: dict[str, str] | None = None,
  ) -> MagicMock:
    """
    Simulates transient lock on first connect attempt and returns `fake_conn` on retry.

    Args:
        database (str): Database file path or `:memory:`.
        read_only (bool): Read-only flag.
        config (dict[str, str] | None): DuckDB connection configuration dict.

    Returns:
        MagicMock: Mock DuckDB connection.

    Raises:
        duckdb.IOException: Simulated `duckdb.IOException` raised intentionally to verify error handling.
    """
    _ = (database, read_only, config)
    nonlocal attempts
    attempts += 1
    if attempts == 1:
      raise duckdb.IOException("Could not set lock on file")
    return fake_conn

  fake_conn = MagicMock(spec=duckdb.DuckDBPyConnection)
  monkeypatch.setattr(duckdb, "connect", _fake_connect)
  conn_res = manager.get_readonly_connection_result(max_retries=3)
  assert isinstance(conn_res, Ok)
  assert conn_res.value is fake_conn
  assert attempts == 2


def test_readonly_connection_exhausts_retries_on_persistent_lock(monkeypatch: pytest.MonkeyPatch) -> None:
  """
  Test that persistent lock error returns `Err` with `DUCKDB_STORAGE_ERROR`.

  Args:
      monkeypatch (pytest.MonkeyPatch): Pytest monkeypatch fixture for overriding attributes and environment variables.
  """
  manager = DuckDBManager("dummy.duckdb")
  monkeypatch.setattr(
    duckdb,
    "connect",
    lambda *_args, **_kwargs: (_ for _ in ()).throw(duckdb.IOException("Could not set lock on file")),
  )

  conn_res = manager.get_readonly_connection_result(max_retries=2)
  assert isinstance(conn_res, Err)
  assert "lock" in conn_res.error.message.lower()


def test_readonly_connection_zero_retries() -> None:
  """Test that zero retries immediately returns `Err`."""
  manager = DuckDBManager("dummy.duckdb")
  conn_res = manager.get_readonly_connection_result(max_retries=0)
  assert isinstance(conn_res, Err)
  assert "retries" in conn_res.error.message.lower()


def test_connection_result_wrappers(db_manager: DuckDBManager) -> None:
  """
  Verify `get_connection_result`, `get_readonly_connection_result`, and `get_readonly_cursor_result` branches.

  Args:
      db_manager (DuckDBManager): Isolated DuckDB connection manager instance under test.
  """
  rw_ok = db_manager.get_connection_result()
  assert isinstance(rw_ok, Ok)
  rw_ok.value.close()

  ro_ok = db_manager.get_readonly_connection_result()
  assert isinstance(ro_ok, Ok)
  ro_ok.value.close()

  rw_err = db_manager.get_connection_result(max_retries=0)
  assert isinstance(rw_err, Err)
  assert "raw_exception" not in rw_err.error.details

  ro_err = db_manager.get_readonly_connection_result(max_retries=0)
  assert isinstance(ro_err, Err)
  assert "raw_exception" not in ro_err.error.details

  cur_err = db_manager.get_readonly_cursor_result(max_retries=0)
  assert isinstance(cur_err, Err)


@pytest.mark.asyncio
async def test_duckdb_udf_available_across_multiple_readonly_connections_and_threads(tmp_path: Path) -> None:
  """
  Verifies `OPTIMIZE_SERVICE_UNIT_BEDS` UDF is registered on every read-only connection and works concurrently.

  Args:
      tmp_path (Path): Temporary filesystem directory unique to the current test invocation.
  """
  import asyncio
  import json
  from app.database.duckdb import run_in_duckdb_thread

  db_file = str(tmp_path / "concurrent_udf.duckdb")
  manager = DuckDBManager(db_file)
  rw_res = manager.get_connection_result()
  assert isinstance(rw_res, Ok)
  rw_conn = rw_res.value
  rw_conn.execute("CREATE TABLE t (x INT); INSERT INTO t VALUES (1);")
  rw_conn.close()

  from app.schemas.json_types import JsonObject

  def _query_udf() -> list[JsonObject]:
    """
    Opens a read-only connection, invokes `OPTIMIZE_SERVICE_UNIT_BEDS`, and returns parsed JSON rows.

    Returns:
        list[JsonObject]: Deserialized JSON assignment records returned by the DuckDB optimization UDF.
    """
    ro_res = manager.get_readonly_connection_result()
    assert isinstance(ro_res, Ok)
    ro_conn = ro_res.value
    try:
      row = ro_conn.execute("SELECT OPTIMIZE_SERVICE_UNIT_BEDS('stanford_childrens', '[]')").fetchone()
      assert row is not None
      parsed: list[JsonObject] = json.loads(str(row[0]))
      return parsed
    finally:
      ro_conn.close()

  results = await asyncio.gather(
    run_in_duckdb_thread(_query_udf),
    run_in_duckdb_thread(_query_udf),
  )
  assert len(results) == 2
  assert len(results[0]) > 0
  assert len(results[1]) > 0


def test_pooled_readonly_connection_lifecycle_and_overflow(tmp_path: Path) -> None:
  """
  Verifies `PooledReadOnlyDuckDBConnectionProxy`, pool checkout/return, capacity overflow, and pool draining.

  Args:
      tmp_path (Path): Temporary filesystem directory unique to the current test invocation.
  """
  from app.database.duckdb import PooledReadOnlyDuckDBConnectionProxy

  # 1. File-backed pool with pool_size=1
  db_file = str(tmp_path / "pooled_ro.duckdb")
  mgr = DuckDBManager(db_file, pool_size=1)
  rw_res = mgr.get_connection_result()
  assert isinstance(rw_res, Ok)
  rw = rw_res.value
  rw.execute("CREATE TABLE items (v INT); INSERT INTO items VALUES (42);")
  rw.close()

  pooled1_res = mgr.get_pooled_readonly_connection_result()
  assert isinstance(pooled1_res, Ok)
  pooled1 = pooled1_res.value
  assert isinstance(pooled1, PooledReadOnlyDuckDBConnectionProxy)
  assert pooled1.inner is not None
  cur = pooled1.cursor()
  assert cur.execute("SELECT v FROM items").fetchone() == (42,)
  assert pooled1.execute("SELECT v FROM items").fetchone() == (42,)

  # Acquire a second pooled connection while first is checked out
  pooled2_res = mgr.get_pooled_readonly_connection_result()
  assert isinstance(pooled2_res, Ok)
  pooled2 = pooled2_res.value
  assert isinstance(pooled2, PooledReadOnlyDuckDBConnectionProxy)

  # Return first connection -> goes into pool (size=1)
  pooled1.close()
  # Second close on pooled1 is idempotent no-op
  pooled1.close()
  # Return second connection -> pool is full (maxsize=1), so it closes immediately
  pooled2.close()

  # Next checkout reuses the pooled connection from _readonly_pool
  reused_res = mgr.get_pooled_readonly_connection_result()
  assert isinstance(reused_res, Ok)
  reused = reused_res.value
  assert isinstance(reused, PooledReadOnlyDuckDBConnectionProxy)
  assert reused.inner is pooled1.inner
  reused.close()

  # Opening a write connection drains the read-only pool first
  closed_cnt = mgr.close_readonly_pool()
  assert closed_cnt == 1
  assert mgr.close_readonly_pool() == 0

  # 2. In-memory pooled connection and pool_size=0 (disabled pool)
  mem_mgr = DuckDBManager(":memory:", pool_size=1)
  mem_pooled_res = mem_mgr.get_pooled_readonly_connection_result()
  assert isinstance(mem_pooled_res, Ok)
  mem_pooled = mem_pooled_res.value
  assert isinstance(mem_pooled, PooledReadOnlyDuckDBConnectionProxy)
  mem_pooled.close()
  mem_mgr.close_readonly_pool()

  no_pool_mgr = DuckDBManager(":memory:", pool_size=0)
  unpooled_res = no_pool_mgr.get_pooled_readonly_connection_result()
  assert isinstance(unpooled_res, Ok)
  unpooled = unpooled_res.value
  assert not isinstance(unpooled, PooledReadOnlyDuckDBConnectionProxy)
  no_pool_mgr._release_readonly_connection(unpooled)


def test_jaeb_readonly_attach_and_cursor_enforcement(
  tmp_path: Path,
  monkeypatch: pytest.MonkeyPatch,
) -> None:
  """
  Verifies `attach_jaeb_readonly`, `get_readonly_cursor`, `readonly_cursor_scope`,

  and `get_readonly_olap_cursor` reading Jaeb tables from a temporary `/mnt/data/t1d/jaeb/t1d.duckdb`
  fixture while rejecting any mutation query (`INSERT`, `UPDATE`, `DELETE`, `DROP`, `CREATE`, `COPY`).

  Args:
      tmp_path (Path): Temporary filesystem directory unique to the current test invocation.
      monkeypatch (pytest.MonkeyPatch): Pytest monkeypatch fixture for overriding attributes and environment variables.
  """
  import duckdb
  from app.core.config import settings
  from app.database.duckdb import (
    DuckDBConnectionProtocol,
    DuckDBFetchableProtocol,
    ReadOnlyDuckDBCursorProxy,
    attach_jaeb_readonly,
    get_readonly_olap_cursor,
  )

  # Create temporary hospital analytics DuckDB and Jaeb T1D DuckDB fixture
  hosp_db_path = str(tmp_path / "hospital_analytics.duckdb")
  jaeb_dir = tmp_path / "mnt" / "data" / "t1d" / "jaeb"
  jaeb_dir.mkdir(parents=True)
  jaeb_db_path = str(jaeb_dir / "t1d.duckdb")

  hosp_conn = duckdb.connect(hosp_db_path)
  hosp_conn.execute("CREATE TABLE hospital_data (patient_id INT, unit VARCHAR);")
  hosp_conn.execute("INSERT INTO hospital_data VALUES (1, 'PICU'), (2, 'NICU');")
  hosp_conn.close()

  jaeb_conn = duckdb.connect(jaeb_db_path)
  jaeb_conn.execute("CREATE TABLE cgm_readings (pt_id INT, mg_dl DOUBLE);")
  jaeb_conn.execute("INSERT INTO cgm_readings VALUES (101, 118.5), (102, 142.0);")
  jaeb_conn.close()

  # Edge cases for attach_jaeb_readonly: missing file, self-attach, and failing connection stub
  raw_mem = duckdb.connect(":memory:")
  assert attach_jaeb_readonly(raw_mem, jaeb_path=str(tmp_path / "nonexistent.duckdb")) is False
  assert attach_jaeb_readonly(raw_mem, jaeb_path=hosp_db_path, db_path=hosp_db_path) is False
  raw_mem.close()

  class _FailingAttachConn(DuckDBConnectionProtocol):
    """Stub connection that raises RuntimeError during ATTACH."""

    def execute(self, _query: str) -> DuckDBFetchableProtocol:
      """
      Raise RuntimeError on execute.

      Args:
          _query (str): Ignored SQL query string accepted by the test double.

      Returns:
          DuckDBFetchableProtocol: Simulated cursor or connection result returned after query execution.

      Raises:
          RuntimeError: Simulated `RuntimeError` raised intentionally to verify error handling.
      """
      raise RuntimeError("attach failed")

    def close(self) -> None:
      """No-op close."""

  assert attach_jaeb_readonly(_FailingAttachConn(), jaeb_path=jaeb_db_path) is False

  # Configure settings to point to the temporary Jaeb DuckDB fixture
  monkeypatch.setattr(settings, "JAEB_DUCKDB_PATH", jaeb_db_path)
  monkeypatch.setattr(settings, "T1D_JAEB_DIR", str(tmp_path / "mnt" / "data" / "t1d"))
  assert settings.resolve_jaeb_duckdb_path() == jaeb_db_path

  # 1. File-backed DuckDBManager with Jaeb attached
  mgr = DuckDBManager(hosp_db_path)
  status_dict = mgr.validate_duckdb_storage()
  assert status_dict["status"] == "ready"
  assert status_dict["jaeb_duckdb_path"] == jaeb_db_path
  assert status_dict["jaeb_attached"] is True

  with mgr.readonly_cursor_scope() as cur:
    assert isinstance(cur, ReadOnlyDuckDBCursorProxy)
    # Query hospital table in main
    hosp_rows = cur.execute("SELECT patient_id, unit FROM hospital_data ORDER BY patient_id").fetchall()
    assert hosp_rows == [(1, "PICU"), (2, "NICU")]
    # Query Jaeb table via schema-qualified name AND unqualified name via search_path = 'main,jaeb'
    jaeb_qual = cur.execute("SELECT pt_id, mg_dl FROM jaeb.cgm_readings ORDER BY pt_id").fetchall()
    assert jaeb_qual == [(101, 118.5), (102, 142.0)]
    jaeb_unqual = cur.execute("SELECT pt_id, mg_dl FROM cgm_readings ORDER BY pt_id").fetchmany(2)
    assert jaeb_unqual == [(101, 118.5), (102, 142.0)]

    # Verify all mutation queries are strictly rejected
    for mutation_sql in (
      "INSERT INTO jaeb.cgm_readings VALUES (103, 99.0)",
      "UPDATE jaeb.cgm_readings SET mg_dl = 100.0 WHERE pt_id = 101",
      "DELETE FROM jaeb.cgm_readings WHERE pt_id = 101",
      "DROP TABLE jaeb.cgm_readings",
      "CREATE TABLE jaeb.hacked (x INT)",
      "COPY (SELECT 1) TO 'out.csv'",
    ):
      with pytest.raises(duckdb.InvalidInputException, match=r"(?i)read-only mode violation"):
        cur.execute(mutation_sql)

    # Verify external filesystem access is disabled after attach
    with pytest.raises(Exception, match=r"(?i)(disabled|permission|cannot access)"):
      cur.execute("SELECT * FROM read_csv('/etc/hosts')")

  # Idempotent close on cursor without release_fn
  standalone_conn = duckdb.connect(":memory:")
  standalone_cur = ReadOnlyDuckDBCursorProxy(standalone_conn)
  standalone_cur.close()
  standalone_cur.close()

  # 2. In-memory DuckDBManager with Jaeb attached and get_readonly_olap_cursor dependency
  mem_mgr = DuckDBManager(":memory:")
  with mem_mgr.readonly_cursor_scope() as mcur:
    assert mcur.execute("SELECT COUNT(*) FROM jaeb.cgm_readings").fetchone() == (2,)

  monkeypatch.setattr("app.database.duckdb.duckdb_manager", mgr)
  dep_gen = get_readonly_olap_cursor()
  dep_cur = next(dep_gen)
  assert dep_cur.execute("SELECT COUNT(*) FROM cgm_readings").fetchone() == (2,)
  with pytest.raises(StopIteration):
    next(dep_gen)

  # 3. Also verify get_readonly_cursor when no Jaeb DuckDB is present
  monkeypatch.setattr(settings, "JAEB_DUCKDB_PATH", "")
  monkeypatch.setattr(settings, "T1D_JAEB_DIR", "")
  monkeypatch.setattr(settings, "T1D_DB_SEARCH_DIR", "")
  with mgr.readonly_cursor_scope() as no_jaeb_cur:
    assert no_jaeb_cur.execute("SELECT COUNT(*) FROM hospital_data").fetchone() == (2,)


def test_concurrent_storage_validation_and_readonly_queries(tmp_path: Path) -> None:
  """
  Verifies concurrent `validate_duckdb_storage` and read-only queries serialize without configuration mismatch errors.

  Args:
      tmp_path (Path): Temporary filesystem directory unique to the current test invocation.
  """
  from concurrent.futures import ThreadPoolExecutor

  db_file = str(tmp_path / "concurrent_sync.duckdb")
  mgr = DuckDBManager(db_file)
  seed_res = mgr.get_connection_result()
  assert isinstance(seed_res, Ok)
  seed_conn = seed_res.value
  seed_conn.execute("CREATE TABLE census (id INT); INSERT INTO census SELECT range FROM range(500);")
  seed_conn.close()

  def _writer_task(_idx: int) -> str:
    """
    Runs storage validation acquiring a read-write DuckDB connection under `_write_lock`.

    Args:
        _idx (int): Worker iteration index.

    Returns:
        str: Reported DuckDB storage status string.
    """
    return mgr.validate_duckdb_storage()["status"]

  def _reader_task(_idx: int) -> int:
    """
    Runs a read-only query under `read_write_lock` concurrently with storage validation.

    Args:
        _idx (int): Worker iteration index.

    Returns:
        int: Queried row count from `census`.
    """
    with mgr.read_write_lock():
      ro_res = mgr.get_readonly_connection_result()
      assert isinstance(ro_res, Ok)
      ro_conn = ro_res.value
      try:
        row = ro_conn.execute("SELECT COUNT(*) FROM census").fetchone()
        assert row is not None
        assert isinstance(row[0], int)
        return row[0]
      finally:
        ro_conn.close()

  with ThreadPoolExecutor(max_workers=6) as pool:
    writer_futs = [pool.submit(_writer_task, i) for i in range(8)]
    reader_futs = [pool.submit(_reader_task, i) for i in range(16)]
    assert all(f.result() == "ready" for f in writer_futs)
    assert all(f.result() == 500 for f in reader_futs)
