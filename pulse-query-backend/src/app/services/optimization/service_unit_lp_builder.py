"""
Linear Programming Matrix & Feasibility Builder for Use Case 1 Service-Unit Optimization.

Constructs equality demand conservation rows, inequality unit capacity rows,
box bounds, objective cost coefficients, and post-solve `ServiceUnitAssignmentRow`
records for MPAX `r2HPDHG`.
"""

from __future__ import annotations

from dataclasses import dataclass

from app.core.result import AppError, AppResult, Err, ErrorCode, Ok
from app.schemas.optimization import (
  InstitutionProfileSchema,
  ServiceUnitAssignmentRow,
  ServiceUnitConstraint,
)
from app.services.optimization.empirical_census_blender import HORIZON_DAYS
from typing import TYPE_CHECKING

if TYPE_CHECKING:
  from collections.abc import Sequence


@dataclass(frozen=True)
class ServiceUnitLpMatrices:
  """
  Assembled linear programming matrices and bounds for Use Case 1 MPAX optimization.

  Attributes:
      services (list[str]): Ordered clinical service names.
      units (list[str]): Ordered hospital unit names.
      unit_caps_beds (dict[str, float]): Effective bed capacities per unit after constraints.
      cost_list (list[float]): Objective linear cost vector $c$.
      a_rows (list[list[float]]): Equality demand conservation matrix $A$.
      b_vals (list[float]): Equality right-hand-side service demands $b$.
      g_rows (list[list[float]]): Inequality unit capacity matrix $G$.
      h_vals (list[float]): Inequality right-hand-side capacity bounds $h$.
      l_bounds (list[float]): Decision variable lower bounds $l$.
      u_bounds (list[float]): Decision variable upper bounds $u$.
  """

  services: list[str]
  units: list[str]
  unit_caps_beds: dict[str, float]
  cost_list: list[float]
  a_rows: list[list[float]]
  b_vals: list[float]
  g_rows: list[list[float]]
  h_vals: list[float]
  l_bounds: list[float]
  u_bounds: list[float]


def _apply_unit_capacity_constraint(
  c: ServiceUnitConstraint,
  unit_match: str | None,
  unit_caps_beds: dict[str, float],
) -> AppResult[None]:
  """
  Applies a `unit_capacity_delta` or `unit_capacity_override` constraint to `unit_caps_beds`.

  Args:
      c (ServiceUnitConstraint): Capacity constraint to apply.
      unit_match (str | None): Canonical unit name if matched.
      unit_caps_beds (dict[str, float]): Mutable unit capacity dictionary.

  Returns:
      AppResult[None]: `Ok(None)` if valid and feasible, else `Err(AppError)`.
  """
  if unit_match is None:
    return Err(
      AppError(
        code=ErrorCode.OPTIMIZATION_INVALID_CONSTRAINT,
        message=f"Unknown hospital unit '{c.unit}' for capacity constraint.",
        status_code=400,
      )
    )
  new_cap = (unit_caps_beds[unit_match] + c.value) if c.constraint_type == "unit_capacity_delta" else c.value
  if new_cap < 0.0:
    return Err(
      AppError(
        code=ErrorCode.OPTIMIZATION_INFEASIBLE,
        message=f"Unit '{unit_match}' resulting capacity cannot be negative ({new_cap} beds).",
        status_code=400,
      )
    )
  unit_caps_beds[unit_match] = new_cap
  return Ok(None)


