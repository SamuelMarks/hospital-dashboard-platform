"""
Generic `any-llm` Provider Adapter & Structural Completion Protocols Module.

Defines typed structural protocols for `any-llm` / SDK completion chunks,
`SwarmCombatantDict`, `ArenaResponse`, API key resolution, and threadpool
completion invocation shared across provider-specific adapters.
"""

from __future__ import annotations

from collections.abc import AsyncIterable, Awaitable, Callable, Iterable, Mapping, Sequence
from typing import NamedTuple, Protocol, TypedDict, runtime_checkable, TYPE_CHECKING

from any_llm import AnyLLM
from starlette.concurrency import run_in_threadpool

from app.core.result import AppError, AppResult, Err, ErrorCode, Ok

if TYPE_CHECKING:
  from app.services.llm.gemma4_sql_provider import Gemma4SqlProvider
  from app.services.llm.fallback_mock import FallbackMockProvider


@runtime_checkable
class CompletionDeltaProtocol(Protocol):
  """Structural protocol representing a streaming completion delta with `content`."""

  @property
  def content(self) -> str | None:
    """
    Delta content token string or None.

    Returns:
        str | None: Streamed delta token text.
    """


@runtime_checkable
class CompletionMessageProtocol(Protocol):
  """Structural protocol representing a non-streaming completion message with `content`."""

  @property
  def content(self) -> str | None:
    """
    Message content string.

    Returns:
        str | None: Full completion text.
    """


@runtime_checkable
class CompletionStreamChoiceProtocol(Protocol):
  """Structural protocol representing a single streaming choice item with `delta`."""

  @property
  def delta(self) -> CompletionDeltaProtocol | None:
    """
    Streaming delta payload.

    Returns:
        CompletionDeltaProtocol | None: Delta object if present.
    """


@runtime_checkable
class CompletionTextChoiceProtocol(Protocol):
  """Structural protocol representing a legacy text-streaming choice item with `text`."""

  @property
  def text(self) -> str | None:
    """
    Legacy text completion delta.

    Returns:
        str | None: Streamed text fragment.
    """


@runtime_checkable
class CompletionMessageChoiceProtocol(Protocol):
  """Structural protocol representing a single non-streaming choice item with `message`."""

  @property
  def message(self) -> CompletionMessageProtocol:
    """
    Non-streaming completion message.

    Returns:
        CompletionMessageProtocol: Message payload.
    """


@runtime_checkable
class CompletionChunkProtocol(Protocol):
  """Structural protocol representing an `any-llm` streaming chunk or non-streaming completion response."""

  @property
  def choices(
    self,
  ) -> Sequence[CompletionStreamChoiceProtocol | CompletionTextChoiceProtocol | CompletionMessageChoiceProtocol]:
    """
    Sequence of completion choices.

    Returns:
        Sequence[CompletionStreamChoiceProtocol | CompletionTextChoiceProtocol | CompletionMessageChoiceProtocol]: Choice items.
    """


StreamChunkProtocol = CompletionChunkProtocol
"""Alias for `CompletionChunkProtocol` used by streaming consumers."""

type StreamableCompletionResult = (
  CompletionChunkProtocol | AsyncIterable[CompletionChunkProtocol] | Iterable[CompletionChunkProtocol]
)


class LLMProviderClientProtocol(Protocol):
  """Structural protocol representing an initialized `AnyLLM` or `Gemma4SqlProvider` client supporting `.completion(...)`."""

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
  ) -> StreamableCompletionResult:
    """
    Executes a synchronous or streaming chat completion request.

    Args:
        model (str): Target model identifier.
        messages (list[dict[str, str]]): OpenAI-formatted conversation messages.
        temperature (float): Sampling temperature.
        max_tokens (int): Maximum completion tokens.
        stop (list[str] | None): Optional stop sequences.
        stream (bool): Whether to return a streaming iterator.
        api_key (str | None): Optional API key override.

    Returns:
        StreamableCompletionResult: Completion response or chunk iterator.
    """


class SwarmCombatantDict(TypedDict):
  """
  Typed dictionary representing an active LLM combatant in `LLMArenaClient.swarm`.

  Attributes:
      client (LLMProviderClientProtocol | AnyLLM | Gemma4SqlProvider | FallbackMockProvider | None):
          Initialized provider client or `FallbackMockProvider`.
      name (str): Display name for the model.
      id (str): Unique tracking identifier (`provider/model`).
      model_name (str): Underlying model identifier passed to completion calls.
      provider (str): Provider slug (`openai`, `gemini`, `mistral`, `anthropic`, `gemma4sql`, `mock`).
      is_local (bool): True if hosted locally.
  """

  client: LLMProviderClientProtocol | AnyLLM | Gemma4SqlProvider | FallbackMockProvider | None
  name: str
  id: str
  model_name: str
  provider: str
  is_local: bool


class ArenaResponse(NamedTuple):
  """
  Standardized response object for a single model's contribution to the Arena.

  Attributes:
      provider_name (str): The display name of the model (e.g., `"GPT-4o"`).
      model_identifier (str): The technical ID (e.g., `"openai/gpt-4o"`).
      content (str): The raw text response (SQL).
      latency_ms (int): Time taken to generate in milliseconds.
      error (str | None): Error message if generation failed.
      is_fallback (bool): Flag indicating if response originated from `FallbackMockProvider`.
  """

  provider_name: str
  model_identifier: str
  content: str
  latency_ms: int
  error: str | None = None
  is_fallback: bool = False


