"""
Widget Validation Schemas.

This module defines the strict Pydantic models for Widget Configurations.
It uses **Discriminated Unions** to enforce polymorphic validation checks at
the API Gateway level and across response/update payloads.
"""

from collections.abc import Mapping
from typing import Annotated, Literal

from pydantic import BaseModel, ConfigDict, Field, HttpUrl, ValidationError, field_validator, model_validator

from app.core.result import AppError, AppResult, Err, ErrorCode, Ok
from app.schemas.json_types import JsonObject, JsonValue


class SqlWidgetConfigError(ValueError):
  """Raised when a `SqlConfig` widget payload has an invalid processor or missing SQL query."""

  def __init__(self, reason_kind: Literal["processor", "query"]) -> None:
    """
    Initializes `SqlWidgetConfigError` for the specified validation failure `reason_kind`.

    Args:
        reason_kind (Literal["processor", "query"]): Validation failure category.
    """
    message = (
      "Invalid processor identifier. Expected 'SQL' or '<provider>:<model>'."
      if reason_kind == "processor"
      else "Field required: 'query' must be a non-empty SQL string when allow_natural_text is False."
    )
    super().__init__(message)


CANONICAL_VISUALIZATION_ALIASES: dict[str, str] = {
  "table": "table",
  "grid": "table",
  "metric": "metric",
  "kpi": "metric",
  "scalar": "scalar",
  "gauge": "scalar",
  "bar_chart": "bar_chart",
  "barchart": "bar_chart",
  "bar": "bar_chart",
  "line_chart": "line_chart",
  "line_graph": "line_chart",
  "linechart": "line_chart",
  "line": "line_chart",
  "pie_chart": "pie_chart",
  "pie": "pie_chart",
  "donut": "pie_chart",
  "heatmap": "heatmap",
  "matrix": "heatmap",
  "markdown": "markdown",
  "text": "markdown",
  "note": "markdown",
}


def normalize_visualization_type(raw_viz: str | None, widget_type: str | None = None) -> str:
  """
  Normalizes a raw visualization wire string and optional widget source type into a canonical identifier.

  Args:
      raw_viz (str | None): Raw visualization identifier (e.g., `'pie'`, `'pie_chart'`, `'line_graph'`).
      widget_type (str | None): Optional widget source type (`'SQL'`, `'HTTP'`, `'TEXT'`).

  Returns:
      str: Canonical visualization identifier (`'table'`, `'metric'`, `'scalar'`, `'bar_chart'`,
           `'line_chart'`, `'pie_chart'`, `'heatmap'`, `'markdown'`, or `'unknown'`).
  """
  if widget_type and widget_type.strip().upper() == "TEXT":
    return "markdown"
  cleaned = raw_viz.strip().lower() if isinstance(raw_viz, str) else ""
  if not cleaned:
    return "table"
  return CANONICAL_VISUALIZATION_ALIASES.get(cleaned, "unknown")


def is_valid_processor_identifier(processor: str) -> bool:
  """
  Checks whether a processor string is `'SQL'` or a valid `provider:model` / `provider/model` identifier.

  Args:
      processor (str): Processor identifier string to validate.

  Returns:
      bool: True if `'SQL'` or non-empty `provider:model` / `provider/model`, else False.
  """
  cleaned = processor.strip()
  if cleaned == "SQL":
    return True
  sep = ":" if ":" in cleaned else ("/" if "/" in cleaned else "")
  if not sep:
    return False
  provider, model_name = [part.strip() for part in cleaned.split(sep, 1)]
  return bool(provider and model_name)