def _apply_service_flow_constraint(
  c: ServiceUnitConstraint,
  svc_match: str | None,
  unit_match: str | None,
  services: list[str],
  units: list[str],
  l_bounds: list[float],
  u_bounds: list[float],
) -> AppResult[None]:
  """
  Applies a service-to-unit flow bound constraint (`prohibit_service_on_unit`, `lock_service_to_unit`,

  `min_service_beds`, `max_service_beds`) to `l_bounds` and `u_bounds`.

  Args:
      c (ServiceUnitConstraint): Service-unit constraint.
      svc_match (str | None): Matched clinical service name.
      unit_match (str | None): Matched hospital unit name.
      services (list[str]): Ordered list of clinical services.
      units (list[str]): Ordered list of hospital units.
      l_bounds (list[float]): Mutable variable lower bounds.
      u_bounds (list[float]): Mutable variable upper bounds.

  Returns:
      AppResult[None]: `Ok(None)` if valid, else `Err(AppError)`.
  """
  if svc_match is None or unit_match is None:
    return Err(
      AppError(
        code=ErrorCode.OPTIMIZATION_INVALID_CONSTRAINT,
        message=f"Unknown service '{c.service}' or unit '{c.unit}' in service-unit constraint.",
        status_code=400,
      )
    )
  num_u = len(units)
  s_idx = services.index(svc_match)
  u_idx = units.index(unit_match)
  var_idx = s_idx * num_u + u_idx

  if c.constraint_type == "prohibit_service_on_unit":
    u_bounds[var_idx] = 0.0
  elif c.constraint_type == "lock_service_to_unit":
    for other_u_idx in range(num_u):
      if other_u_idx != u_idx:
        u_bounds[s_idx * num_u + other_u_idx] = 0.0
  elif c.constraint_type == "min_service_beds":
    l_bounds[var_idx] = max(l_bounds[var_idx], c.value * float(HORIZON_DAYS))
  else:
    u_bounds[var_idx] = min(u_bounds[var_idx], c.value * float(HORIZON_DAYS))
  return Ok(None)


def _apply_all_service_unit_constraints(
  constraints: Sequence[ServiceUnitConstraint],
  services: list[str],
  units: list[str],
  unit_caps_beds: dict[str, float],
  l_bounds: list[float],
  u_bounds: list[float],
) -> AppResult[None]:
  """
  Applies all `ServiceUnitConstraint` items and verifies bound and capacity feasibility.

  Args:
      constraints (Sequence[ServiceUnitConstraint]): Input constraints.
      services (list[str]): Ordered clinical services.
      units (list[str]): Ordered hospital units.
      unit_caps_beds (dict[str, float]): Mutable unit bed capacities.
      l_bounds (list[float]): Mutable lower bounds.
      u_bounds (list[float]): Mutable upper bounds.

  Returns:
      AppResult[None]: `Ok(None)` if feasible, else `Err(AppError)`.
  """
  for c in constraints:
    svc_match = next((s for s in services if c.service and s.lower() == c.service.strip().lower()), None)
    unit_match = next((u for u in units if c.unit and u.lower() == c.unit.strip().lower()), None)
    if c.constraint_type in ("unit_capacity_delta", "unit_capacity_override"):
      cap_res = _apply_unit_capacity_constraint(c, unit_match, unit_caps_beds)
    else:
      cap_res = _apply_service_flow_constraint(c, svc_match, unit_match, services, units, l_bounds, u_bounds)
    if isinstance(cap_res, Err):
      return cap_res

  num_s = len(services)
  num_u = len(units)
  for idx in range(num_s * num_u):
    if l_bounds[idx] > u_bounds[idx] + 1e-5:
      return Err(
        AppError(
          code=ErrorCode.OPTIMIZATION_INFEASIBLE,
          message="Conflicting lower/upper bed bounds for service-unit pair.",
          status_code=400,
        )
      )

  for u_idx, u_name in enumerate(units):
    min_req_days = sum(l_bounds[s_idx * num_u + u_idx] for s_idx in range(num_s))
    if min_req_days > (unit_caps_beds[u_name] * float(HORIZON_DAYS)) + 1e-5:
      return Err(
        AppError(
          code=ErrorCode.OPTIMIZATION_INFEASIBLE,
          message=f"Minimum guaranteed beds on unit '{u_name}' exceed unit capacity.",
          status_code=400,
        )
      )
  return Ok(None)


