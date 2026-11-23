"""
Optimization Session & Conversational Iteration Persistence Service.

Manages stateful multi-turn JAX/MPAX optimization sessions, ownership authorization,
constraint merging, clinical explanation synthesis, and PostgreSQL persistence.
"""

from __future__ import annotations

from collections.abc import Awaitable, Callable
import inspect
import time
import uuid

from sqlalchemy import select
from sqlalchemy.orm import selectinload

from app.core.i18n import format_translated_message
from app.core.result import AppError, AppResult, Err, ErrorCode, Ok
from app.database.unit_of_work import UnitOfWork
from app.models.optimization import OptimizationIteration, OptimizationSession
from app.schemas.optimization import (
  InstitutionId,
  InstitutionProfileSchema,
  OptimizationIterationRequest,
  OptimizationIterationResponse,
  OptimizationSessionCreate,
  OptimizationSessionResponse,
  OptimizationSolutionPayload,
  OptimizationSolveRequest,
  OptimizationUseCase,
  ServiceUnitConstraint,
  StaffingConstraint,
  SurgicalScheduleConstraint,
)
from app.services.optimization.institution_profiles import (
  INSTITUTION_PROFILES,
  get_institution_profile_result,
)
from app.services.optimization.optimization_survey_service import coerce_stored_use_case
from typing import TYPE_CHECKING

if TYPE_CHECKING:
  from app.schemas.json_types import JsonObject
  from app.models.user import User
  from sqlalchemy.ext.asyncio import AsyncSession

StatelessSolveFn = Callable[
  [OptimizationSolveRequest],
  AppResult[OptimizationSolutionPayload] | Awaitable[AppResult[OptimizationSolutionPayload]],
]


async def _invoke_solve_fn(
  solve_fn: StatelessSolveFn,
  request: OptimizationSolveRequest,
) -> AppResult[OptimizationSolutionPayload]:
  """
  Invokes either a synchronous or asynchronous stateless optimization solver callback.

  Args:
      solve_fn (StatelessSolveFn): Synchronous or async solver callable.
      request (OptimizationSolveRequest): Stateless solve request payload.

  Returns:
      AppResult[OptimizationSolutionPayload]: `Ok(solution)` or `Err(AppError)`.
  """
  maybe_result = solve_fn(request)
  if inspect.isawaitable(maybe_result):
    return await maybe_result
  return maybe_result


def generate_follow_up_suggestions(
  use_case: OptimizationUseCase,
  profile: InstitutionProfileSchema,
  accept_language: str | None = None,
) -> list[str]:
  """
  Generates actionable localized follow-up prompt suggestions for iterative refinement without

  recomputing full clinical Markdown explanations.

  Args:
      use_case (OptimizationUseCase): Active optimization use case.
      profile (InstitutionProfileSchema): Active partner hospital profile.
      accept_language (str | None): Optional HTTP `Accept-Language` header (`en`, `es`, `fr`).

  Returns:
      list[str]: Suggested localized follow-up natural-language prompts.
  """
  if use_case == "service_unit":
    units = list(profile.unit_capacities.keys())
    u0 = units[0]
    u1 = units[1] if len(units) > 1 else u0
    s0 = profile.clinical_services[0]
    s1 = profile.clinical_services[1] if len(profile.clinical_services) > 1 else s0
    return [
      format_translated_message(accept_language, "opt.suggest.service_unit.1", s0=s0, u0=u0, u1=u1),
      format_translated_message(accept_language, "opt.suggest.service_unit.2", s1=s1, u1=u1),
      format_translated_message(accept_language, "opt.suggest.service_unit.3", u0=u0),
    ]
  if use_case == "surgical_scheduling":
    return [
      format_translated_message(accept_language, "opt.suggest.surgical.1"),
      format_translated_message(accept_language, "opt.suggest.surgical.2"),
      format_translated_message(accept_language, "opt.suggest.surgical.3"),
    ]
  return [
    format_translated_message(accept_language, "opt.suggest.staffing.1"),
    format_translated_message(accept_language, "opt.suggest.staffing.2"),
    format_translated_message(accept_language, "opt.suggest.staffing.3"),
  ]


