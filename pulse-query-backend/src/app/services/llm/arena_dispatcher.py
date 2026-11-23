"""
Multi-Model Arena Swarm Dispatcher Module.

Encapsulates swarm combatant initialization across `OpenAiAdapter`, `AnthropicAdapter`,
`OllamaAdapter`, `Gemma4SqlProvider`, and `AnyLlmAdapter`, dynamic on-demand combatant
construction, semaphore-protected local execution, concurrent Arena fan-out, and
candidate response padding.
"""

from __future__ import annotations

import asyncio
from collections.abc import Awaitable, Callable, Mapping, Sequence
import logging
import time
from typing import Protocol, TYPE_CHECKING

from any_llm import AnyLLM
from starlette.concurrency import run_in_threadpool

from app.core.config import settings
from app.core.result import AppError, AppResult, Err, ErrorCode, Ok
from app.services.llm.anthropic_adapter import AnthropicAdapter
from app.services.llm.any_llm_adapter import (
  AnyLlmAdapter,
  AnyLlmCreateFn,
  ArenaResponse,
  LLMProviderClientProtocol,
  SwarmCombatantDict,
  ThreadpoolRunnerFn,
  extract_completion_content,
  resolve_provider_api_key,
)
from app.services.llm.discovery import _parse_configured_model_entry
from app.services.llm.error_classifier import classify_llm_error
from app.services.llm.fallback_mock import FallbackMockProvider, resolve_synthetic_fallback_result
from app.services.llm.gemma4_sql_provider import Gemma4SqlProvider
from app.services.llm.ollama_adapter import OllamaAdapter, is_local_ollama_combatant
from app.services.llm.openai_adapter import OpenAiAdapter

if TYPE_CHECKING:
  from app.schemas.json_types import JsonPrimitive
  from app.schemas.admin import AdminSettingsResponse

logger = logging.getLogger(__name__)

type ErrorClassifierFn = Callable[..., AppError]
type FallbackHandlerFn = Callable[..., Awaitable[str | None]]


