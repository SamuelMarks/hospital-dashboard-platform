"""
Database Schema Service.

This module is responsible for extracting metadata (tables, columns, types) from the
internal DuckDB instance. It formats this metadata into context strings that enable
the AI/LLM to generate syntactically correct SQL queries corresponding to the
actual data structure.
"""

import asyncio
from collections.abc import Sequence
from typing import Protocol, TypedDict

import duckdb

from app.core.result import AppError, AppResult, Err, ErrorCode, Ok, unwrap_or_raise_http
from app.database.duckdb import (
  DuckDBConnectionProtocol,
  DuckDBManager,
  DuckDBReadableConnectionProtocol,
  PooledReadOnlyDuckDBConnectionProxy,
  ReadOnlyDuckDBConnectionProxy,
  duckdb_manager,
)
from app.schemas.json_types import SqlScalar


_CANONICAL_HOSPITAL_TABLES: dict[str, int] = {
  "hospital_data": 0,
  "synthetic_hospital_data": 1,
  "synthetic_hospital_data_transfers": 2,
  "patients": 3,
}


def _quote_describe_identifier(table_name: str) -> str:
  """
  Formats a table identifier (either unqualified `<table_name>` or schema-qualified

  `jaeb.<table_name>`) for safe execution in a DuckDB `DESCRIBE` statement.

  Args:
      table_name (str): Raw table name or `jaeb.<table_name>` identifier.

  Returns:
      str: Safely double-quoted SQL identifier (`"table"` or `"jaeb"."table"`).
  """
  if "." in table_name:
    schema_part, rel_part = table_name.split(".", 1)
    safe_schema = schema_part.replace('"', '""')
    safe_rel = rel_part.replace('"', '""')
    return f'"{safe_schema}"."{safe_rel}"'
  safe_table = table_name.replace('"', '""')
  return f'"{safe_table}"'


def _list_tables_and_views(conn: DuckDBConnectionProtocol) -> list[tuple[SqlScalar, ...]]:
  """
  Retrieves base tables and views (`table_type IN ('BASE TABLE', 'VIEW')`) from `information_schema.tables`

  across both `main` and `jaeb` catalogs/schemas on real DuckDB connections, or falls back to `SHOW TABLES`
  for lightweight protocol test doubles.

  Args:
      conn (DuckDBConnectionProtocol): Active DuckDB connection or protocol stub.

  Returns:
      list[tuple[SqlScalar, ...]]: Sequence of `(table_name,)` tuples.
  """
  is_real_duckdb = isinstance(
    conn,
    (duckdb.DuckDBPyConnection, ReadOnlyDuckDBConnectionProxy, PooledReadOnlyDuckDBConnectionProxy),
  )
  if is_real_duckdb:
    return conn.execute(
      "SELECT CASE WHEN table_catalog = 'jaeb' OR table_schema = 'jaeb' "
      "THEN 'jaeb.' || table_name ELSE table_name END AS table_name "
      "FROM information_schema.tables "
      "WHERE (table_schema IN ('main', 'jaeb') OR table_catalog = 'jaeb') "
      "AND table_type IN ('BASE TABLE', 'VIEW') "
      "ORDER BY CASE WHEN table_catalog = 'jaeb' OR table_schema = 'jaeb' THEN 1 ELSE 0 END, table_name"
    ).fetchall()
  return conn.execute("SHOW TABLES").fetchall()


def _prioritize_hospital_tables(raw_tables: Sequence[tuple[SqlScalar, ...]]) -> list[tuple[SqlScalar, ...]]:
  """
  Orders DuckDB table rows so canonical hospital analytical tables

  (`hospital_data`, `synthetic_hospital_data`, `Synthetic_hospital_data_transfers`, `patients`)
  appear first, retains attached Jaeb clinical tables (`jaeb.*`), and filters out unrelated
  foreign tables (such as `gdietdata_master14`) when at least one canonical hospital table is present.

  Args:
      raw_tables (Sequence[tuple[SqlScalar, ...]]): Raw `(table_name,)` tuples returned by schema introspection.

  Returns:
      list[tuple[SqlScalar, ...]]: Prioritized and filtered `(table_name,)` tuples.
  """
  if not raw_tables:
    return []
  canonical = [row for row in raw_tables if str(row[0]).strip().lower() in _CANONICAL_HOSPITAL_TABLES]
  jaeb_rows = [row for row in raw_tables if str(row[0]).strip().lower().startswith("jaeb.")]
  if canonical:
    ordered_canonical = sorted(
      canonical,
      key=lambda r: _CANONICAL_HOSPITAL_TABLES.get(str(r[0]).strip().lower(), 99),
    )
    ordered_jaeb = sorted(jaeb_rows, key=lambda r: str(r[0]).strip().lower())
    return ordered_canonical + ordered_jaeb
  return list(raw_tables)


