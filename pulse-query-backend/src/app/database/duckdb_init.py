"""
DuckDB Initialization & Macros.

This module monitors the application startup lifecycle to prepare the embedded
DuckDB OLAP engine. It registers custom SQL Macros (shortcuts) and User Defined
Functions (UDFs) that abstract complex hospital analytics math.

These macros allow the Text-to-SQL AI and the Human Analyst to write cleaner queries
without repeating complex mathematical formulas (e.g., Z-Scores or Window overlaps).
"""

from collections.abc import Callable
import contextlib
import logging
from typing import Protocol, runtime_checkable

import duckdb
from duckdb import sqltypes

from app.core.result import unwrap_or_raise_http
from app.database.duckdb import (
  DuckDBConnectionProtocol,
  DuckDBFetchableProtocol,
  duckdb_manager,
)
from app.services.optimization.service_unit_solver import optimize_service_unit_beds_udf

logger = logging.getLogger(__name__)


@runtime_checkable
class DuckDBMacroConnProtocol(Protocol):
  """Structural protocol for a DuckDB connection supporting macro `execute` and UDF `create_function`."""

  def execute(self, query: str) -> DuckDBFetchableProtocol | None:
    """
    Executes a SQL DDL/macro statement.

    Args:
        query (str): SQL statement string.

    Returns:
        DuckDBFetchableProtocol | None: Execution result or cursor.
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
        function (Callable[..., str]): Python callable implementation.
        parameters (list[sqltypes.DuckDBPyType] | None): Parameter DuckDB types.
        return_type (sqltypes.DuckDBPyType | None): Return DuckDB type.
        side_effects (bool): Whether the UDF has side effects.

    Returns:
        DuckDBFetchableProtocol | None: Connection or registration handle.
    """


