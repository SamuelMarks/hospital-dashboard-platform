"""
Use Case 1 Solver Facade: LLM-Enabled Service-Unit Assignments & Bed-Use Optimization.

Composes:
1. `empirical_census_blender.py`: DuckDB midnight census blending and 180-day horizon priors.
2. `service_unit_lp_builder.py`: MPAX LP matrix construction and constraint feasibility checks.
3. `census_quick_actions.py`: Stanford Children's alpha Bed-Use Tool Quick Action runners.
4. `mpax_lp_runner.py` & `des_baseline_engine.py`: JAX/MPAX `r2HPDHG` solve and DES evaluation.
"""

from __future__ import annotations

import json
import time

from app.core.result import AppResult, Err, Ok
from app.schemas.optimization import (
  OptimizationSolutionPayload,
  QuickActionExecutionResponse,
  QuickActionType,
  ServiceUnitConstraint,
)
from app.services.optimization.census_quick_actions import (
  execute_census_quick_action_with_solver_result,
)
from app.services.optimization.des_baseline_engine import evaluate_service_unit_des
from app.services.optimization.empirical_census_blender import (
  HORIZON_DAYS,
  _build_baseline_matrix,
  _query_duckdb_empirical_counts,
  resolve_dataset_version_tag,
)
from app.services.optimization.institution_profiles import get_institution_profile_result
from app.services.optimization.mpax_lp_runner import (
  optimization_solution_cache,
  solve_mpax_linear_program_result,
)
from app.services.optimization.service_unit_lp_builder import (
  _apply_all_service_unit_constraints,
  _build_service_unit_assignment_rows,
  build_service_unit_lp_matrices_result,
)
from typing import TYPE_CHECKING

if TYPE_CHECKING:
  from collections.abc import Sequence


def solve_service_unit_assignment_result(
  institution_id: str = "stanford_childrens",
  constraints: Sequence[ServiceUnitConstraint] = (),
  query_empirical_census: bool = True,
) -> AppResult[OptimizationSolutionPayload]:
  r"""
  Solves Use Case 1 (Service-Unit Assignment Optimization) using JAX and MPAX `r2HPDHG`.

  Formulates a linear program over decision vector $z = [x_{1,1}, \dots, x_{S,U}, d_1, \dots, d_S]^T$
  where $x_{s,u}$ is the patient-days of service $s$ placed on unit $u$ over the 180-day horizon
  and $d_s$ is the unmet transfer demand (divert) slack for service $s$.

  Args:
      institution_id (str): Partner hospital institution identifier.
      constraints (Sequence[ServiceUnitConstraint]): Iterative natural-language-derived constraints.
      query_empirical_census (bool): Whether to query DuckDB census tables (False inside DuckDB UDF execution).

  Returns:
      AppResult[OptimizationSolutionPayload]: `Ok(solution)` on convergence, or `Err(AppError)` on infeasibility.
  """
  t0 = time.perf_counter()
  prof_res = get_institution_profile_result(institution_id)
  if isinstance(prof_res, Err):
    return prof_res
  profile = prof_res.value

  baseline_matrix, service_demands = _build_baseline_matrix(
    profile,
    query_empirical_census=query_empirical_census,
  )
  lp_mat_res = build_service_unit_lp_matrices_result(profile, service_demands, constraints)
  if isinstance(lp_mat_res, Err):
    return lp_mat_res
  lp_mat = lp_mat_res.value

  ds_ver = resolve_dataset_version_tag(query_empirical_census)
  cache_key = json.dumps(
    {"uc": "service_unit", "inst": profile.institution_id, "ds": ds_ver, "c": [c.model_dump() for c in constraints]},
    sort_keys=True,
  )
  cached = optimization_solution_cache.get(cache_key)
  if cached is not None:
    return Ok(cached)

  lp_res = solve_mpax_linear_program_result(
    lp_mat.cost_list,
    lp_mat.a_rows,
    lp_mat.b_vals,
    lp_mat.g_rows,
    lp_mat.h_vals,
    lp_mat.l_bounds,
    lp_mat.u_bounds,
  )
  if isinstance(lp_res, Err):
    return lp_res
  lp_sol = lp_res.value

  assignment_rows = _build_service_unit_assignment_rows(
    profile,
    lp_mat.services,
    lp_mat.units,
    lp_mat.unit_caps_beds,
    baseline_matrix,
    service_demands,
    lp_sol.primal,
  )
  des_summary = evaluate_service_unit_des(
    assignments=assignment_rows,
    total_capacity=max(round(sum(lp_mat.unit_caps_beds.values())), 1),
  )
  elapsed_ms = round((time.perf_counter() - t0) * 1000.0, 2)

  payload = OptimizationSolutionPayload(
    use_case="service_unit",
    institution_id=profile.institution_id,
    solver_status=lp_sol.solver_status,
    objective_value=lp_sol.objective_value,
    solve_time_ms=elapsed_ms,
    service_unit_assignments=assignment_rows,
    surgical_schedule_assignments=[],
    staffing_assignments=[],
    des_evaluation=des_summary,
    applied_service_constraints=list(constraints),
    applied_surgical_constraints=[],
    applied_staffing_constraints=[],
  )
  optimization_solution_cache.set(cache_key, payload)
  return Ok(payload)


