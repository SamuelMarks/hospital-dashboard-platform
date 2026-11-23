"""
Local Ollama Provider Adapter & CPU KV-Cache Compaction Module.

Encapsulates local Ollama OpenAI-compatible `/v1` client creation, CPU-safe
2048-token system prompt compaction, tag alias normalization, and ordered
lightweight model fallback recovery (`llama3.2:1b`, `phi4-mini`, `gemma:2b`).
"""

from __future__ import annotations

import asyncio
from collections.abc import Awaitable, Callable
import logging

from any_llm import AnyLLM
import httpx
from starlette.concurrency import run_in_threadpool

from app.core.result import AppResult, Ok
from app.schemas.ai import ModelInfo
from app.services.llm.any_llm_adapter import (
  AnyLlmAdapter,
  AnyLlmCreateFn,
  LLMProviderClientProtocol,
  SwarmCombatantDict,
  ThreadpoolRunnerFn,
  extract_completion_content,
)
from app.services.llm.discovery import (
  _normalize_ollama_root_url,
  normalize_ollama_tag_key,
  resolve_ollama_model_alias,
)
from app.services.llm.gemma4_sql_provider import Gemma4SqlProvider
from typing import TYPE_CHECKING

if TYPE_CHECKING:
  from app.schemas.admin import AdminSettingsResponse

logger = logging.getLogger(__name__)

LOCAL_OLLAMA_MAX_SYSTEM_CHARS: int = 1200
LOCAL_OLLAMA_MAX_TOKENS: int = 512

FALLBACK_OLLAMA_PRIORITY: tuple[str, ...] = (
  "llama3.2:1b",
  "phi4-mini",
  "qwen2.5-coder:1.5b",
  "qwen2.5:0.5b",
  "qwen2.5:1.5b",
  "gemma:2b",
  "llama3.2:3b",
  "qwen2.5:3b",
)

type DiscoverOllamaFn = Callable[[str | None], Awaitable[AppResult[list[ModelInfo]]]]


def fallback_ollama_sort_key(tag: str) -> tuple[int, int, str]:
  """
  Computes a deterministic sort key ordering lightweight CPU-safe Ollama fallback tags

  (`llama3.2:1b`, `phi4-mini`, `qwen2.5-coder:1.5b`, etc.) ahead of larger models.

  Args:
      tag (str): Candidate Ollama model tag.

  Returns:
      tuple[int, int, str]: Sort key `(tier, priority_index, normalized_tag)`.
  """
  norm = normalize_ollama_tag_key(tag)
  if norm in FALLBACK_OLLAMA_PRIORITY:
    return (0, FALLBACK_OLLAMA_PRIORITY.index(norm), norm)
  return (1, 0, norm)


def compact_messages_for_local_ollama(messages: list[dict[str, str]]) -> list[dict[str, str]]:
  """
  Compacts overly long system schema prompts so local CPU Ollama runners (`gemma:2b`, `llama3.2:1b`, `phi4-mini`)

  do not exceed the 2048-token KV cache window on CPU-only nodes, while preserving explicit
  table-to-column ownership for `patients`, `visits`, and `hospital_data`.

  Args:
      messages (list[dict[str, str]]): OpenAI-formatted conversation messages.

  Returns:
      list[dict[str, str]]: Conversation messages with oversized system prompts bounded.
  """
  compacted: list[dict[str, str]] = []
  for msg in messages:
    role = msg.get("role", "")
    content = msg.get("content", "")
    if role == "system" and len(content) > LOCAL_OLLAMA_MAX_SYSTEM_CHARS:
      nl = chr(10)
      compacted.append(
        {
          **msg,
          "content": (
            f"{content[:LOCAL_OLLAMA_MAX_SYSTEM_CHARS]}{nl}"
            "-- [Schema compacted for local CPU context window; primary tables: "
            "hospital_data(patient_id, visit_id, Clinical_Service, Hospital_Service, Location, LOS_Days, Length_of_Stay, age, sex, treatment_group, severe_hypoglycemia_events, dka_events, hba1c, time_in_range), "
            "patients(patient_id, age, sex, gender, treatment_group, severe_hypoglycemia_events, dka_events, hba1c, time_in_range, Clinical_Service, Location, LOS_Days), "
            "visits(visit_id, patient_id, admission_date, discharge_date, insurance_provider, Clinical_Service, Location, LOS_Days, age, treatment_group, severe_hypoglycemia_events), "
            "Synthetic_hospital_data_transfers]"
          ),
        }
      )
    else:
      compacted.append(msg)
  return compacted


def is_local_ollama_combatant(combatant: SwarmCombatantDict) -> bool:
  """
  Determines whether `combatant` executes against a local Ollama OpenAI-compatible runner.

  Args:
      combatant (SwarmCombatantDict): Active swarm combatant dictionary.

  Returns:
      bool: True if the combatant targets local Ollama.
  """
  provider = str(combatant["provider"])
  return provider == "ollama" or (bool(combatant.get("is_local")) and provider in {"ollama", "openai"})


