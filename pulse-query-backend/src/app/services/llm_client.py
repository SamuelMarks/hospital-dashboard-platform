"""
LLM Arena Client Facade Module.

Provides `LLMArenaClient`, composing provider-specific adapters (`OpenAiAdapter`,
`AnthropicAdapter`, `OllamaAdapter`, `AnyLlmAdapter`), `ArenaDispatcher`, and
`TokenStreamer` under `app.services.llm` for multi-model Arena dispatch, local
Ollama discovery, and SSE token streaming.
"""

from __future__ import annotations

import asyncio
import logging

from any_llm import AnyLLM
import httpx
from starlette.concurrency import run_in_threadpool

from app.core.config import settings
from app.core.result import AppResult, Ok
from app.services.llm.any_llm_adapter import (
  ArenaResponse,
  CompletionChunkProtocol,
  CompletionDeltaProtocol,
  CompletionMessageChoiceProtocol,
  CompletionMessageProtocol,
  CompletionStreamChoiceProtocol,
  CompletionTextChoiceProtocol,
  LLMProviderClientProtocol,
  StreamChunkProtocol,
  StreamableCompletionResult,
  SwarmCombatantDict,
  extract_completion_content as _extract_completion_content,
)
from app.services.llm.arena_dispatcher import ArenaDispatcher, pad_arena_responses
from app.services.llm.discovery import (
  SQL_NO_MODEL_INFO,
  _infer_processor_type,
  _normalize_ollama_root_url,
  _parse_configured_model_entry,
  assemble_available_models,
  build_gemma4_sql_model_info,
  discover_ollama_models_result as _discover_ollama_models_result,
)
from app.services.llm.error_classifier import classify_llm_error
from app.services.llm.fallback_mock import FallbackMockProvider
from app.services.llm.gemma4_sql_provider import Gemma4SqlProvider
from app.services.llm.ollama_adapter import (
  OllamaAdapter,
  compact_messages_for_local_ollama as _compact_messages_for_local_ollama,
  fallback_ollama_sort_key as _fallback_ollama_sort_key,
)
from app.services.llm.swarm_registry import build_raw_swarm_configs
from app.services.llm.token_streamer import (
  StreamQueueItem,
  TokenStreamer,
  extract_chunk_delta as _extract_chunk_delta,
  pump_stream_to_queue as _pump_stream_to_queue,
)
from typing import TYPE_CHECKING

if TYPE_CHECKING:
  from app.schemas.json_types import JsonPrimitive
  from app.schemas.ai import ModelInfo
  from app.schemas.admin import AdminSettingsResponse
  from collections.abc import AsyncGenerator

logger = logging.getLogger(__name__)