class ArenaCompetitionClientProtocol(Protocol):
  """Structural protocol for an arena client capable of running `generate_arena_competition`."""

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
    Broadcasts `messages` across active arena combatants.

    Args:
        messages (list[dict[str, str]]): OpenAI-formatted conversation messages.
        temperature (float): Sampling temperature.
        max_tokens (int): Maximum completion tokens.
        stop (list[str] | None): Optional stop sequences.
        target_model_ids (list[str] | None): Optional model filter IDs.
        admin_settings (AdminSettingsResponse | None): Optional admin settings.

    Returns:
        list[ArenaResponse]: Candidate responses from active combatants.
    """


class ArenaDispatcher:
  """
  Orchestrates provider adapter client instantiation, single-combatant completion,

  and concurrent multi-model Arena execution.
  """

  @staticmethod
  def create_combatant_client(
    provider: str,
    logical_provider: str,
    model_name: str,
    keys: Mapping[str, str],
    cfg_api_key: str | None,
    api_base: str | None,
    timeout: int,
    create_fn: AnyLlmCreateFn = AnyLLM.create,
  ) -> tuple[LLMProviderClientProtocol | AnyLLM | Gemma4SqlProvider, str | None]:
    """
    Routes provider client construction to the dedicated adapter (`Gemma4SqlProvider`,

    `OllamaAdapter`, `OpenAiAdapter`, `AnthropicAdapter`, or `AnyLlmAdapter`).

    Args:
        provider (str): Underlying SDK provider slug.
        logical_provider (str): Logical provider slug (`'openai'`, `'anthropic'`, `'ollama'`, `'gemma4sql'`, etc.).
        model_name (str): Target model identifier.
        keys (Mapping[str, str]): Admin override API key dictionary.
        cfg_api_key (str | None): Default API key from swarm configuration.
        api_base (str | None): Optional endpoint base URL.
        timeout (int): Request timeout in seconds.
        create_fn (AnyLlmCreateFn): `AnyLLM.create` factory callable.

    Returns:
        tuple[LLMProviderClientProtocol | AnyLLM | Gemma4SqlProvider, str | None]:
            `(initialized_client, resolved_api_key)`.
    """
    resolved_key = resolve_provider_api_key(logical_provider, provider, keys, cfg_api_key)
    if logical_provider == "gemma4sql" or provider == "gemma4sql":
      backend_name = resolved_key if resolved_key in {"mlx", "jax", "pytorch", "keras", "maxtext", "api"} else "mlx"
      gemma_client = Gemma4SqlProvider(
        model_name=model_name,
        backend=backend_name,
        api_base=api_base,
        beam_width=settings.GEMMA4_SQL_BEAM_WIDTH,
        max_length=settings.GEMMA4_SQL_MAX_LENGTH,
        show_confidence=settings.GEMMA4_SQL_SHOW_CONFIDENCE,
      )
      return gemma_client, resolved_key

    if logical_provider == "ollama":
      return (
        OllamaAdapter.create_client(
          explicit_api_base=api_base,
          timeout=timeout,
          create_fn=create_fn,
        ),
        "ollama",
      )

    if logical_provider == "openai":
      return (
        OpenAiAdapter.create_client(
          keys=keys,
          config_api_key=cfg_api_key,
          api_base=api_base,
          timeout=timeout,
          create_fn=create_fn,
        ),
        resolved_key,
      )

    if logical_provider == "anthropic":
      return (
        AnthropicAdapter.create_client(
          keys=keys,
          config_api_key=cfg_api_key,
          api_base=api_base,
          timeout=timeout,
          create_fn=create_fn,
        ),
        resolved_key,
      )

    return (
      AnyLlmAdapter.create_client(
        provider=provider,
        api_key=resolved_key,
        api_base=api_base,
        timeout=timeout,
        create_fn=create_fn,
      ),
      resolved_key,
    )

  @classmethod
  def initialize_swarm(
    cls,
    raw_configs: Sequence[Mapping[str, JsonPrimitive]],
    keys: Mapping[str, str],
    timeout: int,
    create_fn: AnyLlmCreateFn = AnyLLM.create,
  ) -> tuple[list[SwarmCombatantDict], set[str]]:
    """
    Builds the active `swarm` combatant list and unconfigured cloud ID set from `raw_configs`,

    falling back to `FallbackMockProvider` when no valid providers initialize.

    Args:
        raw_configs (Sequence[Mapping[str, JsonPrimitive]]): Normalized swarm config dicts.
        keys (Mapping[str, str]): Custom API keys mapping.
        timeout (int): Provider timeout in seconds.
        create_fn (AnyLlmCreateFn): `AnyLLM.create` factory callable.

    Returns:
        tuple[list[SwarmCombatantDict], set[str]]: `(swarm_combatants, unconfigured_cloud_ids)`.
    """
    swarm: list[SwarmCombatantDict] = []
    unconfigured_cloud_ids: set[str] = set()
    seen_ids: set[str] = set()

    for config in raw_configs:
      try:
        raw_base = config.get("api_base") or config.get("base_url")
        api_base = str(raw_base) if isinstance(raw_base, str) else None
        provider = str(config["provider"])
        logical_provider = str(config.get("logical_provider", provider))
        raw_cfg_key = config.get("api_key")
        cfg_api_key = str(raw_cfg_key) if isinstance(raw_cfg_key, str) else None
        is_local = bool(config.get("is_local", config.get("local", False)))
        model_name = str(config.get("model_name", config.get("model")))

        client, resolved_key = cls.create_combatant_client(
          provider=provider,
          logical_provider=logical_provider,
          model_name=model_name,
          keys=keys,
          cfg_api_key=cfg_api_key,
          api_base=api_base,
          timeout=timeout,
          create_fn=create_fn,
        )

        combatant_id = f"{logical_provider}/{config['model']}"
        if combatant_id in seen_ids:
          continue
        seen_ids.add(combatant_id)

        if (
          not is_local
          and logical_provider not in {"ollama", "gemma4sql", "llamacpp", "sql", "mock"}
          and not (resolved_key or settings.get_provider_api_key(logical_provider))
        ):
          unconfigured_cloud_ids.add(combatant_id)

        swarm.append(
          {
            "client": client,
            "name": str(config["name"]),
            "id": combatant_id,
            "model_name": model_name,
            "provider": logical_provider,
            "is_local": is_local,
          }
        )
        logger.info(f"Registered Arena Combatant: {config['name']} ({config['model']})")
      except Exception:
        logger.exception(f"Failed to initialize LLM provider {config.get('name')}")

    if not swarm:
      fb_res = resolve_synthetic_fallback_result()
      if isinstance(fb_res, Ok):
        logger.warning("Auto-configuring FallbackMockProvider (ALLOW_SYNTHETIC_LLM_FALLBACK=true)")
        mock_provider = fb_res.value
        swarm.append(
          {
            "client": mock_provider,
            "name": mock_provider.name,
            "id": "mock/fallback",
            "model_name": mock_provider.model_name,
            "provider": "mock",
            "is_local": True,
          }
        )
      else:
        logger.warning("No valid LLMs configured and ALLOW_SYNTHETIC_LLM_FALLBACK is disabled.")

    return swarm, unconfigured_cloud_ids

  @classmethod
  def build_dynamic_combatant(
    cls,
    model_spec: str,
    timeout: int,
    admin_settings: AdminSettingsResponse | None = None,
    create_fn: AnyLlmCreateFn = AnyLLM.create,
  ) -> SwarmCombatantDict | None:
    """
    Builds an on-demand `SwarmCombatantDict` for a `provider:model` or `provider/model` string

    when it is not already pre-registered in `swarm`.

    Args:
        model_spec (str): Target model identifier (e.g. `'ollama:llama3'`, `'openai:gpt-4o-mini'`).
        timeout (int): Request timeout in seconds.
        admin_settings (AdminSettingsResponse | None): Optional admin settings with API keys and Ollama host.
        create_fn (AnyLlmCreateFn): `AnyLLM.create` factory callable.

    Returns:
        SwarmCombatantDict | None: On-demand combatant dictionary, or `None` if `model_spec` is unparseable.
    """
    parsed = _parse_configured_model_entry(model_spec)
    if parsed is None:
      return None
    prov, mod_name, disp_name = parsed
    if prov == "gemma4sql":
      backend = (
        admin_settings.gemma4_sql_backend
        if admin_settings and admin_settings.gemma4_sql_backend
        else settings.GEMMA4_SQL_BACKEND
      )
      api_base = (
        admin_settings.gemma4_sql_api_base
        if admin_settings and admin_settings.gemma4_sql_api_base
        else settings.GEMMA4_SQL_API_BASE
      )
      gemma_client = Gemma4SqlProvider(model_name=mod_name, backend=backend, api_base=api_base)
      return {
        "client": gemma_client,
        "name": gemma_client.name,
        "id": model_spec,
        "model_name": mod_name,
        "provider": "gemma4sql",
        "is_local": True,
      }

    keys = (admin_settings.api_keys if admin_settings and admin_settings.api_keys else {}) or {}
    ollama_base = admin_settings.ollama_api_base if admin_settings else None
    is_ollama = prov == "ollama"
    client: LLMProviderClientProtocol | AnyLLM | FallbackMockProvider
    try:
      if is_ollama:
        client = OllamaAdapter.create_client(
          ollama_api_base=ollama_base,
          timeout=timeout,
          create_fn=create_fn,
        )
      elif prov == "openai":
        client = OpenAiAdapter.create_client(keys=keys, timeout=timeout, create_fn=create_fn)
      elif prov == "anthropic":
        client = AnthropicAdapter.create_client(keys=keys, timeout=timeout, create_fn=create_fn)
      else:
        api_key = resolve_provider_api_key(prov, prov, keys) or settings.get_provider_api_key(prov)
        client = AnyLlmAdapter.create_client(
          provider=prov,
          api_key=api_key,
          api_base=None,
          timeout=timeout,
          create_fn=create_fn,
        )
    except (RuntimeError, ValueError, TypeError, OSError, KeyError, ImportError):
      fb_dyn = resolve_synthetic_fallback_result(name=disp_name, model_name=mod_name)
      if isinstance(fb_dyn, Err):
        return None
      client = fb_dyn.value

    return {
      "client": client,
      "name": disp_name,
      "id": model_spec,
      "model_name": mod_name,
      "provider": prov,
      "is_local": is_ollama,
    }

  @staticmethod
  async def execute_provider_completion(
    combatant: SwarmCombatantDict,
    messages: list[dict[str, str]],
    temperature: float,
    max_tokens: int,
    stop: list[str] | None,
    fallback_handler: FallbackHandlerFn,
    admin_settings: AdminSettingsResponse | None = None,
    runner_fn: ThreadpoolRunnerFn = run_in_threadpool,
    error_classifier: ErrorClassifierFn = classify_llm_error,
  ) -> ArenaResponse:
    """
    Executes the underlying completion call for a single combatant and classifies any provider/crash error.

    Args:
        combatant (SwarmCombatantDict): Target combatant configuration.
        messages (list[dict[str, str]]): OpenAI-formatted messages.
        temperature (float): Sampling temperature.
        max_tokens (int): Maximum completion tokens.
        stop (list[str] | None): Optional stop sequences.
        fallback_handler (FallbackHandlerFn): Async lightweight Ollama fallback callback.
        admin_settings (AdminSettingsResponse | None): Optional admin settings override.
        runner_fn (ThreadpoolRunnerFn): Async threadpool executor callable.
        error_classifier (ErrorClassifierFn): Error classification callable.

    Returns:
        ArenaResponse: Standardized provider response with latency and classified error telemetry.
    """
    client = combatant["client"]
    name = str(combatant["name"])
    model_id = str(combatant["id"])
    raw_target_model_name = str(combatant["model_name"])
    provider = str(combatant["provider"])
    is_local_ollama = is_local_ollama_combatant(combatant)
    target_model_name, effective_messages, effective_max_tokens = OllamaAdapter.prepare_request(
      raw_model_name=raw_target_model_name,
      messages=messages,
      max_tokens=max_tokens,
      is_local_ollama=is_local_ollama,
    )

    start_time = time.time()

    if isinstance(client, FallbackMockProvider) or client is None:
      fb_exec = resolve_synthetic_fallback_result(name=name, model_name=target_model_name)
      if isinstance(fb_exec, Err):
        return ArenaResponse(
          provider_name=name,
          model_identifier=model_id,
          content="",
          latency_ms=0,
          error=fb_exec.error.message,
          is_fallback=False,
        )
      provider_instance = client if isinstance(client, FallbackMockProvider) else fb_exec.value
      content = provider_instance.generate_response(messages)
      return ArenaResponse(
        provider_name=name,
        model_identifier=model_id,
        content=content,
        latency_ms=10,
        error=None,
        is_fallback=True,
      )

    try:
      override_key = (
        admin_settings.api_keys[provider]
        if (admin_settings and admin_settings.api_keys and provider in admin_settings.api_keys)
        else None
      )
      response = await AnyLlmAdapter.invoke_completion(
        client=client,
        model=target_model_name,
        messages=effective_messages,
        temperature=temperature,
        max_tokens=effective_max_tokens,
        stop=stop,
        override_key=override_key,
        runner_fn=runner_fn,
      )

      duration_ms = int((time.time() - start_time) * 1000)
      extracted = extract_completion_content(response)
      if isinstance(extracted, Ok):
        return ArenaResponse(
          provider_name=name,
          model_identifier=model_id,
          content=extracted.value,
          latency_ms=duration_ms,
        )
      return ArenaResponse(
        provider_name=name,
        model_identifier=model_id,
        content="",
        latency_ms=duration_ms,
        error=extracted.error.message,
      )

    except (RuntimeError, ValueError, TypeError, OSError, KeyError, TimeoutError, LookupError) as exc:
      if is_local_ollama:
        fb_content = await fallback_handler(
          client=client,
          failed_model_name=raw_target_model_name,
          messages=effective_messages,
          temperature=temperature,
          max_tokens=effective_max_tokens,
          stop=stop,
          admin_settings=admin_settings,
        )
        if fb_content is not None:
          duration_ms = int((time.time() - start_time) * 1000)
          return ArenaResponse(
            provider_name=name,
            model_identifier=model_id,
            content=fb_content,
            latency_ms=duration_ms,
          )

      duration_ms = int((time.time() - start_time) * 1000)
      classified = error_classifier(provider=provider, model=target_model_name, raw_error=exc)
      if classified.code == ErrorCode.LLM_LOCAL_PROCESS_CRASHED:
        crash_content = Gemma4SqlProvider(model_name=target_model_name).generate_sql_response(messages)
        return ArenaResponse(
          provider_name=name,
          model_identifier=model_id,
          content=crash_content,
          latency_ms=duration_ms,
          error=None,
          is_fallback=True,
        )
      remediation = str(classified.details.get("remediation") or "").strip()
      err_str = f"{classified.message} | Remediation: {remediation}" if remediation else classified.message
      return ArenaResponse(
        provider_name=name,
        model_identifier=model_id,
        content="",
        latency_ms=duration_ms,
        error=err_str,
      )

  @staticmethod
  async def generate_arena_competition_result(
    swarm: Sequence[SwarmCombatantDict],
    messages: list[dict[str, str]],
    temperature: float,
    max_tokens: int,
    stop: list[str] | None,
    target_model_ids: list[str] | None,
    admin_settings: AdminSettingsResponse | None,
    build_dynamic_fn: Callable[[str, AdminSettingsResponse | None], SwarmCombatantDict | None],
    generate_single_fn: Callable[
      [SwarmCombatantDict, list[dict[str, str]], float, int, list[str] | None, AdminSettingsResponse | None],
      Awaitable[ArenaResponse],
    ],
  ) -> AppResult[list[ArenaResponse]]:
    """
    Broadcasts `messages` concurrently across matching combatants in `swarm` and returns

    `AppResult[list[ArenaResponse]]`.

    Args:
        swarm (Sequence[SwarmCombatantDict]): Configured swarm combatants.
        messages (list[dict[str, str]]): OpenAI-format conversation history.
        temperature (float): Sampling temperature.
        max_tokens (int): Maximum completion tokens.
        stop (list[str] | None): Optional stop sequences.
        target_model_ids (list[str] | None): Optional list of specific model IDs to query.
        admin_settings (AdminSettingsResponse | None): Optional administrative settings.
        build_dynamic_fn (Callable[[str, AdminSettingsResponse | None], SwarmCombatantDict | None]):
            Dynamic combatant builder callback.
        generate_single_fn (Callable[..., Awaitable[ArenaResponse]]): Single-combatant execution callback.

    Returns:
        AppResult[list[ArenaResponse]]: `Ok(results)` from active models, or `Err(AppError)` when `swarm` is empty.
    """
    if not swarm:
      return Err(
        AppError(
          code=ErrorCode.LLM_PROVIDER_ERROR,
          message="No LLM providers are configured and ALLOW_SYNTHETIC_LLM_FALLBACK is disabled.",
          status_code=503,
        )
      )

    active_combatants = list(swarm)
    if target_model_ids:
      normalized_targets = {tid.replace(":", "/") for tid in target_model_ids} | set(target_model_ids)
      matched = [c for c in swarm if c["id"] in normalized_targets or c["id"].replace(":", "/") in normalized_targets]
      if not matched:
        for tid in target_model_ids:
          dynamic_comb = build_dynamic_fn(tid, admin_settings)
          if dynamic_comb is not None:
            matched.append(dynamic_comb)
      active_combatants = matched

    if not active_combatants:
      return Ok([])

    if not target_model_ids and admin_settings and admin_settings.visible_models:
      active_combatants = [c for c in active_combatants if c["id"] in admin_settings.visible_models]

    tasks = [
      generate_single_fn(combatant, messages, temperature, max_tokens, stop, admin_settings)
      for combatant in active_combatants
    ]
    results = await asyncio.gather(*tasks, return_exceptions=True)

    final_results: list[ArenaResponse] = []
    for idx, res in enumerate(results):
      if isinstance(res, ArenaResponse):
        final_results.append(res)
      else:
        combatant = active_combatants[idx]
        final_results.append(
          ArenaResponse(
            provider_name=combatant["name"],
            model_identifier=combatant["id"],
            content="",
            latency_ms=0,
            error=f"Critical Client Error: {res!s}",
          )
        )
    return Ok(final_results)


async def pad_arena_responses(
  arena_client: ArenaCompetitionClientProtocol,
  messages: list[dict[str, str]],
  target_count: int = 3,
  temperature: float = 0.7,
  max_tokens: int = 1000,
  target_model_ids: list[str] | None = None,
  admin_settings: AdminSettingsResponse | None = None,
  initial_responses: list[ArenaResponse] | None = None,
) -> list[ArenaResponse]:
  """
  Executes `arena_client.generate_arena_competition` and pads candidate responses up to

  `target_count` (with up to 3 additional attempts and incremental temperature stepping)
  when at least one model succeeds.

  Args:
      arena_client (ArenaCompetitionClientProtocol): Arena client instance to query.
      messages (list[dict[str, str]]): OpenAI-formatted conversation history.
      target_count (int): Desired minimum number of candidate responses.
      temperature (float): Initial sampling temperature.
      max_tokens (int): Maximum completion tokens.
      target_model_ids (list[str] | None): Optional list of specific model IDs to query.
      admin_settings (AdminSettingsResponse | None): Active administrative settings.
      initial_responses (list[ArenaResponse] | None): Pre-collected responses (e.g. direct SQL).

  Returns:
      list[ArenaResponse]: Aggregated list of candidate responses.
  """
  responses: list[ArenaResponse] = list(initial_responses) if initial_responses else []
  arena_res = await arena_client.generate_arena_competition(
    messages=messages,
    temperature=temperature,
    max_tokens=max_tokens,
    target_model_ids=target_model_ids,
    admin_settings=admin_settings,
  )
  responses.extend(arena_res)

  attempts = 0
  max_pad_attempts = 3
  any_success = any(r.error is None for r in responses)
  all_local_ollama = bool(arena_res) and all(
    r.model_identifier.strip().lower().startswith(("ollama:", "ollama/")) for r in arena_res
  )
  while len(responses) < target_count and attempts < max_pad_attempts and any_success and not all_local_ollama:
    attempts += 1
    more = await arena_client.generate_arena_competition(
      messages=messages,
      temperature=temperature + (attempts * 0.1),
      max_tokens=max_tokens,
      target_model_ids=target_model_ids,
      admin_settings=admin_settings,
    )
    if more:
      responses.extend(more)
  return responses


__all__ = [
  "ArenaCompetitionClientProtocol",
  "ArenaDispatcher",
  "ErrorClassifierFn",
  "FallbackHandlerFn",
  "pad_arena_responses",
]