class WidgetLayout(BaseModel):
  """
  Common layout and metadata properties shared by all widget configurations.

  Attributes:
      x (int): Horizontal grid position (`0`-`12`).
      y (int): Vertical grid position.
      w (int): Width in grid columns (`1`-`12`).
      h (int): Height in grid rows (`>= 1`).
      subtitle (str | None): Optional subtitle or caption explaining what the widget measures or displays.
      description (str | None): Optional template description or supplementary notes.
  """

  x: int = Field(0, ge=0, description="Horizontal grid X position (0-12).")
  y: int = Field(0, ge=0, description="Vertical grid Y position.")
  w: int = Field(6, ge=1, le=12, description="Widget width in 12-column grid units.")
  h: int = Field(4, ge=1, description="Widget height in grid row units.")
  subtitle: str | None = Field(
    default=None,
    max_length=300,
    description="Optional subtitle or caption explaining what the widget measures or displays.",
  )
  description: str | None = Field(
    default=None,
    description="Optional description or clinical guidance for the widget.",
  )


class SqlConfig(WidgetLayout):
  """
  Strict creation configuration schema for SQL-type widgets.

  Attributes:
      query (str | None): Raw SQL query to execute (optional when `allow_natural_text=True`).
      xKey (str | None): Column name mapping for X-Axis/Labels.
      yKey (str | None): Column name mapping for Y-Axis/Values.
      allow_natural_text (bool): Whether the widget renders a natural text input on the dashboard.
      processor (str): Processor identifier (`'SQL'` [no model], `'ollama:<model>'`, or `'<provider>:<model>'`).
      natural_text_prompt (str | None): Default or saved natural text prompt for this widget.
      placeholder_text (str | None): Optional placeholder shown in the widget's natural text input.
  """

  query: str | None = Field(default=None, description="Raw DuckDB SQL query string to execute.")
  xKey: str | None = Field(default=None, description="Column name mapped to X-axis labels.")
  yKey: str | None = Field(default=None, description="Column name mapped to numeric Y-axis values.")
  allow_natural_text: bool = Field(
    default=False,
    description="Whether the widget allows the user to enter natural text on the dashboard.",
  )
  processor: str = Field(
    default="SQL",
    description="Processor identifier: 'SQL' [no model], 'ollama:<model>', or '<any-llm-provider>:<model>'.",
  )
  natural_text_prompt: str | None = Field(
    default=None,
    description="Default or saved natural text prompt for this widget.",
  )
  placeholder_text: str | None = Field(
    default=None,
    description="Optional custom placeholder text for the widget's natural text input.",
  )

  @model_validator(mode="after")
  def validate_query_and_processor(self) -> "SqlConfig":
    """
    Validates that `processor` follows `'SQL'` or `provider:model` syntax and that

    `query` is non-empty when `allow_natural_text` is `False`.

    Returns:
        SqlConfig: Validated configuration instance.

    Raises:
        SqlWidgetConfigError: If `processor` is malformed or `query` is missing when required.
    """
    if not is_valid_processor_identifier(self.processor):
      raise SqlWidgetConfigError("processor")

    has_query = bool(self.query and self.query.strip())
    if not self.allow_natural_text and not has_query:
      raise SqlWidgetConfigError("query")
    if self.allow_natural_text and not has_query:
      if self.processor.strip() == "SQL" and self.natural_text_prompt and self.natural_text_prompt.strip():
        self.query = self.natural_text_prompt
      else:
        self.query = ""
    return self


SQLWidgetConfig = SqlConfig


class HttpConfig(WidgetLayout):
  """
  Strict creation configuration schema for HTTP-type widgets.

  Attributes:
      url (HttpUrl): Target endpoint URL.
      method (Literal["GET", "POST", "PUT", "DELETE"]): HTTP request verb.
      headers (dict[str, str]): Request headers.
      params (dict[str, str]): URL query parameters.
      body (JsonValue): JSON body for mutation requests.
      meta_forward_auth (bool): If True, forwards the caller's Bearer token to the target URL.
      xKey (str | None): JSON path for X-Axis/Labels.
      yKey (str | None): JSON path for Y-Axis/Values.
  """

  url: HttpUrl = Field(..., description="Target HTTP/HTTPS endpoint URL.")
  method: Literal["GET", "POST", "PUT", "DELETE"] = Field(default="GET", description="HTTP request verb.")
  headers: dict[str, str] = Field(default_factory=dict, description="HTTP request headers dictionary.")
  params: dict[str, str] = Field(default_factory=dict, description="URL query string parameters dictionary.")
  body: JsonValue = Field(default=None, description="Optional JSON request body payload.")
  meta_forward_auth: bool = Field(
    default=False,
    description="If true, forwards the caller's JWT Authorization header to the target endpoint.",
  )
  xKey: str | None = Field(default=None, description="JSON field key mapped to X-axis labels.")
  yKey: str | None = Field(default=None, description="JSON field key mapped to Y-axis values.")