class ColumnSchemaDict(TypedDict):
  """
  Typed dictionary describing a single DuckDB column.

  Attributes:
      name (str): Column identifier in the DuckDB table.
      type (str): DuckDB SQL data type string.
  """

  name: str
  type: str


class TableSchemaDict(TypedDict):
  """
  Typed dictionary describing a DuckDB table and its columns.

  Attributes:
      table_name (str): Unqualified or catalog-qualified DuckDB table name.
      columns (list[ColumnSchemaDict]): Ordered column metadata entries.
  """

  table_name: str
  columns: list[ColumnSchemaDict]


class DuckDBManagerProtocol(Protocol):
  """Protocol describing the DuckDB connection manager interface required by `SchemaService`."""

  def get_readonly_connection_result(
    self,
  ) -> AppResult[DuckDBReadableConnectionProtocol] | AppResult[DuckDBConnectionProtocol] | DuckDBConnectionProtocol:
    """
    Opens and returns a read-only DuckDB connection wrapped in `AppResult`.

    Returns:
        AppResult[DuckDBReadableConnectionProtocol] | AppResult[DuckDBConnectionProtocol] | DuckDBConnectionProtocol:
            Read-only DuckDB connection result.
    """
    ...


class SchemaService:
  """
  Service class for inspecting the DuckDB schema.

  Provides methods to retrieve schema information in both text (for LLM context)
  and JSON (for UI builders) formats.
  """

  def __init__(self, manager: DuckDBManagerProtocol | DuckDBManager | None = None) -> None:
    """
    Initialize the SchemaService with the global DuckDB manager.

    Args:
        manager (DuckDBManagerProtocol | DuckDBManager | None): Optional DuckDB manager override.
    """
    self.manager: DuckDBManagerProtocol | DuckDBManager = manager if manager is not None else duckdb_manager

  def _acquire_readonly_conn_result(self) -> AppResult[DuckDBConnectionProtocol]:
    """
    Acquires a read-only connection from `self.manager` and normalizes it into `AppResult[DuckDBConnectionProtocol]`.

    Returns:
        AppResult[DuckDBConnectionProtocol]: `Ok(conn)` or `Err(AppError)`.
    """
    raw_out = self.manager.get_readonly_connection_result()
    if isinstance(raw_out, Err):
      return raw_out
    if isinstance(raw_out, Ok):
      return Ok(raw_out.value)
    return Ok(raw_out)

  def get_schema_context_result(self, conn: DuckDBConnectionProtocol | None = None) -> AppResult[str]:
    """
    Generates the LLM system prompt schema context string wrapped in an `AppResult[str]`.

    Args:
        conn (DuckDBConnectionProtocol | None): Optional pre-opened DuckDB connection.

    Returns:
        AppResult[str]: `Ok(schema_string)` on success, or `Err(AppError)` on DuckDB failure.
    """
    owns_conn = conn is None
    with duckdb_manager.read_write_lock():
      if conn is not None:
        active_conn = conn
      else:
        conn_res = self._acquire_readonly_conn_result()
        if isinstance(conn_res, Err):
          return Err(
            AppError(
              code=ErrorCode.DATABASE_UNAVAILABLE,
              message=f"Error retrieving schema: {conn_res.error.message}",
              status_code=500,
            )
          )
        active_conn = conn_res.value
      nl = chr(10)
      try:
        tables = _prioritize_hospital_tables(_list_tables_and_views(active_conn))
        schema_lines: list[str] = []

        if not tables:
          schema_lines.append("No tables found in the database.")
        else:
          for (table_name,) in tables:
            t_str = str(table_name)
            describe_ident = _quote_describe_identifier(t_str)
            schema_lines.append(f"Table: {t_str} [{t_str}]")

            columns = active_conn.execute(f"DESCRIBE {describe_ident}").fetchall()
            for col in columns:
              col_name = col[0]
              col_type = col[1]
              schema_lines.append(f"- {col_name} ({col_type})")

            schema_lines.append("")

        domain_logic = (
          f"{nl}--- STANDARD SQL RECIPES (ADAPT THESE) ---{nl}"
          f"RECIPE 1: CAPACITY & OCCUPANCY (Mental Model: Max Historic vs Current){nl}"
          f"Use when asked: 'Available beds', 'Capacity', 'Full units'{nl}"
          f"WITH historic_peaks AS ({nl}"
          f"    SELECT Location, MAX(daily_census) as capacity {nl}"
          f"    FROM (SELECT Location, CAST(Midnight_Census_DateTime AS DATE), COUNT(*) as daily_census FROM synthetic_hospital_data GROUP BY 1,2) {nl}"
          f"    GROUP BY 1{nl}"
          f"),{nl}"
          f"current_census AS ({nl}"
          f"    SELECT Location, COUNT(*) as occupied {nl}"
          f"    FROM synthetic_hospital_data {nl}"
          f"    WHERE Midnight_Census_DateTime = (SELECT MAX(Midnight_Census_DateTime) FROM synthetic_hospital_data){nl}"
          f"    GROUP BY 1{nl}"
          f"){nl}"
          f"SELECT p.Location, (p.capacity - COALESCE(c.occupied, 0)) as available{nl}"
          f"FROM historic_peaks p {nl}"
          f"LEFT JOIN current_census c ON p.Location = c.Location;{nl}"
          f"{nl}"
          f"RECIPE 2: BOTTLENECKS & FLOW (Mental Model: Filtered Aggregates){nl}"
          f"Use when asked: 'Bottlenecks', 'Throughput', 'Admits vs Discharges'{nl}"
          f"SELECT {nl}"
          f"    Clinical_Service, {nl}"
          f"    SUM(1) FILTER (WHERE Admit_DT IS NOT NULL) as admits,{nl}"
          f"    SUM(1) FILTER (WHERE Discharge_DT IS NOT NULL) as discharges{nl}"
          f"FROM synthetic_hospital_data{nl}"
          f"GROUP BY 1;{nl}"
          f"{nl}"
          f"RECIPE 3: TIME WINDOWS & TRENDS (Mental Model: Window Functions){nl}"
          f"Use when asked: 'Moving Average', 'Consecutive Days', 'Spikes'{nl}"
          f"WITH daily AS ({nl}"
          f"    SELECT CAST(Midnight_Census_DateTime AS DATE) as dt, COUNT(*) as val {nl}"
          f"    FROM synthetic_hospital_data GROUP BY 1{nl}"
          f"){nl}"
          f"SELECT {nl}"
          f"    dt, {nl}"
          f"    val,{nl}"
          f"    AVG(val) OVER (ORDER BY dt ROWS BETWEEN 6 PRECEDING AND CURRENT ROW) as rolling_7_day{nl}"
          f"FROM daily;{nl}"
          f"{nl}"
          f"--- CRITICAL RULES ---{nl}"
          f"1. NO HALLUCINATIONS: Do not use table names like 'hospital', 'beds', or 'rooms'. Use ONLY `synthetic_hospital_data`.{nl}"
          f"2. NO RAW MAX: Do not write `MAX(count)`. Count is a function, not a column. You must aggregate in a CTE first.{nl}"
          f"3. PREFER MACROS: If a specific statistical macro is available (e.g. PROBABILITY), use it instead of writing raw math.{nl}"
        )

        macros_doc = (
          f"{nl}AVAILABLE DUCKDB MACROS (Use these for statistical logic):{nl}"
          f"- PROBABILITY(condition) -> float: Returns percentage (0-100) where condition is true.{nl}"
          f"- IS_OUTLIER(val, mean, sd) -> bool: True if value is > 2 standard deviations from mean.{nl}"
          f"- IS_BOTTLENECK(adm, dis) -> bool: True if admissions exceed discharges by >20%.{nl}"
          f"- SAFE_DIV(num, den) -> float: Division handling zero denominator.{nl}"
          f"- MOVING_AVERAGE(val, sort_col) -> float: 7-day simple moving average.{nl}"
          f"- HOLIDAY_DIFF(date_col, m, d) -> int: Days elapsed since specific month/day.{nl}"
          f"- IS_WEEKEND(date_col) -> bool: True if Sat/Sun.{nl}"
          f"- WEEKEND_LAG(date_col) -> bool: True if Fri/Sat (predicting lag).{nl}"
          f"- Z_SCORE(val, mu, sigma) -> float: Standard score calculation.{nl}"
          f"- CORRELATION_MATRIX(x, y) -> float: Pearson correlation.{nl}"
          f"- CONSECUTIVE_OVERLOAD(v1, v2, v3, cap) -> bool: True if 3 consecutive values > cap.{nl}"
          f"- SHIFT_CHANGE(dt, start_hr, end_hr) -> bool: True if timestamp hour is within range.{nl}"
          f"- GENERATE_DATES(start, end) -> TABLE: Date spine for LEFT JOINs.{nl}"
        )

        functions_doc = (
          f"{nl}AVAILABLE ANALYTIC EXTENSIONS (User Defined Functions & Census Macros):{nl}"
          f"1. OPTIMIZE_SERVICE_UNIT_BEDS(institution_id, constraints_json) -> JSON String{nl}"
          f"   - Description: Solves Use Case 1 JAX/MPAX Service-Unit Assignment optimization.{nl}"
          f"   - Arguments:{nl}"
          "       - institution_id (VARCHAR): Partner hospital identifier (e.g., 'stanford_childrens')."
          f"{nl}"
          '       - constraints_json (VARCHAR): JSON list of ServiceUnitConstraint objects (e.g., \'[{"constraint_type": "unit_capacity_delta", "unit": "PCU 360", "value": 10}]\').'
          f"{nl}"
          f"   - Output: A JSON String representing solved Service x Unit bed allocations.{nl}"
          f"2. CENSUS_PATIENT_DAYS_BY_UNIT(), CENSUS_PATIENT_DAYS_BY_SERVICE(), CENSUS_COMBINED_BREAKDOWN(), CENSUS_SUMMARY_STATISTICS() -> TABLE{nl}"
        )

        examples_doc = (
          f"{nl}EXAMPLE QUERIES:{nl}"
          f"1. Calculate Utilization Probability:{nl}"
          f"   SELECT PROBABILITY(cnt > 20) FROM (SELECT CAST(Midnight_Census_DateTime AS DATE), COUNT(*) as cnt FROM synthetic_hospital_data GROUP BY 1);{nl}"
          f"{nl}"
          f"2. Identify Bottlenecks:{nl}"
          f"   SELECT Clinical_Service FROM synthetic_hospital_data GROUP BY 1 HAVING IS_BOTTLENECK(SUM(1), SUM(1));{nl}"
        )

        return Ok(nl.join(schema_lines) + domain_logic + macros_doc + functions_doc + examples_doc)

      except (duckdb.Error, RuntimeError, ValueError, TypeError, OSError) as e:
        return Err(
          AppError(
            code=ErrorCode.DATABASE_UNAVAILABLE,
            message=f"Error retrieving schema: {e!s}",
            status_code=500,
          )
        )
      finally:
        if owns_conn:
          active_conn.close()

  def get_schema_context_string(self, conn: DuckDBConnectionProtocol | None = None) -> str:
    """
    Generates a condensed text representation of the database schema and available

    analytical extensions (UDFs) specifically formatted for LLM System Prompts.

    Args:
        conn (DuckDBConnectionProtocol | None): Optional pre-opened DuckDB connection.

    Returns:
        str: The formatted schema context string.
    """
    res = self.get_schema_context_result(conn=conn)
    if isinstance(res, Ok):
      return res.value
    return res.error.message

  async def get_schema_context_string_async(self, conn: DuckDBConnectionProtocol | None = None) -> str:
    """
    Asynchronously generates the schema context string in a background worker thread.

    Args:
        conn (DuckDBConnectionProtocol | None): Optional pre-opened DuckDB connection.

    Returns:
        str: Formatted schema context string.
    """
    return await asyncio.to_thread(self.get_schema_context_string, conn)

  def get_schema_json(self, conn: DuckDBConnectionProtocol | None = None) -> list[TableSchemaDict]:
    """
    Returns structured JSON representation of the database schema.

    Useful for the Frontend SQL Builder UI to display available columns.

    Args:
        conn (DuckDBConnectionProtocol | None): Optional pre-opened DuckDB connection.

    Returns:
        list[TableSchemaDict]: List of table objects containing name and columns.
    """
    owns_conn = conn is None
    with duckdb_manager.read_write_lock():
      active_conn: DuckDBConnectionProtocol = (
        conn if conn is not None else unwrap_or_raise_http(self._acquire_readonly_conn_result())
      )
      try:
        tables_list: list[TableSchemaDict] = []
        tables = _prioritize_hospital_tables(_list_tables_and_views(active_conn))

        for (table_name,) in tables:
          t_str = str(table_name)
          describe_ident = _quote_describe_identifier(t_str)
          columns = active_conn.execute(f"DESCRIBE {describe_ident}").fetchall()
          cols_data: list[ColumnSchemaDict] = [{"name": str(col[0]), "type": str(col[1])} for col in columns]
          tables_list.append({"table_name": t_str, "columns": cols_data})
        return tables_list
      finally:
        if owns_conn:
          active_conn.close()

  async def get_schema_json_async(self, conn: DuckDBConnectionProtocol | None = None) -> list[TableSchemaDict]:
    """
    Asynchronously retrieves structured schema metadata in a background worker thread.

    Args:
        conn (DuckDBConnectionProtocol | None): Optional pre-opened DuckDB connection.

    Returns:
        list[TableSchemaDict]: List of table metadata dictionaries.
    """
    return await asyncio.to_thread(self.get_schema_json, conn)


# Singleton instance
schema_service = SchemaService()
