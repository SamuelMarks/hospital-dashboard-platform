"""
LLM-Enabled Iterative Hospital Optimization Copilot Service.

Composes:
1. Natural-Language Constraint Parsers (`constraint_parser.py`)
2. Stateful Session & Iteration Persistence (`optimization_session_service.py`)
3. Qualitative & Quantitative UX Survey Analytics (`optimization_survey_service.py`)
4. Deterministic JAX/MPAX Solvers + DES Expert Baseline Evaluation across Use Cases 1-3.
"""

from __future__ import annotations

from sqlalchemy.ext.asyncio import AsyncSession

from app.core.result import AppResult, Err
from app.models.user import User
from app.schemas.optimization import (
  CustomCensusCalibrationResponse,
  CustomCensusUploadRequest,
  FederatedAggregationRequest,
  FederatedAggregationResponse,
  ModelComparisonReportResponse,
  OptimizationEvaluationSummaryResponse,
  OptimizationIterationRequest,
  OptimizationIterationResponse,
  OptimizationSessionCreate,
  OptimizationSessionResponse,
  OptimizationSolutionPayload,
  OptimizationSolveRequest,
  OptimizationSurveyCreate,
  OptimizationSurveyResponse,
  QuickActionExecutionRequest,
  QuickActionExecutionResponse,
  validate_quick_action_result,
)
from app.services.optimization.constraint_parser import (
  apply_model_domain_calibration,
  detect_clarifying_questions,
  extract_service_unit_constraints_from_prompt,
  extract_staffing_constraints_from_prompt,
  extract_surgical_constraints_from_prompt,
  parse_llm_constraints_json_result,
)
from app.services.optimization.custom_census_service import calibrate_and_solve_custom_census_result
from app.services.optimization.federated_learning_service import aggregate_federated_hospital_priors_result
from app.services.optimization.institution_profiles import get_institution_profile_result
from app.services.optimization.model_benchmark_service import build_model_comparison_report_result
from app.services.optimization.optimization_session_service import (
  OptimizationSessionService,
  generate_clinical_explanation,
  generate_follow_up_suggestions,
  optimization_session_service,
)
from app.services.optimization.optimization_survey_service import (
  OptimizationSurveyService,
  coerce_stored_use_case as _coerce_stored_use_case,
  optimization_survey_service,
)
from app.services.optimization.service_unit_solver import (
  execute_census_quick_action_result,
  solve_service_unit_assignment_result,
)
from app.services.optimization.staffing_scheduling_solver import (
  solve_staffing_optimization_result,
)
from app.services.optimization.surgical_scheduling_solver import (
  solve_surgical_scheduling_result,
)