class TextConfig(WidgetLayout):
  """
  Strict creation configuration schema for Static Text/Markdown widgets.

  Attributes:
      content (str): Static Markdown text content.
  """

  content: str = Field(..., description="Markdown text content rendered inside the widget.")


class _PatchableWidgetConfig(WidgetLayout):
  """
  Base class providing lossless partial-patch serialization for persisted/update widget configs.

  Attributes:
      order (int | None): Zero-based display order index within the dashboard grid.
      group (str | None): Optional logical widget section or group label.
  """

  model_config = ConfigDict(extra="allow")

  order: int | None = Field(default=None, description="Zero-based display order index within the dashboard grid.")
  group: str | None = Field(default=None, description="Optional logical widget section or group label.")

  def to_patch_dict(self) -> JsonObject:
    """
    Serializes explicitly populated configuration fields into a `JsonObject` for JSONB persistence.

    Returns:
        JsonObject: Dictionary of explicitly set configuration properties (excluding synthetic `widget_type`).
    """
    dumped = self.model_dump(exclude_unset=True)
    dumped.pop("widget_type", None)
    return dumped


class SqlWidgetConfig(_PatchableWidgetConfig):
  """
  Discriminated OpenAPI model for persisted or partially updated SQL widget configurations.

  Attributes:
      widget_type (Literal["SQL"]): Discriminator tag identifying a SQL widget configuration.
      query (str | None): Raw DuckDB SQL query string executed by the widget.
      xKey (str | None): Column name mapped to X-axis labels.
      yKey (str | None): Column name mapped to numeric Y-axis values.
      allow_natural_text (bool): Whether interactive natural-language query entry is enabled on the card.
      processor (str): Processor identifier (`'SQL'`, `'ollama:<model>'`, or `'<provider>:<model>'`).
      natural_text_prompt (str | None): Default or saved natural-language prompt for this widget.
      placeholder_text (str | None): Optional placeholder text shown in the natural-text input bar.
      placeholder (str | None): Optional alias placeholder text for the natural-text input bar.
  """

  widget_type: Literal["SQL"] = Field(
    default="SQL",
    description="Discriminator tag identifying a SQL widget configuration.",
  )
  query: str | None = Field(default=None, description="Raw DuckDB SQL query string executed by the widget.")
  xKey: str | None = Field(default=None, description="Column name mapped to X-axis labels.")
  yKey: str | None = Field(default=None, description="Column name mapped to numeric Y-axis values.")
  allow_natural_text: bool = Field(
    default=False,
    description="Whether interactive natural-language query entry is enabled on the card.",
  )
  processor: str = Field(
    default="SQL",
    description="Processor identifier ('SQL', 'ollama:<model>', or '<provider>:<model>').",
  )
  natural_text_prompt: str | None = Field(
    default=None,
    description="Default or saved natural-language prompt for this widget.",
  )
  placeholder_text: str | None = Field(
    default=None,
    description="Optional custom placeholder text shown in the natural-text input bar.",
  )
  placeholder: str | None = Field(
    default=None,
    description="Optional shorthand placeholder text for the natural-text input bar.",
  )


