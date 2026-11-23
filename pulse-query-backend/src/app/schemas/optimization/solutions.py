"""
MPAX solution rows, DES evaluation summaries, and stateless solve/Quick Action schemas.

Defines output assignment rows across Use Cases 1-3, Discrete Event Simulation (DES)
expert baseline comparisons, and stateless solve / Quick Action payloads.
"""

from __future__ import annotations

from typing import Literal

from pydantic import BaseModel, ConfigDict, Field

from app.schemas.json_types import SqlScalar
from app.schemas.optimization.constraints import (
  OptimizationUseCase,
  QuickActionType,
  ServiceUnitConstraint,
  StaffingConstraint,
  SurgicalScheduleConstraint,
)


class PropensityLosImpactSchema(BaseModel):
  """
  Propensity-matched Length of Stay (LOS) impact estimate for Use Case 1.

  Attributes:
      baseline_mean_los_days (float): Historical mean length of stay in days.
      optimized_mean_los_days (float): Propensity-matched estimated mean LOS after reducing off-service placements.
      estimated_patient_days_saved (float): Annualized inpatient bed-days saved from on-service care specialization.
      off_service_los_penalty_days (float): Estimated additional LOS per off-service admission from propensity matching.
  """

  model_config = ConfigDict(extra="forbid")

  baseline_mean_los_days: float = Field(..., description="Historical mean length of stay in days.")
  optimized_mean_los_days: float = Field(
    ...,
    description="Propensity-matched estimated mean LOS after reducing off-service placements.",
  )
  estimated_patient_days_saved: float = Field(
    ...,
    description="Annualized inpatient bed-days saved from on-service care specialization.",
  )
  off_service_los_penalty_days: float = Field(
    ...,
    description="Estimated additional LOS per off-service admission from propensity matching.",
  )


class ServiceUnitAssignmentRow(BaseModel):
  """
  Single row in the Use Case 1 Service-Unit Assignment MPAX optimization output.

  Attributes:
      service (str): Clinical service name.
      unit (str): Hospital unit name.
      is_home_unit (bool): True if `unit` is a designated specialized home unit for `service`.
      baseline_patient_days (float): Historical/manual patient days assigned to this `(service, unit)` pair.
      expert_baseline_patient_days (float): Expert Gurobi/MPAX reference patient days.
      optimized_patient_days (float): User + LLM iterative MPAX optimized patient days.
      allocated_beds (int): Integer beds dedicated to `service` on `unit`.
      delta_patient_days (float): Change in patient days (`optimized_patient_days - baseline_patient_days`).
  """

  model_config = ConfigDict(extra="forbid")

  service: str = Field(..., description="Clinical service name.")
  unit: str = Field(..., description="Hospital unit name.")
  is_home_unit: bool = Field(..., description="True if unit is a designated specialized home unit for service.")
  baseline_patient_days: float = Field(
    ...,
    description="Historical manual patient days assigned to this (service, unit) pair.",
  )
  expert_baseline_patient_days: float = Field(..., description="Expert Gurobi/MPAX reference patient days.")
  optimized_patient_days: float = Field(..., description="User + LLM iterative MPAX optimized patient days.")
  allocated_beds: int = Field(..., description="Integer beds dedicated to service on unit.")
  delta_patient_days: float = Field(
    ...,
    description="Change in patient days (optimized_patient_days - baseline_patient_days).",
  )


class SurgicalBlockAssignmentRow(BaseModel):
  """
  Single row in the Use Case 2 (BEDS & POINTS) Surgical Scheduling MPAX optimization output.

  Attributes:
      program (Literal["BEDS", "POINTS"]): Non-cardiovascular (`BEDS`) or cardiovascular (`POINTS`) program.
      procedure_group (str): Elective surgical procedure cohort name.
      recovery_unit (str): Primary post-operative recovery unit (`PICU`, `CVICU`, `PCU 380`, etc.).
      day_of_week (Literal["Mon", "Tue", "Wed", "Thu", "Fri"]): Assigned day of surgery.
      baseline_cases (float): Historical number of cases scheduled on this day.
      optimized_cases (float): MPAX-smoothed number of cases scheduled on this day.
      expected_postop_los_days (float): JAX ML estimated mean post-operative LOS (accounting for long tail).
      expected_unit_occupancy (float): Resulting expected recovery unit bed demand on this day.
      unit_capacity (int): Total recovery unit bed capacity.
  """

  model_config = ConfigDict(extra="forbid")

  program: Literal["BEDS", "POINTS"] = Field(
    ...,
    description="Non-cardiovascular ('BEDS') or cardiovascular ('POINTS') surgical program.",
  )
  procedure_group: str = Field(..., description="Elective surgical procedure cohort name.")
  recovery_unit: str = Field(..., description="Primary post-operative recovery unit.")
  day_of_week: Literal["Mon", "Tue", "Wed", "Thu", "Fri"] = Field(..., description="Assigned weekday of surgery.")
  baseline_cases: float = Field(..., description="Historical number of cases scheduled on this day.")
  optimized_cases: float = Field(..., description="MPAX-smoothed number of cases scheduled on this day.")
  expected_postop_los_days: float = Field(
    ...,
    description="JAX forecast mean post-operative length of stay in days.",
  )
  expected_unit_occupancy: float = Field(
    ...,
    description="Expected recovery unit bed demand on this day.",
  )
  unit_capacity: int = Field(..., description="Total recovery unit physical bed capacity.")