def generate_clinical_explanation(
  solution: OptimizationSolutionPayload,
  profile: InstitutionProfileSchema,
  model_id: str,
  accept_language: str | None = None,
) -> tuple[str, list[str]]:
  """
  Generates an interpretable localized clinical summary of the JAX/MPAX optimization output and

  suggests actionable follow-up prompts for iterative refinement.

  Args:
      solution (OptimizationSolutionPayload): Solved JAX/MPAX payload with DES metrics.
      profile (InstitutionProfileSchema): Active partner hospital profile.
      model_id (str): Identifier of the active LLM / LiteRT assistant model.
      accept_language (str | None): Optional HTTP `Accept-Language` header (`en`, `es`, `fr`).

  Returns:
      tuple[str, list[str]]: `(assistant_explanation_markdown, follow_up_suggestions)`.
  """
  metrics = solution.des_evaluation.metrics
  suggestions = generate_follow_up_suggestions(solution.use_case, profile, accept_language)

  if solution.use_case == "service_unit":
    off_m = metrics[0]
    div_m = metrics[1]
    los_impact = solution.des_evaluation.propensity_los_impact
    saved_days = los_impact.estimated_patient_days_saved if los_impact else 0.0

    explanation = format_translated_message(
      accept_language,
      "opt.explain.service_unit",
      short_name=profile.short_name,
      model_id=model_id,
      off_manual=f"{off_m.manual_historical_value:,.1f}",
      off_mpax=f"{off_m.llm_mpax_value:,.1f}",
      off_imp=off_m.improvement_vs_manual_pct,
      off_att=off_m.expert_attainment_pct,
      div_manual=f"{div_m.manual_historical_value:,.1f}",
      div_mpax=f"{div_m.llm_mpax_value:,.1f}",
      div_imp=div_m.improvement_vs_manual_pct,
      saved_days=f"{saved_days:,.1f}",
    )
    return explanation, suggestions

  if solution.use_case == "surgical_scheduling":
    canc_m = metrics[0]
    tail_m = metrics[1]
    explanation = format_translated_message(
      accept_language,
      "opt.explain.surgical",
      short_name=profile.short_name,
      model_id=model_id,
      canc_manual=f"{canc_m.manual_historical_value:,.1f}",
      canc_mpax=f"{canc_m.llm_mpax_value:,.1f}",
      canc_imp=canc_m.improvement_vs_manual_pct,
      tail_manual=f"{tail_m.manual_historical_value:.2f}",
      tail_mpax=f"{tail_m.llm_mpax_value:.2f}",
      tail_expert=f"{tail_m.expert_baseline_value:.2f}",
    )
    return explanation, suggestions

  ot_m = metrics[0]
  ad_m = metrics[1]
  cost_m = metrics[2]
  explanation = format_translated_message(
    accept_language,
    "opt.explain.staffing",
    short_name=profile.short_name,
    model_id=model_id,
    ot_manual=f"{ot_m.manual_historical_value:,.1f}",
    ot_mpax=f"{ot_m.llm_mpax_value:,.1f}",
    ot_imp=ot_m.improvement_vs_manual_pct,
    ad_manual=f"{ad_m.manual_historical_value:,.1f}",
    ad_mpax=f"{ad_m.llm_mpax_value:,.1f}",
    ad_imp=ad_m.improvement_vs_manual_pct,
    cost_manual=f"{cost_m.manual_historical_value:,.2f}",
    cost_mpax=f"{cost_m.llm_mpax_value:,.2f}",
    cost_imp=cost_m.improvement_vs_manual_pct,
  )
  return explanation, suggestions


