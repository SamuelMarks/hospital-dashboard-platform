"""
Analytics Schemas.

Defines DTOs for analytics views over LLM candidate output and bed capacity alerts.
"""

from typing import Literal
from uuid import UUID

from pydantic import BaseModel, ConfigDict, Field

from app.models.alert_rule import AlertSeverity
from app.schemas.json_types import UtcDatetime


class LlmOutputAnalyticsRow(BaseModel):
  """
  Flattened analytics row representing a single LLM candidate response or optimization iteration.

  Attributes:
      source (Literal["chat", "ai", "optimization"]): Originating subsystem (`'chat'`, `'ai'`, or `'optimization'`).
      candidate_id (UUID): Unique candidate or iteration UUID.
      assistant_message_id (UUID | None): Optional parent chat assistant message UUID.
      conversation_id (UUID | None): Optional parent chat conversation or optimization session UUID.
      conversation_title (str | None): Optional parent conversation or session title.
      user_id (UUID): UUID of the user who initiated the request.
      user_email (str): Email address of the requesting user.
      query_text (str | None): User prompt or clinical question text.
      prompt_strategy (str | None): Prompting or solver strategy label.
      llm (str): Generating LLM or processor identifier.
      sql_snippet (str | None): Extracted SQL snippet or serialized constraint summary.
      sql_hash (str | None): Normalized SQL equivalence hash.
      is_selected (bool): True when selected as the winning response.
      created_at (datetime): UTC creation timestamp.
  """

  source: Literal["chat", "ai", "optimization"] = Field(
    ...,
    description="Originating subsystem ('chat', 'ai', or 'optimization').",
  )
  candidate_id: UUID = Field(..., description="Unique candidate or optimization iteration UUID.")
  assistant_message_id: UUID | None = Field(
    default=None,
    description="Optional parent chat assistant message UUID.",
  )
  conversation_id: UUID | None = Field(
    default=None,
    description="Optional parent conversation or optimization session UUID.",
  )
  conversation_title: str | None = Field(
    default=None,
    description="Optional parent conversation or session title.",
  )
  user_id: UUID = Field(..., description="UUID of the user who initiated the prompt.")
  user_email: str = Field(..., description="Email address of the user who initiated the prompt.")
  query_text: str | None = Field(default=None, description="Submitted user prompt or clinical question text.")
  prompt_strategy: str | None = Field(default=None, description="Prompting or solver strategy identifier.")
  llm: str = Field(..., description="Generating LLM or processor identifier.")
  sql_snippet: str | None = Field(default=None, description="Extracted SQL query or constraint summary.")
  sql_hash: str | None = Field(default=None, description="Normalized SQL equivalence hash.")
  is_selected: bool = Field(..., description="True if the user voted for or selected this candidate.")
  created_at: UtcDatetime = Field(..., description="UTC timestamp when the candidate was recorded.")

  model_config = ConfigDict(from_attributes=True)


class BedCapacityAlert(BaseModel):
  """
  Real-time capacity alert triggered when unit occupancy exceeds configured thresholds.

  Attributes:
      unit_category (str): Hospital unit or department category triggering the alert.
      current_census (int): Current inpatient headcount in the unit.
      max_capacity (int): Staffed physical bed capacity of the unit.
      occupancy_percentage (float): Computed occupancy percentage (`0.0`-`200.0`).
      threshold_percentage (float): Configured rule trigger threshold percentage.
      severity (AlertSeverity | Literal["INFO", "WARNING", "CRITICAL"]): Triggered alert severity level.
      message (str): Localized actionable capacity alert description.
      timestamp (datetime): UTC timestamp when the alert was evaluated.
  """

  unit_category: str = Field(..., description="Hospital unit or department category triggering the alert.")
  current_census: int = Field(..., description="Current inpatient headcount in the unit.")
  max_capacity: int = Field(..., description="Staffed physical bed capacity of the unit.")
  occupancy_percentage: float = Field(..., description="Computed bed occupancy percentage.")
  threshold_percentage: float = Field(..., description="Configured rule trigger threshold percentage.")
  severity: AlertSeverity | Literal["INFO", "WARNING", "CRITICAL"] = Field(
    ...,
    description="Triggered alert severity classification.",
  )
  message: str = Field(..., description="Actionable human-readable capacity alert message.")
  timestamp: UtcDatetime = Field(..., description="UTC timestamp when the alert was evaluated.")

  model_config = ConfigDict(from_attributes=True)