class LlmOptimizationCopilotService:
  """
  Domain service orchestrating stateless and stateful conversational JAX/MPAX optimization

  across all three clinical operational use cases, Quick Actions, and qualitative UX surveys.
  """

  def __init__(
    self,
    session_service: OptimizationSessionService = optimization_session_service,
    survey_service: OptimizationSurveyService = optimization_survey_service,
  ) -> None:
    """
    Initializes `LlmOptimizationCopilotService` via explicit composition.

    Args:
        session_service (OptimizationSessionService): Session and iteration persistence delegate.
        survey_service (OptimizationSurveyService): UX survey analytics delegate.
    """
    self.session_service = session_service
    self.survey_service = survey_service

  def solve_stateless_result(
    self,
    request: OptimizationSolveRequest,
  ) -> AppResult[OptimizationSolutionPayload]:
    """
    Executes a stateless JAX/MPAX optimization solve for any of the three clinical use cases.

    Args:
        request (OptimizationSolveRequest): Stateless solve request payload.

    Returns:
        AppResult[OptimizationSolutionPayload]: `Ok(solution)` or `Err(AppError)`.
    """
    prof_res = get_institution_profile_result(request.institution_id)
    if isinstance(prof_res, Err):
      return prof_res
    profile = prof_res.value

    if request.use_case == "service_unit":
      svc_constraints = list(request.service_constraints)
      prompt_svc = extract_service_unit_constraints_from_prompt(request.prompt, profile) if request.prompt else []
      cal_svc, _, _ = apply_model_domain_calibration(request.model_id, request.prompt or "", prompt_svc, [], [])
      svc_constraints.extend(cal_svc)
      clarifying = detect_clarifying_questions("service_unit", request.prompt, profile, len(svc_constraints))
      return solve_service_unit_assignment_result(profile.institution_id, svc_constraints).map(
        lambda s: s.model_copy(update={"clarifying_questions": clarifying})
      )

    if request.use_case == "surgical_scheduling":
      surg_constraints = list(request.surgical_constraints)
      prompt_surg = extract_surgical_constraints_from_prompt(request.prompt, profile) if request.prompt else []
      _, cal_surg, _ = apply_model_domain_calibration(request.model_id, request.prompt or "", [], prompt_surg, [])
      surg_constraints.extend(cal_surg)
      clarifying = detect_clarifying_questions("surgical_scheduling", request.prompt, profile, len(surg_constraints))
      return solve_surgical_scheduling_result(profile.institution_id, surg_constraints).map(
        lambda s: s.model_copy(update={"clarifying_questions": clarifying})
      )

    staff_constraints = list(request.staffing_constraints)
    prompt_staff = extract_staffing_constraints_from_prompt(request.prompt) if request.prompt else []
    _, _, cal_staff = apply_model_domain_calibration(request.model_id, request.prompt or "", [], [], prompt_staff)
    staff_constraints.extend(cal_staff)
    clarifying = detect_clarifying_questions("staffing_optimization", request.prompt, profile, len(staff_constraints))
    return solve_staffing_optimization_result(profile.institution_id, staff_constraints).map(
      lambda s: s.model_copy(update={"clarifying_questions": clarifying})
    )

  def execute_quick_action_result(
    self,
    raw_action_id: str,
    request: QuickActionExecutionRequest,
  ) -> AppResult[QuickActionExecutionResponse]:
    """
    Executes a deterministic Quick Action chip.

    Args:
        raw_action_id (str): Quick Action identifier from URL path.
        request (QuickActionExecutionRequest): Institution and use-case context.

    Returns:
        AppResult[QuickActionExecutionResponse]: `Ok(QuickActionExecutionResponse)` or `Err(AppError)`.
    """
    act_res = validate_quick_action_result(raw_action_id)
    if isinstance(act_res, Err):
      return act_res
    action_id = act_res.value

    prof_res = get_institution_profile_result(request.institution_id)
    if isinstance(prof_res, Err):
      return prof_res
    profile = prof_res.value

    if action_id in (
      "patient_days_by_unit",
      "patient_days_by_service",
      "combined_analysis",
      "summary_statistics",
      "optimize_service_units",
    ):
      return execute_census_quick_action_result(
        action_id=action_id,
        institution_id=profile.institution_id,
        unit_filter=request.unit_filter,
        service_filter=request.service_filter,
      )

    if action_id == "smooth_surgical_schedule":
      surg_res = solve_surgical_scheduling_result(institution_id=profile.institution_id)

      def _build_surg_qa(sol: OptimizationSolutionPayload) -> QuickActionExecutionResponse:
        """
        Formats a surgical scheduling `OptimizationSolutionPayload` as a `QuickActionExecutionResponse`.

        Args:
            sol (OptimizationSolutionPayload): Solved surgical schedule payload.

        Returns:
            QuickActionExecutionResponse: Formatted Quick Action response.
        """
        return QuickActionExecutionResponse(
          action_id=action_id,
          title=f"BEDS & POINTS Surgical Schedule Smoothing — {profile.short_name}",
          summary_markdown=(
            f"**Surgical Schedule Smoothing Complete:** Post-op tail ratio improved to "
            f"**{sol.des_evaluation.postop_mean_to_median_ratio}**."
          ),
          columns=[
            "Program",
            "Procedure_Group",
            "Recovery_Unit",
            "Day",
            "Baseline_Cases",
            "Optimized_Cases",
            "Expected_LOS_Days",
            "Expected_Unit_Occupancy",
          ],
          rows=[
            {
              "Program": r.program,
              "Procedure_Group": r.procedure_group,
              "Recovery_Unit": r.recovery_unit,
              "Day": r.day_of_week,
              "Baseline_Cases": r.baseline_cases,
              "Optimized_Cases": r.optimized_cases,
              "Expected_LOS_Days": r.expected_postop_los_days,
              "Expected_Unit_Occupancy": r.expected_unit_occupancy,
            }
            for r in sol.surgical_schedule_assignments
          ],
          optimization_solution=sol,
        )

      return surg_res.map(_build_surg_qa)

    staff_res = solve_staffing_optimization_result(institution_id=profile.institution_id)

    def _build_staff_qa(sol: OptimizationSolutionPayload) -> QuickActionExecutionResponse:
      """
      Formats a staffing `OptimizationSolutionPayload` as a `QuickActionExecutionResponse`.

      Args:
          sol (OptimizationSolutionPayload): Solved staffing optimization payload.

      Returns:
          QuickActionExecutionResponse: Formatted Quick Action response.
      """
      return QuickActionExecutionResponse(
        action_id=action_id,
        title=f"Cross-Unit Physician & Nurse Staffing Optimization — {profile.short_name}",
        summary_markdown=(
          f"**Cross-Unit Staffing Optimization Complete:** Unexpected RN overtime reduced by "
          f"**{sol.des_evaluation.metrics[0].improvement_vs_manual_pct}%**."
        ),
        columns=[
          "Unit",
          "Season_Window",
          "Core_RNs",
          "Float_RNs",
          "Physicians",
          "Overtime_Shifts",
          "A_Days",
          "Cost_Per_Patient_Day",
        ],
        rows=[
          {
            "Unit": r.unit,
            "Season_Window": r.season_window,
            "Core_RNs": r.scheduled_core_rns,
            "Float_RNs": r.scheduled_float_rns,
            "Physicians": r.scheduled_physicians,
            "Overtime_Shifts": r.unexpected_overtime_shifts,
            "A_Days": r.administrative_a_days,
            "Cost_Per_Patient_Day": r.staffing_cost_per_patient_day,
          }
          for r in sol.staffing_assignments
        ],
        optimization_solution=sol,
      )

    return staff_res.map(_build_staff_qa)

  async def create_session_result(
    self,
    payload: OptimizationSessionCreate,
    db: AsyncSession,
    current_user: User,
  ) -> AppResult[OptimizationSessionResponse]:
    """
    Creates and persists a new iterative `OptimizationSession` with an initial baseline solve.

    Args:
        payload (OptimizationSessionCreate): Session creation parameters.
        db (AsyncSession): Active PostgreSQL async session.
        current_user (User): Authenticated hospital user.

    Returns:
        AppResult[OptimizationSessionResponse]: `Ok(OptimizationSessionResponse)` or `Err(AppError)`.
    """
    return await self.session_service.create_session_result(payload, db, current_user, self.solve_stateless_result)

  async def list_sessions_result(
    self,
    db: AsyncSession,
    current_user: User,
  ) -> AppResult[list[OptimizationSessionResponse]]:
    """
    Lists all iterative optimization sessions owned by `current_user`.

    Args:
        db (AsyncSession): Active PostgreSQL async session.
        current_user (User): Authenticated user.

    Returns:
        AppResult[list[OptimizationSessionResponse]]: `Ok(sessions)` ordered newest first.
    """
    return await self.session_service.list_sessions_result(db, current_user)

  async def get_session_result(
    self,
    session_id: str,
    db: AsyncSession,
    current_user: User,
  ) -> AppResult[OptimizationSessionResponse]:
    """
    Retrieves a single `OptimizationSession` and its conversational iteration history.

    Args:
        session_id (str): Target session UUID string.
        db (AsyncSession): Active PostgreSQL async session.
        current_user (User): Authenticated user.

    Returns:
        AppResult[OptimizationSessionResponse]: `Ok(session)` or `Err(AppError)` on 404/403.
    """
    return await self.session_service.get_session_result(session_id, db, current_user)

  async def delete_session_result(
    self,
    session_id: str,
    db: AsyncSession,
    current_user: User,
  ) -> AppResult[dict[str, str]]:
    """
    Deletes an `OptimizationSession` owned by `current_user`.

    Args:
        session_id (str): Target session UUID string.
        db (AsyncSession): Active PostgreSQL async session.
        current_user (User): Authenticated user.

    Returns:
        AppResult[dict[str, str]]: `Ok({"status": "deleted"})` or `Err(AppError)`.
    """
    return await self.session_service.delete_session_result(session_id, db, current_user)

  async def iterate_session_result(
    self,
    session_id: str,
    request: OptimizationIterationRequest,
    db: AsyncSession,
    current_user: User,
  ) -> AppResult[OptimizationIterationResponse]:
    """
    Executes a conversational optimization turn within `session_id`.

    Args:
        session_id (str): Target optimization session UUID string.
        request (OptimizationIterationRequest): Conversational turn request.
        db (AsyncSession): Active PostgreSQL async session.
        current_user (User): Authenticated user.

    Returns:
        AppResult[OptimizationIterationResponse]: `Ok(iteration_response)` or `Err(AppError)`.
    """
    return await self.session_service.iterate_session_result(
      session_id, request, db, current_user, self.solve_stateless_result
    )

  async def submit_survey_result(
    self,
    payload: OptimizationSurveyCreate,
    db: AsyncSession,
    current_user: User,
  ) -> AppResult[OptimizationSurveyResponse]:
    """
    Persists a structured qualitative & quantitative UX evaluation survey.

    Args:
        payload (OptimizationSurveyCreate): Validated survey submission payload.
        db (AsyncSession): Active PostgreSQL async session.
        current_user (User): Authenticated user submitting feedback.

    Returns:
        AppResult[OptimizationSurveyResponse]: `Ok(survey_response)` or `Err(AppError)`.
    """
    return await self.survey_service.submit_survey_result(payload, db, current_user)

  async def get_evaluation_summary_result(
    self,
    db: AsyncSession,
  ) -> AppResult[OptimizationEvaluationSummaryResponse]:
    """
    Computes aggregated quantitative and qualitative evaluation metrics across all sessions.

    Args:
        db (AsyncSession): Active PostgreSQL async session.

    Returns:
        AppResult[OptimizationEvaluationSummaryResponse]: `Ok(summary)`.
    """
    return await self.survey_service.get_evaluation_summary_result(db)

  def get_federated_status_result(self) -> AppResult[FederatedAggregationResponse]:
    """
    Computes the default privacy-preserving Federated Averaging + Differential Privacy summary

    across all active partner hospital nodes.

    Returns:
        AppResult[FederatedAggregationResponse]: Consensus LOS priors and seasonal multipliers.
    """
    return aggregate_federated_hospital_priors_result()

  def aggregate_federated_priors_result(
    self,
    request: FederatedAggregationRequest,
  ) -> AppResult[FederatedAggregationResponse]:
    """
    Executes a parameterized privacy-preserving Federated Averaging + Differential Privacy round.

    Args:
        request (FederatedAggregationRequest): Participating hospital IDs and DP budget `(epsilon, delta)`.

    Returns:
        AppResult[FederatedAggregationResponse]: Consensus priors or `Err(AppError)` on invalid institution.
    """
    return aggregate_federated_hospital_priors_result(request)

  def calibrate_custom_census_result(
    self,
    request: CustomCensusUploadRequest,
  ) -> AppResult[CustomCensusCalibrationResponse]:
    """
    Screens, calibrates, and solves a custom non-PHI hospital census upload in JAX/MPAX.

    Args:
        request (CustomCensusUploadRequest): Non-PHI CSV text or structured unit-by-service rows.

    Returns:
        AppResult[CustomCensusCalibrationResponse]: Calibrated profile, TPU footprint, and MPAX solution.
    """
    return calibrate_and_solve_custom_census_result(request)

  def get_model_comparison_report_result(self) -> AppResult[ModelComparisonReportResponse]:
    """
    Builds the reproducible model compendium comparison dataset comparing Out-of-the-Box vs.

    JAX/MaxText/TPU Fine-Tuned LLMs across Use Cases 1, 2, and 3.

    Returns:
        AppResult[ModelComparisonReportResponse]: Ranked model metrics and TFRC TPU footprint.
    """
    return build_model_comparison_report_result(self.solve_stateless_result)


llm_optimization_copilot = LlmOptimizationCopilotService()

__all__ = [
  "LlmOptimizationCopilotService",
  "_coerce_stored_use_case",
  "extract_service_unit_constraints_from_prompt",
  "extract_staffing_constraints_from_prompt",
  "extract_surgical_constraints_from_prompt",
  "generate_clinical_explanation",
  "generate_follow_up_suggestions",
  "llm_optimization_copilot",
  "parse_llm_constraints_json_result",
]