class HttpWidgetConfig(_PatchableWidgetConfig):
  """
  Discriminated OpenAPI model for persisted or partially updated HTTP widget configurations.

  Attributes:
      widget_type (Literal["HTTP"]): Discriminator tag identifying an HTTP widget configuration.
      url (str | None): Target HTTP/HTTPS endpoint URL queried by the widget.
      method (Literal["GET", "POST", "PUT", "DELETE"]): HTTP request verb.
      headers (dict[str, str]): HTTP request headers dictionary.
      params (dict[str, str]): URL query string parameters dictionary.
      body (dict[str, str] | None): Optional JSON request body dictionary.
      meta_forward_auth (bool): Whether to forward the caller's Authorization Bearer header.
      xKey (str | None): JSON field key mapped to X-axis labels.
      yKey (str | None): JSON field key mapped to Y-axis values.
  """

  widget_type: Literal["HTTP"] = Field(
    default="HTTP",
    description="Discriminator tag identifying an HTTP widget configuration.",
  )
  url: str | None = Field(default=None, description="Target HTTP/HTTPS endpoint URL queried by the widget.")
  method: Literal["GET", "POST", "PUT", "DELETE"] = Field(default="GET", description="HTTP request verb.")
  headers: dict[str, str] = Field(default_factory=dict, description="HTTP request headers dictionary.")
  params: dict[str, str] = Field(default_factory=dict, description="URL query string parameters dictionary.")
  body: dict[str, str] | None = Field(
    default=None,
    description="Optional JSON request body dictionary.",
  )
  meta_forward_auth: bool = Field(
    default=False,
    description="Whether to forward the caller's Authorization Bearer header.",
  )
  xKey: str | None = Field(default=None, description="JSON field key mapped to X-axis labels.")
  yKey: str | None = Field(default=None, description="JSON field key mapped to Y-axis values.")


class TextWidgetConfig(_PatchableWidgetConfig):
  """
  Discriminated OpenAPI model for persisted or partially updated static Markdown text widget configurations.

  Attributes:
      widget_type (Literal["TEXT"]): Discriminator tag identifying a static Markdown text widget configuration.
      content (str | None): Markdown text content rendered inside the widget.
  """

  widget_type: Literal["TEXT"] = Field(
    default="TEXT",
    description="Discriminator tag identifying a static Markdown text widget configuration.",
  )
  content: str | None = Field(default=None, description="Markdown text content rendered inside the widget.")


def coerce_widget_config(
  val: Mapping[str, JsonValue] | SqlWidgetConfig | HttpWidgetConfig | TextWidgetConfig,
) -> JsonObject | SqlWidgetConfig | HttpWidgetConfig | TextWidgetConfig:
  """
  Infers `widget_type` when validating persisted JSONB dicts or partial PATCH payloads into `WidgetConfig`.

  Args:
      val (Mapping[str, JsonValue] | SqlWidgetConfig | HttpWidgetConfig | TextWidgetConfig):
          Raw mapping or pre-constructed discriminated widget configuration model.

  Returns:
      JsonObject | SqlWidgetConfig | HttpWidgetConfig | TextWidgetConfig:
          Mapping enriched with `widget_type` or pre-constructed configuration model.
  """
  if isinstance(val, (SqlWidgetConfig, HttpWidgetConfig, TextWidgetConfig)):
    return val
  d: JsonObject = dict(val)
  wt = d.get("widget_type")
  if isinstance(wt, str) and wt.upper() in {"SQL", "HTTP", "TEXT"}:
    d["widget_type"] = wt.upper()
    return d
  if "url" in d or "headers" in d or "meta_forward_auth" in d:
    d["widget_type"] = "HTTP"
  elif "content" in d and "query" not in d:
    d["widget_type"] = "TEXT"
  else:
    d["widget_type"] = "SQL"
  return d


type WidgetConfig = Annotated[
  SqlWidgetConfig | HttpWidgetConfig | TextWidgetConfig,
  Field(discriminator="widget_type"),
]
"""Discriminated union of persisted and partial-update widget configurations."""


# --- Polymorphic Creation Models ---


