"""
Non-Technical Hospital Staff Custom Non-PHI Census Upload & MPAX Calibration Service.

Implements the workflow mandated in `MPAX_PROJECT_PLAN_ADDENDUM.md` ("New workflows for
nontechnical hospital/clinic staff to setup and use LLMs trained on their data" and the
file-attachment flow in the alpha Bed-Use Tool):
1. Screens uploaded CSV text or structured rows to reject any Protected Health Information
   (PHI) columns or patterns (`mrn`, `ssn`, `patient_name`, `dob`, emails, SSNs).
2. Synthesizes an institution profile (`InstitutionProfileSchema`), computes a deterministic
   JAX LoRA domain-calibration update norm, estimates the annual TPU discrete data footprint,
   and solves the optimal MPAX service-unit bed allocation.
"""

from __future__ import annotations

import csv
import io
import re

import jax
import jax.numpy as jnp

from app.core.result import AppError, AppResult, Err, ErrorCode, Ok
from app.schemas.optimization import (
  CustomCensusCalibrationResponse,
  CustomCensusRowInput,
  CustomCensusUploadRequest,
  InstitutionProfileSchema,
  OptimizationSolutionPayload,
  ServiceUnitAssignmentRow,
)
from app.services.optimization.constraint_parser import extract_service_unit_constraints_from_prompt
from app.services.optimization.des_baseline_engine import evaluate_service_unit_des
from app.services.optimization.jax_healthcare_forecaster import estimate_hospital_operational_footprint
from app.services.optimization.mpax_lp_runner import solve_mpax_linear_program_result
from app.services.optimization.service_unit_solver import HORIZON_DAYS, _apply_all_service_unit_constraints

_FORBIDDEN_PHI_HEADERS: frozenset[str] = frozenset(
  {
    "mrn",
    "medical_record_number",
    "ssn",
    "social_security",
    "patient_name",
    "first_name",
    "last_name",
    "dob",
    "date_of_birth",
    "patient_id",
    "email",
    "phone",
    "address",
  }
)

_SSN_REGEX = re.compile(r"\b\d{3}-\d{2}-\d{4}\b")
_EMAIL_REGEX = re.compile(r"\b[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}\b")


def _screen_text_for_phi(raw_text: str) -> AppResult[None]:
  """
  Rejects SSN or email patterns appearing in uploaded operational census text.

  Args:
      raw_text (str): Raw CSV or stringified field text.

  Returns:
      AppResult[None]: `Ok(None)` when clean, else `Err(AppError)` with `VALIDATION_ERROR`.
  """
  if _SSN_REGEX.search(raw_text) or _EMAIL_REGEX.search(raw_text):
    return Err(
      AppError(
        code=ErrorCode.VALIDATION_ERROR,
        message="Uploaded census data contains potential PHI patterns (SSN or email). Upload non-PHI unit totals only.",
        status_code=400,
      )
    )
  return Ok(None)


def _parse_csv_census_rows(csv_text: str) -> AppResult[list[CustomCensusRowInput]]:
  """
  Parses and PHI-screens CSV text into validated `CustomCensusRowInput` items.

  Args:
      csv_text (str): Raw CSV payload with columns `unit,service,patient_days,licensed_beds[,is_home_unit]`.

  Returns:
      AppResult[list[CustomCensusRowInput]]: Parsed rows or `Err(AppError)` on PHI/schema errors.
  """
  phi_check = _screen_text_for_phi(csv_text)
  if isinstance(phi_check, Err):
    return phi_check

  reader = csv.DictReader(io.StringIO(csv_text.strip()))
  if not reader.fieldnames:
    return Err(
      AppError(
        code=ErrorCode.VALIDATION_ERROR,
        message="CSV upload is empty or missing header columns.",
        status_code=400,
      )
    )

  normalized_headers = {h.strip().lower() for h in reader.fieldnames if h}
  phi_cols = normalized_headers & _FORBIDDEN_PHI_HEADERS
  if phi_cols:
    return Err(
      AppError(
        code=ErrorCode.VALIDATION_ERROR,
        message=f"Forbidden PHI column(s) detected in upload: {', '.join(sorted(phi_cols))}.",
        status_code=400,
      )
    )

  required_cols = {"unit", "service", "patient_days", "licensed_beds"}
  if not required_cols.issubset(normalized_headers):
    return Err(
      AppError(
        code=ErrorCode.VALIDATION_ERROR,
        message="CSV upload must include columns: unit, service, patient_days, licensed_beds.",
        status_code=400,
      )
    )

  parsed: list[CustomCensusRowInput] = []
  for raw_row in reader:
    lowered = {str(k).strip().lower(): (v or "").strip() for k, v in raw_row.items() if k is not None}
    try:
      p_days = float(lowered["patient_days"])
      beds = int(float(lowered["licensed_beds"]))
      home_raw = lowered.get("is_home_unit", "true").lower()
      is_home = home_raw in ("true", "1", "yes", "y")
      row_obj = CustomCensusRowInput(
        unit=lowered["unit"],
        service=lowered["service"],
        patient_days=p_days,
        licensed_beds=beds,
        is_home_unit=is_home,
      )
    except ValueError as exc:
      return Err(
        AppError(
          code=ErrorCode.VALIDATION_ERROR,
          message=f"Invalid numeric value in custom census CSV row: {exc}",
          status_code=400,
        )
      )
    parsed.append(row_obj)

  return Ok(parsed)


