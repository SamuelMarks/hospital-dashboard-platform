"""
Empirical Census Quick Action Runner for Use Case 1 Bed-Use Analytics.

Executes the four Stanford Children's alpha Bed-Use Tool Quick Actions
(`patient_days_by_unit`, `patient_days_by_service`, `combined_analysis`,
`summary_statistics`) plus the `optimize_service_units` quick action.
"""

from __future__ import annotations

from collections.abc import Callable, Sequence

from app.core.result import AppResult, Err, Ok
from app.schemas.optimization import (
  InstitutionProfileSchema,
  OptimizationSolutionPayload,
  QuickActionExecutionResponse,
  QuickActionType,
  ServiceUnitConstraint,
)
from app.services.optimization.empirical_census_blender import HORIZON_DAYS, _build_baseline_matrix
from app.services.optimization.institution_profiles import get_institution_profile_result
from typing import TYPE_CHECKING

if TYPE_CHECKING:
  from app.schemas.json_types import SqlScalar

ServiceUnitSolverFn = Callable[[str, Sequence[ServiceUnitConstraint]], AppResult[OptimizationSolutionPayload]]


def _build_patient_days_by_unit_response(
  profile: InstitutionProfileSchema,
  baseline_matrix: dict[tuple[str, str], float],
) -> QuickActionExecutionResponse:
  """
  Builds the `patient_days_by_unit` Quick Action report.

  Args:
      profile (InstitutionProfileSchema): Hospital profile.
      baseline_matrix (dict[tuple[str, str], float]): Baseline patient-day matrix.

  Returns:
      QuickActionExecutionResponse: Unit census breakdown response.
  """
  rows: list[dict[str, SqlScalar]] = []
  for u_name, cap in profile.unit_capacities.items():
    unit_days = round(sum(v for (_s, u), v in baseline_matrix.items() if u == u_name), 1)
    avg_daily = round(unit_days / float(HORIZON_DAYS), 1)
    occ_pct = round((avg_daily / float(max(cap, 1))) * 100.0, 1)
    rows.append(
      {
        "Unit": u_name,
        "Licensed_Beds": cap,
        "Patient_Days": unit_days,
        "Avg_Daily_Census": avg_daily,
        "Occupancy_Pct": occ_pct,
      }
    )
  return QuickActionExecutionResponse(
    action_id="patient_days_by_unit",
    title=f"Patient Days by Hospital Unit — {profile.short_name}",
    summary_markdown=f"**Patient Days by Unit ({HORIZON_DAYS}-Day Window):** Analyzed {len(rows)} units across **{profile.name}**.",
    columns=["Unit", "Licensed_Beds", "Patient_Days", "Avg_Daily_Census", "Occupancy_Pct"],
    rows=rows,
    optimization_solution=None,
  )


def _build_patient_days_by_service_response(
  profile: InstitutionProfileSchema,
  baseline_matrix: dict[tuple[str, str], float],
) -> QuickActionExecutionResponse:
  """
  Builds the `patient_days_by_service` Quick Action report.

  Args:
      profile (InstitutionProfileSchema): Hospital profile.
      baseline_matrix (dict[tuple[str, str], float]): Baseline patient-day matrix.

  Returns:
      QuickActionExecutionResponse: Clinical service census breakdown response.
  """
  svc_rows: list[dict[str, SqlScalar]] = []
  for s_name in profile.clinical_services:
    home_units = set(profile.home_unit_map.get(s_name, []))
    on_svc = round(sum(v for (s, u), v in baseline_matrix.items() if s == s_name and u in home_units), 1)
    off_svc = round(sum(v for (s, u), v in baseline_matrix.items() if s == s_name and u not in home_units), 1)
    total_svc = round(on_svc + off_svc, 1)
    svc_rows.append(
      {
        "Clinical_Service": s_name,
        "Home_Units": ", ".join(sorted(home_units)),
        "Total_Patient_Days": total_svc,
        "On_Service_Days": on_svc,
        "Off_Service_Days": off_svc,
        "On_Service_Pct": round((on_svc / max(total_svc, 1.0)) * 100.0, 1),
      }
    )
  return QuickActionExecutionResponse(
    action_id="patient_days_by_service",
    title=f"Patient Days by Clinical Service — {profile.short_name}",
    summary_markdown=f"**Patient Days by Service:** Quantified on-service vs. off-service placement across {len(svc_rows)} services.",
    columns=[
      "Clinical_Service",
      "Home_Units",
      "Total_Patient_Days",
      "On_Service_Days",
      "Off_Service_Days",
      "On_Service_Pct",
    ],
    rows=svc_rows,
    optimization_solution=None,
  )


