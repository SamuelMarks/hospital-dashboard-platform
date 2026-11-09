"""
Feedback Domain Schemas.

Defines the Data Transfer Objects (DTOs) for logging benchmark data.
These schemas allow the frontend to report user selections ("Wins") and
receive anonymized model candidates associated with an experiment.
"""

from datetime import datetime
from typing import Literal
from uuid import UUID

from pydantic import BaseModel, ConfigDict, Field


class ModelCandidateBase(BaseModel):
  """
  Shared properties for a model response candidate.
  """

  model_tag: str
  generated_sql: str
  sql_hash: str | None = None
  latency_ms: int | None = None


class ModelCandidateCreate(ModelCandidateBase):
  """
  Schema for creating a candidate entry in the DB (Internal use by AI Service).
  Includes the actual model identifier which is masked in the response.
  """

  model_identifier: str
  execution_success: bool | None = None
  error_message: str | None = None


class ModelCandidateResponse(ModelCandidateBase):
  """
  Public response schema for the frontend.
  Hides 'model_identifier' to maintain double-blind benchmarking.
  """

  id: UUID
  experiment_id: UUID
  is_selected: bool
  execution_success: bool | None = None
  error_message: str | None = None

  model_config = ConfigDict(from_attributes=True)


class FeedbackUpdate(BaseModel):
  """
  Payload for the frontend to report a user's choice and optional execution telemetry.
  """

  is_selected: bool = True
  execution_success: bool | None = None
  error_message: str | None = None


class ExperimentBase(BaseModel):
  """
  Shared properties for an AI experiment/prompt.
  """

  prompt_text: str
  prompt_strategy: str | None = "default"


class ExperimentCreate(ExperimentBase):
  """
  Schema for initiating a new experiment log.
  """


class ExperimentResponse(ExperimentBase):
  """
  Return schema containing the UUID and list of anonymous candidates.
  """

  id: UUID
  user_id: UUID
  created_at: datetime
  candidates: list[ModelCandidateResponse] = []

  model_config = ConfigDict(from_attributes=True)


class ExperimentJobResponse(BaseModel):
  """
  Asynchronous Arena SQL generation job status and result schema.
  """

  job_id: UUID = Field(..., description="Unique identifier for the asynchronous Arena SQL generation job.")
  status: Literal["pending", "complete", "failed"] = Field(
    default="pending",
    description="Lifecycle status of the Arena SQL generation job ('pending', 'complete', 'failed').",
  )
  experiment: ExperimentResponse | None = Field(
    default=None,
    description="Populated ExperimentResponse once status transitions to 'complete'.",
  )
  error: str | None = Field(
    default=None,
    description="Error message when status is 'failed'.",
  )
