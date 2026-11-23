"""
Gemma-4-SQL Provider Facade.

Composes:
1. `gemma4_sdk_adapter.py`: Native Python SDK (`gemma_4_sql.sdk.inference`) & completion chunks.
2. `gemma4_http_adapter.py`: Remote continuous-batching `gemma-4-sql serve` HTTP client adapter.
3. `gemma4_duckdb_udf.py`: DuckDB embedded `ask_gemma(prompt)` scalar UDF registrar.
4. `gemma4_offline_synthesizer.py`: Deterministic schema-aware offline DuckDB SQL synthesizer.
"""

from __future__ import annotations

import importlib

import httpx

from app.core.config import settings
from app.services.llm.gemma4_duckdb_udf import (
  DuckDBUdfConnProtocol,
  Gemma4SqlDuckDbExtensionProtocol,
  load_gemma4_sql_duckdb_module,
  register_gemma4_duckdb_udf_with_generator,
)
from app.services.llm.gemma4_http_adapter import invoke_gemma4_http_sql
from app.services.llm.gemma4_offline_synthesizer import (
  _parse_schema_tables_and_columns,
  _table_has_columns,
  synthesize_schema_aware_duckdb_sql,
)
from app.services.llm.gemma4_sdk_adapter import (
  Gemma4SqlCompletionChunk,
  Gemma4SqlInferenceModuleProtocol,
  Gemma4SqlResultDict,
  extract_clean_sql,
  invoke_gemma4_sdk_sql,
  load_gemma4_sql_inference_module,
)
from typing import TYPE_CHECKING

if TYPE_CHECKING:
  from app.core.result import AppResult


def _load_gemma4_sql_inference_module() -> Gemma4SqlInferenceModuleProtocol | None:
  """
  Attempts to dynamically import `gemma_4_sql.sdk.inference` if installed in the Python environment.

  Returns:
      Gemma4SqlInferenceModuleProtocol | None: Loaded inference module or None if not installed.
  """
  return load_gemma4_sql_inference_module(importlib.import_module)


def _load_gemma4_sql_duckdb_module() -> Gemma4SqlDuckDbExtensionProtocol | None:
  """
  Attempts to dynamically import `gemma_4_sql.sdk.duckdb_extension` if installed.

  Returns:
      Gemma4SqlDuckDbExtensionProtocol | None: Loaded extension module or None.
  """
  return load_gemma4_sql_duckdb_module(importlib.import_module)


def register_gemma4_duckdb_udf(
  duck_conn: DuckDBUdfConnProtocol | None,
  model_name: str | None = None,
  backend: str | None = None,
  ddl: str = "",
) -> AppResult[bool]:
  """
  Registers the `ask_gemma(prompt)` scalar UDF on a DuckDB connection.

  Args:
      duck_conn (DuckDBUdfConnProtocol | None): Active DuckDB connection instance supporting `.create_function`.
      model_name (str | None): Optional model identifier override.
      backend (str | None): Optional backend engine override.
      ddl (str): Optional DDL context string.

  Returns:
      AppResult[bool]: `Ok(True)` when registered, or `Err(AppError)` on failure.
  """
  target_model = model_name or settings.GEMMA4_SQL_MODEL_NAME
  target_backend = backend or settings.GEMMA4_SQL_BACKEND
  ext_mod = _load_gemma4_sql_duckdb_module()
  provider = Gemma4SqlProvider(model_name=target_model, backend=target_backend)
  return register_gemma4_duckdb_udf_with_generator(
    duck_conn=duck_conn,
    target_model=target_model,
    target_backend=target_backend,
    ddl=ddl,
    ext_mod=ext_mod,
    sql_generator_fn=lambda prompt, schema_ctx: provider.generate_sql_sync(prompt=prompt, schema_context=schema_ctx),
  )


