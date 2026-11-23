"""
Deterministic Schema-Aware Offline DuckDB SQL Synthesizer for `gemma-4-sql`.

Parses DuckDB DDL / schema context strings and synthesizes valid read-only DuckDB
SQL queries for catalog introspection, clinical Table 1 cohorts, length-of-stay
aggregations, and service-level encounter counts when offline.
"""

from __future__ import annotations

import re


def _format_synthesized_header(target: str, model_name: str | None) -> str:
  """
  Formats the optional synthesized fallback SQL header comment for `target`.

  Args:
      target (str): Target table or catalog relation name.
      model_name (str | None): Optional model identifier for synthesized header attribution.

  Returns:
      str: Formatted SQL comment line ending in a newline, or empty string.
  """
  if model_name and model_name.strip():
    nl = chr(10)
    return f"-- Synthesized schema-guided fallback SQL for {target} ({model_name.strip()}){nl}"
  return ""


def _synthesize_catalog_introspection_sql(lower_p: str, model_name: str | None) -> str | None:
  """
  Synthesizes `information_schema.tables` SQL when the prompt asks about database tables or schema metadata.

  Args:
      lower_p (str): Lowercased user prompt string.
      model_name (str | None): Optional model identifier for synthesized header attribution.

  Returns:
      str | None: Synthesized catalog introspection SQL, or None if not a table-metadata query.
  """
  nl = chr(10)
  if any(
    k in lower_p
    for k in (
      "how many tables",
      "number of tables",
      "count of tables",
      "tables do i have",
      "tables exist",
    )
  ):
    hdr = _format_synthesized_header("information_schema.tables", model_name)
    return (
      f"{hdr}SELECT{nl}"
      f"  COUNT(*) AS total_tables,{nl}"
      f"  STRING_AGG(table_name, ', ' ORDER BY table_name) AS table_names{nl}"
      f"FROM information_schema.tables{nl}"
      f"WHERE table_schema = 'main';"
    )

  if any(k in lower_p for k in ("list tables", "what tables", "which tables", "show tables")):
    hdr = _format_synthesized_header("information_schema.tables", model_name)
    return (
      f"{hdr}SELECT{nl}"
      f"  table_name,{nl}"
      f"  table_type{nl}"
      f"FROM information_schema.tables{nl}"
      f"WHERE table_schema = 'main'{nl}"
      f"ORDER BY table_name;"
    )
  return None


def _parse_schema_tables_and_columns(schema_context: str) -> dict[str, set[str]]:
  """
  Parses a DuckDB schema context string into a mapping of lowercased table names

  to sets of lowercased column names (`Table: <name>` and `CREATE TABLE <name> (...)`).

  Args:
      schema_context (str): Raw schema context string.

  Returns:
      dict[str, set[str]]: Mapping from lowercased table name to set of lowercased column names.
  """
  tables: dict[str, set[str]] = {}
  current_table: str | None = None
  for raw_line in schema_context.splitlines():
    line = raw_line.strip()
    if not line:
      continue
    tbl_match = re.match(r'^Table:\s*([a-zA-Z0-9_."]+)', line, re.IGNORECASE)
    if tbl_match:
      current_table = tbl_match.group(1).strip('"').lower()
      tables.setdefault(current_table, set())
      continue
    col_match = re.match(r'^-\s*([a-zA-Z0-9_"]+)\s*\(', line)
    if col_match and current_table is not None:
      tables[current_table].add(col_match.group(1).strip('"').lower())
      continue
    ddl_match = re.search(
      r'CREATE\s+TABLE\s+(?:IF\s+NOT\s+EXISTS\s+)?([a-zA-Z0-9_."]+)\s*\((.*?)\)',
      line,
      re.IGNORECASE,
    )
    if ddl_match:
      ddl_tbl = ddl_match.group(1).strip('"').lower()
      col_set = tables.setdefault(ddl_tbl, set())
      for part in ddl_match.group(2).split(","):
        tokens = [t.strip('"').lower() for t in part.strip().split() if t.strip('"')]
        col_set.update(tokens[:1])
  return tables