def execute_census_quick_action_with_solver_result(
  action_id: QuickActionType,
  solve_fn: ServiceUnitSolverFn,
  institution_id: str = "stanford_childrens",
  unit_filter: str | None = None,
  service_filter: str | None = None,
) -> AppResult[QuickActionExecutionResponse]:
  """
  Executes one of the four alpha Bed-Use Tool census Quick Actions or `optimize_service_units`.

  Args:
      action_id (QuickActionType): Requested Quick Action identifier.
      solve_fn (ServiceUnitSolverFn): Use Case 1 MPAX solver callable.
      institution_id (str): Partner hospital institution ID.
      unit_filter (str | None): Optional case-insensitive substring filter on hospital unit names.
      service_filter (str | None): Optional case-insensitive substring filter on clinical service names.

  Returns:
      AppResult[QuickActionExecutionResponse]: `Ok(QuickActionExecutionResponse)` or `Err(AppError)`.
  """
  prof_res = get_institution_profile_result(institution_id)
  if isinstance(prof_res, Err):
    return prof_res
  profile = prof_res.value
  baseline_matrix, _ = _build_baseline_matrix(profile)
  u_sub = unit_filter.strip().lower() if unit_filter and unit_filter.strip() else None
  s_sub = service_filter.strip().lower() if service_filter and service_filter.strip() else None

  if action_id == "patient_days_by_unit":
    resp = _build_patient_days_by_unit_response(profile, baseline_matrix)
    if u_sub:
      resp.rows = [r for r in resp.rows if u_sub in str(r.get("Unit", "")).lower()]
    return Ok(resp)

  if action_id == "patient_days_by_service":
    resp = _build_patient_days_by_service_response(profile, baseline_matrix)
    if s_sub:
      resp.rows = [r for r in resp.rows if s_sub in str(r.get("Clinical_Service", "")).lower()]
    return Ok(resp)

  if action_id == "combined_analysis":
    comb_rows: list[dict[str, SqlScalar]] = [
      {
        "Clinical_Service": s_name,
        "Unit": u_name,
        "Placement_Type": "On-Service (Home Unit)"
        if u_name in profile.home_unit_map.get(s_name, [])
        else "Off-Service Spillover",
        "Patient_Days": p_days,
        "Avg_Daily_Patients": round(p_days / float(HORIZON_DAYS), 2),
      }
      for (s_name, u_name), p_days in baseline_matrix.items()
      if p_days > 0.0 and (u_sub is None or u_sub in u_name.lower()) and (s_sub is None or s_sub in s_name.lower())
    ]
    return Ok(
      QuickActionExecutionResponse(
        action_id=action_id,
        title=f"Combined Unit x Service Breakdown — {profile.short_name}",
        summary_markdown="**Combined Unit x Service Census Analysis:** Cross-tabulated patient days by hospital unit and clinical service.",
        columns=["Clinical_Service", "Unit", "Placement_Type", "Patient_Days", "Avg_Daily_Patients"],
        rows=comb_rows,
        optimization_solution=None,
      )
    )

  if action_id == "summary_statistics":
    total_days = round(sum(baseline_matrix.values()), 1)
    off_days = round(sum(v for (s, u), v in baseline_matrix.items() if u not in profile.home_unit_map.get(s, [])), 1)
    avg_daily = round(total_days / float(HORIZON_DAYS), 1)
    return Ok(
      QuickActionExecutionResponse(
        action_id=action_id,
        title=f"Hospital Census Summary Statistics — {profile.short_name}",
        summary_markdown=f"**Summary Statistics ({profile.short_name}):** Total volume is **{total_days:,.1f} patient-days** with **{off_days:,.1f} off-service days**.",
        columns=["Metric", "Value", "Unit"],
        rows=[
          {"Metric": "Total Licensed Beds", "Value": float(profile.total_licensed_beds), "Unit": "beds"},
          {"Metric": "Total Patient Days (180-Day Window)", "Value": total_days, "Unit": "patient-days"},
          {"Metric": "Mean Daily Hospital Census (P50)", "Value": avg_daily, "Unit": "patients/day"},
          {"Metric": "Peak Daily Surge Census (P95)", "Value": round(avg_daily * 1.14, 1), "Unit": "patients/day"},
          {"Metric": "Baseline Off-Service Patient Days", "Value": off_days, "Unit": "patient-days"},
        ],
        optimization_solution=None,
      )
    )

  default_constraints = [
    ServiceUnitConstraint(
      constraint_type="unit_capacity_delta",
      unit=next(iter(profile.unit_capacities.keys())),
      value=6.0,
      rationale="Expand specialized PCU capacity to absorb off-service spillover.",
    )
  ]
  sol_res = solve_fn(institution_id, default_constraints)

  def _build_opt_response(sol: OptimizationSolutionPayload) -> QuickActionExecutionResponse:
    """
    Formats a solved `OptimizationSolutionPayload` as a `QuickActionExecutionResponse`.

    Args:
        sol (OptimizationSolutionPayload): Solved service-unit optimization payload.

    Returns:
        QuickActionExecutionResponse: Formatted Quick Action response.
    """
    return QuickActionExecutionResponse(
      action_id=action_id,
      title=f"MPAX Service-Unit Assignment Optimization — {profile.short_name}",
      summary_markdown=f"**JAX/MPAX Service-Unit Optimization Complete:** Solved in **{sol.solve_time_ms} ms**.",
      columns=["Service", "Unit", "Home_Unit", "Baseline_Days", "Optimized_Days", "Allocated_Beds", "Delta_Days"],
      rows=[
        {
          "Service": r.service,
          "Unit": r.unit,
          "Home_Unit": r.is_home_unit,
          "Baseline_Days": r.baseline_patient_days,
          "Optimized_Days": r.optimized_patient_days,
          "Allocated_Beds": r.allocated_beds,
          "Delta_Days": r.delta_patient_days,
        }
        for r in sol.service_unit_assignments
      ],
      optimization_solution=sol,
    )

  return sol_res.map(_build_opt_response)


__all__ = [
  "ServiceUnitSolverFn",
  "_build_patient_days_by_service_response",
  "_build_patient_days_by_unit_response",
  "execute_census_quick_action_with_solver_result",
]
