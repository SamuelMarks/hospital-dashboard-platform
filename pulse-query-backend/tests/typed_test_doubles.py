"""
Strongly typed test doubles and deterministic fake LLM providers for backend tests.

Provides reusable `ExcType`, `ExcVal`, and `ExcTb` type aliases alongside
generic synchronous/asynchronous context manager stubs and `LLMProviderClientProtocol`
doubles (`DeterministicLLMProviderClient`, `DeterministicArenaSequencer`) that
exercise full Markdown SQL extraction, `sqlglot` AST validation, and DuckDB
preview execution without `MagicMock` or `AsyncMock`.
"""

from __future__ import annotations

from dataclasses import dataclass
from types import TracebackType
from typing import Literal, TYPE_CHECKING

from app.services.llm.any_llm_adapter import (
  ArenaResponse,
  CompletionChunkProtocol,
  CompletionMessageChoiceProtocol,
  CompletionMessageProtocol,
  LLMProviderClientProtocol,
  StreamableCompletionResult,
  SwarmCombatantDict,
)

if TYPE_CHECKING:
  from app.services.llm.arena_dispatcher import ArenaCompetitionClientProtocol
  from app.schemas.admin import AdminSettingsResponse
  from collections.abc import Sequence
  import asyncio

type ExcType = type[BaseException] | None
type ExcVal = BaseException | None
type ExcTb = TracebackType | None


class TypedAsyncContextManager[T]:
  """
  Generic asynchronous context manager test double yielding a pre-configured value.

  Attributes:
      _value (T): Value returned upon entering the async context.
  """

  def __init__(self, value: T) -> None:
    """
    Initializes the async context manager with `value`.

    Args:
        value (T): Value to return from `__aenter__`.
    """
    self._value = value

  async def __aenter__(self) -> T:
    """
    Enters the async context and returns the configured value.

    Returns:
        T: Configured context value.
    """
    return self._value

  async def __aexit__(self, exc_type: ExcType, exc: ExcVal, tb: ExcTb) -> Literal[False]:
    """
    Exits the async context without suppressing exceptions.

    Args:
        exc_type (ExcType): Exception type if raised.
        exc (ExcVal): Exception instance if raised.
        tb (ExcTb): Traceback if raised.

    Returns:
        Literal[False]: Always False so exceptions propagate.
    """
    _ = (exc_type, exc, tb)
    return False


class TypedSyncContextManager[T]:
  """
  Generic synchronous context manager test double yielding a pre-configured value.

  Attributes:
      _value (T): Value returned upon entering the sync context.
  """

  def __init__(self, value: T) -> None:
    """
    Initializes the sync context manager with `value`.

    Args:
        value (T): Value to return from `__enter__`.
    """
    self._value = value

  def __enter__(self) -> T:
    """
    Enters the sync context and returns the configured value.

    Returns:
        T: Configured context value.
    """
    return self._value

  def __exit__(self, exc_type: ExcType, exc: ExcVal, tb: ExcTb) -> Literal[False]:
    """
    Exits the sync context without suppressing exceptions.

    Args:
        exc_type (ExcType): Exception type if raised.
        exc (ExcVal): Exception instance if raised.
        tb (ExcTb): Traceback if raised.

    Returns:
        Literal[False]: Always False so exceptions propagate.
    """
    _ = (exc_type, exc, tb)
    return False


@dataclass(frozen=True)
class DeterministicCompletionMessage(CompletionMessageProtocol):
  """
  Strongly typed `CompletionMessageProtocol` implementation carrying deterministic completion text.

  Attributes:
      _content (str | None): Raw completion text (typically a fenced ` ```sql ... ``` ` block).
  """

  _content: str | None

  @property
  def content(self) -> str | None:
    """
    Message content string.

    Returns:
        str | None: Configured completion text.
    """
    return self._content


@dataclass(frozen=True)
class DeterministicCompletionChoice(CompletionMessageChoiceProtocol):
  """
  Strongly typed `CompletionMessageChoiceProtocol` wrapping a `DeterministicCompletionMessage`.

  Attributes:
      _message (DeterministicCompletionMessage): Inner completion message.
  """

  _message: DeterministicCompletionMessage

  @property
  def message(self) -> CompletionMessageProtocol:
    """
    Non-streaming completion message.

    Returns:
        CompletionMessageProtocol: Inner `DeterministicCompletionMessage`.
    """
    return self._message