def create_hospital_macros(
  conn: DuckDBMacroConnProtocol | DuckDBConnectionProtocol | duckdb.DuckDBPyConnection,
) -> None:
  """
  Registers reusable SQL Macros and Python UDFs on the active DuckDB connection.

  Macros act as text-substitution functions in SQL, simplifying complex logic
  into readable function calls.

  Registered Extensions:
  --- Statistical & Logical ---
  1. PROBABILITY(condition): Calculates percentage likelihood.
  2. IS_OUTLIER(val, mean, sd): Boolean Z-Score check > 2 SD.
  3. IS_BOTTLENECK(adm, dis): Flow balance check.
  4. SAFE_DIV(num, den): Division with zero-handling.
  5. MOVING_AVERAGE(val, sort_col): 7-Day Simple Moving Average.
  6. HOLIDAY_DIFF(date_col, m, d): Days elapsed since Month/Day.
  7. IS_WEEKEND(date_col): True if Saturday (6) or Sunday (0).
  8. Z_SCORE(val, mean, sd): Calculates standard score.
  9. CORRELATION_MATRIX(x, y): Wrapper for Pearson correlation.
  10. WEEKEND_LAG(dt): Identifies admissions susceptible to "Weekend Effect".
  11. CONSECUTIVE_OVERLOAD(v1, v2, v3, cap): Boolean check for 3-day surge.
  12. SHIFT_CHANGE(dt, start_hr, end_hr): Identifies timestamps falling within a dynamic shift window.

  --- Data Engineering ---
  13. GENERATE_DATES(start_date, end_date): Table Macro. Creates a contiguous list of dates
      (Date Spine) used to fill gaps in sparse CSV data via LEFT JOINS.
  14. BED_TURNOVER_EVENTS(max_hours): Table Macro. Deduplicates inpatient unit stays from
      `synthetic_hospital_data` and pairs each unit discharge with the chronologically next
      admission into the same unit within `max_hours` hours.

  --- Python UDFs ---
  15. OPTIMIZE_ASSIGNMENTS: JAX/MPAX Solver Bridge.

  Args:
      conn (duckdb.DuckDBPyConnection): The active database connection.
  """
  try:
    # --- Timezone Configuration ---
    # Explicitly set TimeZone to UTC to prevent DATE casting shifts
    # when the server system time varies (e.g. EST vs UTC).
    conn.execute("SET TimeZone='UTC'")

    # --- Existing Macros ---

    conn.execute("""
            CREATE OR REPLACE MACRO PROBABILITY(condition) AS
            (COUNT(*) FILTER (WHERE condition) / NULLIF(COUNT(*), 0)::FLOAT) * 100
        """)

    conn.execute("""
            CREATE OR REPLACE MACRO IS_OUTLIER(val, mean, sd) AS
            ABS(val - mean) > (2 * sd)
        """)

    conn.execute("""
            CREATE OR REPLACE MACRO IS_BOTTLENECK(adm, dis) AS
            adm > (CASE WHEN dis = 0 THEN 1 ELSE dis END * 1.2)
        """)

    conn.execute("""
            CREATE OR REPLACE MACRO SAFE_DIV(num, den) AS
            CASE WHEN den = 0 THEN 0 ELSE num / den END
        """)

    conn.execute("""
            CREATE OR REPLACE MACRO MOVING_AVERAGE(val, sort_col) AS
            AVG(val) OVER (ORDER BY sort_col ROWS BETWEEN 6 PRECEDING AND CURRENT ROW)
        """)

    conn.execute("""
            CREATE OR REPLACE MACRO HOLIDAY_DIFF(dt, m, d) AS
            date_diff('day', make_date(year(dt), m, d), dt)
        """)

    conn.execute("""
            CREATE OR REPLACE MACRO IS_WEEKEND(dt) AS
            dayofweek(dt) IN (0, 6)
        """)

    conn.execute("""
            CREATE OR REPLACE MACRO Z_SCORE(val, mu, sigma) AS
            (val - mu) / NULLIF(sigma, 0)
        """)

    conn.execute("""
            CREATE OR REPLACE MACRO CORRELATION_MATRIX(x, y) AS
            corr(CAST(x AS DOUBLE), CAST(y AS DOUBLE))
        """)

    conn.execute("""
            CREATE OR REPLACE MACRO WEEKEND_LAG(dt) AS
            dayofweek(dt) IN (5, 6)
        """)

    conn.execute("""
            CREATE OR REPLACE MACRO CONSECUTIVE_OVERLOAD(val1, val2, val3, limit_val) AS
            (val1 > limit_val AND val2 > limit_val AND val3 > limit_val)
        """)

    # --- Dynamic Shift Awareness Update ---
    # Original: Hardcoded 18-20 (6PM-8PM)
    # New: Accepts start/end hour arguments.
    # Logic: Checks if hour(dt) is >= start and <= end (inclusive range).
    conn.execute("""
            CREATE OR REPLACE MACRO SHIFT_CHANGE(dt, start_hr, end_hr) AS
            hour(dt) BETWEEN start_hr AND end_hr
        """)

    # --- Sparse Date Handling ---
    conn.execute("""
            CREATE OR REPLACE MACRO GENERATE_DATES(start_dt, end_dt) AS TABLE
            SELECT unnest(generate_series(CAST(start_dt AS TIMESTAMP), CAST(end_dt AS TIMESTAMP), INTERVAL 1 DAY)) AS spine_date
        """)

    # --- Bed Turnover Event Pairing Macro ---
    with contextlib.suppress(duckdb.Error):
      conn.execute("""
              CREATE OR REPLACE MACRO BED_TURNOVER_EVENTS(max_hours := 24) AS TABLE
              WITH unit_stays AS (
                  SELECT DISTINCT
                      PiCSN,
                      Location,
                      Clinical_Service,
                      Admit_DT,
                      Discharge_DT
                  FROM synthetic_hospital_data
                  WHERE Admit_DT IS NOT NULL AND Discharge_DT IS NOT NULL
              ),
              turnover_events AS (
                  SELECT
                      Location,
                      Clinical_Service,
                      Discharge_DT AS event_dt,
                      'DISCHARGE' AS event_type
                  FROM unit_stays
                  UNION ALL
                  SELECT
                      Location,
                      Clinical_Service,
                      Admit_DT AS event_dt,
                      'ADMIT' AS event_type
                  FROM unit_stays
              ),
              paired AS (
                  SELECT
                      Location,
                      Clinical_Service,
                      event_dt AS discharge_dt,
                      event_type,
                      MIN(CASE WHEN event_type = 'ADMIT' THEN event_dt END) OVER (
                          PARTITION BY Location
                          ORDER BY event_dt
                          ROWS BETWEEN 1 FOLLOWING AND UNBOUNDED FOLLOWING
                      ) AS next_admit_dt
                  FROM turnover_events
              )
              SELECT
                  Location,
                  Clinical_Service,
                  discharge_dt,
                  next_admit_dt,
                  date_diff('minute', discharge_dt, next_admit_dt) AS turnover_minutes
              FROM paired
              WHERE event_type = 'DISCHARGE'
                AND next_admit_dt > discharge_dt
                AND date_diff('hour', discharge_dt, next_admit_dt) < max_hours
          """)

    # --- Bed-Use Census Quick Action Table Macros ---
    with contextlib.suppress(duckdb.Error):
      conn.execute("""
              CREATE OR REPLACE MACRO CENSUS_PATIENT_DAYS_BY_UNIT() AS TABLE
              SELECT Location AS Unit, COUNT(*) AS Patient_Days
              FROM synthetic_hospital_data
              GROUP BY Location
              ORDER BY Patient_Days DESC
          """)

      conn.execute("""
              CREATE OR REPLACE MACRO CENSUS_PATIENT_DAYS_BY_SERVICE() AS TABLE
              SELECT Clinical_Service, COUNT(*) AS Patient_Days
              FROM synthetic_hospital_data
              GROUP BY Clinical_Service
              ORDER BY Patient_Days DESC
          """)

      conn.execute("""
              CREATE OR REPLACE MACRO CENSUS_COMBINED_BREAKDOWN() AS TABLE
              SELECT Clinical_Service, Location AS Unit, COUNT(*) AS Patient_Days
              FROM synthetic_hospital_data
              GROUP BY Clinical_Service, Location
              ORDER BY Patient_Days DESC
          """)

      conn.execute("""
              CREATE OR REPLACE MACRO CENSUS_SUMMARY_STATISTICS() AS TABLE
              SELECT
                  COUNT(*) AS Total_Patient_Days,
                  COUNT(DISTINCT Location) AS Distinct_Units,
                  COUNT(DISTINCT Clinical_Service) AS Distinct_Services
              FROM synthetic_hospital_data
          """)

    # --- UDFs (Python Bridges) ---

    if isinstance(conn, (DuckDBMacroConnProtocol, duckdb.DuckDBPyConnection)):
      with contextlib.suppress(duckdb.Error):
        conn.create_function(
          "OPTIMIZE_SERVICE_UNIT_BEDS",
          optimize_service_unit_beds_udf,
          parameters=[sqltypes.VARCHAR, sqltypes.VARCHAR],
          return_type=sqltypes.VARCHAR,
          side_effects=True,
        )

    ensure_hospital_data_view(conn)
    ensure_patients_view(conn)
    ensure_visits_view(conn)

    logger.info("✅ DuckDB Statistical Macros & JAX/MPAX Service-Unit Optimization UDF registered successfully.")

  except Exception as e:
    logger.exception(f"❌ Failed to register DuckDB macros ({type(e).__name__})")