class StaffingShiftAssignmentRow(BaseModel):
  """
  Single row in the Use Case 3 (Physician & Nurse Scheduling) MPAX optimization output.

  Attributes:
      unit (str): Hospital unit name.
      season_window (str): Weekday / month-of-year seasonal demand window (e.g., `'Winter Mon-Wed Surge'`).
      scheduled_core_rns (float): Scheduled core unit RN FTE shifts per day.
      scheduled_float_rns (float): Cross-unit float pool RN FTE shifts allocated.
      scheduled_physicians (float): Scheduled attending/fellow physician shifts.
      unexpected_overtime_shifts (float): Expected non-voluntary overtime shifts per week.
      administrative_a_days (float): Expected A-days (shifts sent home due to low volume) per week.
      staffing_cost_per_patient_day (float): Total RN staffing cost per patient day ($ USD).
      net_margin_contribution (float): Estimated net revenue minus staffing cost per patient day ($ USD).
  """

  model_config = ConfigDict(extra="forbid")

  unit: str = Field(..., description="Hospital unit name.")
  season_window: str = Field(..., description="Seasonal and weekday demand window label.")
  scheduled_core_rns: float = Field(..., description="Scheduled core unit RN FTE shifts per day.")
  scheduled_float_rns: float = Field(..., description="Cross-unit float pool RN FTE shifts allocated.")
  scheduled_physicians: float = Field(..., description="Scheduled attending or fellow physician shifts.")
  unexpected_overtime_shifts: float = Field(..., description="Expected non-voluntary overtime shifts per week.")
  administrative_a_days: float = Field(..., description="Expected low-census administrative A-days per week.")
  staffing_cost_per_patient_day: float = Field(..., description="Total RN staffing cost per patient day in USD.")
  net_margin_contribution: float = Field(
    ...,
    description="Estimated net revenue minus staffing cost per patient day in USD.",
  )


class ExpertBaselineMetricItem(BaseModel):
  """
  Quantitative comparison of a single operational KPI across Manual Historical,

  Expert-Attained Baseline (Gurobi/MPAX reference), and User + LLM MPAX Policy.

  Attributes:
      metric_key (str): Machine-readable metric key.
      label (str): Human-readable metric label.
      unit_label (str): Measurement unit (e.g., `'patient-days'`, `'cancellations/mo'`, `'$/patient-day'`).
      lower_is_better (bool): True if lower values represent better clinical/operational performance.
      manual_historical_value (float): Value under current unoptimized hospital operations.
      expert_baseline_value (float): Value attained by optimization experts (graduate-student baseline).
      llm_mpax_value (float): Value attained by the decision maker using the LLM + JAX/MPAX interface.
      improvement_vs_manual_pct (float): Percentage improvement of `llm_mpax_value` over `manual_historical_value`.
      expert_attainment_pct (float): Percentage of the expert baseline improvement captured by the user's policy.
  """

  model_config = ConfigDict(extra="forbid")

  metric_key: str = Field(..., description="Machine-readable operational KPI key.")
  label: str = Field(..., description="Human-readable metric label.")
  unit_label: str = Field(..., description="Measurement unit (e.g., 'patient-days', '$/patient-day').")
  lower_is_better: bool = Field(
    default=True,
    description="True if lower values represent better clinical or operational performance.",
  )
  manual_historical_value: float = Field(..., description="Value under historical unoptimized hospital operations.")
  expert_baseline_value: float = Field(..., description="Value attained by the expert optimization baseline.")
  llm_mpax_value: float = Field(..., description="Value attained by the user's LLM + JAX/MPAX policy.")
  improvement_vs_manual_pct: float = Field(
    ...,
    description="Percentage improvement of llm_mpax_value over manual_historical_value.",
  )
  expert_attainment_pct: float = Field(
    ...,
    description="Percentage of the expert baseline improvement captured by the user's policy.",
  )


