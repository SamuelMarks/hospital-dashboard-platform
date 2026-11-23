"""Schema definitions for admin settings operations."""

from pydantic import BaseModel, Field


class AdminSettingsResponse(BaseModel):
  """
  Response schema containing the currently configured admin settings.

  Attributes:
      api_keys (dict[str, str]): Map of provider slugs to configured API keys.
      visible_models (list[str]): List of visible model IDs.
      configured_models (list[str]): Additional `provider/model` or `provider:model` entries registered for `any-llm`.
      ollama_api_base (str | None): Optional custom Ollama base URL override.
      gemma4_sql_enabled (bool): Whether the `gemma-4-sql` text-to-SQL engine is enabled.
      gemma4_sql_backend (str): Selected `gemma-4-sql` backend (`'mlx'`, `'jax'`, `'pytorch'`, `'keras'`, `'maxtext'`, `'api'`).
      gemma4_sql_model_name (str): Target `gemma-4-sql` model identifier.
      gemma4_sql_api_base (str | None): Optional `gemma-4-sql serve` HTTP endpoint URL.
  """

  api_keys: dict[str, str] = Field(
    default_factory=dict,
    description="Map of LLM provider slugs to masked configured API keys.",
  )
  visible_models: list[str] = Field(
    default_factory=list,
    description="List of model identifiers visible in the Arena and Widget selectors.",
  )
  configured_models: list[str] = Field(
    default_factory=list,
    description="Additional provider/model entries registered for any-llm.",
  )
  ollama_api_base: str | None = Field(
    default=None,
    description="Optional custom Ollama HTTP base URL override.",
  )
  gemma4_sql_enabled: bool = Field(
    default=True,
    description="Whether the specialized gemma-4-sql text-to-SQL engine is enabled.",
  )
  gemma4_sql_backend: str = Field(
    default="mlx",
    description="Selected gemma-4-sql execution backend ('mlx', 'jax', 'pytorch', 'keras', 'maxtext', 'api').",
  )
  gemma4_sql_model_name: str = Field(
    default="google/gemma-4-sql-9b",
    description="Target gemma-4-sql model identifier.",
  )
  gemma4_sql_api_base: str | None = Field(
    default=None,
    description="Optional gemma-4-sql serve HTTP endpoint URL.",
  )


class AdminSettingsUpdateRequest(BaseModel):
  """
  Request schema for updating admin settings.

  Attributes:
      api_keys (dict[str, str]): Map of provider slugs to configured API keys.
      visible_models (list[str]): List of visible model IDs.
      configured_models (list[str] | None): Optional list of `any-llm` model identifiers (`provider/model`).
      ollama_api_base (str | None): Optional custom Ollama base URL override.
      gemma4_sql_enabled (bool | None): Optional toggle for `gemma-4-sql`.
      gemma4_sql_backend (str | None): Optional `gemma-4-sql` backend override.
      gemma4_sql_model_name (str | None): Optional `gemma-4-sql` model identifier override.
      gemma4_sql_api_base (str | None): Optional `gemma-4-sql serve` endpoint override.
  """

  api_keys: dict[str, str] = Field(
    default_factory=dict,
    description="Map of LLM provider slugs to updated API keys.",
  )
  visible_models: list[str] = Field(
    default_factory=list,
    description="Updated list of visible model identifiers.",
  )
  configured_models: list[str] | None = Field(
    default=None,
    description="Optional updated list of any-llm provider/model identifiers.",
  )
  ollama_api_base: str | None = Field(
    default=None,
    description="Optional custom Ollama base URL override.",
  )
  gemma4_sql_enabled: bool | None = Field(
    default=None,
    description="Optional toggle enabling or disabling gemma-4-sql.",
  )
  gemma4_sql_backend: str | None = Field(
    default=None,
    description="Optional gemma-4-sql execution backend override.",
  )
  gemma4_sql_model_name: str | None = Field(
    default=None,
    description="Optional gemma-4-sql model identifier override.",
  )
  gemma4_sql_api_base: str | None = Field(
    default=None,
    description="Optional gemma-4-sql serve HTTP endpoint override.",
  )