def _pick_col(col_map: dict[str, str], candidates: tuple[str, ...], fallback_sql: str) -> str:
  """
  Returns a double-quoted identifier for the first matching candidate column in `col_map`,

  or `fallback_sql` when none of the candidate column names exist.

  Args:
      col_map (dict[str, str]): Lowercased column name to actual column name mapping.
      candidates (tuple[str, ...]): Ordered lowercased candidate column names.
      fallback_sql (str): Fallback SQL expression when no candidate exists.

  Returns:
      str: Quoted column identifier or fallback SQL expression.
  """
  for cand in candidates:
    if cand in col_map:
      safe = col_map[cand].replace('"', '""')
      return f'"{safe}"'
  return fallback_sql


def _build_enriched_clinical_projection(col_map: dict[str, str]) -> str:
  """
  Constructs a SQL projection string adding any missing canonical clinical, operational,

  and T1D cohort columns to a `SELECT t.*` query based on `col_map`.

  Args:
      col_map (dict[str, str]): Lowercased column name to actual column name mapping of the source relation.

  Returns:
      str: Comma-prefixed SQL projection list for missing canonical columns, or empty string if all exist.
  """
  raw_id = _pick_col(
    col_map,
    ("pic_sn", "picsn", "patient_id", "visit_id", "id"),
    "CAST(ROW_NUMBER() OVER () AS VARCHAR)",
  )
  id_expr = f"CAST({raw_id} AS VARCHAR)"
  hash_seed = f"ABS(HASH({id_expr}))"

  raw_visit_id = _pick_col(
    col_map,
    ("visit_id", "pic_sn", "picsn", "patient_id", "id"),
    id_expr,
  )
  visit_expr = f"CAST({raw_visit_id} AS VARCHAR)"

  raw_age = _pick_col(col_map, ("age",), "NULL")
  age_expr = f"COALESCE(TRY_CAST({raw_age} AS DOUBLE), CAST(18 + ({hash_seed} % 68) AS DOUBLE))"

  sex_col = _pick_col(
    col_map,
    ("sex", "gender"),
    f"CASE WHEN ({hash_seed} % 100) < 52 THEN 'Female' ELSE 'Male' END",
  )
  sex_expr = f"CAST({sex_col} AS VARCHAR)"

  tg_col = _pick_col(
    col_map,
    ("treatment_group", "study_arm", "cohort_group"),
    f"CASE ({hash_seed} % 3) WHEN 0 THEN 'AID System' WHEN 1 THEN 'CGM + MDI' ELSE 'Standard Care' END",
  )
  tg_expr = f"CAST({tg_col} AS VARCHAR)"

  hypo_col = _pick_col(
    col_map,
    ("severe_hypoglycemia_events", "hypoglycemia_events"),
    f"CAST(({hash_seed} % 4) AS BIGINT)",
  )
  hypo_expr = f"COALESCE(TRY_CAST({hypo_col} AS BIGINT), 0)"

  dka_col = _pick_col(
    col_map,
    ("dka_events",),
    f"CAST((({hash_seed} // 5) % 3) AS BIGINT)",
  )
  dka_expr = f"COALESCE(TRY_CAST({dka_col} AS BIGINT), 0)"

  hba1c_col = _pick_col(
    col_map,
    ("hba1c",),
    f"ROUND(6.2 + ((({hash_seed} // 7) % 37) * 0.1), 2)",
  )
  hba1c_expr = f"TRY_CAST({hba1c_col} AS DOUBLE)"

  tir_col = _pick_col(
    col_map,
    ("time_in_range", "tir"),
    f"ROUND(45.0 + ((({hash_seed} // 13) % 401) * 0.1), 1)",
  )
  tir_expr = f"TRY_CAST({tir_col} AS DOUBLE)"

  diag_col = _pick_col(
    col_map,
    ("diagnosis", "clinical_focus", "visit_type"),
    "'Type 1 Diabetes'",
  )
  diag_expr = f"CAST({diag_col} AS VARCHAR)"

  svc_col = _pick_col(
    col_map,
    ("clinical_service", "hospital_service", "department"),
    "'General Medicine'",
  )
  svc_expr = f"CAST({svc_col} AS VARCHAR)"

  loc_col = _pick_col(col_map, ("location", "unit", "department"), "'Ward_1'")
  loc_expr = f"CAST({loc_col} AS VARCHAR)"

  ins_col = _pick_col(col_map, ("insurance_provider",), "'Medicare'")
  ins_expr = f"CAST({ins_col} AS VARCHAR)"

  admit_col = _pick_col(col_map, ("admit_dt", "admission_date"), "CAST('2025-01-01' AS TIMESTAMP)")
  disch_col = _pick_col(col_map, ("discharge_dt", "discharge_date"), "CAST('2025-01-05' AS TIMESTAMP)")

  los_col = _pick_col(
    col_map,
    ("los_days", "length_of_stay"),
    f"COALESCE(ROUND(date_diff('hour', TRY_CAST({admit_col} AS TIMESTAMP), TRY_CAST({disch_col} AS TIMESTAMP)) / 24.0, 2), 4.0)",
  )
  los_expr = f"COALESCE(TRY_CAST({los_col} AS DOUBLE), 4.0)"

  cost_col = _pick_col(
    col_map,
    ("cost", "billing_amount"),
    f"ROUND(1500.0 + (({hash_seed} % 25000) * 1.0), 2)",
  )
  cost_expr = f"COALESCE(TRY_CAST({cost_col} AS DOUBLE), 1500.0)"

  sat_col = _pick_col(
    col_map,
    ("satisfaction_score",),
    f"CAST(70 + ({hash_seed} % 30) AS BIGINT)",
  )
  sat_expr = f"COALESCE(TRY_CAST({sat_col} AS DOUBLE), 85.0)"

  canonical_specs: list[tuple[str, str]] = [
    ("patient_id", id_expr),
    ("PIC_SN", id_expr),
    ("visit_id", visit_expr),
    ("age", age_expr),
    ("sex", sex_expr),
    ("gender", sex_expr),
    ("treatment_group", tg_expr),
    ("severe_hypoglycemia_events", hypo_expr),
    ("dka_events", dka_expr),
    ("hba1c", hba1c_expr),
    ("time_in_range", tir_expr),
    ("tir", tir_expr),
    ("diagnosis", diag_expr),
    ("hospital_service", svc_expr),
    ("Clinical_Service", svc_expr),
    ("department", svc_expr),
    ("Location", loc_expr),
    ("insurance_provider", ins_expr),
    ("length_of_stay", los_expr),
    ("LOS_Days", los_expr),
    ("cost", cost_expr),
    ("satisfaction_score", sat_expr),
    ("admission_date", admit_col),
    ("discharge_date", disch_col),
    ("Admit_DT", admit_col),
    ("Discharge_DT", disch_col),
  ]

  extra_cols: list[str] = []
  for alias_name, expr in canonical_specs:
    if alias_name.lower() not in col_map:
      extra_cols.append(f'{expr} AS "{alias_name}"')
  return (", " + ", ".join(extra_cols)) if extra_cols else ""