class LLMArenaClient:
  """
  Async facade managing a swarm of LLM providers (`OpenAiAdapter`, `AnthropicAdapter`,

  `OllamaAdapter`, `AnyLlmAdapter`, `Gemma4SqlProvider`), concurrent Arena dispatch,
  and SSE token streaming.
  """

  def __init__(self) -> None:
    """
    Initializes the `LLMArenaClient` swarm from `settings` and creates a local

    inference concurrency semaphore.
    """
    self.swarm: list[SwarmCombatantDict] = []
    self._unconfigured_cloud_ids: set[str] = set()
    self._local_semaphore = asyncio.Semaphore(1)
    self.timeout: int = settings.LLM_TIMEOUT_SECONDS
    self.init_swarm()

  def init_swarm(
    self,
    custom_api_keys: dict[str, str] | None = None,
    configured_models: list[str] | None = None,
    ollama_api_base: str | None = None,
    gemma4_sql_enabled: bool | None = None,
    gemma4_sql_backend: str | None = None,
    gemma4_sql_model_name: str | None = None,
    gemma4_sql_api_base: str | None = None,
  ) -> None:
    """
    Parses settings and optional admin overrides to instantiate provider adapters.

    Args:
        custom_api_keys (dict[str, str] | None): Optional mapping of provider names to API keys.
        configured_models (list[str] | None): Optional list of `provider:model` strings from admin config.
        ollama_api_base (str | None): Optional override for the local Ollama base URL.
        gemma4_sql_enabled (bool | None): Optional override enabling `gemma-4-sql`.
        gemma4_sql_backend (str | None): Optional override for `gemma-4-sql` backend (`mlx`, `jax`, etc.).
        gemma4_sql_model_name (str | None): Optional override for `gemma-4-sql` model name or path.
        gemma4_sql_api_base (str | None): Optional override for `gemma-4-sql` API base URL.
    """
    keys = custom_api_keys or {}
    raw_configs = build_raw_swarm_configs(
      keys=keys,
      configured_models=configured_models,
      ollama_api_base=ollama_api_base,
      gemma4_sql_enabled=gemma4_sql_enabled,
      gemma4_sql_backend=gemma4_sql_backend,
      gemma4_sql_model_name=gemma4_sql_model_name,
      gemma4_sql_api_base=gemma4_sql_api_base,
    )
    self.swarm, self._unconfigured_cloud_ids = ArenaDispatcher.initialize_swarm(
      raw_configs=raw_configs,
      keys=keys,
      timeout=self.timeout,
      create_fn=AnyLLM.create,
    )

  def reload_swarm(self, admin_settings: AdminSettingsResponse | None = None) -> None:
    """
    Reloads the swarm using updated API keys and configured models from admin configuration.

    Args:
        admin_settings (AdminSettingsResponse | None): Updated admin settings containing `api_keys` and `configured_models`.
    """
    api_keys = admin_settings.api_keys if admin_settings is not None else None
    configured_models = (
      admin_settings.configured_models
      if admin_settings is not None and isinstance(admin_settings.configured_models, list)
      else None
    )
    ollama_api_base = (
      admin_settings.ollama_api_base
      if admin_settings is not None and isinstance(admin_settings.ollama_api_base, str)
      else None
    )
    gemma4_enabled = (
      admin_settings.gemma4_sql_enabled
      if admin_settings is not None and isinstance(admin_settings.gemma4_sql_enabled, bool) and bool(configured_models)
      else None
    )
    gemma4_backend = (
      admin_settings.gemma4_sql_backend
      if admin_settings is not None and isinstance(admin_settings.gemma4_sql_backend, str)
      else None
    )
    gemma4_model = (
      admin_settings.gemma4_sql_model_name
      if admin_settings is not None and isinstance(admin_settings.gemma4_sql_model_name, str)
      else None
    )
    gemma4_base = (
      admin_settings.gemma4_sql_api_base
      if admin_settings is not None and isinstance(admin_settings.gemma4_sql_api_base, str)
      else None
    )
    self.init_swarm(
      custom_api_keys=api_keys,
      configured_models=configured_models,
      ollama_api_base=ollama_api_base,
      gemma4_sql_enabled=gemma4_enabled,
      gemma4_sql_backend=gemma4_backend,
      gemma4_sql_model_name=gemma4_model,
      gemma4_sql_api_base=gemma4_base,
    )

  async def discover_ollama_models_result(
    self,
    ollama_api_base: str | None = None,
    http_client: httpx.AsyncClient | None = None,
  ) -> AppResult[list[ModelInfo]]:
    """
    Queries the Ollama `/api/tags` endpoint to dynamically discover locally available Ollama models.

    Args:
        ollama_api_base (str | None): Optional override for the Ollama server base URL.
        http_client (httpx.AsyncClient | None): Optional pre-configured async HTTP client for testing.

    Returns:
        AppResult[list[ModelInfo]]: `Ok` containing discovered Ollama `ModelInfo` items, or `Err(AppError)`.
    """
    return await _discover_ollama_models_result(
      ollama_api_base=ollama_api_base,
      http_client=http_client,
      http_client_cls=httpx.AsyncClient,
    )

  def get_available_models(
    self,
    admin_settings: AdminSettingsResponse | None = None,
    include_sql: bool = False,
    discovered_ollama: list[ModelInfo] | None = None,
    show_all: bool = False,
  ) -> list[ModelInfo]:
    """
    Returns a list of configured models (and optionally `SQL [no model]` + discovered Ollama models).

    Args:
        admin_settings (AdminSettingsResponse | None): Optional admin configuration to filter models by visibility.
        include_sql (bool): Whether to prepend the `SQL [no model]` processor option.
        discovered_ollama (list[ModelInfo] | None): Optional list of dynamically discovered Ollama models.
        show_all (bool): Whether to include unconfigured/unavailable models with non-connected status.

    Returns:
        list[ModelInfo]: List of configured model/processor information objects.
    """
    swarm_entries: list[dict[str, JsonPrimitive]] = [
      {
        "id": m["id"],
        "name": m["name"],
        "provider": m["provider"],
        "is_local": m["is_local"],
        "has_api_key": m["id"] not in self._unconfigured_cloud_ids,
      }
      for m in self.swarm
    ]
    return assemble_available_models(
      swarm_entries=swarm_entries,
      admin_settings=admin_settings,
      include_sql=include_sql,
      discovered_ollama=discovered_ollama,
      show_all=show_all,
    )

  async def get_available_processors_async(
    self,
    admin_settings: AdminSettingsResponse | None = None,
    include_sql: bool = False,
    discover_ollama: bool = False,
    http_client: httpx.AsyncClient | None = None,
    show_all: bool = False,
  ) -> list[ModelInfo]:
    """
    Asynchronously resolves all available processors (`SQL [no model]`, `gemma-4-sql`, discovered Ollama models, and `any-llm` models).

    Args:
        admin_settings (AdminSettingsResponse | None): Optional admin configuration.
        include_sql (bool): Whether to include the `SQL [no model]` processor option.
        discover_ollama (bool): Whether to dynamically query Ollama `/api/tags`.
        http_client (httpx.AsyncClient | None): Optional HTTP client for Ollama discovery.
        show_all (bool): Whether to include unconfigured/unavailable models with non-connected status.

    Returns:
        list[ModelInfo]: Ordered list of selectable processors/models.
    """
    discovered: list[ModelInfo] | None = None
    if discover_ollama:
      ollama_base = admin_settings.ollama_api_base if admin_settings else None
      disc_res = await self.discover_ollama_models_result(ollama_api_base=ollama_base, http_client=http_client)
      discovered = disc_res.value if isinstance(disc_res, Ok) else []
    models = self.get_available_models(
      admin_settings=admin_settings,
      include_sql=include_sql,
      discovered_ollama=discovered,
      show_all=show_all,
    )
    gemma4_explicitly_enabled = bool(settings.GEMMA4_SQL_ENABLED) or bool(
      admin_settings
      and admin_settings.gemma4_sql_enabled
      and include_sql
      and (
        not discover_ollama
        or show_all
        or bool(admin_settings.gemma4_sql_api_base)
        or any("gemma4sql" in c.lower() for c in (admin_settings.configured_models or []))
      )
    )
    if gemma4_explicitly_enabled and all(m.processor_type != "GEMMA_4_SQL" for m in models):
      gemma_info = build_gemma4_sql_model_info(admin_settings)
      if (gemma_info.status == "connected" or show_all) and (
        show_all
        or not (admin_settings and admin_settings.visible_models)
        or gemma_info.id in admin_settings.visible_models
      ):
        models.append(gemma_info)
    return models

  async def _try_lightweight_ollama_fallback(
    self,
    client: LLMProviderClientProtocol | AnyLLM | Gemma4SqlProvider,
    failed_model_name: str,
    messages: list[dict[str, str]],
    temperature: float,
    max_tokens: int,
    stop: list[str] | None,
    admin_settings: AdminSettingsResponse | None,
    allow_gemma4_fallback: bool = False,
  ) -> str | None:
    """
    Delegates lightweight Ollama fallback completion retry to `OllamaAdapter`.

    Args:
        client (LLMProviderClientProtocol | AnyLLM | Gemma4SqlProvider): Active provider client.
        failed_model_name (str): Original model tag that raised an exception.
        messages (list[dict[str, str]]): OpenAI-formatted messages.
        temperature (float): Sampling temperature.
        max_tokens (int): Maximum completion tokens.
        stop (list[str] | None): Optional stop sequences.
        admin_settings (AdminSettingsResponse | None): Optional admin settings containing `ollama_api_base`.
        allow_gemma4_fallback (bool): Whether to fall back to `Gemma4SqlProvider` when all Ollama candidates fail.

    Returns:
        str | None: Trimmed completion content from a fallback model, or `None` if unavailable/failed.
    """
    return await OllamaAdapter.try_lightweight_ollama_fallback(
      client=client,
      failed_model_name=failed_model_name,
      messages=messages,
      temperature=temperature,
      max_tokens=max_tokens,
      stop=stop,
      admin_settings=admin_settings,
      discover_fn=lambda base: self.discover_ollama_models_result(ollama_api_base=base),
      runner_fn=run_in_threadpool,
      allow_gemma4_fallback=allow_gemma4_fallback,
    )

  async def _execute_provider_completion(
    self,
    combatant: SwarmCombatantDict,
    messages: list[dict[str, str]],
    temperature: float,
    max_tokens: int,
    stop: list[str] | None,
    admin_settings: AdminSettingsResponse | None = None,
  ) -> ArenaResponse:
    """
    Delegates single-combatant completion execution and error classification to `ArenaDispatcher`.

    Args:
        combatant (SwarmCombatantDict): Target combatant configuration.
        messages (list[dict[str, str]]): OpenAI-formatted messages.
        temperature (float): Sampling temperature.
        max_tokens (int): Maximum completion tokens.
        stop (list[str] | None): Optional stop sequences.
        admin_settings (AdminSettingsResponse | None): Optional admin settings override.

    Returns:
        ArenaResponse: Standardized provider response with latency and classified error telemetry.
    """
    return await ArenaDispatcher.execute_provider_completion(
      combatant=combatant,
      messages=messages,
      temperature=temperature,
      max_tokens=max_tokens,
      stop=stop,
      fallback_handler=self._try_lightweight_ollama_fallback,
      admin_settings=admin_settings,
      runner_fn=run_in_threadpool,
      error_classifier=classify_llm_error,
    )

  async def _generate_single(
    self,
    combatant: SwarmCombatantDict,
    messages: list[dict[str, str]],
    temperature: float,
    max_tokens: int,
    stop: list[str] | None,
    admin_settings: AdminSettingsResponse | None = None,
  ) -> ArenaResponse:
    """
    Serializes local Ollama / `llama-server` requests via `self._local_semaphore` and

    executes `_execute_provider_completion`.

    Args:
        combatant (SwarmCombatantDict): Target combatant configuration.
        messages (list[dict[str, str]]): OpenAI-formatted messages.
        temperature (float): Sampling temperature.
        max_tokens (int): Maximum completion tokens.
        stop (list[str] | None): Optional stop sequences.
        admin_settings (AdminSettingsResponse | None): Optional admin settings override.

    Returns:
        ArenaResponse: Standardized provider response with latency and error telemetry.
    """
    is_local_ollama = bool(combatant.get("is_local")) and combatant.get("provider") in {"ollama", "openai", "llamacpp"}
    if is_local_ollama:
      async with self._local_semaphore:
        return await self._execute_provider_completion(combatant, messages, temperature, max_tokens, stop, admin_settings)
    return await self._execute_provider_completion(combatant, messages, temperature, max_tokens, stop, admin_settings)

  def _build_dynamic_combatant(
    self,
    model_spec: str,
    admin_settings: AdminSettingsResponse | None = None,
  ) -> SwarmCombatantDict | None:
    """
    Delegates on-demand `SwarmCombatantDict` construction to `ArenaDispatcher`.

    Args:
        model_spec (str): Target model identifier (`provider:model` or `provider/model`).
        admin_settings (AdminSettingsResponse | None): Optional admin settings.

    Returns:
        SwarmCombatantDict | None: On-demand combatant dictionary, or `None` if unparseable.
    """
    return ArenaDispatcher.build_dynamic_combatant(
      model_spec=model_spec,
      timeout=self.timeout,
      admin_settings=admin_settings,
      create_fn=AnyLLM.create,
    )

  async def generate_arena_competition_result(
    self,
    messages: list[dict[str, str]],
    temperature: float = 0.0,
    max_tokens: int = 512,
    stop: list[str] | None = None,
    target_model_ids: list[str] | None = None,
    admin_settings: AdminSettingsResponse | None = None,
  ) -> AppResult[list[ArenaResponse]]:
    """
    Broadcasts `messages` to all configured LLMs concurrently via `ArenaDispatcher`.

    Args:
        messages (list[dict[str, str]]): OpenAI-format history.
        temperature (float): Determinism factor.
        max_tokens (int): Length limit.
        stop (list[str] | None): Stop sequences.
        target_model_ids (list[str] | None): Optional list of specific model IDs to query.
        admin_settings (AdminSettingsResponse | None): Optional administrative settings.

    Returns:
        AppResult[list[ArenaResponse]]: `Ok(results)` from active models, or `Err(AppError)` when `swarm` is empty.
    """
    return await ArenaDispatcher.generate_arena_competition_result(
      swarm=self.swarm,
      messages=messages,
      temperature=temperature,
      max_tokens=max_tokens,
      stop=stop,
      target_model_ids=target_model_ids,
      admin_settings=admin_settings,
      build_dynamic_fn=self._build_dynamic_combatant,
      generate_single_fn=self._generate_single,
    )

  async def generate_arena_competition(
    self,
    messages: list[dict[str, str]],
    temperature: float = 0.0,
    max_tokens: int = 512,
    stop: list[str] | None = None,
    target_model_ids: list[str] | None = None,
    admin_settings: AdminSettingsResponse | None = None,
  ) -> list[ArenaResponse]:
    """
    Broadcasts the prompt to all configured LLMs concurrently.

    Args:
        messages (list[dict[str, str]]): OpenAI-format history.
        temperature (float): Determinism factor.
        max_tokens (int): Length limit.
        stop (list[str] | None): Stop sequences.
        target_model_ids (list[str] | None): Optional list of specific model IDs to query.
        admin_settings (AdminSettingsResponse | None): Optional administrative settings.

    Returns:
        list[ArenaResponse]: A list of results from every active model, including errors.

    Raises:
        RuntimeError: When `self.swarm` is empty.
    """
    res = await self.generate_arena_competition_result(
      messages=messages,
      temperature=temperature,
      max_tokens=max_tokens,
      stop=stop,
      target_model_ids=target_model_ids,
      admin_settings=admin_settings,
    )
    if isinstance(res, Ok):
      return res.value
    raise RuntimeError(res.error.message)

  def _select_stream_combatant(
    self,
    model_id: str | None,
    admin_settings: AdminSettingsResponse | None = None,
  ) -> SwarmCombatantDict:
    """
    Selects the target combatant dictionary for streaming via `TokenStreamer`.

    Args:
        model_id (str | None): Optional model ID to match.
        admin_settings (AdminSettingsResponse | None): Optional admin settings for dynamic combatant construction.

    Returns:
        SwarmCombatantDict: Selected combatant dictionary from `self.swarm` or dynamically built.
    """
    return TokenStreamer.select_stream_combatant(
      swarm=self.swarm,
      model_id=model_id,
      admin_settings=admin_settings,
      build_dynamic_fn=self._build_dynamic_combatant,
    )

  async def _stream_from_live_result(
    self,
    stream_result: StreamableCompletionResult,
  ) -> AsyncGenerator[str, None]:
    """
    Yields token deltas from an `any-llm` completion result via `TokenStreamer`.

    Args:
        stream_result (StreamableCompletionResult):
            Raw stream object returned by `client.completion(..., stream=True)`.

    Yields:
        str: Token delta strings.
    """
    async for token in TokenStreamer.stream_from_live_result(stream_result):
      yield token

  async def stream_tokens(
    self,
    messages: list[dict[str, str]],
    model_id: str | None = None,
    temperature: float = 0.7,
    max_tokens: int = 1000,
    admin_settings: AdminSettingsResponse | None = None,
  ) -> AsyncGenerator[str, None]:
    """
    Streams tokens incrementally from the selected model via `TokenStreamer`.

    Args:
        messages (list[dict[str, str]]): List of message dictionaries representing conversation history.
        model_id (str | None): Optional specific model identifier to target.
        temperature (float): Sampling temperature for generation.
        max_tokens (int): Maximum tokens to generate.
        admin_settings (AdminSettingsResponse | None): Admin settings for API key and model visibility overrides.

    Yields:
        str: Incremental token strings.
    """
    async for token in TokenStreamer.stream_tokens(
      swarm=self.swarm,
      messages=messages,
      model_id=model_id,
      temperature=temperature,
      max_tokens=max_tokens,
      admin_settings=admin_settings,
      select_combatant_fn=self._select_stream_combatant,
      generate_single_fn=self._generate_single,
      stream_live_fn=self._stream_from_live_result,
      runner_fn=run_in_threadpool,
      error_classifier=classify_llm_error,
    ):
      yield token


llm_client = LLMArenaClient()


__all__ = [
  "SQL_NO_MODEL_INFO",
  "ArenaResponse",
  "CompletionChunkProtocol",
  "CompletionDeltaProtocol",
  "CompletionMessageChoiceProtocol",
  "CompletionMessageProtocol",
  "CompletionStreamChoiceProtocol",
  "CompletionTextChoiceProtocol",
  "FallbackMockProvider",
  "Gemma4SqlProvider",
  "LLMArenaClient",
  "LLMProviderClientProtocol",
  "StreamChunkProtocol",
  "StreamQueueItem",
  "StreamableCompletionResult",
  "SwarmCombatantDict",
  "_compact_messages_for_local_ollama",
  "_extract_chunk_delta",
  "_extract_completion_content",
  "_fallback_ollama_sort_key",
  "_infer_processor_type",
  "_normalize_ollama_root_url",
  "_parse_configured_model_entry",
  "_pump_stream_to_queue",
  "httpx",
  "llm_client",
  "pad_arena_responses",
]