type AnyLlmCreateFn = Callable[..., LLMProviderClientProtocol | AnyLLM]
type ThreadpoolRunnerFn = Callable[..., Awaitable[StreamableCompletionResult]]


def extract_completion_content(response: StreamableCompletionResult) -> AppResult[str]:
  """
  Extracts trimmed text content from a non-streaming completion response as an `AppResult[str]`.

  Args:
      response (StreamableCompletionResult): Completion response object from provider.

  Returns:
      AppResult[str]: `Ok(content)` with trimmed completion text, or `Err(AppError)` when malformed.
  """
  if not isinstance(response, CompletionChunkProtocol) or not response.choices:
    return Err(
      AppError(
        code=ErrorCode.LLM_PROVIDER_ERROR,
        message="Malformed response structure",
        status_code=502,
      )
    )
  first_choice = response.choices[0]
  if not isinstance(first_choice, CompletionMessageChoiceProtocol) or first_choice.message.content is None:
    return Err(
      AppError(
        code=ErrorCode.LLM_PROVIDER_ERROR,
        message="Malformed response structure",
        status_code=502,
      )
    )
  return Ok(first_choice.message.content.strip())


def resolve_provider_api_key(
  logical_provider: str,
  provider: str,
  keys: Mapping[str, str],
  config_api_key: str | None = None,
) -> str | None:
  """
  Resolves the effective API key for a provider from admin overrides or raw swarm config.

  Args:
      logical_provider (str): Logical provider slug (e.g. `'gemini'`, `'mistral'`, `'groq'`).
      provider (str): Underlying SDK provider slug.
      keys (Mapping[str, str]): Admin override API key dictionary.
      config_api_key (str | None): Default API key configured on the swarm entry.

  Returns:
      str | None: Resolved API key string or `None`.
  """
  return (
    keys.get(logical_provider) or keys.get(provider) or keys.get(f"{logical_provider.upper()}_API_KEY") or config_api_key
  )


class AnyLlmAdapter:
  """
  Adapter for generic `any-llm` cloud and OpenAI-compatible SDK providers

  (e.g., Gemini, Mistral, Groq, Cohere).
  """

  @staticmethod
  def create_client(
    provider: str,
    api_key: str | None,
    api_base: str | None,
    timeout: int,
    create_fn: AnyLlmCreateFn = AnyLLM.create,
  ) -> LLMProviderClientProtocol | AnyLLM:
    """
    Instantiates an `any-llm` client for `provider`.

    Args:
        provider (str): SDK provider identifier (`'gemini'`, `'mistral'`, `'groq'`, etc.).
        api_key (str | None): Optional provider API key.
        api_base (str | None): Optional custom API base URL.
        timeout (int): Request timeout in seconds.
        create_fn (AnyLlmCreateFn): `AnyLLM.create` factory callable.

    Returns:
        LLMProviderClientProtocol | AnyLLM: Initialized provider client.
    """
    return create_fn(
      provider,
      api_key=api_key,
      api_base=api_base,
      timeout=timeout,
    )

  @staticmethod
  async def invoke_completion(
    client: LLMProviderClientProtocol | AnyLLM | Gemma4SqlProvider,
    model: str,
    messages: list[dict[str, str]],
    temperature: float,
    max_tokens: int,
    stop: list[str] | None = None,
    stream: bool = False,
    override_key: str | None = None,
    runner_fn: ThreadpoolRunnerFn = run_in_threadpool,
  ) -> StreamableCompletionResult:
    """
    Executes synchronous or streaming `.completion(...)` in a worker threadpool.

    Args:
        client (LLMProviderClientProtocol | AnyLLM | Gemma4SqlProvider): Active provider client.
        model (str): Target model identifier.
        messages (list[dict[str, str]]): OpenAI-formatted conversation messages.
        temperature (float): Sampling temperature.
        max_tokens (int): Maximum completion tokens.
        stop (list[str] | None): Optional stop sequences.
        stream (bool): Whether to request streaming chunks.
        override_key (str | None): Optional runtime API key override.
        runner_fn (ThreadpoolRunnerFn): Async threadpool executor callable.

    Returns:
        StreamableCompletionResult: Raw completion response or streaming iterator.
    """
    if stream:
      if override_key is not None:
        return await runner_fn(
          client.completion,
          model=model,
          messages=messages,
          temperature=temperature,
          max_tokens=max_tokens,
          stream=True,
          api_key=override_key,
        )
      return await runner_fn(
        client.completion,
        model=model,
        messages=messages,
        temperature=temperature,
        max_tokens=max_tokens,
        stream=True,
      )

    if override_key is not None:
      return await runner_fn(
        client.completion,
        model=model,
        messages=messages,
        temperature=temperature,
        max_tokens=max_tokens,
        stop=stop,
        api_key=override_key,
      )
    return await runner_fn(
      client.completion,
      model=model,
      messages=messages,
      temperature=temperature,
      max_tokens=max_tokens,
      stop=stop,
    )


__all__ = [
  "AnyLlmAdapter",
  "AnyLlmCreateFn",
  "ArenaResponse",
  "CompletionChunkProtocol",
  "CompletionDeltaProtocol",
  "CompletionMessageChoiceProtocol",
  "CompletionMessageProtocol",
  "CompletionStreamChoiceProtocol",
  "CompletionTextChoiceProtocol",
  "LLMProviderClientProtocol",
  "StreamChunkProtocol",
  "StreamableCompletionResult",
  "SwarmCombatantDict",
  "ThreadpoolRunnerFn",
  "extract_completion_content",
  "resolve_provider_api_key",
]