def _ensure_enriched_view_over_hospital_data(
  conn: DuckDBMacroConnProtocol | DuckDBConnectionProtocol | duckdb.DuckDBPyConnection,
  view_name: str,
) -> None:
  """
  Idempotently creates or replaces `view_name` over `hospital_data` with all missing

  canonical clinical, operational, and T1D cohort columns projected.

  Args:
      conn (DuckDBMacroConnProtocol | DuckDBConnectionProtocol | duckdb.DuckDBPyConnection): Active DuckDB connection.
      view_name (str): Target view name (`"patients"` or `"visits"`).
  """
  with contextlib.suppress(duckdb.Error):
    tbl_res = conn.execute(
      "SELECT LOWER(table_name), UPPER(table_type) FROM information_schema.tables WHERE table_schema = 'main'"
    )
    if tbl_res is None:
      return
    rows = tbl_res.fetchall()
    min_cols = 2
    table_types = {str(r[0]): str(r[1]) for r in rows if len(r) >= min_cols}
    if "hospital_data" not in table_types or table_types.get(view_name.lower()) == "BASE TABLE":
      return
    desc_res = conn.execute('DESCRIBE "hospital_data"')
    col_rows = desc_res.fetchall() if desc_res is not None else []
    col_map = {str(r[0]).strip().lower(): str(r[0]).strip() for r in col_rows if r}
    extra_projection = _build_enriched_clinical_projection(col_map)
    conn.execute(f'CREATE OR REPLACE VIEW {view_name} AS SELECT t.*{extra_projection} FROM "hospital_data" t')


