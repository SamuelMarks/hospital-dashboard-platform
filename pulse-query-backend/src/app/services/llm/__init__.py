"""
Sub-package containing LLM provider adapters (`OpenAiAdapter`, `AnthropicAdapter`,

`OllamaAdapter`, `AnyLlmAdapter`), `ArenaDispatcher`, `TokenStreamer`, `Gemma4SqlProvider`,
fallback mock providers, and local Ollama model discovery utilities.
"""

from app.services.llm.anthropic_adapter import AnthropicAdapter
from app.services.llm.any_llm_adapter import (
  AnyLlmAdapter,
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
  extract_completion_content,
  resolve_provider_api_key,
)
from app.services.llm.arena_dispatcher import ArenaDispatcher, pad_arena_responses
from app.services.llm.discovery import (
  SQL_NO_MODEL_INFO,
  _infer_processor_type,
  _normalize_ollama_root_url,
  _parse_configured_model_entry,
  assemble_available_models,
  discover_ollama_models_result,
)
from app.services.llm.fallback_mock import (
  FallbackMockProvider,
  build_streaming_error_fallback_sql,
  build_streaming_mock_sql_response,
)
from app.services.llm.ollama_adapter import (
  OllamaAdapter,
  compact_messages_for_local_ollama,
  fallback_ollama_sort_key,
  is_local_ollama_combatant,
)
from app.services.llm.openai_adapter import OpenAiAdapter
from app.services.llm.token_streamer import (
  StreamQueueItem,
  TokenStreamer,
  extract_chunk_delta,
  pump_stream_to_queue,
)

__all__ = [
  "SQL_NO_MODEL_INFO",
  "AnthropicAdapter",
  "AnyLlmAdapter",
  "ArenaDispatcher",
  "ArenaResponse",
  "CompletionChunkProtocol",
  "CompletionDeltaProtocol",
  "CompletionMessageChoiceProtocol",
  "CompletionMessageProtocol",
  "CompletionStreamChoiceProtocol",
  "CompletionTextChoiceProtocol",
  "FallbackMockProvider",
  "LLMProviderClientProtocol",
  "OllamaAdapter",
  "OpenAiAdapter",
  "StreamChunkProtocol",
  "StreamQueueItem",
  "StreamableCompletionResult",
  "SwarmCombatantDict",
  "TokenStreamer",
  "_infer_processor_type",
  "_normalize_ollama_root_url",
  "_parse_configured_model_entry",
  "assemble_available_models",
  "build_streaming_error_fallback_sql",
  "build_streaming_mock_sql_response",
  "compact_messages_for_local_ollama",
  "discover_ollama_models_result",
  "extract_chunk_delta",
  "extract_completion_content",
  "fallback_ollama_sort_key",
  "is_local_ollama_combatant",
  "pad_arena_responses",
  "pump_stream_to_queue",
  "resolve_provider_api_key",
]