class OllamaAdapter:
  """Provider adapter for local Ollama `/v1` inference and lightweight CPU fallback retry."""

  @staticmethod
  def create_client(
    ollama_api_base: str | None = None,
    explicit_api_base: str | None = None,
    timeout: int = 60,
    create_fn: AnyLlmCreateFn = AnyLLM.create,
  ) -> LLMProviderClientProtocol | AnyLLM:
    """
    Creates an OpenAI-compatible `any-llm` client targeting the local Ollama `/v1` server.

    Args:
        ollama_api_base (str | None): Optional Ollama server base URL from admin settings.
        explicit_api_base (str | None): Optional pre-normalized `/v1` base URL from swarm config.
        timeout (int): Request timeout in seconds.
        create_fn (AnyLlmCreateFn): `AnyLLM.create` factory callable.

    Returns:
        LLMProviderClientProtocol | AnyLLM: Initialized Ollama OpenAI-compatible client.
    """
    resolved_base = explicit_api_base if explicit_api_base else f"{_normalize_ollama_root_url(ollama_api_base)}/v1"
    return AnyLlmAdapter.create_client(
      provider="openai",
      api_key="ollama",
      api_base=resolved_base,
      timeout=timeout,
      create_fn=create_fn,
    )

  @staticmethod
  def prepare_request(
    raw_model_name: str,
    messages: list[dict[str, str]],
    max_tokens: int,
    is_local_ollama: bool,
  ) -> tuple[str, list[dict[str, str]], int]:
    """
    Normalizes the target model tag, compacts oversized system messages, and bounds `max_tokens`

    for local Ollama runners.

    Args:
        raw_model_name (str): Raw configured model name.
        messages (list[dict[str, str]]): OpenAI-formatted conversation messages.
        max_tokens (int): Requested completion token limit.
        is_local_ollama (bool): Whether the combatant is a local Ollama runner.

    Returns:
        tuple[str, list[dict[str, str]], int]: `(target_model_name, effective_messages, effective_max_tokens)`.
    """
    if not is_local_ollama:
      return raw_model_name, messages, max_tokens
    return (
      resolve_ollama_model_alias(raw_model_name),
      compact_messages_for_local_ollama(messages),
      min(max_tokens, LOCAL_OLLAMA_MAX_TOKENS),
    )

  @staticmethod
  async def try_lightweight_ollama_fallback(
    client: LLMProviderClientProtocol | AnyLLM | Gemma4SqlProvider,
    failed_model_name: str,
    messages: list[dict[str, str]],
    temperature: float,
    max_tokens: int,
    stop: list[str] | None,
    admin_settings: AdminSettingsResponse | None,
    discover_fn: DiscoverOllamaFn,
    runner_fn: ThreadpoolRunnerFn = run_in_threadpool,
    allow_gemma4_fallback: bool = False,
  ) -> str | None:
    """
    Attempts fallback completions across discovered lightweight Ollama models

    (`llama3.2:1b`, `phi4-mini`, `qwen2.5-coder:1.5b`, etc.) when a requested local Ollama
    model fails, and optionally falls back to `Gemma4SqlProvider` in-process synthesis.

    Args:
        client (LLMProviderClientProtocol | AnyLLM | Gemma4SqlProvider): Active provider client.
        failed_model_name (str): Original model tag that raised an exception.
        messages (list[dict[str, str]]): OpenAI-formatted messages.
        temperature (float): Sampling temperature.
        max_tokens (int): Maximum completion tokens.
        stop (list[str] | None): Optional stop sequences.
        admin_settings (AdminSettingsResponse | None): Optional admin settings containing `ollama_api_base`.
        discover_fn (DiscoverOllamaFn): Async Ollama `/api/tags` discovery callable.
        runner_fn (ThreadpoolRunnerFn): Async threadpool executor callable.
        allow_gemma4_fallback (bool): Whether to fall back to `Gemma4SqlProvider` when all Ollama candidates fail.

    Returns:
        str | None: Trimmed completion content from a fallback model, or `None` if unavailable/failed.
    """
    ollama_base = admin_settings.ollama_api_base if admin_settings else None
    disc_res = await discover_fn(ollama_base)
    candidate_tags: list[str] = []
    if isinstance(disc_res, Ok) and disc_res.value:
      for candidate in disc_res.value:
        cand_tag = candidate.id.removeprefix("ollama:").removeprefix("ollama/")
        if (
          cand_tag != failed_model_name
          and normalize_ollama_tag_key(cand_tag) != normalize_ollama_tag_key(failed_model_name)
          and cand_tag not in candidate_tags
        ):
          candidate_tags.append(cand_tag)
      candidate_tags.sort(key=fallback_ollama_sort_key)

    compacted_messages = compact_messages_for_local_ollama(messages)
    bounded_max_tokens = min(max_tokens, LOCAL_OLLAMA_MAX_TOKENS)

    if candidate_tags:
      await asyncio.sleep(0.25)

    for fallback_tag in candidate_tags:
      try:
        fallback_resp = await AnyLlmAdapter.invoke_completion(
          client=client,
          model=fallback_tag,
          messages=compacted_messages,
          temperature=temperature,
          max_tokens=bounded_max_tokens,
          stop=stop,
          runner_fn=runner_fn,
        )
        extracted_fb = extract_completion_content(fallback_resp)
        if isinstance(extracted_fb, Ok):
          return extracted_fb.value
      except (httpx.HTTPError, OSError, RuntimeError, ValueError, TypeError, KeyError) as fallback_exc:
        logger.warning(f"Lightweight Ollama fallback '{fallback_tag}' also failed: {fallback_exc}")

    if allow_gemma4_fallback:
      return Gemma4SqlProvider(model_name=failed_model_name).generate_sql_response(messages)
    return None


__all__ = [
  "FALLBACK_OLLAMA_PRIORITY",
  "LOCAL_OLLAMA_MAX_SYSTEM_CHARS",
  "LOCAL_OLLAMA_MAX_TOKENS",
  "DiscoverOllamaFn",
  "OllamaAdapter",
  "compact_messages_for_local_ollama",
  "fallback_ollama_sort_key",
  "is_local_ollama_combatant",
]