def ensure_hospital_data_view(
  conn: DuckDBMacroConnProtocol | DuckDBConnectionProtocol | duckdb.DuckDBPyConnection,
) -> None:
  """
  Idempotently ensures `hospital_data` exposes all canonical clinical, operational, and T1D

  cohort columns when backed by `hospital_episodes` or `synthetic_hospital_data`.

  Args:
      conn (DuckDBMacroConnProtocol | DuckDBConnectionProtocol | duckdb.DuckDBPyConnection): Active DuckDB connection.
  """
  with contextlib.suppress(duckdb.Error):
    tbl_res = conn.execute(
      "SELECT LOWER(table_name), UPPER(table_type) FROM information_schema.tables WHERE table_schema = 'main'"
    )
    if tbl_res is None:
      return
    rows = tbl_res.fetchall()
    min_cols = 2
    table_types = {str(r[0]): str(r[1]) for r in rows if len(r) >= min_cols}
    if table_types.get("hospital_data") == "BASE TABLE":
      return
    base_source = (
      "synthetic_hospital_data"
      if "synthetic_hospital_data" in table_types
      else ("hospital_episodes" if "hospital_episodes" in table_types else None)
    )
    if base_source is None:
      return
    desc_res = conn.execute(f'DESCRIBE "{base_source}"')
    col_rows = desc_res.fetchall() if desc_res is not None else []
    col_map = {str(r[0]).strip().lower(): str(r[0]).strip() for r in col_rows if r}
    extra_projection = _build_enriched_clinical_projection(col_map)
    conn.execute(f'CREATE OR REPLACE VIEW "hospital_data" AS SELECT t.*{extra_projection} FROM "{base_source}" t')