class WidgetCreateSql(BaseModel):
  """
  Payload for creating a SQL Widget (`type="SQL"`).

  Attributes:
      title (str): Display title of the widget (`1`-`100` chars).
      subtitle (str | None): Optional subtitle or caption explaining what the widget measures.
      type (Literal["SQL"]): Discriminator literal identifying a SQL widget.
      visualization (str): Visualization renderer identifier (`'table'`, `'bar_chart'`, etc.).
      config (SqlConfig): SQL-specific widget configuration.
  """

  title: str = Field(..., min_length=1, max_length=100, description="Display title of the widget.")
  subtitle: str | None = Field(
    default=None,
    max_length=300,
    description="Optional subtitle or caption explaining what the widget measures or displays.",
  )
  type: Literal["SQL"] = Field(..., description="Discriminator literal identifying a SQL widget.")
  visualization: str = Field(..., description="Visualization ID (e.g. 'table', 'bar_chart').")
  config: SqlConfig = Field(..., description="SQL-specific widget configuration.")


class WidgetCreateHttp(BaseModel):
  """
  Payload for creating an HTTP Widget (`type="HTTP"`).

  Attributes:
      title (str): Display title of the widget (`1`-`100` chars).
      subtitle (str | None): Optional subtitle or caption explaining what the widget measures.
      type (Literal["HTTP"]): Discriminator literal identifying an HTTP widget.
      visualization (str): Visualization renderer identifier (`'table'`, `'metric'`, etc.).
      config (HttpConfig): HTTP-specific widget configuration.
  """

  title: str = Field(..., min_length=1, max_length=100, description="Display title of the widget.")
  subtitle: str | None = Field(
    default=None,
    max_length=300,
    description="Optional subtitle or caption explaining what the widget measures or displays.",
  )
  type: Literal["HTTP"] = Field(..., description="Discriminator literal identifying an HTTP widget.")
  visualization: str = Field(..., description="Visualization ID (e.g. 'table', 'metric').")
  config: HttpConfig = Field(..., description="HTTP-specific widget configuration.")


class WidgetCreateText(BaseModel):
  """
  Payload for creating a static Markdown Text Widget (`type="TEXT"`).

  Attributes:
      title (str): Display title of the widget (`1`-`100` chars).
      subtitle (str | None): Optional subtitle or caption explaining what the widget displays.
      type (Literal["TEXT"]): Discriminator literal identifying a static Markdown text widget.
      visualization (Literal["markdown"]): Fixed `'markdown'` visualization identifier.
      config (TextConfig): Static Markdown text widget configuration.
  """

  title: str = Field(..., min_length=1, max_length=100, description="Display title of the widget.")
  subtitle: str | None = Field(
    default=None,
    max_length=300,
    description="Optional subtitle or caption explaining what the widget measures or displays.",
  )
  type: Literal["TEXT"] = Field(..., description="Discriminator literal identifying a static Markdown text widget.")
  visualization: Literal["markdown"] = Field("markdown", description="Fixed visualization ID for text widgets.")
  config: TextConfig = Field(..., description="Text-specific widget configuration.")


type WidgetIn = Annotated[WidgetCreateSql | WidgetCreateHttp | WidgetCreateText, Field(discriminator="type")]
WidgetCreate = WidgetIn


WidgetConfigUnion = SqlConfig | HttpConfig | TextConfig


def parse_widget_config_result(
  widget_type: str,
  raw_config: Mapping[str, JsonValue],
) -> AppResult[WidgetConfigUnion]:
  """
  Parses an untyped widget configuration dictionary into its discriminated domain model.

  Args:
      widget_type (str): Widget type discriminator (`'SQL'`, `'HTTP'`, or `'TEXT'`).
      raw_config (Mapping[str, JsonValue]): Raw JSON configuration dictionary.

  Returns:
      AppResult[WidgetConfigUnion]: `Ok(SqlConfig | HttpConfig | TextConfig)` or `Err(AppError)`.
  """
  normalized_type = widget_type.upper()
  try:
    if normalized_type == "SQL":
      return Ok(SqlConfig.model_validate(dict(raw_config)))
    if normalized_type == "HTTP":
      return Ok(HttpConfig.model_validate(dict(raw_config)))
    if normalized_type == "TEXT":
      return Ok(TextConfig.model_validate(dict(raw_config)))
    return Err(
      AppError(
        code=ErrorCode.VALIDATION_ERROR,
        message=f"Unknown widget type: {widget_type}",
        status_code=400,
      )
    )
  except ValidationError as exc:
    return Err(
      AppError(
        code=ErrorCode.VALIDATION_ERROR,
        message=str(exc),
        status_code=400,
      )
    )