def build_service_unit_lp_matrices_result(
  profile: InstitutionProfileSchema,
  service_demands: dict[str, float],
  constraints: Sequence[ServiceUnitConstraint],
) -> AppResult[ServiceUnitLpMatrices]:
  """
  Constructs validated MPAX linear programming matrices and box bounds for Use Case 1.

  Args:
      profile (InstitutionProfileSchema): Partner hospital institution profile.
      service_demands (dict[str, float]): Baseline patient-day demand per clinical service.
      constraints (Sequence[ServiceUnitConstraint]): Active natural-language or explicit constraints.

  Returns:
      AppResult[ServiceUnitLpMatrices]: `Ok(matrices)` if constraints are feasible, else `Err(AppError)`.
  """
  services = profile.clinical_services
  units = list(profile.unit_capacities.keys())
  num_s = len(services)
  num_u = len(units)
  num_flow = num_s * num_u
  num_vars = num_flow + num_s

  unit_caps_beds: dict[str, float] = {u: float(cap) for u, cap in profile.unit_capacities.items()}
  l_bounds = [0.0] * num_vars
  u_bounds = [service_demands[s_name] for s_name in services for _ in units] + [
    service_demands[s_name] for s_name in services
  ]

  check_res = _apply_all_service_unit_constraints(constraints, services, units, unit_caps_beds, l_bounds, u_bounds)
  if isinstance(check_res, Err):
    return check_res

  cost_list = [
    1.0 if u_name in profile.home_unit_map.get(s_name, []) else 14.0 for s_name in services for u_name in units
  ] + ([95.0] * num_s)

  a_rows: list[list[float]] = []
  b_vals: list[float] = []
  for s_idx, s_name in enumerate(services):
    row = [0.0] * num_vars
    for u_idx in range(num_u):
      row[s_idx * num_u + u_idx] = 1.0
    row[num_flow + s_idx] = 1.0
    a_rows.append(row)
    b_vals.append(service_demands[s_name])

  g_rows: list[list[float]] = []
  h_vals: list[float] = []
  for u_idx, u_name in enumerate(units):
    row = [0.0] * num_vars
    for s_idx in range(num_s):
      row[s_idx * num_u + u_idx] = -1.0
    g_rows.append(row)
    h_vals.append(-(unit_caps_beds[u_name] * float(HORIZON_DAYS)))

  return Ok(
    ServiceUnitLpMatrices(
      services=services,
      units=units,
      unit_caps_beds=unit_caps_beds,
      cost_list=cost_list,
      a_rows=a_rows,
      b_vals=b_vals,
      g_rows=g_rows,
      h_vals=h_vals,
      l_bounds=l_bounds,
      u_bounds=u_bounds,
    )
  )


def _build_service_unit_assignment_rows(
  profile: InstitutionProfileSchema,
  services: list[str],
  units: list[str],
  unit_caps_beds: dict[str, float],
  baseline_matrix: dict[tuple[str, str], float],
  service_demands: dict[str, float],
  primal: list[float],
) -> list[ServiceUnitAssignmentRow]:
  """
  Converts the MPAX primal solution vector into `ServiceUnitAssignmentRow` records.

  Args:
      profile (InstitutionProfileSchema): Hospital profile.
      services (list[str]): Ordered clinical services.
      units (list[str]): Ordered hospital units.
      unit_caps_beds (dict[str, float]): Active unit capacities.
      baseline_matrix (dict[tuple[str, str], float]): Historical patient-day matrix.
      service_demands (dict[str, float]): Total service patient-day demands.
      primal (list[float]): Solved MPAX primal vector.

  Returns:
      list[ServiceUnitAssignmentRow]: Assignment rows with non-trivial patient days.
  """
  num_u = len(units)
  rows: list[ServiceUnitAssignmentRow] = []
  for s_idx, s_name in enumerate(services):
    home_units = [u for u in profile.home_unit_map.get(s_name, []) if u in unit_caps_beds]
    other_units = [u for u in units if u not in home_units]
    demand_val = service_demands[s_name]

    for u_idx, u_name in enumerate(units):
      opt_days = round(primal[s_idx * num_u + u_idx], 1)
      base_days = baseline_matrix[(s_name, u_name)]
      is_home = u_name in home_units
      expert_days = (
        round((demand_val * 0.94) / float(max(len(home_units), 1)), 1)
        if is_home
        else round((demand_val * 0.06) / float(max(len(other_units), 1)), 1)
      )
      rows.append(
        ServiceUnitAssignmentRow(
          service=s_name,
          unit=u_name,
          is_home_unit=is_home,
          baseline_patient_days=base_days,
          expert_baseline_patient_days=expert_days,
          optimized_patient_days=opt_days,
          allocated_beds=round(opt_days / float(HORIZON_DAYS)),
          delta_patient_days=round(opt_days - base_days, 1),
        )
      )
  return rows


__all__ = [
  "ServiceUnitLpMatrices",
  "_apply_all_service_unit_constraints",
  "_build_service_unit_assignment_rows",
  "build_service_unit_lp_matrices_result",
]