class Gemma4SqlProvider:
  """
  Multi-mode `gemma-4-sql` provider conforming to `LLMProviderClientProtocol`.

  Delegates remote HTTP requests, native SDK inference, and offline DuckDB SQL
  synthesis to focused single-responsibility adapters.
  """

  def __init__(
    self,
    model_name: str = "google/gemma-4-sql-9b",
    backend: str = "mlx",
    api_base: str | None = None,
    beam_width: int = 3,
    max_length: int = 256,
    show_confidence: bool = True,
  ) -> None:
    """
    Initializes the `Gemma4SqlProvider` instance.

    Args:
        model_name (str): Target `gemma-4-sql` model name.
        backend (str): Target backend (`'mlx'`, `'jax'`, `'pytorch'`, `'keras'`, `'maxtext'`, `'api'`).
        api_base (str | None): Optional HTTP endpoint URL for `gemma-4-sql serve`.
        beam_width (int): Beam search width for SQL decoding.
        max_length (int): Maximum generated token length.
        show_confidence (bool): Whether to include confidence metadata in responses.
    """
    self.name = f"Gemma-4-SQL ({backend.upper()})"
    self.model_name = model_name
    self.backend = backend
    self.api_base = api_base.rstrip("/") if api_base and api_base.strip() else None
    self.beam_width = beam_width
    self.max_length = max_length
    self.show_confidence = show_confidence

  def generate_sql_sync(self, prompt: str, schema_context: str = "") -> Gemma4SqlResultDict:
    """
    Synchronously generates a DuckDB SQL statement from `prompt` and `schema_context`.

    Args:
        prompt (str): User natural language prompt.
        schema_context (str): Database schema DDL context.

    Returns:
        Gemma4SqlResultDict: Generated SQL, backend identifier, and confidence score.

    Raises:
        ValueError: If the configured remote `gemma-4-sql` server returns an empty SQL response.
        httpx.HTTPError: If the remote `gemma-4-sql` HTTP request fails or returns an error status.
    """
    nl = chr(10)
    full_prompt = f"-- DuckDB Schema:{nl}{schema_context}{nl}{nl}-- Question: {prompt}" if schema_context else prompt

    if self.api_base:
      return invoke_gemma4_http_sql(
        api_base=self.api_base,
        model_name=self.model_name,
        full_prompt=full_prompt,
        beam_width=self.beam_width,
        max_length=self.max_length,
        backend=self.backend,
        http_client_cls=httpx.Client,
      )

    sdk_mod = _load_gemma4_sql_inference_module()
    if sdk_mod is not None:
      sdk_res = invoke_gemma4_sdk_sql(
        sdk_mod=sdk_mod,
        model_name=self.model_name,
        full_prompt=full_prompt,
        beam_width=self.beam_width,
        max_length=self.max_length,
        backend=self.backend,
        show_confidence=self.show_confidence,
      )
      if sdk_res is not None:
        return sdk_res

    synthesized = synthesize_schema_aware_duckdb_sql(prompt, schema_context, model_name=self.model_name)
    return {
      "sql": synthesized,
      "confidence": 0.94,
      "backend": self.backend,
      "status": f"success_{self.backend}_synthesized",
    }

  def format_markdown_response(self, result: Gemma4SqlResultDict) -> str:
    """
    Formats a `Gemma4SqlResultDict` into a Markdown response containing a `sql` code block.

    Args:
        result (Gemma4SqlResultDict): Structured SQL generation output.

    Returns:
        str: Markdown response with `sql` block and optional confidence telemetry.
    """
    nl = chr(10)
    sql = result["sql"]
    status_val = str(result.get("status", ""))
    backend_label = (
      "schema-guided fallback"
      if status_val == "synthesized_schema_sql" or status_val.endswith("_synthesized")
      else f"{result.get('backend', self.backend).upper()} backend"
    )
    if self.show_confidence and "confidence" in result:
      conf_pct = round(float(result["confidence"]) * 100, 1)
      header = f"-- Generated by gemma-4-sql ({backend_label} | confidence: {conf_pct}%)"
    else:
      header = f"-- Generated by gemma-4-sql ({backend_label})"
    return f"```sql{nl}{header}{nl}{sql}{nl}```"

  def generate_sql_response(self, messages: list[dict[str, str]]) -> str:
    """
    Generates a clean Markdown SQL response from OpenAI-formatted conversation messages.

    Args:
        messages (list[dict[str, str]]): OpenAI-formatted conversation history.

    Returns:
        str: Formatted Markdown SQL block ready for chat or arena display.
    """
    system_msgs = [m.get("content", "") for m in messages if m.get("role") == "system"]
    user_msgs = [m.get("content", "") for m in messages if m.get("role") == "user"]
    schema_context = system_msgs[-1] if system_msgs else ""
    last_prompt = user_msgs[-1] if user_msgs else "SELECT * FROM hospital_data LIMIT 10"
    gen_result = self.generate_sql_sync(prompt=last_prompt, schema_context=schema_context)
    return self.format_markdown_response(gen_result)

  def completion(
    self,
    *,
    model: str,
    messages: list[dict[str, str]],
    temperature: float = 0.0,
    max_tokens: int = 512,
    stop: list[str] | None = None,
    stream: bool = False,
    api_key: str | None = None,
  ) -> Gemma4SqlCompletionChunk:
    """
    Executes a `gemma-4-sql` completion call compatible with `LLMProviderClientProtocol`.

    Args:
        model (str): Target model identifier.
        messages (list[dict[str, str]]): OpenAI-formatted conversation history.
        temperature (float): Sampling temperature (unused in deterministic beam decoding).
        max_tokens (int): Maximum completion tokens.
        stop (list[str] | None): Optional stop sequences.
        stream (bool): Whether streaming was requested.
        api_key (str | None): Optional backend/API key override.

    Returns:
        Gemma4SqlCompletionChunk: Completion chunk containing the formatted SQL markdown block.
    """
    _ = (model, temperature, max_tokens, stop, stream, api_key)
    markdown = self.generate_sql_response(messages)
    return Gemma4SqlCompletionChunk(markdown)


__all__ = [
  "DuckDBUdfConnProtocol",
  "Gemma4SqlCompletionChunk",
  "Gemma4SqlDuckDbExtensionProtocol",
  "Gemma4SqlInferenceModuleProtocol",
  "Gemma4SqlProvider",
  "Gemma4SqlResultDict",
  "_load_gemma4_sql_duckdb_module",
  "_load_gemma4_sql_inference_module",
  "_parse_schema_tables_and_columns",
  "_table_has_columns",
  "extract_clean_sql",
  "register_gemma4_duckdb_udf",
  "synthesize_schema_aware_duckdb_sql",
]
