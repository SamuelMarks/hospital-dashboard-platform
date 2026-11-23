"""
Template API Schemas.

This module defines the Data Transfer Objects (DTOs) for the Template Registry API.
It includes rigorous validation for the `parameters_schema` field, ensuring
that stored templates conform to valid JSON Schema Draft 7 specifications for easy
frontend rendering.
"""

import re
from uuid import UUID

from pydantic import BaseModel, ConfigDict, Field, model_validator

from app.schemas.json_types import JsonObject, JsonPrimitive, JsonValue


class JsonSchemaProperty(BaseModel):
  """
  Typed JSON Schema Draft-7 property definition for dynamic template form parameters.

  Attributes:
      type (str): JSON Schema primitive type (`'string'`, `'number'`, `'integer'`, `'boolean'`).
      title (str | None): Human-readable field label.
      description (str | None): Field helper text.
      default (JsonPrimitive): Default parameter value.
      enum (list[JsonPrimitive] | None): Optional enumerated allowed values.
      minimum (float | None): Optional inclusive numeric lower bound.
      maximum (float | None): Optional inclusive numeric upper bound.
  """

  model_config = ConfigDict(extra="allow")

  type: str = Field(
    default="string", description="JSON Schema primitive type ('string', 'number', 'integer', 'boolean')."
  )
  title: str | None = Field(default=None, description="Human-readable field label.")
  description: str | None = Field(default=None, description="Field helper text explaining the parameter.")
  default: JsonPrimitive = Field(default=None, description="Default parameter value when omitted.")
  enum: list[JsonPrimitive] | None = Field(default=None, description="Optional enumerated allowed values.")
  minimum: float | None = Field(default=None, description="Optional inclusive numeric lower bound.")
  maximum: float | None = Field(default=None, description="Optional inclusive numeric upper bound.")


class JsonSchemaDefinition(BaseModel):
  """
  Strongly typed JSON Schema Draft-7 object definition for template parameters.

  Attributes:
      type (str): Schema root type, defaulting to `'object'`.
      properties (dict[str, JsonSchemaProperty] | None): Map of parameter names to property schemas.
      required (list[str]): List of required parameter names.
  """

  model_config = ConfigDict(extra="allow")

  type: str = Field(default="object", description="JSON Schema root container type, defaulting to 'object'.")
  properties: dict[str, JsonSchemaProperty] | None = Field(
    default_factory=dict,
    description="Map of Handlebars parameter names to typed JSON Schema property definitions.",
  )
  required: list[str] = Field(
    default_factory=list,
    description="List of required parameter names.",
  )

  def to_json_dict(self) -> JsonObject:
    """
    Serializes the JSON Schema definition into a plain `JsonObject` dictionary for JSONB storage.

    Returns:
        JsonObject: Plain JSON dictionary representation of the schema.
    """
    dumped = self.model_dump(exclude_unset=True)
    result: JsonObject = {
      "type": self.type,
      "properties": dumped.get("properties", {}),
    }
    if self.required:
      result["required"] = list(self.required)
    return result


class TemplateParameterPlaceholderError(ValueError):
  """Raised when `parameters_schema` declares properties missing from `sql_template`."""

  def __init__(self, missing_str: str) -> None:
    """
    Initializes the error with the comma-separated missing placeholder names.

    Args:
        missing_str (str): Sorted missing placeholder names.
    """
    super().__init__(f"Parameters schema defines properties not found as {{{{placeholder}}}} in SQL: {missing_str}")