class DesEvaluationSummary(BaseModel):
  """
  JAX Discrete Event Simulation (DES) evaluation summary comparing the user's MPAX solution

  against the manual hospital baseline and the expert-attained baseline.

  Attributes:
      use_case (OptimizationUseCase): Evaluated use case.
      replications (int): Number of vectorized JAX Monte Carlo DES trajectories simulated.
      horizon_days (int): Simulated operational horizon in days.
      overall_expert_gap_pct (float): Relative optimality gap (%) vs. the expert baseline (0% = matches expert).
      metrics (list[ExpertBaselineMetricItem]): Breakdown of primary clinical and financial metrics.
      propensity_los_impact (PropensityLosImpactSchema | None): Propensity-matched LOS estimate (for Use Case 1).
      postop_mean_to_median_ratio (float | None): Post-op admission tail ratio (for Use Case 2).
  """

  model_config = ConfigDict(extra="forbid")

  use_case: OptimizationUseCase = Field(..., description="Evaluated clinical optimization use case.")
  replications: int = Field(default=128, description="Number of vectorized JAX Monte Carlo DES trajectories.")
  horizon_days: int = Field(default=180, description="Simulated operational horizon in days.")
  overall_expert_gap_pct: float = Field(
    ...,
    description="Relative optimality gap (%) versus the expert baseline.",
  )
  metrics: list[ExpertBaselineMetricItem] = Field(
    ...,
    description="Breakdown of primary clinical and financial evaluation metrics.",
  )
  propensity_los_impact: PropensityLosImpactSchema | None = Field(
    default=None,
    description="Propensity-matched length-of-stay impact estimate for Use Case 1.",
  )
  postop_mean_to_median_ratio: float | None = Field(
    default=None,
    description="Post-operative mean-to-median length-of-stay tail ratio for Use Case 2.",
  )


OptimizationSolverMode = Literal[
  "llm_structured_json",
  "litert_on_device",
  "explicit_constraints",
  "deterministic_regex_fallback",
]


class OptimizationSolutionPayload(BaseModel):
  """
  Unified JAX/MPAX optimization result payload across all three clinical use cases.

  Attributes:
      use_case (OptimizationUseCase): Use case that was solved.
      institution_id (str): Target hospital institution identifier.
      solver_status (Literal["OPTIMAL", "FEASIBLE", "INFEASIBLE"]): MPAX solver convergence status.
      solver_mode (OptimizationSolverMode): Constraint translation mode ('llm_structured_json',
          'litert_on_device', 'explicit_constraints', or 'deterministic_regex_fallback').
      objective_value (float): Optimal objective value from MPAX `r2HPDHG` / `raPDHG`.
      solve_time_ms (float): JAX/MPAX solver execution duration in milliseconds.
      service_unit_assignments (list[ServiceUnitAssignmentRow]): Assignments for Use Case 1.
      surgical_schedule_assignments (list[SurgicalBlockAssignmentRow]): Assignments for Use Case 2.
      staffing_assignments (list[StaffingShiftAssignmentRow]): Assignments for Use Case 3.
      des_evaluation (DesEvaluationSummary): Quantitative JAX DES comparison against the expert baseline.
      applied_service_constraints (list[ServiceUnitConstraint]): Active Use Case 1 constraints.
      applied_surgical_constraints (list[SurgicalScheduleConstraint]): Active Use Case 2 constraints.
      applied_staffing_constraints (list[StaffingConstraint]): Active Use Case 3 constraints.
      clarifying_questions (list[str]): Clarifying prompts surfaced when a user's request is underspecified.
  """

  model_config = ConfigDict(extra="forbid")

  use_case: OptimizationUseCase = Field(..., description="Clinical optimization use case that was solved.")
  institution_id: str = Field(default="stanford_childrens", description="Target hospital institution identifier.")
  solver_status: Literal["OPTIMAL", "FEASIBLE", "INFEASIBLE"] = Field(
    default="OPTIMAL",
    description="MPAX primal-dual solver convergence status.",
  )
  solver_mode: OptimizationSolverMode = Field(
    default="explicit_constraints",
    description=(
      "Constraint translation and solver dispatch mode ('llm_structured_json', "
      "'litert_on_device', 'explicit_constraints', or 'deterministic_regex_fallback')."
    ),
  )
  objective_value: float = Field(..., description="Optimal linear-program objective value from MPAX.")
  solve_time_ms: float = Field(..., description="JAX/MPAX solver execution duration in milliseconds.")
  service_unit_assignments: list[ServiceUnitAssignmentRow] = Field(
    default_factory=list,
    description="Service-unit assignments for Use Case 1.",
  )
  surgical_schedule_assignments: list[SurgicalBlockAssignmentRow] = Field(
    default_factory=list,
    description="Surgical block assignments for Use Case 2.",
  )
  staffing_assignments: list[StaffingShiftAssignmentRow] = Field(
    default_factory=list,
    description="Clinician staffing shift assignments for Use Case 3.",
  )
  des_evaluation: DesEvaluationSummary = Field(
    ...,
    description="Quantitative JAX DES comparison against the expert baseline.",
  )
  applied_service_constraints: list[ServiceUnitConstraint] = Field(
    default_factory=list,
    description="Active Use Case 1 linear constraints applied during the solve.",
  )
  applied_surgical_constraints: list[SurgicalScheduleConstraint] = Field(
    default_factory=list,
    description="Active Use Case 2 linear constraints applied during the solve.",
  )
  applied_staffing_constraints: list[StaffingConstraint] = Field(
    default_factory=list,
    description="Active Use Case 3 linear constraints applied during the solve.",
  )
  clarifying_questions: list[str] = Field(
    default_factory=list,
    description="Clarifying prompts surfaced when a user's request is underspecified.",
  )