@dataclass(frozen=True)
class DeterministicCompletionResponse(CompletionChunkProtocol):
  """
  Strongly typed `CompletionChunkProtocol` wrapping a sequence of completion choices.

  Attributes:
      _choices (tuple[DeterministicCompletionChoice, ...]): Tuple of completion choice objects.
  """

  _choices: tuple[DeterministicCompletionChoice, ...]

  @property
  def choices(self) -> Sequence[CompletionMessageChoiceProtocol]:
    """
    Sequence of completion choices.

    Returns:
        Sequence[CompletionMessageChoiceProtocol]: Configured completion choices.
    """
    return self._choices

  @classmethod
  def from_text(cls, text: str | None) -> DeterministicCompletionResponse:
    """
    Constructs a single-choice `DeterministicCompletionResponse` containing `text`.

    Args:
        text (str | None): Markdown SQL or raw response content.

    Returns:
        DeterministicCompletionResponse: Structured completion response.
    """
    return cls(_choices=(DeterministicCompletionChoice(DeterministicCompletionMessage(text)),))


@dataclass(frozen=True)
class RecordedCompletionCall:
  """
  Immutable telemetry record captured on each `DeterministicLLMProviderClient.completion` invocation.

  Attributes:
      model (str): Target model identifier passed to `.completion(...)`.
      messages (list[dict[str, str]]): Prompt history passed to `.completion(...)`.
      temperature (float): Sampling temperature.
      max_tokens (int): Maximum completion tokens.
  """

  model: str
  messages: list[dict[str, str]]
  temperature: float
  max_tokens: int