def parse_sql_config_lenient(raw_config: Mapping[str, JsonValue]) -> SqlConfig:
  """
  Parses a stored or partial SQL widget configuration dictionary into a typed `SqlConfig` instance

  without raising on empty queries for legacy or partial update records.

  Args:
      raw_config (Mapping[str, JsonValue]): Raw configuration mapping.

  Returns:
      SqlConfig: Typed `SqlConfig` instance with normalized attributes.
  """
  raw_query = raw_config.get("query")
  query_val = str(raw_query) if isinstance(raw_query, str) else ""
  raw_proc = raw_config.get("processor")
  proc_val = str(raw_proc).strip() if isinstance(raw_proc, str) and str(raw_proc).strip() else "SQL"
  raw_prompt = raw_config.get("natural_text_prompt")
  prompt_val = str(raw_prompt) if isinstance(raw_prompt, str) else None
  raw_placeholder = raw_config.get("placeholder_text")
  placeholder_val = str(raw_placeholder) if isinstance(raw_placeholder, str) else None
  raw_x = raw_config.get("xKey")
  raw_y = raw_config.get("yKey")
  raw_sub = raw_config.get("subtitle")
  raw_desc = raw_config.get("description")
  return SqlConfig.model_construct(
    query=query_val,
    xKey=str(raw_x) if isinstance(raw_x, str) else None,
    yKey=str(raw_y) if isinstance(raw_y, str) else None,
    allow_natural_text=bool(raw_config.get("allow_natural_text", False)),
    processor=proc_val,
    natural_text_prompt=prompt_val,
    placeholder_text=placeholder_val,
    subtitle=str(raw_sub) if isinstance(raw_sub, str) else None,
    description=str(raw_desc) if isinstance(raw_desc, str) else None,
  )


class WidgetUpdate(BaseModel):
  """
  Payload for partially updating an existing widget's metadata, visualization, or configuration.

  Attributes:
      title (str | None): Optional updated widget display title.
      subtitle (str | None): Optional updated subtitle or caption.
      visualization (str | None): Optional updated visualization renderer identifier.
      config (WidgetConfig | None): Discriminated SQL, HTTP, or TEXT widget configuration update.
  """

  title: str | None = Field(default=None, description="Optional updated widget display title.")
  subtitle: str | None = Field(
    default=None,
    max_length=300,
    description="Optional subtitle or caption explaining what the widget measures or displays.",
  )
  visualization: str | None = Field(default=None, description="Optional updated visualization renderer identifier.")
  config: WidgetConfig | None = Field(
    default=None,
    description="Discriminated SQL, HTTP, or TEXT widget configuration update.",
  )

  @field_validator("config", mode="before")
  @classmethod
  def _coerce_optional_config(
    cls,
    val: Mapping[str, JsonValue] | SqlWidgetConfig | HttpWidgetConfig | TextWidgetConfig | None,
  ) -> JsonObject | SqlWidgetConfig | HttpWidgetConfig | TextWidgetConfig | None:
    """
    Coerces partial PATCH configuration dicts by inferring `widget_type` when `val` is non-null.

    Args:
        val (Mapping[str, JsonValue] | SqlWidgetConfig | HttpWidgetConfig | TextWidgetConfig | None):
            Candidate partial widget configuration.

    Returns:
        JsonObject | SqlWidgetConfig | HttpWidgetConfig | TextWidgetConfig | None:
            Normalized configuration or `None`.
    """
    if val is None:
      return None
    return coerce_widget_config(val)
