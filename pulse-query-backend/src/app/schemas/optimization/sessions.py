"""
Iterative optimization session, turn iteration, and UX evaluation survey schemas.

Defines request/response contracts for multi-turn stateful optimization sessions
and clinician UX evaluation surveys (`MPAX_PROJECT_PLAN_ADDENDUM.md` Metric 2).
"""

from __future__ import annotations

from pydantic import BaseModel, ConfigDict, Field

from app.schemas.json_types import UtcDatetime
from app.schemas.optimization.constraints import (
  OptimizationUseCase,
  QuickActionType,
  ServiceUnitConstraint,
  StaffingConstraint,
  SurgicalScheduleConstraint,
)
from app.schemas.optimization.solutions import OptimizationSolutionPayload


class OptimizationSessionCreate(BaseModel):
  """
  Request payload to create a new iterative Hospital Optimization session.

  Attributes:
      use_case (OptimizationUseCase): Clinical use case (`'service_unit'`, `'surgical_scheduling'`, or `'staffing_optimization'`).
      institution_id (str): Partner hospital institution profile ID.
      title (str | None): Optional custom session title.
      initial_prompt (str | None): Optional initial natural-language instruction to execute immediately.
      model_id (str): Default LLM or LiteRT model identifier for the session.
  """

  model_config = ConfigDict(extra="forbid")

  use_case: OptimizationUseCase = Field(
    default="service_unit",
    description="Clinical optimization use case ('service_unit', 'surgical_scheduling', or 'staffing_optimization').",
  )
  institution_id: str = Field(
    default="stanford_childrens",
    description="Partner hospital institution profile identifier.",
  )
  title: str | None = Field(default=None, description="Optional custom session title.")
  initial_prompt: str | None = Field(
    default=None,
    description="Optional initial natural-language instruction to execute immediately.",
  )
  model_id: str = Field(
    default="gemini-2.5-pro",
    description="Default LLM or LiteRT model identifier for the session.",
  )


class OptimizationIterationRequest(BaseModel):
  """
  Request payload for submitting a conversational prompt or constraint update in an active session.

  Attributes:
      prompt (str): Natural language instruction from the hospital decision maker.
      quick_action_id (QuickActionType | None): Optional Quick Action triggered alongside the turn.
      model_id (str): Selected LLM or LiteRT model ID (`'gemini-2.5-pro'`, `'medgemma-27b-text-it'`, `'vaultgemma-9b'`, etc.).
      service_constraints (list[ServiceUnitConstraint] | None): Optional explicit Use Case 1 constraint overrides.
      surgical_constraints (list[SurgicalScheduleConstraint] | None): Optional explicit Use Case 2 constraint overrides.
      staffing_constraints (list[StaffingConstraint] | None): Optional explicit Use Case 3 constraint overrides.
      reset_constraints (bool): If True, clears prior session constraints before applying the new turn.
  """

  model_config = ConfigDict(extra="forbid")

  prompt: str = Field(..., description="Natural-language instruction from the hospital decision maker.")
  quick_action_id: QuickActionType | None = Field(
    default=None,
    description="Optional Quick Action triggered alongside the turn.",
  )
  model_id: str = Field(
    default="gemini-2.5-pro",
    description="Selected LLM or LiteRT model identifier.",
  )
  service_constraints: list[ServiceUnitConstraint] | None = Field(
    default=None,
    description="Optional explicit Use Case 1 constraint overrides.",
  )
  surgical_constraints: list[SurgicalScheduleConstraint] | None = Field(
    default=None,
    description="Optional explicit Use Case 2 constraint overrides.",
  )
  staffing_constraints: list[StaffingConstraint] | None = Field(
    default=None,
    description="Optional explicit Use Case 3 constraint overrides.",
  )
  reset_constraints: bool = Field(
    default=False,
    description="If true, clears prior session constraints before applying the new turn.",
  )