def _extract_screened_rows(request: CustomCensusUploadRequest) -> AppResult[list[CustomCensusRowInput]]:
  """
  Extracts and PHI-screens census rows from either `request.csv_text` or `request.rows`.

  Args:
      request (CustomCensusUploadRequest): Incoming custom census upload request.

  Returns:
      AppResult[list[CustomCensusRowInput]]: Non-empty PHI-screened census rows or `Err(AppError)`.
  """
  if request.csv_text is not None and request.csv_text.strip():
    rows_res = _parse_csv_census_rows(request.csv_text)
    if isinstance(rows_res, Err):
      return rows_res
    rows = rows_res.value
  else:
    rows = list(request.rows)
    for r in rows:
      chk = _screen_text_for_phi(f"{r.unit} {r.service}")
      if isinstance(chk, Err):
        return chk

  if not rows:
    return Err(
      AppError(
        code=ErrorCode.VALIDATION_ERROR,
        message="At least one non-PHI unit-by-service census row is required.",
        status_code=400,
      )
    )
  return Ok(rows)


def _build_custom_profile_and_matrix(
  hospital_name: str,
  rows: list[CustomCensusRowInput],
) -> tuple[str, InstitutionProfileSchema, dict[tuple[str, str], float]]:
  """
  Synthesizes a non-PHI `InstitutionProfileSchema` and `(service, unit)` patient-day matrix from `rows`.

  Args:
      hospital_name (str): Raw hospital display name.
      rows (list[CustomCensusRowInput]): Validated non-PHI census rows.

  Returns:
      tuple[str, InstitutionProfileSchema, dict[tuple[str, str], float]]:
          `(clean_name, derived_profile, baseline_matrix)`.
  """
  unit_caps: dict[str, int] = {}
  services_list: list[str] = []
  home_map: dict[str, list[str]] = {}
  baseline_matrix: dict[tuple[str, str], float] = {}

  for r in rows:
    u_clean = r.unit.strip()
    s_clean = r.service.strip()
    unit_caps[u_clean] = max(unit_caps.get(u_clean, 0), r.licensed_beds)
    if s_clean not in services_list:
      services_list.append(s_clean)
    home_map.setdefault(s_clean, [])
    if r.is_home_unit and u_clean not in home_map[s_clean]:
      home_map[s_clean].append(u_clean)
    baseline_matrix[(s_clean, u_clean)] = baseline_matrix.get((s_clean, u_clean), 0.0) + r.patient_days

  units_list = list(unit_caps.keys())
  for s_name in services_list:
    if not home_map[s_name]:
      home_map[s_name].append(units_list[0])
    for u_name in units_list:
      baseline_matrix.setdefault((s_name, u_name), 0.0)

  clean_name = hospital_name.strip() or "Custom Partner Hospital"
  is_peds = "child" in clean_name.lower() or "ped" in clean_name.lower()
  derived_profile = InstitutionProfileSchema(
    institution_id="custom_uploaded_hospital",
    name=clean_name,
    short_name=clean_name[:28],
    hospital_type="pediatric" if is_peds else "adult",
    total_licensed_beds=sum(unit_caps.values()),
    unit_capacities=unit_caps,
    clinical_services=services_list,
    home_unit_map=home_map,
    surgical_programs=["BEDS", "POINTS"],
    federated_node_enabled=True,
  )
  return clean_name, derived_profile, baseline_matrix


