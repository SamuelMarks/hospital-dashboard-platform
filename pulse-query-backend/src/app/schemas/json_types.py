"""
Strongly Typed JSON and SQL Value Type Definitions.

Defines recursive, strongly typed JSON primitives, JSON containers, global filter
models, and SQL row structures without relying on `Any` or `object`.
"""

from datetime import UTC, date, datetime, time
from decimal import Decimal
from typing import Annotated
from uuid import UUID

from pydantic import AfterValidator, BaseModel, ConfigDict, Field, WithJsonSchema


def ensure_utc_datetime(value: datetime) -> datetime:
  """
  Normalizes timezone-naive database timestamps to explicit UTC so RFC 3339 JSON serialization always emits `'Z'`.

  Args:
      value (datetime): Parsed or ORM-loaded timestamp instance.

  Returns:
      datetime: Timezone-aware timestamp in UTC (or original offset when already timezone-aware).
  """
  return value.replace(tzinfo=UTC) if value.tzinfo is None else value


type UtcDatetime = Annotated[datetime, AfterValidator(ensure_utc_datetime)]
"""UTC-normalized `datetime` guaranteeing RFC 3339 timezone offsets across both PostgreSQL and SQLite."""

type JsonPrimitive = str | int | float | bool | None
"""Primitive JSON scalar value (`str`, `int`, `float`, `bool`, or `None`)."""

type JsonValue = JsonPrimitive | list[JsonValue] | dict[str, JsonValue]
"""Recursive strongly-typed JSON value (`JsonPrimitive`, `list[JsonValue]`, or `dict[str, JsonValue]`)."""

type JsonObject = dict[str, JsonValue]
"""Strongly typed JSON object mapping string keys to `JsonValue` elements."""

type DecimalScalar = Annotated[
  Decimal,
  WithJsonSchema({"type": "number", "description": "Exact decimal scalar value."}),
]
"""Decimal scalar serialized as a JSON number/string primitive in OpenAPI without untyped nested `anyOf` branches."""

type SqlScalar = str | int | float | bool | datetime | date | time | DecimalScalar | UUID | None
"""Scalar cell value returned from DuckDB or PostgreSQL analytical queries."""

type SqlRow = dict[str, SqlScalar | JsonValue]
"""Single tabular result row mapping column names to `SqlScalar` or `JsonValue` values."""


class GlobalFilterParams(BaseModel):
  """
  Strongly typed global dashboard filter parameters injected into `{{global_*}}` SQL placeholders.

  Attributes:
      dept (str | None): Optional clinical department filter shorthand.
      department (str | None): Optional clinical department filter label.
      service (str | None): Optional clinical service filter value.
      unit (str | None): Optional hospital care unit filter value.
      start_date (str | None): Optional ISO-8601 start date (`YYYY-MM-DD`).
      end_date (str | None): Optional ISO-8601 end date (`YYYY-MM-DD`).
      time_range (str | None): Optional preset relative time range (e.g., `'7d'`, `'30d'`).
  """

  model_config = ConfigDict(extra="allow")

  dept: str | None = Field(default=None, description="Optional clinical department filter shorthand.")
  department: str | None = Field(default=None, description="Optional clinical department filter label.")
  service: str | None = Field(default=None, description="Optional clinical service filter value.")
  unit: str | None = Field(default=None, description="Optional hospital care unit filter value.")
  start_date: str | None = Field(default=None, description="Optional ISO-8601 start date (YYYY-MM-DD).")
  end_date: str | None = Field(default=None, description="Optional ISO-8601 end date (YYYY-MM-DD).")
  time_range: str | None = Field(default=None, description="Optional preset relative time range (e.g., '7d', '30d').")

  def to_dict(self) -> JsonObject:
    """
    Serializes populated global filter parameters into a `JsonObject` dictionary.

    Returns:
        JsonObject: Dictionary of non-null global filter keys and values.
    """
    raw = self.model_dump(exclude_unset=True)
    return {k: v for k, v in raw.items() if v is not None}


__all__ = [
  "DecimalScalar",
  "GlobalFilterParams",
  "JsonObject",
  "JsonPrimitive",
  "JsonValue",
  "SqlRow",
  "SqlScalar",
  "UtcDatetime",
  "ensure_utc_datetime",
]