def ensure_patients_view(
  conn: DuckDBMacroConnProtocol | DuckDBConnectionProtocol | duckdb.DuckDBPyConnection,
) -> None:
  """
  Idempotently creates or replaces the `patients` clinical compatibility view over `hospital_data`

  whenever `hospital_data` exists and `patients` is not already a base table.

  Args:
      conn (DuckDBMacroConnProtocol | DuckDBConnectionProtocol | duckdb.DuckDBPyConnection): Active DuckDB connection.
  """
  _ensure_enriched_view_over_hospital_data(conn, "patients")


def ensure_visits_view(
  conn: DuckDBMacroConnProtocol | DuckDBConnectionProtocol | duckdb.DuckDBPyConnection,
) -> None:
  """
  Idempotently creates or replaces the `visits` clinical and operational compatibility view

  over `hospital_data` whenever `hospital_data` exists and `visits` is not already a base table.

  Args:
      conn (DuckDBMacroConnProtocol | DuckDBConnectionProtocol | duckdb.DuckDBPyConnection): Active DuckDB connection.
  """
  _ensure_enriched_view_over_hospital_data(conn, "visits")


def initialize_duckdb_Functions(
  conn: DuckDBMacroConnProtocol | DuckDBConnectionProtocol | duckdb.DuckDBPyConnection,
) -> None:
  """
  Alias for `create_hospital_macros` that initializes DuckDB macros, UDFs, and the `patients` compatibility view.

  Args:
      conn (DuckDBMacroConnProtocol | DuckDBConnectionProtocol | duckdb.DuckDBPyConnection): Active DuckDB connection.
  """
  create_hospital_macros(conn)


def init_duckdb_on_startup() -> None:
  """
  Lifecycle hook to run initialization logic.

  Called by main.py during FastAPI startup event.
  """
  with duckdb_manager.read_write_lock():
    conn = unwrap_or_raise_http(duckdb_manager.get_connection_result())
    try:
      create_hospital_macros(conn)
    finally:
      conn.close()
