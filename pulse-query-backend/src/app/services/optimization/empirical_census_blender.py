"""
DuckDB Empirical Midnight Census Blender for Hospital Service-Unit Optimization.

Queries ingested `Synthetic_hospital_data` midnight census distributions from DuckDB
when available and blends them with institution profile capacity priors across the
180-day optimization horizon.
"""

from __future__ import annotations

from pathlib import Path
from typing import TYPE_CHECKING

import duckdb

from app.core.result import AppResult, Err
import app.database.duckdb_manager as _duckdb_mgr_mod

if TYPE_CHECKING:
  from app.schemas.optimization import InstitutionProfileSchema
  from collections.abc import Callable
  from app.database.duckdb import DuckDBReadableConnectionProtocol

HORIZON_DAYS: int = 180

_RAW_SERVICE_ALIASES: dict[str, str] = {
  "gen_peds": "General Pediatrics",
  "general pediatrics": "General Pediatrics",
  "neurosurgery": "Neurosurgery",
  "cardiology": "Cardiology",
  "hem_onc": "Oncology",
  "oncology": "Oncology",
  "pulmonary": "Pulmonary",
  "nicu": "Neonatology",
  "neonatology": "Neonatology",
}

_RAW_LOCATION_ALIASES: dict[str, str] = {
  "pcu_nursery_a": "PCU 350",
  "pcu_mixed_a": "PCU 350",
  "pcu_mixed_d": "PCU 350",
  "pcu_cardiology_a": "PCU 360",
  "pcu_maternity_a": "PCU 360",
  "pcu_maternity_b": "PCU 360",
  "pcu_hem_onc_a": "PCU 380",
  "pcu_hem_onc/genpeds/gensurg_a": "PCU 380",
  "icu_mixed_a": "PICU",
  "icu_cardiology_b": "CVICU",
  "icu_neonatalogy_a": "NICU",
  "icu_neonatalogy_b": "NICU",
}


def resolve_dataset_version_tag(query_empirical_census: bool) -> str:
  """
  Computes a cache invalidation tag derived from the active DuckDB dataset modification timestamp.

  Args:
      query_empirical_census (bool): Whether empirical DuckDB census blending is enabled.

  Returns:
      str: Nanosecond file mtime string when backed by an on-disk DuckDB file, else `'static'`.
  """
  mgr_path = _duckdb_mgr_mod.duckdb_manager.db_path
  if query_empirical_census and mgr_path != ":memory:" and Path(mgr_path).exists():
    return str(Path(mgr_path).stat().st_mtime_ns)
  return "static"


def _resolve_profile_service_and_unit(
  raw_service: str,
  raw_location: str,
  profile: InstitutionProfileSchema,
) -> tuple[str | None, str | None]:
  """
  Resolves raw DuckDB `Clinical_Service` and `Location` labels onto `profile`'s canonical names.

  Args:
      raw_service (str): Raw service string from `Synthetic_hospital_data`.
      raw_location (str): Raw unit/location string from `Synthetic_hospital_data`.
      profile (InstitutionProfileSchema): Target hospital institution profile.

  Returns:
      tuple[str | None, str | None]: Matched `(canonical_service, canonical_unit)` or `(None, None)`.
  """
  svc_lower = raw_service.strip().lower()
  loc_lower = raw_location.strip().lower()
  mapped_svc = _RAW_SERVICE_ALIASES.get(svc_lower, raw_service.strip())
  mapped_loc = _RAW_LOCATION_ALIASES.get(loc_lower, raw_location.strip())

  canon_svc = next((s for s in profile.clinical_services if s.lower() == mapped_svc.lower()), None)
  canon_unit = next((u for u in profile.unit_capacities if u.lower() == mapped_loc.lower()), None)
  return canon_svc, canon_unit


def _query_duckdb_empirical_counts(
  profile: InstitutionProfileSchema,
  connection_factory: Callable[[], AppResult[DuckDBReadableConnectionProtocol]] | None = None,
) -> dict[tuple[str, str], float] | None:
  """
  Queries ingested `Synthetic_hospital_data` midnight census records from DuckDB when available.

  Args:
      profile (InstitutionProfileSchema): Partner hospital institution profile.
      connection_factory (Callable[[], AppResult[DuckDBReadableConnectionProtocol]] | None): Optional read-only connection provider.

  Returns:
      dict[tuple[str, str], float] | None: Empirical `(service, unit)` counts, or `None` when unavailable.
  """
  if profile.institution_id != "stanford_childrens":
    return None

  with _duckdb_mgr_mod.duckdb_manager.read_write_lock():
    if connection_factory is None:
      mgr = _duckdb_mgr_mod.duckdb_manager
      if mgr.db_path == ":memory:" or not Path(mgr.db_path).exists():
        return None
      conn_res = mgr.get_readonly_connection_result(use_pool=False)
    else:
      conn_res = connection_factory()

    if isinstance(conn_res, Err):
      return None

    conn = conn_res.value
    try:
      cursor = conn.execute(
        "SELECT Clinical_Service, Location, COUNT(*) AS patient_days "
        "FROM Synthetic_hospital_data "
        "WHERE Clinical_Service IS NOT NULL AND Location IS NOT NULL "
        "GROUP BY Clinical_Service, Location"
      )
      fetched = cursor.fetchall()
    except duckdb.Error:
      return None
    finally:
      conn.close()

  counts: dict[tuple[str, str], float] = {}
  for raw_svc, raw_loc, raw_cnt in fetched:
    canon_svc, canon_unit = _resolve_profile_service_and_unit(str(raw_svc), str(raw_loc), profile)
    cnt_val = float(raw_cnt) if isinstance(raw_cnt, (int, float)) else 0.0
    if canon_svc is not None and canon_unit is not None and cnt_val > 0.0:
      counts[(canon_svc, canon_unit)] = counts.get((canon_svc, canon_unit), 0.0) + cnt_val

  return counts if sum(counts.values()) > 0.0 else None