class OptimizationIterationResponse(BaseModel):
  """
  Response representing a completed conversational optimization iteration.

  Attributes:
      id (str): Iteration UUID string.
      session_id (str): Parent session UUID string.
      turn_index (int): 1-based sequential turn index.
      user_prompt (str): Submitted user prompt.
      quick_action_id (str | None): Optional Quick Action identifier.
      model_id (str): Model identifier that translated constraints and explained the solution.
      assistant_explanation (str): Transparent, clinician-friendly explanation of the MPAX optimization result.
      follow_up_suggestions (list[str]): Suggested next-step prompts for iterative refinement.
      clarifying_questions (list[str]): Clarifying questions when user specifications are ambiguous.
      solution (OptimizationSolutionPayload): Deterministic JAX/MPAX solution and DES baseline evaluation.
      latency_ms (int): End-to-end turn execution time in milliseconds.
      created_at (datetime): Turn completion timestamp.
  """

  model_config = ConfigDict(extra="forbid")

  id: str = Field(..., description="Unique iteration UUID string.")
  session_id: str = Field(..., description="Parent optimization session UUID string.")
  turn_index: int = Field(..., description="1-based sequential turn index.")
  user_prompt: str = Field(..., description="Submitted user prompt.")
  quick_action_id: str | None = Field(default=None, description="Optional Quick Action identifier.")
  model_id: str = Field(..., description="Model identifier that translated constraints and explained the solution.")
  assistant_explanation: str = Field(
    ...,
    description="Transparent, clinician-friendly explanation of the MPAX optimization result.",
  )
  follow_up_suggestions: list[str] = Field(
    default_factory=list,
    description="Suggested next-step prompts for iterative refinement.",
  )
  clarifying_questions: list[str] = Field(
    default_factory=list,
    description="Clarifying questions surfaced when user specifications are ambiguous.",
  )
  solution: OptimizationSolutionPayload = Field(
    ...,
    description="Deterministic JAX/MPAX solution and DES baseline evaluation.",
  )
  latency_ms: int = Field(..., description="End-to-end turn execution time in milliseconds.")
  created_at: UtcDatetime = Field(..., description="UTC turn completion timestamp.")


class OptimizationSessionResponse(BaseModel):
  """
  Full state of an iterative Hospital Optimization session including its history of turns.

  Attributes:
      id (str): Session UUID string.
      user_id (str): Owner user UUID string.
      use_case (OptimizationUseCase): Session optimization use case.
      institution_id (str): Partner hospital institution ID.
      title (str): Session title.
      latest_solution (OptimizationSolutionPayload | None): Most recent JAX/MPAX solution payload.
      iterations (list[OptimizationIterationResponse]): Chronological list of conversational turns.
      created_at (datetime): Session creation timestamp.
      updated_at (datetime): Session last update timestamp.
  """

  model_config = ConfigDict(extra="forbid")

  id: str = Field(..., description="Session UUID string.")
  user_id: str = Field(..., description="Owner user UUID string.")
  use_case: OptimizationUseCase = Field(..., description="Session optimization use case.")
  institution_id: str = Field(..., description="Partner hospital institution identifier.")
  title: str = Field(..., description="Session display title.")
  latest_solution: OptimizationSolutionPayload | None = Field(
    default=None,
    description="Most recent JAX/MPAX solution payload.",
  )
  iterations: list[OptimizationIterationResponse] = Field(
    default_factory=list,
    description="Chronological list of conversational optimization turns.",
  )
  created_at: UtcDatetime = Field(..., description="UTC session creation timestamp.")
  updated_at: UtcDatetime = Field(..., description="UTC session last update timestamp.")


class OptimizationSurveyCreate(BaseModel):
  """
  Payload for submitting the structured qualitative & quantitative UX evaluation survey

  mandated in `[Technical_addendum]_MPAX_PROJECT_PLAN.md`.

  Attributes:
      session_id (str | None): Optional optimization session UUID being evaluated.
      use_case (OptimizationUseCase): Evaluated optimization use case.
      role_category (str): Clinical/operational role of the respondent.
      score_vs_manual_process (int): 1-5 rating vs. the current manual graduate-student email loop.
      score_vs_other_workflow_tech (int): 1-5 rating vs. other hospital workflow technology (EHR/spreadsheets).
      interpretability_score (int): 1-5 rating of result transparency and clinical interpretability.
      qualitative_feedback (str): Free-text feedback on workflow impact and suggested improvements.
  """

  model_config = ConfigDict(extra="forbid")

  session_id: str | None = Field(default=None, description="Optional optimization session UUID being evaluated.")
  use_case: OptimizationUseCase = Field(default="service_unit", description="Evaluated optimization use case.")
  role_category: str = Field(default="Physician", description="Clinical or operational role of the respondent.")
  score_vs_manual_process: int = Field(
    ...,
    ge=1,
    le=5,
    description="1-5 rating comparing against the manual graduate-student email loop.",
  )
  score_vs_other_workflow_tech: int = Field(
    ...,
    ge=1,
    le=5,
    description="1-5 rating comparing against other hospital workflow technology.",
  )
  interpretability_score: int = Field(
    ...,
    ge=1,
    le=5,
    description="1-5 rating of result transparency and clinical interpretability.",
  )
  qualitative_feedback: str = Field(
    default="",
    description="Free-text feedback on workflow impact and suggested improvements.",
  )


