"""
AI Domain Schemas.

This module defines the Pydantic models used for the AI/LLM interaction endpoints,
specifically for the Text-to-SQL generation feature, model discovery, and live
connection health verification.
"""

from datetime import UTC, datetime
from typing import Literal

from pydantic import BaseModel, ConfigDict, Field

from app.schemas.json_types import GlobalFilterParams, SqlRow

type ProcessorType = Literal["SQL", "OLLAMA", "ANY_LLM", "GEMMA_4_SQL", "GEMINI"]

type LlmConnectionStatus = Literal[
  "connected",
  "degraded",
  "offline",
  "unconfigured",
  "auth_error",
  "crashed",
  "error",
]


class SQLGenerationRequest(BaseModel):
  """
  Request model for generating SQL from natural language.

  Attributes:
      prompt (str): Natural-language clinical question to translate into DuckDB SQL.
  """

  prompt: str = Field(..., description="Natural-language clinical question to translate into DuckDB SQL.")


class SQLGenerationResponse(BaseModel):
  """
  Response model containing the generated SQL query.

  Attributes:
      sql (str): Generated DuckDB SQL query string.
  """

  sql: str = Field(..., description="Generated DuckDB SQL query string.")

  model_config = ConfigDict(from_attributes=True)


class SQLExecutionRequest(BaseModel):
  """
  Request model for executing read-only SQL and returning a tabular preview result.

  Attributes:
      sql (str): Read-only DuckDB SQL query string to execute.
      max_rows (int | None): Maximum number of preview rows to return (`1`-`1000`).
      global_params (GlobalFilterParams): Strongly typed global dashboard filter parameters.
  """

  sql: str = Field(..., description="Read-only DuckDB SQL query string to execute.")
  max_rows: int | None = Field(
    default=100,
    ge=1,
    le=1000,
    description="Maximum number of preview rows to return (1-1000).",
  )
  global_params: GlobalFilterParams = Field(
    default_factory=GlobalFilterParams,
    description="Strongly typed global dashboard filter parameters injected into {{global_*}} placeholders.",
  )


class SQLExecutionResponse(BaseModel):
  """
  Response model containing read-only SQL execution preview results.

  Attributes:
      data (list[SqlRow]): Tabular preview rows returned by DuckDB.
      columns (list[str]): Ordered result column names.
      error (str | None): Validation or execution error message if execution failed.
  """

  data: list[SqlRow] = Field(..., description="Tabular preview rows returned by DuckDB.")
  columns: list[str] = Field(..., description="Ordered result column names.")
  error: str | None = Field(default=None, description="Validation or execution error message if execution failed.")


class ModelInfo(BaseModel):
  """
  Information about a configured LLM or SQL processor in the platform.

  Attributes:
      id (str): Unique processor identifier (e.g. `'SQL'`, `'ollama/llama3'`, `'openai/gpt-4o'`).
      name (str): Human-readable display label (e.g. `'SQL [no model]'`, `'GPT-4o'`).
      provider (str): Provider slug (`'sql'`, `'ollama'`, `'openai'`, `'gemini'`, `'gemma4sql'`, etc.).
      is_local (bool): True if the processor executes locally (DuckDB SQL, `gemma-4-sql`, or local Ollama).
      processor_type (ProcessorType): High-level processor category (`'SQL'`, `'OLLAMA'`, `'ANY_LLM'`, `'GEMMA_4_SQL'`, or `'GEMINI'`).
      status (LlmConnectionStatus): Current connection health status of the model/provider.
      latency_ms (float | None): Last measured probe or generation latency in milliseconds.
      error_message (str | None): Diagnostic error message when status is unhealthy.
      remediation (str | None): Actionable remediation advice when status is unhealthy.
      supports_sql_generation (bool): True if the processor converts natural language into SQL.
      supports_streaming (bool): True if the processor supports token streaming.
      backend_engine (str | None): Underlying execution engine (e.g. `'duckdb'`, `'mlx'`, `'jax'`, `'any-llm'`).
  """

  id: str = Field(..., description="Unique processor identifier (e.g. 'SQL', 'ollama/llama3', 'openai/gpt-4o').")
  name: str = Field(..., description="Human-readable display label (e.g. 'SQL [no model]', 'GPT-4o').")
  provider: str = Field(..., description="Provider slug ('sql', 'ollama', 'openai', 'gemini', 'gemma4sql').")
  is_local: bool = Field(..., description="True if the processor executes locally without external cloud calls.")
  processor_type: ProcessorType = Field(
    default="ANY_LLM",
    description="High-level processor category ('SQL', 'OLLAMA', 'ANY_LLM', 'GEMMA_4_SQL', or 'GEMINI').",
  )
  status: LlmConnectionStatus = Field(
    default="connected",
    description="Current connection health status of the model or provider.",
  )
  latency_ms: float | None = Field(
    default=None,
    description="Last measured probe or generation latency in milliseconds.",
  )
  error_message: str | None = Field(
    default=None,
    description="Diagnostic error message when connection status is unhealthy.",
  )
  remediation: str | None = Field(
    default=None,
    description="Actionable remediation guidance when connection status is unhealthy.",
  )
  supports_sql_generation: bool = Field(
    default=True,
    description="True if the processor translates natural-language prompts into SQL.",
  )
  supports_streaming: bool = Field(
    default=True,
    description="True if the processor supports incremental SSE token streaming.",
  )
  backend_engine: str | None = Field(
    default=None,
    description="Underlying execution runtime ('duckdb', 'mlx', 'jax', 'any-llm').",
  )