def _build_prior_matrix(
  profile: InstitutionProfileSchema,
) -> tuple[dict[tuple[str, str], float], dict[str, float]]:
  """
  Builds the deterministic institution-profile prior patient-day matrix and service demands.

  Args:
      profile (InstitutionProfileSchema): Partner hospital institution profile.

  Returns:
      tuple[dict[tuple[str, str], float], dict[str, float]]: `(prior_matrix, prior_service_demands)`.
  """
  services = profile.clinical_services
  units = list(profile.unit_capacities.keys())
  total_beds = sum(profile.unit_capacities.values())
  target_hospital_patient_days = float(total_beds) * float(HORIZON_DAYS) * 0.84

  weights = [1.25, 0.95, 1.05, 0.90, 0.85, 1.00]
  weight_sum = sum(weights[: len(services)])
  service_demands: dict[str, float] = {}
  for idx, svc in enumerate(services):
    w = weights[idx % len(weights)]
    service_demands[svc] = round(target_hospital_patient_days * (w / weight_sum), 1)

  baseline_matrix: dict[tuple[str, str], float] = {}
  for svc in services:
    demand = service_demands[svc]
    home_units = [u for u in profile.home_unit_map.get(svc, []) if u in profile.unit_capacities]
    other_units = [u for u in units if u not in home_units]
    home_share = 0.78 if other_units else 1.0
    for u in units:
      if u in home_units:
        baseline_matrix[(svc, u)] = round((demand * home_share) / float(len(home_units)), 1)
      else:
        baseline_matrix[(svc, u)] = round((demand * (1.0 - home_share)) / float(len(other_units)), 1)

  return baseline_matrix, service_demands


def _build_baseline_matrix(
  profile: InstitutionProfileSchema,
  query_empirical_census: bool = True,
) -> tuple[dict[tuple[str, str], float], dict[str, float]]:
  """
  Constructs the 6-month (180-day) baseline patient-day matrix and service demand totals,

  incorporating real ingested DuckDB midnight census distributions when available and
  falling back to deterministic institution profile priors otherwise.

  Args:
      profile (InstitutionProfileSchema): Partner hospital institution profile.
      query_empirical_census (bool): Whether to query DuckDB census tables (disabled inside DuckDB UDF callbacks).

  Returns:
      tuple[dict[tuple[str, str], float], dict[str, float]]: `(baseline_matrix, service_demands)`.
  """
  prior_matrix, prior_demands = _build_prior_matrix(profile)
  empirical_counts = _query_duckdb_empirical_counts(profile) if query_empirical_census else None
  if empirical_counts is None:
    return prior_matrix, prior_demands

  services = profile.clinical_services
  units = list(profile.unit_capacities.keys())
  baseline_matrix: dict[tuple[str, str], float] = {}
  service_demands: dict[str, float] = {}

  for svc in services:
    demand = prior_demands[svc]
    emp_svc_total = sum(empirical_counts.get((svc, u), 0.0) for u in units)
    row_days: dict[str, float] = {}
    for u in units:
      prior_share = prior_matrix[(svc, u)] / max(demand, 1.0)
      emp_share = (empirical_counts.get((svc, u), 0.0) / emp_svc_total) if emp_svc_total > 0.0 else prior_share
      blended_share = 0.5 * emp_share + 0.5 * prior_share
      row_days[u] = round(demand * blended_share, 1)
    baseline_matrix.update({(svc, u): row_days[u] for u in units})
    service_demands[svc] = round(sum(row_days.values()), 1)

  return baseline_matrix, service_demands


__all__ = [
  "HORIZON_DAYS",
  "_build_baseline_matrix",
  "_build_prior_matrix",
  "_query_duckdb_empirical_counts",
  "_resolve_profile_service_and_unit",
  "resolve_dataset_version_tag",
]