class DeterministicLLMProviderClient(LLMProviderClientProtocol):
  """
  Strongly typed deterministic fake `LLMProviderClientProtocol`.

  Returns valid Markdown SQL responses (or raises a configured error) so integration tests exercise
  full `LLMArenaClient` dispatch, `extract_and_validate_chat_sql`, `sqlglot` AST parsing,
  and DuckDB `SqlPreviewPayload` execution without `MagicMock`.
  """

  def __init__(
    self,
    responses: Sequence[str | Exception] = ("```sql\x0aSELECT 1 AS patient_count;\x0a```",),
  ) -> None:
    """
    Initializes the fake LLM provider with one or more deterministic outputs.

    Args:
        responses (Sequence[str | Exception]): Ordered outputs; repeats the final entry once exhausted.
    """
    self._responses: list[str | Exception] = list(responses) if responses else [""]
    self._cursor: int = 0
    self.calls: list[RecordedCompletionCall] = []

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
    Records the completion request and returns the next deterministic `DeterministicCompletionResponse`.

    Args:
        model (str): Target model identifier.
        messages (list[dict[str, str]]): OpenAI-formatted conversation messages.
        temperature (float): Sampling temperature.
        max_tokens (int): Maximum completion tokens.
        stop (list[str] | None): Optional stop sequences.
        stream (bool): Whether streaming was requested.
        api_key (str | None): Optional API key override.

    Returns:
        StreamableCompletionResult: Structured `DeterministicCompletionResponse`.

    Raises:
        Exception: Re-raises when the configured entry for this turn is an `Exception`.
    """
    _ = stop, stream, api_key
    self.calls.append(
      RecordedCompletionCall(
        model=model,
        messages=[dict(m) for m in messages],
        temperature=temperature,
        max_tokens=max_tokens,
      )
    )
    idx = min(self._cursor, len(self._responses) - 1)
    self._cursor += 1
    item = self._responses[idx]
    if isinstance(item, Exception):
      raise item
    return DeterministicCompletionResponse.from_text(item)


def build_deterministic_combatant(
  combatant_id: str,
  display_name: str,
  responses: Sequence[str | Exception],
  provider: str = "custom",
  is_local: bool = True,
) -> tuple[SwarmCombatantDict, DeterministicLLMProviderClient]:
  """
  Constructs a strongly typed `(SwarmCombatantDict, DeterministicLLMProviderClient)` pair.

  Ready to assign directly into `LLMArenaClient.swarm`.

  Args:
      combatant_id (str): Unique combatant ID (e.g., `'custom/m1'`).
      display_name (str): Display provider/model label (e.g., `'Model A'`).
      responses (Sequence[str | Exception]): Deterministic Markdown SQL responses or exceptions.
      provider (str): Logical provider slug.
      is_local (bool): Whether the combatant represents a local runner.

  Returns:
      tuple[SwarmCombatantDict, DeterministicLLMProviderClient]: Combatant dict and client handle.
  """
  client = DeterministicLLMProviderClient(responses=responses)
  combatant: SwarmCombatantDict = {
    "client": client,
    "name": display_name,
    "id": combatant_id,
    "model_name": combatant_id,
    "provider": provider,
    "is_local": is_local,
  }
  return combatant, client


@dataclass(frozen=True)
class RecordedArenaCall:
  """
  Immutable call record captured by `DeterministicArenaSequencer`.

  Attributes:
      messages (list[dict[str, str]]): Conversation prompt history.
      temperature (float): Sampling temperature.
      max_tokens (int): Maximum completion tokens.
      target_model_ids (list[str] | None): Requested target model filter IDs.
  """

  messages: list[dict[str, str]]
  temperature: float
  max_tokens: int
  target_model_ids: list[str] | None


class DeterministicArenaSequencer:
  """
  Strongly typed async callable replacing `AsyncMock` for Arena batch sequencing.

  Supports empty-swarm, sequential padding, exception injection, and gated async polling tests.
  """

  def __init__(
    self,
    batches: Sequence[list[ArenaResponse] | Exception],
    gate: asyncio.Event | None = None,
    repeat_last: bool = True,
  ) -> None:
    """
    Initializes the sequencer with ordered `ArenaResponse` batches or exceptions.

    Args:
        batches (Sequence[list[ArenaResponse] | Exception]): Ordered batches per call.
        gate (asyncio.Event | None): Optional event awaited before returning.
        repeat_last (bool): When True, repeats the final batch once `batches` is exhausted; else returns `[]`.
    """
    self._batches: list[list[ArenaResponse] | Exception] = list(batches)
    self._gate = gate
    self._repeat_last = repeat_last
    self._cursor = 0
    self.calls: list[RecordedArenaCall] = []

  @property
  def call_count(self) -> int:
    """
    Total number of invocations recorded.

    Returns:
        int: Invocation count.
    """
    return len(self.calls)

  async def __call__(
    self,
    messages: list[dict[str, str]] | None = None,
    temperature: float = 0.0,
    max_tokens: int = 512,
    stop: list[str] | None = None,
    target_model_ids: list[str] | None = None,
    admin_settings: AdminSettingsResponse | None = None,
    *,
    arena_client: ArenaCompetitionClientProtocol | None = None,
    target_count: int = 3,
    initial_responses: list[ArenaResponse] | None = None,
  ) -> list[ArenaResponse]:
    """
    Records the arena call, optionally awaits `self._gate`, and returns the next configured batch.

    Args:
        messages (list[dict[str, str]] | None): Conversation prompt history.
        temperature (float): Sampling temperature.
        max_tokens (int): Maximum completion tokens.
        stop (list[str] | None): Optional stop sequences.
        target_model_ids (list[str] | None): Optional target model identifiers.
        admin_settings (AdminSettingsResponse | None): Optional admin settings.
        arena_client (ArenaCompetitionClientProtocol | None): Optional arena client passed by `pad_arena_responses`.
        target_count (int): Desired candidate count passed by `pad_arena_responses`.
        initial_responses (list[ArenaResponse] | None): Initial direct-SQL responses passed by `pad_arena_responses`.

    Returns:
        list[ArenaResponse]: Configured batch of `ArenaResponse` items.

    Raises:
        Exception: Re-raises when the configured batch entry is an `Exception`.
    """
    _ = stop, admin_settings, arena_client, target_count
    self.calls.append(
      RecordedArenaCall(
        messages=[dict(m) for m in (messages or [])],
        temperature=temperature,
        max_tokens=max_tokens,
        target_model_ids=list(target_model_ids) if target_model_ids is not None else None,
      )
    )
    if self._gate is not None:
      await self._gate.wait()
    if not self._batches:
      return list(initial_responses or [])
    if self._cursor >= len(self._batches):
      if not self._repeat_last:
        return list(initial_responses or [])
      item = self._batches[-1]
    else:
      item = self._batches[self._cursor]
      self._cursor += 1
    if isinstance(item, Exception):
      raise item
    return [*(initial_responses or []), *item]


__all__ = [
  "DeterministicArenaSequencer",
  "DeterministicCompletionChoice",
  "DeterministicCompletionMessage",
  "DeterministicCompletionResponse",
  "DeterministicLLMProviderClient",
  "ExcTb",
  "ExcType",
  "ExcVal",
  "RecordedArenaCall",
  "RecordedCompletionCall",
  "TypedAsyncContextManager",
  "TypedSyncContextManager",
  "build_deterministic_combatant",
]