def _table_has_columns(
  schema_map: dict[str, set[str]],
  table_name: str,
  required_columns: tuple[str, ...],
) -> bool:
  """
  Checks whether `table_name` in `schema_map` owns all `required_columns` (case-insensitive).

  Args:
      schema_map (dict[str, set[str]]): Parsed table-to-columns mapping from `_parse_schema_tables_and_columns`.
      table_name (str): Target table identifier.
      required_columns (tuple[str, ...]): Column names required on `table_name`.

  Returns:
      bool: True if `table_name` is present in `schema_map` and owns every column in `required_columns`.
  """
  cols = schema_map.get(table_name.strip('"').lower())
  if not cols:
    return False
  return all(req.lower() in cols for req in required_columns)


def _synthesize_treatment_group_or_cohort_sql(
  lower_p: str,
  lower_s: str,
  model_name: str | None,
) -> str | None:
  """
  Synthesizes a treatment-group or hypoglycemia/DKA cohort aggregation query over `patients`

  (or `hospital_data`) when the prompt requests patient count, average age, and severe
  hypoglycemia / DKA events grouped by treatment group.

  Args:
      lower_p (str): Lowercased user prompt string.
      lower_s (str): Lowercased schema context string.
      model_name (str | None): Optional model identifier for synthesized header attribution.

  Returns:
      str | None: Synthesized DuckDB SQL query, or None if the prompt does not target treatment groups/hypoglycemia.
  """
  nl = chr(10)
  if any(k in lower_p for k in ("treatment group", "treatment_group", "severe hypoglycemia", "hypoglycemia", "dka")):
    target_table = (
      "patients" if ("patients" in lower_s or "patients" in lower_p or not lower_s.strip()) else "hospital_data"
    )
    hdr = _format_synthesized_header(target_table, model_name)
    return (
      f"{hdr}SELECT{nl}"
      f"  treatment_group,{nl}"
      f"  COUNT(DISTINCT patient_id) AS patient_count,{nl}"
      f"  ROUND(AVG(TRY_CAST(age AS DOUBLE)), 1) AS average_age,{nl}"
      f"  COALESCE(SUM(TRY_CAST(severe_hypoglycemia_events AS BIGINT)), 0) AS total_severe_hypoglycemia_events{nl}"
      f"FROM {target_table}{nl}"
      f"GROUP BY treatment_group{nl}"
      f"ORDER BY patient_count DESC;"
    )
  return None


def _synthesize_cohort_table1_sql(lower_p: str, lower_s: str, model_name: str | None) -> str | None:
  """
  Synthesizes a Table 1 clinical cohort summary SQL statement over `patients` when requested.

  Args:
      lower_p (str): Lowercased user prompt string.
      lower_s (str): Lowercased schema context string.
      model_name (str | None): Optional model identifier for synthesized header attribution.

  Returns:
      str | None: Synthesized Table 1 SQL statement, or None if not a Table 1 / clinical cohort query.
  """
  treatment_sql = _synthesize_treatment_group_or_cohort_sql(lower_p, lower_s, model_name)
  if treatment_sql is not None:
    return treatment_sql

  nl = chr(10)
  cohort_metric_hits = sum(
    1
    for metric in (
      "participant count",
      "patient count",
      "mean age",
      "average age",
      "percent female",
      "hba1c",
      "time in range",
      "tir",
    )
    if metric in lower_p
  )
  min_cohort_hits = 2
  if (
    "table 1" in lower_p or cohort_metric_hits >= min_cohort_hits or any(k in lower_p for k in ("hba1c", "time in range"))
  ):
    target_cohort_table = (
      "patients"
      if ("patients" in lower_p or "patients" in lower_s or "table 1" in lower_p or cohort_metric_hits >= 1)
      else "hospital_data"
    )
    hdr = _format_synthesized_header(target_cohort_table, model_name)
    return (
      f"{hdr}SELECT{nl}"
      f"  COUNT(*) AS participant_count,{nl}"
      f"  ROUND(AVG(age), 1) AS mean_age,{nl}"
      f"  ROUND(100.0 * AVG(CASE WHEN LOWER(CAST(sex AS VARCHAR)) IN ('f', 'female') THEN 1.0 ELSE 0.0 END), 1) AS percent_female,{nl}"
      f"  ROUND(AVG(hba1c), 2) AS mean_hba1c,{nl}"
      f"  ROUND(AVG(time_in_range), 1) AS mean_time_in_range{nl}"
      f"FROM {target_cohort_table};"
    )
  return None