class OptimizationSessionService:
  """Single-responsibility service handling `OptimizationSession` and `OptimizationIteration` persistence."""

  async def load_owned_session_result(
    self,
    session_id: str,
    db: AsyncSession,
    current_user: User,
  ) -> AppResult[OptimizationSession]:
    """
    Loads an `OptimizationSession` by UUID string and enforces user ownership / admin privileges.

    Args:
        session_id (str): Target session UUID string.
        db (AsyncSession): Active PostgreSQL async session.
        current_user (User): Authenticated user.

    Returns:
        AppResult[OptimizationSession]: `Ok(record)` or `Err(AppError)` on 400/404/403.
    """
    try:
      parsed_uuid = uuid.UUID(session_id)
    except ValueError:
      return Err(
        AppError(
          code=ErrorCode.VALIDATION_ERROR,
          message=f"Invalid session_id UUID: '{session_id}'",
          status_code=400,
        )
      )

    stmt = (
      select(OptimizationSession)
      .where(OptimizationSession.id == parsed_uuid)
      .options(selectinload(OptimizationSession.iterations))
    )
    record = (await db.execute(stmt)).scalars().first()
    if record is None:
      return Err(
        AppError(
          code=ErrorCode.OPTIMIZATION_SESSION_NOT_FOUND,
          message=f"Optimization session '{session_id}' not found.",
          status_code=404,
        )
      )
    if record.user_id != current_user.id and not current_user.is_admin:
      return Err(
        AppError(
          code=ErrorCode.AUTHORIZATION_ERROR,
          message="Not authorized to access this optimization session.",
          status_code=403,
        )
      )
    return Ok(record)

  def serialize_session(
    self,
    record: OptimizationSession,
    accept_language: str | None = None,
  ) -> OptimizationSessionResponse:
    """
    Converts an `OptimizationSession` ORM record and its loaded iterations into an `OptimizationSessionResponse`.

    Args:
        record (OptimizationSession): ORM session instance.
        accept_language (str | None): Optional HTTP `Accept-Language` header (`en`, `es`, `fr`).

    Returns:
        OptimizationSessionResponse: Serialized Pydantic response.
    """
    use_case = coerce_stored_use_case(record.use_case, f"session:{record.id}")

    latest_sol = (
      OptimizationSolutionPayload.model_validate(record.latest_solution_json) if record.latest_solution_json else None
    )
    prof_res = get_institution_profile_result(record.institution_id)
    profile = prof_res.value if isinstance(prof_res, Ok) else INSTITUTION_PROFILES[InstitutionId.STANFORD_CHILDRENS]

    iter_responses: list[OptimizationIterationResponse] = []
    for it in record.iterations:
      sol_payload = OptimizationSolutionPayload.model_validate(it.solver_output_json or record.latest_solution_json)
      suggestions = generate_follow_up_suggestions(sol_payload.use_case, profile, accept_language)
      iter_responses.append(
        OptimizationIterationResponse(
          id=str(it.id),
          session_id=str(record.id),
          turn_index=it.turn_index,
          user_prompt=it.user_prompt,
          quick_action_id=it.quick_action_id,
          model_id=it.model_id,
          assistant_explanation=it.assistant_explanation,
          follow_up_suggestions=suggestions,
          clarifying_questions=sol_payload.clarifying_questions,
          solution=sol_payload,
          latency_ms=it.latency_ms,
          created_at=it.created_at,
        )
      )

    return OptimizationSessionResponse(
      id=str(record.id),
      user_id=str(record.user_id),
      use_case=use_case,
      institution_id=record.institution_id,
      title=record.title,
      latest_solution=latest_sol,
      iterations=iter_responses,
      created_at=record.created_at,
      updated_at=record.updated_at,
    )

  async def create_session_result(
    self,
    payload: OptimizationSessionCreate,
    db: AsyncSession,
    current_user: User,
    solve_fn: StatelessSolveFn,
    accept_language: str | None = None,
  ) -> AppResult[OptimizationSessionResponse]:
    """
    Creates and persists a new iterative `OptimizationSession` with an initial baseline solve.

    Args:
        payload (OptimizationSessionCreate): Session creation parameters.
        db (AsyncSession): Active PostgreSQL async session.
        current_user (User): Authenticated hospital user.
        solve_fn (StatelessSolveFn): Stateless JAX/MPAX solver callback.
        accept_language (str | None): Optional HTTP `Accept-Language` header (`en`, `es`, `fr`).

    Returns:
        AppResult[OptimizationSessionResponse]: `Ok(OptimizationSessionResponse)` or `Err(AppError)`.
    """
    prof_res = get_institution_profile_result(payload.institution_id)
    if isinstance(prof_res, Err):
      return prof_res
    profile = prof_res.value

    default_titles: dict[OptimizationUseCase, str] = {
      "service_unit": f"Service-Unit Assignments — {profile.short_name}",
      "surgical_scheduling": f"Surgical Scheduling (BEDS & POINTS) — {profile.short_name}",
      "staffing_optimization": f"Physician & Nurse Staffing — {profile.short_name}",
    }
    session_title = (payload.title or "").strip() or default_titles[payload.use_case]

    sol_res = await _invoke_solve_fn(
      solve_fn,
      OptimizationSolveRequest(
        use_case=payload.use_case,
        institution_id=profile.institution_id,
        prompt=payload.initial_prompt,
        model_id=payload.model_id,
      ),
    )
    if isinstance(sol_res, Err):
      return sol_res
    initial_solution = sol_res.value

    session_record = OptimizationSession(
      user_id=current_user.id,
      use_case=payload.use_case,
      institution_id=profile.institution_id,
      title=session_title,
      active_constraints_json={
        "service_constraints": [c.model_dump(mode="json") for c in initial_solution.applied_service_constraints],
        "surgical_constraints": [c.model_dump(mode="json") for c in initial_solution.applied_surgical_constraints],
        "staffing_constraints": [c.model_dump(mode="json") for c in initial_solution.applied_staffing_constraints],
      },
      latest_solution_json=initial_solution.model_dump(mode="json"),
      baseline_comparison_json=initial_solution.des_evaluation.model_dump(mode="json"),
    )
    async with UnitOfWork(db) as uow:
      db.add(session_record)
      await uow.flush()

      if payload.initial_prompt and payload.initial_prompt.strip():
        explanation, _ = generate_clinical_explanation(initial_solution, profile, payload.model_id, accept_language)
        db.add(
          OptimizationIteration(
            session_id=session_record.id,
            turn_index=1,
            user_prompt=payload.initial_prompt.strip(),
            quick_action_id=None,
            model_id=payload.model_id,
            extracted_constraints_json=session_record.active_constraints_json,
            solver_output_json=session_record.latest_solution_json,
            des_metrics_json=session_record.baseline_comparison_json,
            expert_baseline_gap=initial_solution.des_evaluation.overall_expert_gap_pct,
            assistant_explanation=explanation,
            latency_ms=max(1, round(initial_solution.solve_time_ms)),
          )
        )

    return await self.get_session_result(str(session_record.id), db, current_user, accept_language)

  async def list_sessions_result(
    self,
    db: AsyncSession,
    current_user: User,
    accept_language: str | None = None,
  ) -> AppResult[list[OptimizationSessionResponse]]:
    """
    Lists all iterative optimization sessions owned by `current_user`.

    Args:
        db (AsyncSession): Active PostgreSQL async session.
        current_user (User): Authenticated user.
        accept_language (str | None): Optional HTTP `Accept-Language` header (`en`, `es`, `fr`).

    Returns:
        AppResult[list[OptimizationSessionResponse]]: `Ok(sessions)` ordered newest first.
    """
    stmt = (
      select(OptimizationSession)
      .where(OptimizationSession.user_id == current_user.id)
      .options(selectinload(OptimizationSession.iterations))
      .order_by(OptimizationSession.created_at.desc())
    )
    rows = (await db.execute(stmt)).scalars().all()
    return Ok([self.serialize_session(row, accept_language) for row in rows])

  async def get_session_result(
    self,
    session_id: str,
    db: AsyncSession,
    current_user: User,
    accept_language: str | None = None,
  ) -> AppResult[OptimizationSessionResponse]:
    """
    Retrieves a single `OptimizationSession` and its conversational iteration history.

    Args:
        session_id (str): Target session UUID string.
        db (AsyncSession): Active PostgreSQL async session.
        current_user (User): Authenticated user.
        accept_language (str | None): Optional HTTP `Accept-Language` header (`en`, `es`, `fr`).

    Returns:
        AppResult[OptimizationSessionResponse]: `Ok(session)` or `Err(AppError)` on 404/403.
    """
    rec_res = await self.load_owned_session_result(session_id, db, current_user)
    if isinstance(rec_res, Err):
      return rec_res
    return Ok(self.serialize_session(rec_res.value, accept_language))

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
    rec_res = await self.load_owned_session_result(session_id, db, current_user)
    if isinstance(rec_res, Err):
      return rec_res
    async with UnitOfWork(db):
      await db.delete(rec_res.value)
    return Ok({"status": "deleted", "session_id": session_id})

  async def iterate_session_result(
    self,
    session_id: str,
    request: OptimizationIterationRequest,
    db: AsyncSession,
    current_user: User,
    solve_fn: StatelessSolveFn,
    accept_language: str | None = None,
  ) -> AppResult[OptimizationIterationResponse]:
    """
    Executes a conversational optimization turn within `session_id`.

    Args:
        session_id (str): Target optimization session UUID string.
        request (OptimizationIterationRequest): Conversational turn request.
        db (AsyncSession): Active PostgreSQL async session.
        current_user (User): Authenticated user.
        solve_fn (StatelessSolveFn): Stateless JAX/MPAX solver callback.
        accept_language (str | None): Optional HTTP `Accept-Language` header (`en`, `es`, `fr`).

    Returns:
        AppResult[OptimizationIterationResponse]: `Ok(iteration_response)` or `Err(AppError)`.
    """
    t0 = time.perf_counter()
    if not request.prompt.strip():
      return Err(
        AppError(
          code=ErrorCode.VALIDATION_ERROR,
          message="Iteration prompt cannot be empty.",
          status_code=400,
        )
      )

    rec_res = await self.load_owned_session_result(session_id, db, current_user)
    if isinstance(rec_res, Err):
      return rec_res
    session_rec = rec_res.value

    use_case = coerce_stored_use_case(session_rec.use_case, f"session:{session_rec.id}")
    profile = get_institution_profile_result(session_rec.institution_id).unwrap_or(
      INSTITUTION_PROFILES[InstitutionId.STANFORD_CHILDRENS]
    )

    prior_json: JsonObject = {} if request.reset_constraints else (session_rec.active_constraints_json or {})
    raw_svc = prior_json.get("service_constraints", [])
    raw_surg = prior_json.get("surgical_constraints", [])
    raw_staff = prior_json.get("staffing_constraints", [])

    svc_c = (
      list(request.service_constraints)
      if request.service_constraints is not None
      else [ServiceUnitConstraint.model_validate(c) for c in (raw_svc if isinstance(raw_svc, list) else [])]
    )
    surg_c = (
      list(request.surgical_constraints)
      if request.surgical_constraints is not None
      else [SurgicalScheduleConstraint.model_validate(c) for c in (raw_surg if isinstance(raw_surg, list) else [])]
    )
    staff_c = (
      list(request.staffing_constraints)
      if request.staffing_constraints is not None
      else [StaffingConstraint.model_validate(c) for c in (raw_staff if isinstance(raw_staff, list) else [])]
    )

    explicit_given = any(
      x is not None for x in (request.service_constraints, request.surgical_constraints, request.staffing_constraints)
    )
    sol_res = await _invoke_solve_fn(
      solve_fn,
      OptimizationSolveRequest(
        use_case=use_case,
        institution_id=profile.institution_id,
        prompt=None if explicit_given else request.prompt,
        model_id=request.model_id,
        service_constraints=svc_c,
        surgical_constraints=surg_c,
        staffing_constraints=staff_c,
      ),
    )
    if isinstance(sol_res, Err):
      return sol_res
    base_sol = sol_res.value
    clarifying = [] if explicit_given else base_sol.clarifying_questions
    solution = base_sol.model_copy(
      update={
        "clarifying_questions": clarifying,
        "solver_mode": "explicit_constraints" if explicit_given else base_sol.solver_mode,
      }
    )

    explanation, suggestions = generate_clinical_explanation(solution, profile, request.model_id, accept_language)
    next_turn = len(session_rec.iterations) + 1
    latency_ms = max(1, round((time.perf_counter() - t0) * 1000.0))

    updated_constraints_json: JsonObject = {
      "service_constraints": [c.model_dump(mode="json") for c in solution.applied_service_constraints],
      "surgical_constraints": [c.model_dump(mode="json") for c in solution.applied_surgical_constraints],
      "staffing_constraints": [c.model_dump(mode="json") for c in solution.applied_staffing_constraints],
    }
    solution_json: JsonObject = solution.model_dump(mode="json")
    des_json: JsonObject = solution.des_evaluation.model_dump(mode="json")

    async with UnitOfWork(db):
      iter_record = OptimizationIteration(
        session_id=session_rec.id,
        turn_index=next_turn,
        user_prompt=request.prompt.strip(),
        quick_action_id=request.quick_action_id,
        model_id=request.model_id,
        extracted_constraints_json=updated_constraints_json,
        solver_output_json=solution_json,
        des_metrics_json=des_json,
        expert_baseline_gap=solution.des_evaluation.overall_expert_gap_pct,
        assistant_explanation=explanation,
        latency_ms=latency_ms,
      )
      session_rec.active_constraints_json = updated_constraints_json
      session_rec.latest_solution_json = solution_json
      session_rec.baseline_comparison_json = des_json

      db.add(iter_record)

    await db.refresh(iter_record)

    return Ok(
      OptimizationIterationResponse(
        id=str(iter_record.id),
        session_id=str(session_rec.id),
        turn_index=iter_record.turn_index,
        user_prompt=iter_record.user_prompt,
        quick_action_id=iter_record.quick_action_id,
        model_id=iter_record.model_id,
        assistant_explanation=iter_record.assistant_explanation,
        follow_up_suggestions=suggestions,
        clarifying_questions=clarifying,
        solution=solution,
        latency_ms=iter_record.latency_ms,
        created_at=iter_record.created_at,
      )
    )


optimization_session_service = OptimizationSessionService()

__all__ = [
  "OptimizationSessionService",
  "StatelessSolveFn",
  "generate_clinical_explanation",
  "generate_follow_up_suggestions",
  "optimization_session_service",
]
