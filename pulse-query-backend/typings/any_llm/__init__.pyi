"""Type stubs for `any_llm`."""

from collections.abc import Iterator
from typing import Protocol

class CompletionDeltaProtocol(Protocol):
  """Streaming delta payload carrying incremental `content`."""

  @property
  def content(self) -> str | None:
    """Incremental text delta."""

class CompletionMessageProtocol(Protocol):
  """Non-streaming completion message carrying `content`."""

  @property
  def content(self) -> str | None:
    """Generated text content."""

class CompletionChoiceProtocol(Protocol):
  """Completion choice item carrying `message` and optional streaming `delta`."""

  @property
  def message(self) -> CompletionMessageProtocol:
    """Full completion message."""

  @property
  def delta(self) -> CompletionDeltaProtocol:
    """Streaming token delta."""

class ChatCompletionProtocol(Protocol):
  """Chat completion response or streaming chunk carrying `choices`."""

  @property
  def choices(self) -> list[CompletionChoiceProtocol]:
    """List of completion choices."""

class AnyLLM:
  """Unified multi-provider LLM client."""

  @classmethod
  def create(
    cls,
    provider: str,
    api_key: str | None = None,
    api_base: str | None = None,
    **kwargs: str | int | float | bool | None,
  ) -> AnyLLM:
    """Instantiates a provider-backed `AnyLLM` client."""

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
  ) -> ChatCompletionProtocol | Iterator[ChatCompletionProtocol]:
    """Executes a synchronous or streaming chat completion request."""

__all__ = [
  "AnyLLM",
  "ChatCompletionProtocol",
  "CompletionChoiceProtocol",
  "CompletionDeltaProtocol",
  "CompletionMessageProtocol",
]