def synthesize_schema_aware_duckdb_sql(
  user_prompt: str,
  schema_context: str = "",
  model_name: str | None = None,
) -> str:
  """
  Synthesizes a valid, read-only DuckDB SQL query tailored to the hospital dataset

  and `user_prompt` when running `gemma-4-sql` in lightweight local mode.

  Args:
      user_prompt (str): Natural language analytical question from the user.
      schema_context (str): Optional DuckDB schema DDL/context string.
      model_name (str | None): Optional model identifier for synthesized header attribution.

  Returns:
      str: Validated read-only DuckDB SQL statement.
  """
  nl = chr(10)
  lower_p = user_prompt.lower()
  lower_s = schema_context.lower()
  schema_map = _parse_schema_tables_and_columns(schema_context)

  catalog_sql = _synthesize_catalog_introspection_sql(lower_p, model_name)
  if catalog_sql is not None:
    return catalog_sql

  table1_sql = _synthesize_cohort_table1_sql(lower_p, lower_s, model_name)
  if table1_sql is not None:
    return table1_sql

  table_name = "hospital_data"
  if "transfer" in lower_p:
    table_name = "Synthetic_hospital_data_transfers"
  elif "patients" in lower_p and ("patients" in lower_s or "patients" in schema_map):
    table_name = "patients"

  hdr = _format_synthesized_header(table_name, model_name)

  if any(
    k in lower_p for k in ("mean", "average", "avg", "median", "stddev", "min", "max", "percent", "length of stay", "los")
  ):
    if "age" in lower_p and "length of stay" not in lower_p and "los" not in lower_p:
      target_age_tbl = "patients" if ("patients" in schema_map or "patients" in lower_s) else table_name
      age_hdr = _format_synthesized_header(target_age_tbl, model_name)
      return (
        f"{age_hdr}SELECT{nl}"
        f"  COUNT(DISTINCT patient_id) AS patient_count,{nl}"
        f"  ROUND(AVG(TRY_CAST(age AS DOUBLE)), 1) AS average_age{nl}"
        f"FROM {target_age_tbl};"
      )
    has_clin_cols = _table_has_columns(schema_map, table_name, ("clinical_service", "location", "los_days")) or (
      not schema_map and ("clinical_service" in lower_s or "los_days" in lower_s)
    )
    if has_clin_cols:
      return (
        f"{hdr}SELECT{nl}"
        f"  Clinical_Service,{nl}"
        f"  Location,{nl}"
        f"  COUNT(*) AS record_count,{nl}"
        f"  ROUND(AVG(TRY_CAST(LOS_Days AS DOUBLE)), 2) AS avg_length_of_stay,{nl}"
        f"  MIN(TRY_CAST(LOS_Days AS DOUBLE)) AS min_los_days,{nl}"
        f"  MAX(TRY_CAST(LOS_Days AS DOUBLE)) AS max_los_days{nl}"
        f"FROM {table_name}{nl}"
        f"GROUP BY Clinical_Service, Location{nl}"
        f"ORDER BY avg_length_of_stay DESC{nl}"
        f"LIMIT 20;"
      )
    return (
      f"{hdr}SELECT Hospital_Service, ROUND(AVG(TRY_CAST(Length_of_Stay AS DOUBLE)), 2) AS avg_length_of_stay "
      f"FROM {table_name} GROUP BY Hospital_Service ORDER BY avg_length_of_stay DESC LIMIT 20;"
    )

  if any(k in lower_p for k in ("how many", "count", "total")) and not any(
    m in lower_p for m in ("table 1", "mean", "average", "percent", "summary", "distribution", "breakdown")
  ):
    if "service" in lower_p or "department" in lower_p or "unit" in lower_p:
      return (
        f"{hdr}SELECT Hospital_Service, COUNT(*) AS patient_count "
        f"FROM {table_name} GROUP BY Hospital_Service ORDER BY patient_count DESC LIMIT 20;"
      )
    return f"{hdr}SELECT COUNT(*) AS total_records FROM {table_name};"

  return f"{hdr}SELECT * FROM {table_name} LIMIT 25;"


__all__ = [
  "_parse_schema_tables_and_columns",
  "_table_has_columns",
  "synthesize_schema_aware_duckdb_sql",
]
