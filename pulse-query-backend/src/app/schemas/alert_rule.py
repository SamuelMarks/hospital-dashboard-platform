"""Pydantic schemas for Clinical Alert Rules management."""

from uuid import UUID

from pydantic import BaseModel, ConfigDict, Field

from app.models.alert_rule import AlertSeverity
from app.schemas.json_types import UtcDatetime


class AlertRuleBase(BaseModel):
  """
  Base attributes shared across Alert Rule requests and responses.

  Attributes:
      unit_category (str): Target hospital unit or department category.
      threshold_percentage (float): Bed occupancy percentage threshold (`1.0`-`100.0`).
      severity (AlertSeverity): Severity classification of the alert.
      is_active (bool): Whether the rule is actively evaluated.
  """

  unit_category: str = Field(
    ..., min_length=1, max_length=100, description="Target hospital unit or department category."
  )
  threshold_percentage: float = Field(..., ge=1.0, le=100.0, description="Bed occupancy trigger percentage (1.0-100.0).")
  severity: AlertSeverity = Field(default=AlertSeverity.WARNING, description="Alert severity classification.")
  is_active: bool = Field(default=True, description="Whether the alert rule is actively evaluated.")


class AlertRuleCreate(AlertRuleBase):
  """Payload for creating a new clinical alert rule."""


class AlertRuleUpdate(BaseModel):
  """
  Payload for updating an existing clinical alert rule with partial attributes.

  Attributes:
      unit_category (str | None): Updated unit or department category.
      threshold_percentage (float | None): Updated trigger percentage.
      severity (AlertSeverity | None): Updated severity classification.
      is_active (bool | None): Updated active evaluation flag.
  """

  unit_category: str | None = Field(
    default=None,
    min_length=1,
    max_length=100,
    description="Optional updated hospital unit or department category.",
  )
  threshold_percentage: float | None = Field(
    default=None,
    ge=1.0,
    le=100.0,
    description="Optional updated occupancy threshold percentage (1.0-100.0).",
  )
  severity: AlertSeverity | None = Field(default=None, description="Optional updated alert severity classification.")
  is_active: bool | None = Field(default=None, description="Optional updated active evaluation flag.")


class AlertRuleResponse(AlertRuleBase):
  """
  Response model representing a persisted clinical alert rule.

  Attributes:
      id (UUID): Unique rule identifier.
      created_at (datetime): Rule registration timestamp.
  """

  id: UUID = Field(..., description="Unique database UUID of the alert rule.")
  created_at: UtcDatetime = Field(..., description="UTC timestamp when the alert rule was registered.")

  model_config = ConfigDict(from_attributes=True)