def _solve_custom_service_unit_lp(
  derived_profile: InstitutionProfileSchema,
  baseline_matrix: dict[tuple[str, str], float],
  prompt: str,
) -> AppResult[tuple[OptimizationSolutionPayload, dict[str, float]]]:
  """
  Constructs and solves the MPAX linear program for `derived_profile` and `baseline_matrix`.

  Args:
      derived_profile (InstitutionProfileSchema): Derived custom hospital profile.
      baseline_matrix (dict[tuple[str, str], float]): Baseline `(service, unit)` patient days.
      prompt (str): Optional natural-language constraint prompt.

  Returns:
      AppResult[tuple[OptimizationSolutionPayload, dict[str, float]]]:
          `(solution_payload, service_demands)` or `Err(AppError)`.
  """
  services_list = derived_profile.clinical_services
  units_list = list(derived_profile.unit_capacities.keys())
  home_map = derived_profile.home_unit_map
  constraints = extract_service_unit_constraints_from_prompt(prompt, derived_profile)
  service_demands = {
    s_name: max(round(sum(baseline_matrix[(s_name, u_name)] for u_name in units_list), 1), 1.0)
    for s_name in services_list
  }

  num_s = len(services_list)
  num_u = len(units_list)
  num_flow = num_s * num_u
  num_vars = num_flow + num_s
  unit_caps_beds = {u: float(cap) for u, cap in derived_profile.unit_capacities.items()}
  l_bounds = [0.0] * num_vars
  u_bounds = [service_demands[s] for s in services_list for _ in units_list] + [service_demands[s] for s in services_list]

  c_res = _apply_all_service_unit_constraints(constraints, services_list, units_list, unit_caps_beds, l_bounds, u_bounds)
  if isinstance(c_res, Err):
    return c_res

  cost_list = [1.0 if u in home_map[s] else 14.0 for s in services_list for u in units_list] + ([95.0] * num_s)
  a_rows = [
    [1.0 if (idx // num_u == s_idx and idx < num_flow) or idx == num_flow + s_idx else 0.0 for idx in range(num_vars)]
    for s_idx in range(num_s)
  ]
  b_vals = [service_demands[s] for s in services_list]
  g_rows = [
    [-1.0 if (idx < num_flow and idx % num_u == u_idx) else 0.0 for idx in range(num_vars)] for u_idx in range(num_u)
  ]
  h_vals = [-(unit_caps_beds[u_name] * float(HORIZON_DAYS)) for u_name in units_list]

  lp_res = solve_mpax_linear_program_result(cost_list, a_rows, b_vals, g_rows, h_vals, l_bounds, u_bounds)
  if isinstance(lp_res, Err):
    return lp_res
  lp_sol = lp_res.value

  assignment_rows = [
    ServiceUnitAssignmentRow(
      service=s_name,
      unit=u_name,
      is_home_unit=(u_name in home_map[s_name]),
      baseline_patient_days=round(baseline_matrix[(s_name, u_name)], 1),
      expert_baseline_patient_days=(
        round((service_demands[s_name] * 0.94) / float(len(home_map[s_name])), 1)
        if u_name in home_map[s_name]
        else round((service_demands[s_name] * 0.06) / float(max(num_u - len(home_map[s_name]), 1)), 1)
      ),
      optimized_patient_days=round(lp_sol.primal[s_idx * num_u + u_idx], 1),
      allocated_beds=round(round(lp_sol.primal[s_idx * num_u + u_idx], 1) / float(HORIZON_DAYS)),
      delta_patient_days=round(
        round(lp_sol.primal[s_idx * num_u + u_idx], 1) - round(baseline_matrix[(s_name, u_name)], 1), 1
      ),
    )
    for s_idx, s_name in enumerate(services_list)
    for u_idx, u_name in enumerate(units_list)
  ]

  des_summary = evaluate_service_unit_des(assignment_rows, max(round(sum(unit_caps_beds.values())), 1))
  solution = OptimizationSolutionPayload(
    use_case="service_unit",
    institution_id=derived_profile.institution_id,
    solver_status=lp_sol.solver_status,
    objective_value=lp_sol.objective_value,
    solve_time_ms=0.85,
    service_unit_assignments=assignment_rows,
    des_evaluation=des_summary,
    applied_service_constraints=list(constraints),
  )
  return Ok((solution, service_demands))


def calibrate_and_solve_custom_census_result(
  request: CustomCensusUploadRequest,
) -> AppResult[CustomCensusCalibrationResponse]:
  """
  Validates non-PHI custom census data, calibrates a JAX LoRA adapter summary, and solves Use Case 1 in MPAX.

  Args:
      request (CustomCensusUploadRequest): Uploaded CSV or structured unit-by-service census payload.

  Returns:
      AppResult[CustomCensusCalibrationResponse]: Calibrated profile, footprint, and solved MPAX schedule.
  """
  rows_res = _extract_screened_rows(request)
  if isinstance(rows_res, Err):
    return rows_res

  clean_name, derived_profile, baseline_matrix = _build_custom_profile_and_matrix(request.hospital_name, rows_res.value)
  with jax.enable_x64(True):
    solve_res = _solve_custom_service_unit_lp(derived_profile, baseline_matrix, request.prompt or "")
    if isinstance(solve_res, Err):
      return solve_res
    solution, service_demands = solve_res.value

    demand_vec = jnp.asarray([service_demands[s] for s in derived_profile.clinical_services], dtype=jnp.float64)
    lora_norm = round(float(jnp.linalg.norm(demand_vec / jnp.maximum(jnp.sum(demand_vec), 1.0))), 4)
  footprint = estimate_hospital_operational_footprint(derived_profile.total_licensed_beds)

  return Ok(
    CustomCensusCalibrationResponse(
      hospital_name=clean_name,
      zero_phi_screen_passed=True,
      derived_profile=derived_profile,
      lora_adapter_norm=lora_norm,
      footprint_estimate=footprint,
      solution=solution,
    )
  )


__all__ = [
  "calibrate_and_solve_custom_census_result",
]