def execute_census_quick_action_result(
  action_id: QuickActionType,
  institution_id: str = "stanford_childrens",
  unit_filter: str | None = None,
  service_filter: str | None = None,
) -> AppResult[QuickActionExecutionResponse]:
  """
  Executes one of the four alpha Bed-Use Tool census Quick Actions or `optimize_service_units`.

  Args:
      action_id (QuickActionType): Requested Quick Action identifier.
      institution_id (str): Partner hospital institution ID.
      unit_filter (str | None): Optional case-insensitive substring filter on hospital unit names.
      service_filter (str | None): Optional case-insensitive substring filter on clinical service names.

  Returns:
      AppResult[QuickActionExecutionResponse]: `Ok(QuickActionExecutionResponse)` or `Err(AppError)`.
  """
  return execute_census_quick_action_with_solver_result(
    action_id=action_id,
    solve_fn=lambda inst_id, c_list: solve_service_unit_assignment_result(institution_id=inst_id, constraints=c_list),
    institution_id=institution_id,
    unit_filter=unit_filter,
    service_filter=service_filter,
  )


def optimize_service_unit_beds_udf(
  institution_id: str,
  constraints_json: str = "[]",
) -> str:
  """
  DuckDB scalar UDF bridge executing Use Case 1 JAX/MPAX Service-Unit Optimization from SQL.

  Args:
      institution_id (str): Partner hospital institution ID (e.g., `'stanford_childrens'`).
      constraints_json (str): JSON list of `ServiceUnitConstraint` objects.

  Returns:
      str: JSON string containing the solved assignment rows or a structured error object.
  """
  try:
    raw_list = json.loads(constraints_json) if constraints_json.strip() else []
    if not isinstance(raw_list, list):
      return json.dumps({"error": "constraints_json must be a JSON list of constraint objects."})
    parsed_constraints = [ServiceUnitConstraint.model_validate(item) for item in raw_list]
    res = solve_service_unit_assignment_result(
      institution_id=institution_id,
      constraints=parsed_constraints,
      query_empirical_census=False,
    )
    if isinstance(res, Err):
      return json.dumps({"error": res.error.message, "code": str(res.error.code)})
    return json.dumps([row.model_dump() for row in res.value.service_unit_assignments])
  except (json.JSONDecodeError, ValueError, TypeError) as exc:
    return json.dumps({"error": str(exc)})


__all__ = [
  "HORIZON_DAYS",
  "_apply_all_service_unit_constraints",
  "_build_baseline_matrix",
  "_query_duckdb_empirical_counts",
  "execute_census_quick_action_result",
  "optimize_service_unit_beds_udf",
  "solve_service_unit_assignment_result",
]