class TemplateBase(BaseModel):
  """
  Shared properties for Widget Templates.

  Attributes:
      title (str): Display name of the clinical analytics template.
      description (str | None): Helper text explaining the analytic metric.
      sql_template (str): Raw DuckDB SQL query with Handlebars `{{variables}}`.
      category (str): Thematic grouping tag (e.g., `'Predictive Availability'`).
      parameters_schema (JsonSchemaDefinition): Strongly typed JSON Schema Draft-7 object
          defining the expected template inputs for dynamic form generation.
  """

  title: str = Field(..., min_length=3, max_length=100, description="Display name of the clinical analytics template.")
  description: str | None = Field(default=None, description="Helper text explaining what the template measures.")
  sql_template: str = Field(..., description="Raw DuckDB SQL query with {{handlebars}} placeholders.")
  category: str = Field(..., min_length=2, description="Thematic grouping tag for marketplace filtering.")

  parameters_schema: JsonSchemaDefinition = Field(
    default_factory=JsonSchemaDefinition,
    description="JSON Schema Draft-7 object definition driving dynamic parameter forms.",
  )

  @model_validator(mode="after")
  def validate_handlebars_match_schema(self) -> "TemplateBase":
    """
    Validates that every variable in `parameters_schema.properties` exists

    as a `{{placeholder}}` in `sql_template`.

    Returns:
        TemplateBase: The validated template instance.

    Raises:
        TemplateParameterPlaceholderError: If a parameter defined in `parameters_schema.properties`
            is not present as a `{{placeholder}}` in `sql_template`.
    """
    properties = self.parameters_schema.properties
    if not isinstance(properties, dict) or not properties:
      return self

    placeholders = set(re.findall(r"\{\{\s*([a-zA-Z0-9_]+)\s*\}\}", self.sql_template))
    defined_props = set(properties.keys())

    missing_in_sql = defined_props - placeholders
    if missing_in_sql:
      missing_str = ", ".join(sorted(missing_in_sql))
      raise TemplateParameterPlaceholderError(missing_str)
    return self


class TemplateCreate(TemplateBase):
  """
  Payload for creating a new template.

  Inherits all attributes and Handlebars validation from `TemplateBase`.
  """


class TemplateUpdate(BaseModel):
  """
  Payload for updating an existing template with partial fields.

  Attributes:
      title (str | None): Optional updated template display title.
      description (str | None): Optional updated template description.
      sql_template (str | None): Optional updated DuckDB SQL query template.
      category (str | None): Optional updated marketplace category tag.
      parameters_schema (JsonSchemaDefinition | None): Optional updated JSON Schema parameter definition.
  """

  title: str | None = Field(default=None, description="Optional updated template display title.")
  description: str | None = Field(default=None, description="Optional updated template description.")
  sql_template: str | None = Field(default=None, description="Optional updated DuckDB SQL query template.")
  category: str | None = Field(default=None, description="Optional updated marketplace category tag.")
  parameters_schema: JsonSchemaDefinition | None = Field(
    default=None,
    description="Optional updated JSON Schema Draft-7 parameter definition.",
  )


class TemplateResponse(TemplateBase):
  """
  API Response model for a persisted Widget Template.

  Attributes:
      id (UUID): Unique database identifier of the template.
  """

  id: UUID = Field(..., description="Unique database UUID of the persisted widget template.")

  model_config = ConfigDict(from_attributes=True)


class TemplateInstantiateRequest(BaseModel):
  """
  Request payload for instantiating a SQL template with user-supplied parameters.

  Attributes:
      parameters (dict[str, JsonValue]): Key-value parameter overrides to inject into `{{placeholders}}`.
  """

  parameters: dict[str, JsonValue] = Field(
    default_factory=dict,
    description="Key-value parameter overrides to substitute into {{placeholders}}.",
  )


class TemplateInstantiateResponse(BaseModel):
  """
  Response payload containing the instantiated SQL query and metadata for widget creation.

  Attributes:
      template_id (UUID): Source template ID.
      title (str): Template title.
      visualization (str): Recommended visualization type (`'metric'`, `'bar_chart'`, `'line_chart'`, `'table'`).
      query (str): Interpolated SQL query string ready for execution or widget configuration.
  """

  template_id: UUID = Field(..., description="Unique identifier of the source widget template.")
  title: str = Field(..., description="Display title of the instantiated template.")
  visualization: str = Field(..., description="Recommended visualization renderer type.")
  query: str = Field(..., description="Interpolated SQL query string ready for execution.")
