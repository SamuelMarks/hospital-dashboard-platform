"""
Dashboard Domain Schemas.

Defines the Data Transfer Objects (DTOs) for Dashboards and Widgets using
discriminated widget configuration unions (`SqlWidgetConfig | HttpWidgetConfig | TextWidgetConfig`).
"""

from collections.abc import Mapping
from typing import Literal
from uuid import UUID

from pydantic import BaseModel, ConfigDict, Field, field_validator

from app.schemas.json_types import JsonObject, JsonValue
from app.schemas.widget import HttpWidgetConfig, SqlWidgetConfig, TextWidgetConfig, WidgetConfig, coerce_widget_config

PermissionLevel = Literal["OWNER", "EDIT", "VIEW"]


class WidgetBase(BaseModel):
  """
  Shared properties for a persisted or previewed Dashboard Widget.

  Attributes:
      title (str): Display header title of the widget card.
      subtitle (str | None): Optional subtitle or caption explaining what the widget measures.
      type (str): Widget data-source discriminator (`'SQL'`, `'HTTP'`, or `'TEXT'`).
      visualization (str): Visualization renderer identifier (`'table'`, `'bar_chart'`, `'line_chart'`, `'pie_chart'`, `'metric'`, `'heatmap'`, `'markdown'`).
      config (WidgetConfig): Discriminated SQL, HTTP, or TEXT widget configuration and layout model.
  """

  title: str = Field(..., description="Display header title of the widget card.")
  subtitle: str | None = Field(
    default=None,
    description="Optional subtitle or caption explaining what the widget measures.",
  )
  type: str = Field(..., description="Widget data-source discriminator ('SQL', 'HTTP', or 'TEXT').")
  visualization: str = Field(
    ...,
    description="Visualization renderer identifier ('table', 'bar_chart', 'line_chart', 'pie_chart', 'metric', 'heatmap', 'markdown').",
  )
  config: WidgetConfig = Field(
    ...,
    description="Discriminated SQL, HTTP, or TEXT widget configuration and grid layout.",
  )

  @field_validator("config", mode="before")
  @classmethod
  def _coerce_persisted_config(
    cls,
    val: Mapping[str, JsonValue] | SqlWidgetConfig | HttpWidgetConfig | TextWidgetConfig,
  ) -> JsonObject | SqlWidgetConfig | HttpWidgetConfig | TextWidgetConfig:
    """
    Coerces persisted PostgreSQL JSONB widget config dictionaries into discriminated `WidgetConfig`.

    Args:
        val (Mapping[str, JsonValue] | SqlWidgetConfig | HttpWidgetConfig | TextWidgetConfig):
            Raw persisted configuration mapping or pre-constructed model.

    Returns:
        JsonObject | SqlWidgetConfig | HttpWidgetConfig | TextWidgetConfig:
            Normalized configuration with `widget_type` populated.
    """
    return coerce_widget_config(val)


class WidgetResponse(WidgetBase):
  """
  API Response model for a persisted Dashboard Widget.

  Attributes:
      id (UUID): Unique widget UUID.
      dashboard_id (UUID): Parent dashboard UUID.
  """

  id: UUID = Field(..., description="Unique database UUID of the widget.")
  dashboard_id: UUID = Field(..., description="UUID of the parent dashboard owning this widget.")

  model_config = ConfigDict(from_attributes=True)


# --- Dashboard Schemas ---


class DashboardBase(BaseModel):
  """
  Shared Dashboard properties.

  Attributes:
      name (str): Human-readable dashboard display name.
  """

  name: str = Field(..., description="Human-readable dashboard display name.")


class DashboardCreate(DashboardBase):
  """Payload for creating a new Dashboard."""


class DashboardResponse(DashboardBase):
  """
  API Response model for a persisted Dashboard including ordered widgets and caller permission level.

  Attributes:
      id (UUID): Unique dashboard UUID.
      owner_id (UUID): UUID of the owning user.
      permission_level (str): Effective permission level granted to the authenticated caller (`'OWNER'`, `'EDIT'`, or `'VIEW'`).
      widgets (list[WidgetResponse]): Ordered widgets configured on the dashboard.
  """

  id: UUID = Field(..., description="Unique database UUID of the dashboard.")
  owner_id: UUID = Field(..., description="UUID of the user who owns the dashboard.")
  permission_level: str = Field(
    default="OWNER",
    description="Effective permission level for the caller ('OWNER', 'EDIT', or 'VIEW').",
  )
  widgets: list[WidgetResponse] = Field(
    default_factory=list,
    description="Ordered widgets configured on the dashboard.",
  )

  model_config = ConfigDict(from_attributes=True)


class DashboardShareCreate(BaseModel):
  """
  Payload for sharing a dashboard with another user by email.

  Attributes:
      user_email (str): Email address of the collaborator receiving access.
      permission_level (str): Requested access level (`'VIEW'` or `'EDIT'`).
  """

  user_email: str = Field(..., description="Email address of the collaborator receiving access.")
  permission_level: str = Field(default="VIEW", description="Requested access level ('VIEW' or 'EDIT').")


class DashboardShareResponse(BaseModel):
  """
  API Response model for an active dashboard share grant.

  Attributes:
      id (UUID): Unique share grant UUID.
      dashboard_id (UUID): Shared dashboard UUID.
      user_id (UUID): Recipient collaborator user UUID.
      user_email (str): Recipient collaborator email address.
      permission_level (str): Granted access level (`'VIEW'` or `'EDIT'`).
  """

  id: UUID = Field(..., description="Unique database UUID of the share grant.")
  dashboard_id: UUID = Field(..., description="UUID of the shared dashboard.")
  user_id: UUID = Field(..., description="UUID of the recipient collaborator user.")
  user_email: str = Field(..., description="Email address of the recipient collaborator.")
  permission_level: str = Field(..., description="Granted access level ('VIEW' or 'EDIT').")

  model_config = ConfigDict(from_attributes=True)


# --- Reordering Schemas ---


class WidgetReorderItem(BaseModel):
  """
  Represents a single widget's updated order and optional group during drag-and-drop reordering.

  Attributes:
      id (UUID): Target widget UUID.
      order (int): Zero-based grid display index.
      group (str | None): Optional logical section or group label.
  """

  id: UUID = Field(..., description="UUID of the widget being reordered.")
  order: int = Field(..., description="Updated zero-based grid display index.")
  group: str | None = Field(default=None, description="Optional logical section or group label.")


class WidgetReorderRequest(BaseModel):
  """
  Bulk update payload for persisting drag-and-drop widget ordering.

  Attributes:
      items (list[WidgetReorderItem]): Ordered widget position updates.
  """

  items: list[WidgetReorderItem] = Field(..., description="Ordered widget position updates.")
