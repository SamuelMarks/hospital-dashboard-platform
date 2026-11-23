"""
Anthropic Claude Provider Adapter Module.

Specializes client construction and `ANTHROPIC_API_KEY` resolution for Anthropic
Claude models (`claude-3-5-sonnet`, `claude-3-7-sonnet`, `claude-3-haiku`).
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


class AnthropicAdapter:
  """Provider adapter for Anthropic Claude chat completion endpoints."""

  @staticmethod
  def create_client(
    keys: Mapping[str, str],
    config_api_key: str | None = None,
    api_base: str | None = None,
    timeout: int = 60,
    create_fn: AnyLlmCreateFn = AnyLLM.create,
  ) -> LLMProviderClientProtocol | AnyLLM:
    """
    Creates an Anthropic `any-llm` client with resolved `ANTHROPIC_API_KEY`.

    Args:
        keys (Mapping[str, str]): Admin override API keys mapping.
        config_api_key (str | None): Optional default API key from swarm configuration.
        api_base (str | None): Optional custom Anthropic proxy base URL.
        timeout (int): Request timeout in seconds.
        create_fn (AnyLlmCreateFn): `AnyLLM.create` factory callable.

    Returns:
        LLMProviderClientProtocol | AnyLLM: Initialized Anthropic provider client.
    """
    resolved_key = resolve_provider_api_key(
      "anthropic", "anthropic", keys, config_api_key
    ) or settings.get_provider_api_key("anthropic")
    cleaned_base = api_base.strip().rstrip("/") if api_base and api_base.strip() else None
    return AnyLlmAdapter.create_client(
      provider="anthropic",
      api_key=resolved_key,
      api_base=cleaned_base,
      timeout=timeout,
      create_fn=create_fn,
    )


__all__ = [
  "AnthropicAdapter",
]