class LlmProviderHealthResponse(BaseModel):
  """
  Live connection probe result for a single LLM provider/model.

  Attributes:
      provider (str): Provider slug (`'ollama'`, `'gemini'`, `'gemma4sql'`, `'openai'`, etc.).
      model_id (str): Probed model identifier.
      display_name (str): Friendly UI display label.
      processor_type (ProcessorType): Processor classification category.
      is_local (bool): True if hosted locally.
      status (LlmConnectionStatus): Connection validity status (`'connected'`, `'offline'`, `'auth_error'`, `'crashed'`, etc.).
      latency_ms (float | None): Round-trip probe latency in milliseconds.
      message (str): Human-readable status summary.
      error_code (str | None): Canonical `ErrorCode` string if probe failed.
      remediation (str | None): Recommended fix command or configuration guidance.
      checked_at (datetime): UTC timestamp when the health probe completed.
  """

  provider: str = Field(..., description="Provider slug ('ollama', 'gemini', 'gemma4sql', 'openai').")
  model_id: str = Field(..., description="Probed model identifier.")
  display_name: str = Field(..., description="Friendly UI display label for the model.")
  processor_type: ProcessorType = Field(default="ANY_LLM", description="Processor classification category.")
  is_local: bool = Field(default=False, description="True if hosted on a local runtime.")
  status: LlmConnectionStatus = Field(default="connected", description="Connection health status.")
  latency_ms: float | None = Field(default=None, description="Round-trip probe latency in milliseconds.")
  message: str = Field(default="Connection healthy", description="Human-readable connection status summary.")
  error_code: str | None = Field(default=None, description="Canonical ErrorCode string when probe failed.")
  remediation: str | None = Field(
    default=None,
    description="Recommended remediation command or configuration guidance.",
  )
  checked_at: datetime = Field(
    default_factory=lambda: datetime.now(UTC),
    description="UTC timestamp when the health probe completed.",
  )


class LlmConnectionTestRequest(BaseModel):
  """
  Request payload to verify connectivity and optional 1-token inference for an LLM provider/model.

  Attributes:
      provider (str): Provider slug (`'ollama'`, `'gemini'`, `'gemma4sql'`, `'openai'`, etc.).
      model_id (str | None): Target model identifier to verify.
      api_key (str | None): Optional API key override to test before saving.
      api_base (str | None): Optional custom API base URL override to test.
      gemma4_sql_backend (str | None): Optional `gemma-4-sql` backend engine (`'mlx'`, `'jax'`, `'pytorch'`, `'api'`).
      run_inference_smoke_test (bool): If True, executes a minimal 1-token/SQL smoke generation to detect crashes.
  """

  provider: str = Field(..., description="Provider slug ('ollama', 'gemini', 'gemma4sql', 'openai').")
  model_id: str | None = Field(default=None, description="Optional target model identifier to verify.")
  api_key: str | None = Field(default=None, description="Optional API key override to test prior to saving.")
  api_base: str | None = Field(default=None, description="Optional custom API base URL override to test.")
  gemma4_sql_backend: str | None = Field(
    default=None,
    description="Optional gemma-4-sql backend engine ('mlx', 'jax', 'pytorch', 'api').",
  )
  run_inference_smoke_test: bool = Field(
    default=False,
    description="True to execute a minimal 1-token inference smoke test.",
  )


class LlmHealthSummaryResponse(BaseModel):
  """
  Aggregated connection health summary across all configured LLM models and read-only DuckDB.

  Attributes:
      overall_status (LlmConnectionStatus): Aggregate status across configured models.
      active_count (int): Total number of configured/discovered models evaluated.
      healthy_count (int): Number of models with `'connected'` status.
      unhealthy_count (int): Number of models with offline, auth, or crash errors.
      mock_mode (bool): True if no real LLM providers are configured and fallback mock is active.
      duckdb_readonly_ready (bool): True if the read-only DuckDB analytics connection is healthy.
      providers (list[LlmProviderHealthResponse]): Per-model connection probe results.
  """

  overall_status: LlmConnectionStatus = Field(
    default="connected",
    description="Aggregate connection status across configured models.",
  )
  active_count: int = Field(default=0, description="Total number of configured or discovered models evaluated.")
  healthy_count: int = Field(default=0, description="Number of models reporting 'connected' status.")
  unhealthy_count: int = Field(default=0, description="Number of models with offline, auth, or crash errors.")
  mock_mode: bool = Field(
    default=False,
    description="True if no live LLM providers are configured and synthetic fallback mode is active.",
  )
  duckdb_readonly_ready: bool = Field(
    default=True,
    description="True if the read-only DuckDB analytics connection is healthy.",
  )
  providers: list[LlmProviderHealthResponse] = Field(
    default_factory=list,
    description="Per-model connection probe results.",
  )
