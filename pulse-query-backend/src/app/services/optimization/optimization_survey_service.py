"""
Optimization Qualitative & Quantitative UX Survey Analytics Service.

Persists structured clinical decision-maker feedback (`OptimizationUserSurvey`) and
aggregates quantitative DES Expert Baseline gap and survey Likert scores across sessions.
"""

from __future__ import annotations

import logging
import uuid

from sqlalchemy import func, select

from app.core.result import AppError, AppResult, Err, ErrorCode, Ok
from app.database.unit_of_work import UnitOfWork
from app.models.optimization import (
  OptimizationIteration,
  OptimizationSession,
  OptimizationUserSurvey,
)
from app.schemas.optimization import (
  OptimizationEvaluationSummaryResponse,
  OptimizationSurveyCreate,
  OptimizationSurveyResponse,
  OptimizationUseCase,
  validate_use_case_result,
)
from typing import TYPE_CHECKING

if TYPE_CHECKING:
  from app.models.user import User
  from sqlalchemy.ext.asyncio import AsyncSession

logger = logging.getLogger(__name__)


def coerce_stored_use_case(raw_use_case: str, context_label: str) -> OptimizationUseCase:
  """
  Validates a stored database `use_case` string and logs a structured warning if fallback coercion is required.

  Args:
      raw_use_case (str): Stored `use_case` column value from PostgreSQL.
      context_label (str): Diagnostic context identifier (e.g., session or survey ID).

  Returns:
      OptimizationUseCase: Validated optimization use case literal.
  """
  uc_res = validate_use_case_result(raw_use_case)
  if isinstance(uc_res, Ok):
    return uc_res.value
  logger.warning(
    f"Invalid stored optimization use_case '{raw_use_case}' in {context_label}; falling back to 'service_unit'."
  )
  return "service_unit"


class OptimizationSurveyService:
  """Single-responsibility service managing UX survey persistence and summary analytics."""

  def serialize_survey(self, record: OptimizationUserSurvey) -> OptimizationSurveyResponse:
    """
    Converts an `OptimizationUserSurvey` ORM record into an `OptimizationSurveyResponse`.

    Args:
        record (OptimizationUserSurvey): ORM survey instance.

    Returns:
        OptimizationSurveyResponse: Serialized Pydantic response.
    """
    use_case = coerce_stored_use_case(record.use_case, f"survey:{record.id}")
    return OptimizationSurveyResponse(
      id=str(record.id),
      user_id=str(record.user_id),
      session_id=str(record.session_id) if record.session_id else None,
      use_case=use_case,
      role_category=record.role_category,
      score_vs_manual_process=record.score_vs_manual_process,
      score_vs_other_workflow_tech=record.score_vs_other_workflow_tech,
      interpretability_score=record.interpretability_score,
      qualitative_feedback=record.qualitative_feedback,
      created_at=record.created_at,
    )

  async def submit_survey_result(
    self,
    payload: OptimizationSurveyCreate,
    db: AsyncSession,
    current_user: User,
  ) -> AppResult[OptimizationSurveyResponse]:
    """
    Persists a structured qualitative & quantitative UX evaluation survey (Metric 2 of Technical Addendum).

    Args:
        payload (OptimizationSurveyCreate): Validated survey submission payload.
        db (AsyncSession): Active PostgreSQL async session.
        current_user (User): Authenticated user submitting feedback.

    Returns:
        AppResult[OptimizationSurveyResponse]: `Ok(survey_response)` or `Err(AppError)`.
    """
    parsed_session_id: uuid.UUID | None = None
    if payload.session_id:
      try:
        parsed_session_id = uuid.UUID(payload.session_id)
      except ValueError:
        return Err(
          AppError(
            code=ErrorCode.SURVEY_SUBMISSION_INVALID,
            message=f"Invalid session_id UUID: '{payload.session_id}'",
            status_code=400,
          )
        )

    async with UnitOfWork(db):
      record = OptimizationUserSurvey(
        user_id=current_user.id,
        session_id=parsed_session_id,
        use_case=payload.use_case,
        role_category=payload.role_category.strip() or "Physician",
        score_vs_manual_process=payload.score_vs_manual_process,
        score_vs_other_workflow_tech=payload.score_vs_other_workflow_tech,
        interpretability_score=payload.interpretability_score,
        qualitative_feedback=payload.qualitative_feedback.strip(),
      )
      db.add(record)
    await db.refresh(record)
    return Ok(self.serialize_survey(record))

  async def get_evaluation_summary_result(
    self,
    db: AsyncSession,
  ) -> AppResult[OptimizationEvaluationSummaryResponse]:
    """
    Computes aggregated quantitative (DES Expert Baseline gap) and qualitative (User Survey)

    evaluation metrics across all hospital optimization sessions.

    Args:
        db (AsyncSession): Active PostgreSQL async session.

    Returns:
        AppResult[OptimizationEvaluationSummaryResponse]: `Ok(summary)`.
    """
    sess_count_res = await db.execute(select(func.count(OptimizationSession.id)))
    total_sessions = int(sess_count_res.scalar() or 0)

    iter_stats_res = await db.execute(
      select(
        func.count(OptimizationIteration.id),
        func.avg(OptimizationIteration.expert_baseline_gap),
      )
    )
    iter_row = iter_stats_res.one()
    total_iterations = int(iter_row[0] or 0)
    mean_gap = round(float(iter_row[1] or 0.0), 2)

    survey_rows_res = await db.execute(
      select(OptimizationUserSurvey).order_by(OptimizationUserSurvey.created_at.desc()).limit(25)
    )
    recent_survey_records = list(survey_rows_res.scalars().all())

    survey_stats_res = await db.execute(
      select(
        func.count(OptimizationUserSurvey.id),
        func.avg(OptimizationUserSurvey.score_vs_manual_process),
        func.avg(OptimizationUserSurvey.score_vs_other_workflow_tech),
        func.avg(OptimizationUserSurvey.interpretability_score),
      )
    )
    s_row = survey_stats_res.one()
    survey_count = int(s_row[0] or 0)
    mean_manual = round(float(s_row[1] or 0.0), 2)
    mean_tech = round(float(s_row[2] or 0.0), 2)
    mean_interp = round(float(s_row[3] or 0.0), 2)

    return Ok(
      OptimizationEvaluationSummaryResponse(
        total_sessions=total_sessions,
        total_iterations=total_iterations,
        mean_expert_baseline_gap_pct=mean_gap,
        survey_count=survey_count,
        mean_score_vs_manual_process=mean_manual,
        mean_score_vs_other_workflow_tech=mean_tech,
        mean_interpretability_score=mean_interp,
        recent_surveys=[self.serialize_survey(r) for r in recent_survey_records],
      )
    )


optimization_survey_service = OptimizationSurveyService()

__all__ = [
  "OptimizationSurveyService",
  "coerce_stored_use_case",
  "optimization_survey_service",
]