class QuickActionExecutionRequest(BaseModel):
  """
  Request payload for executing a deterministic Quick Action (`patient_days_by_unit`, etc.).

  Attributes:
      institution_id (str): Target hospital institution profile ID.
      use_case (OptimizationUseCase): Active optimization use case.
      unit_filter (str | None): Optional specific hospital unit filter for targeted census queries.
      service_filter (str | None): Optional specific clinical service filter for targeted census queries.
  """

  model_config = ConfigDict(extra="forbid")

  institution_id: str = Field(default="stanford_childrens", description="Target hospital institution profile ID.")
  use_case: OptimizationUseCase = Field(default="service_unit", description="Active optimization use case.")
  unit_filter: str | None = Field(
    default=None,
    description="Optional specific hospital unit filter for targeted census queries.",
  )
  service_filter: str | None = Field(
    default=None,
    description="Optional specific clinical service filter for targeted census queries.",
  )


class QuickActionExecutionResponse(BaseModel):
  """
  Response returned when a user clicks one of the Quick Action buttons in the workspace.

  Attributes:
      action_id (QuickActionType): Executed Quick Action identifier.
      title (str): Human-readable report title.
      summary_markdown (str): Concise clinical narrative explaining the table/optimization output.
      columns (list[str]): Ordered column headers for tabular display.
      rows (list[dict[str, SqlScalar]]): Tabular rows computed from DuckDB census data or MPAX.
      optimization_solution (OptimizationSolutionPayload | None): Populated when the Quick Action runs an MPAX solve.
  """

  model_config = ConfigDict(extra="forbid")

  action_id: QuickActionType = Field(..., description="Executed Quick Action identifier.")
  title: str = Field(..., description="Localized human-readable report title.")
  summary_markdown: str = Field(..., description="Clinical narrative explaining the table or MPAX output.")
  columns: list[str] = Field(..., description="Ordered column headers for tabular display.")
  rows: list[dict[str, SqlScalar]] = Field(
    ...,
    description="Tabular rows computed from DuckDB census data or MPAX.",
  )
  optimization_solution: OptimizationSolutionPayload | None = Field(
    default=None,
    description="Populated OptimizationSolutionPayload when the Quick Action runs an MPAX solve.",
  )


class OptimizationSolveRequest(BaseModel):
  """
  Stateless request payload for solving any of the three JAX/MPAX clinical optimization models directly.

  Attributes:
      use_case (OptimizationUseCase): Clinical use case to solve.
      institution_id (str): Partner hospital institution profile identifier.
      prompt (str | None): Optional natural-language constraint instruction to parse and apply.
      model_id (str): LLM or LiteRT model ID used when translating `prompt`.
      service_constraints (list[ServiceUnitConstraint]): Explicit Use Case 1 constraints.
      surgical_constraints (list[SurgicalScheduleConstraint]): Explicit Use Case 2 constraints.
      staffing_constraints (list[StaffingConstraint]): Explicit Use Case 3 constraints.
  """

  model_config = ConfigDict(extra="forbid")

  use_case: OptimizationUseCase = Field(default="service_unit", description="Clinical optimization use case to solve.")
  institution_id: str = Field(
    default="stanford_childrens",
    description="Partner hospital institution profile identifier.",
  )
  prompt: str | None = Field(
    default=None,
    description="Optional natural-language constraint instruction to parse and apply.",
  )
  model_id: str = Field(
    default="gemini-2.5-pro",
    description="LLM or LiteRT model identifier used when translating prompt.",
  )
  service_constraints: list[ServiceUnitConstraint] = Field(
    default_factory=list,
    description="Explicit Use Case 1 linear constraints.",
  )
  surgical_constraints: list[SurgicalScheduleConstraint] = Field(
    default_factory=list,
    description="Explicit Use Case 2 linear constraints.",
  )
  staffing_constraints: list[StaffingConstraint] = Field(
    default_factory=list,
    description="Explicit Use Case 3 linear constraints.",
  )