class OptimizationSurveyResponse(BaseModel):
  """
  Persisted user survey record returned by the API.

  Attributes:
      id (str): Survey UUID string.
      user_id (str): Respondent user UUID string.
      session_id (str | None): Linked session UUID string if provided.
      use_case (OptimizationUseCase): Evaluated use case.
      role_category (str): Respondent role category.
      score_vs_manual_process (int): 1-5 rating vs. manual graduate-student email loop.
      score_vs_other_workflow_tech (int): 1-5 rating vs. other hospital workflow technology.
      interpretability_score (int): 1-5 rating of clinical interpretability.
      qualitative_feedback (str): Respondent's qualitative comments.
      created_at (datetime): Survey submission timestamp.
  """

  model_config = ConfigDict(extra="forbid")

  id: str = Field(..., description="Survey UUID string.")
  user_id: str = Field(..., description="Respondent user UUID string.")
  session_id: str | None = Field(default=None, description="Optional linked session UUID string.")
  use_case: OptimizationUseCase = Field(..., description="Evaluated optimization use case.")
  role_category: str = Field(..., description="Respondent role category.")
  score_vs_manual_process: int = Field(
    ...,
    description="1-5 rating comparing against the manual graduate-student email loop.",
  )
  score_vs_other_workflow_tech: int = Field(
    ...,
    description="1-5 rating comparing against other hospital workflow technology.",
  )
  interpretability_score: int = Field(..., description="1-5 rating of clinical interpretability.")
  qualitative_feedback: str = Field(..., description="Respondent's qualitative comments.")
  created_at: UtcDatetime = Field(..., description="UTC survey submission timestamp.")


class OptimizationEvaluationSummaryResponse(BaseModel):
  """
  Aggregated quantitative (DES Expert Baseline) and qualitative (User Survey) evaluation metrics.

  Attributes:
      total_sessions (int): Total optimization sessions created.
      total_iterations (int): Total conversational MPAX iterations executed.
      mean_expert_baseline_gap_pct (float): Average optimality gap (%) relative to expert baseline.
      survey_count (int): Total qualitative user experience surveys submitted.
      mean_score_vs_manual_process (float): Mean 1-5 rating comparing against the manual graduate-student loop.
      mean_score_vs_other_workflow_tech (float): Mean 1-5 rating comparing against other hospital workflow tech.
      mean_interpretability_score (float): Mean 1-5 rating of result transparency and interpretability.
      recent_surveys (list[OptimizationSurveyResponse]): Most recent survey submissions.
  """

  model_config = ConfigDict(extra="forbid")

  total_sessions: int = Field(..., description="Total optimization sessions created.")
  total_iterations: int = Field(..., description="Total conversational MPAX iterations executed.")
  mean_expert_baseline_gap_pct: float = Field(
    ...,
    description="Average optimality gap (%) relative to the expert baseline.",
  )
  survey_count: int = Field(..., description="Total qualitative user experience surveys submitted.")
  mean_score_vs_manual_process: float = Field(
    ...,
    description="Mean 1-5 rating comparing against the manual graduate-student loop.",
  )
  mean_score_vs_other_workflow_tech: float = Field(
    ...,
    description="Mean 1-5 rating comparing against other hospital workflow technology.",
  )
  mean_interpretability_score: float = Field(
    ...,
    description="Mean 1-5 rating of result transparency and interpretability.",
  )
  recent_surveys: list[OptimizationSurveyResponse] = Field(
    default_factory=list,
    description="Most recent survey submissions.",
  )
