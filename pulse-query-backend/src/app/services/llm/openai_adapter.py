"""
OpenAI & OpenAI-Compatible Endpoint Provider Adapter Module.

Specializes client construction and API base/key resolution for OpenAI cloud
models (`gpt-4o`, `gpt-4o-mini`, `o3-mini`) and OpenAI-compatible local/proxy servers.
"""

from __future__ import annotations


from any_llm import AnyLLM

from app.core.config import settings
from app.services.llm.any_llm_adapter import (
  AnyLlmAdapter,
  AnyLlmCreateFn,
  LLMProviderClientProtocol,
  resolve_provider_api_key,
)
from typing import TYPE_CHECKING

if TYPE_CHECKING:
  from collections.abc import Mapping


class OpenAiAdapter:
  """Provider adapter for OpenAI cloud and OpenAI-compatible endpoints."""

  @staticmethod
  def create_client(
    keys: Mapping[str, str],
    config_api_key: str | None = None,
    api_base: str | None = None,
    timeout: int = 60,
    create_fn: AnyLlmCreateFn = AnyLLM.create,
  ) -> LLMProviderClientProtocol | AnyLLM:
    """
    Creates an OpenAI `any-llm` client with normalized `api_base` and resolved `OPENAI_API_KEY`.

    Args:
        keys (Mapping[str, str]): Admin override API keys mapping.
        config_api_key (str | None): Optional default API key from swarm configuration.
        api_base (str | None): Optional custom OpenAI-compatible base URL.
        timeout (int): Request timeout in seconds.
        create_fn (AnyLlmCreateFn): `AnyLLM.create` factory callable.

    Returns:
        LLMProviderClientProtocol | AnyLLM: Initialized OpenAI provider client.
    """
    resolved_key = resolve_provider_api_key("openai", "openai", keys, config_api_key) or settings.get_provider_api_key(
      "openai"
    )
    cleaned_base = api_base.strip().rstrip("/") if api_base and api_base.strip() else None
    return AnyLlmAdapter.create_client(
      provider="openai",
      api_key=resolved_key,
      api_base=cleaned_base,
      timeout=timeout,
      create_fn=create_fn,
    )


__all__ = [
  "OpenAiAdapter",
]
