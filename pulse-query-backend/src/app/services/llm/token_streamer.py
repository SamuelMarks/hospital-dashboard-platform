"""
LLM Token Streamer Module.

Encapsulates synchronous/asynchronous completion chunk extraction, background
thread-to-`asyncio.Queue` token pumping, combatant stream selection, and
automatic fallback recovery when live SSE streaming fails.
"""

from __future__ import annotations

import asyncio
from collections.abc import AsyncGenerator, AsyncIterable, Awaitable, Callable, Iterable, Sequence
import contextlib
import logging

import httpx
from starlette.concurrency import run_in_threadpool

from app.core.result import AppError, ErrorCode
from app.services.llm.any_llm_adapter import (
  AnyLlmAdapter,
  ArenaResponse,
  CompletionChunkProtocol,
  CompletionMessageChoiceProtocol,
  CompletionStreamChoiceProtocol,
  CompletionTextChoiceProtocol,
  StreamableCompletionResult,
  SwarmCombatantDict,
  ThreadpoolRunnerFn,
)
from app.services.llm.error_classifier import classify_llm_error
from app.services.llm.fallback_mock import (
  FallbackMockProvider,
  build_streaming_error_fallback_sql,
  build_streaming_mock_sql_response,
)
from app.services.llm.gemma4_sql_provider import Gemma4SqlProvider
from app.services.llm.ollama_adapter import OllamaAdapter, is_local_ollama_combatant
from typing import TYPE_CHECKING

if TYPE_CHECKING:
  from app.schemas.admin import AdminSettingsResponse

logger = logging.getLogger(__name__)


class _StreamDoneSentinel:
  """Typed sentinel marker signaling completion of a background token stream."""


_DONE_SENTINEL = _StreamDoneSentinel()

type StreamQueueItem = str | Exception | _StreamDoneSentinel
type ErrorClassifierFn = Callable[..., AppError]


def extract_chunk_delta(chunk: CompletionChunkProtocol) -> str | None:
  """
  Extracts text delta from a streaming completion chunk.

  Args:
      chunk (CompletionChunkProtocol): Completion chunk from any-llm provider.

  Returns:
      str | None: The extracted delta content string, or None if unavailable.
  """
  if isinstance(chunk, CompletionChunkProtocol) and chunk.choices:
    choice = chunk.choices[0]
    delta = choice.delta if isinstance(choice, CompletionStreamChoiceProtocol) else None
    if delta is not None and delta.content:
      return str(delta.content)
    if isinstance(choice, CompletionTextChoiceProtocol) and choice.text:
      return str(choice.text)
  return None


def pump_stream_to_queue(
  stream_iterable: Iterable[CompletionChunkProtocol],
  queue: asyncio.Queue[StreamQueueItem],
  loop: asyncio.AbstractEventLoop,
) -> None:
  """
  Consumes a synchronous iterable in a background thread and queues tokens.

  Args:
      stream_iterable (Iterable[CompletionChunkProtocol]): Synchronous generator or iterable producing chunks.
      queue (asyncio.Queue[StreamQueueItem]): Destination async queue for tokens or exceptions.
      loop (asyncio.AbstractEventLoop): The running asyncio event loop.
  """
  try:
    for chunk in stream_iterable:
      delta = extract_chunk_delta(chunk)
      if delta:
        loop.call_soon_threadsafe(queue.put_nowait, delta)
    loop.call_soon_threadsafe(queue.put_nowait, _DONE_SENTINEL)
  except (httpx.HTTPError, OSError, RuntimeError, ValueError, TypeError, LookupError) as exc:
    loop.call_soon_threadsafe(queue.put_nowait, exc)


class TokenStreamer:
  """
  Handles combatant selection, chunk delta streaming, and non-streaming fallback

  recovery for Server-Sent Event (`SSE`) chat endpoints.
  """

  @staticmethod
  def select_stream_combatant(
    swarm: Sequence[SwarmCombatantDict],
    model_id: str | None,
    admin_settings: AdminSettingsResponse | None,
    build_dynamic_fn: Callable[[str, AdminSettingsResponse | None], SwarmCombatantDict | None],
  ) -> SwarmCombatantDict:
    """
    Selects the target combatant dictionary for streaming, building a dynamic combatant if needed.

    Args:
        swarm (Sequence[SwarmCombatantDict]): Configured swarm combatants (must be non-empty).
        model_id (str | None): Optional model ID to match.
        admin_settings (AdminSettingsResponse | None): Optional admin settings for dynamic combatant construction.
        build_dynamic_fn (Callable[[str, AdminSettingsResponse | None], SwarmCombatantDict | None]):
            Dynamic combatant builder callback.

    Returns:
        SwarmCombatantDict: Selected combatant dictionary from `swarm` or dynamically built.
    """
    if model_id:
      norm = model_id.replace(":", "/")
      combatant = next((c for c in swarm if c["id"] in {model_id, norm} or c["id"].replace(":", "/") == norm), None)
      if combatant is not None:
        return combatant
      dynamic = build_dynamic_fn(model_id, admin_settings)
      if dynamic is not None:
        return dynamic
    return swarm[0]

  @staticmethod
  async def stream_from_live_result(
    stream_result: StreamableCompletionResult,
  ) -> AsyncGenerator[str, None]:
    """
    Yields token deltas from an `any-llm` completion result (single chunk, async iterator, or sync generator).

    Args:
        stream_result (StreamableCompletionResult):
            Raw stream object returned by `client.completion(..., stream=True)`.

    Yields:
        str: Token delta strings.

    Raises:
        Exception: Propagates any exception raised while iterating the synchronous completion stream.
    """
    if isinstance(stream_result, CompletionChunkProtocol):
      first_choice = stream_result.choices[0]
      raw_msg = (
        first_choice.message.content
        if isinstance(first_choice, CompletionMessageChoiceProtocol) and first_choice.message.content is not None
        else ""
      )
      content = str(raw_msg)
      for word in content.split(" "):
        yield word + " "
      return

    if isinstance(stream_result, AsyncIterable):
      async for chunk in stream_result:
        delta = extract_chunk_delta(chunk)
        if delta:
          yield delta
      return

    loop = asyncio.get_running_loop()
    queue: asyncio.Queue[StreamQueueItem] = asyncio.Queue()
    pump_task = asyncio.create_task(asyncio.to_thread(pump_stream_to_queue, stream_result, queue, loop))
    try:
      while True:
        item = await queue.get()
        if item is _DONE_SENTINEL:
          break
        if isinstance(item, Exception):
          raise item
        yield str(item)
    finally:
      pump_task.cancel()
      with contextlib.suppress(asyncio.CancelledError, Exception):
        await pump_task

  @classmethod
  async def stream_tokens(
    cls,
    swarm: Sequence[SwarmCombatantDict],
    messages: list[dict[str, str]],
    model_id: str | None,
    temperature: float,
    max_tokens: int,
    admin_settings: AdminSettingsResponse | None,
    select_combatant_fn: Callable[[str | None, AdminSettingsResponse | None], SwarmCombatantDict],
    generate_single_fn: Callable[
      [SwarmCombatantDict, list[dict[str, str]], float, int, list[str] | None, AdminSettingsResponse | None],
      Awaitable[ArenaResponse],
    ],
    stream_live_fn: Callable[[StreamableCompletionResult], AsyncGenerator[str, None]] | None = None,
    runner_fn: ThreadpoolRunnerFn = run_in_threadpool,
    error_classifier: ErrorClassifierFn = classify_llm_error,
  ) -> AsyncGenerator[str, None]:
    """
    Streams tokens incrementally from the selected combatant with automatic fallback

    to `generate_single_fn` when live streaming raises an exception.

    Args:
        swarm (Sequence[SwarmCombatantDict]): Configured swarm combatants.
        messages (list[dict[str, str]]): Conversation message history.
        model_id (str | None): Optional target model identifier.
        temperature (float): Sampling temperature.
        max_tokens (int): Maximum completion tokens.
        admin_settings (AdminSettingsResponse | None): Optional admin settings override.
        select_combatant_fn (Callable[[str | None, AdminSettingsResponse | None], SwarmCombatantDict]):
            Combatant selector callback.
        generate_single_fn (Callable[..., Awaitable[ArenaResponse]]): Non-streaming fallback callback.
        stream_live_fn (Callable[[StreamableCompletionResult], AsyncGenerator[str, None]] | None):
            Optional live stream consumer override.
        runner_fn (ThreadpoolRunnerFn): Async threadpool executor callable.
        error_classifier (ErrorClassifierFn): Error classification callable.

    Yields:
        str: Incremental token strings.
    """
    if not swarm:
      yield "SELECT 'No LLM providers configured' as status;"
      return

    combatant = select_combatant_fn(model_id, admin_settings)
    client = combatant.get("client")
    if isinstance(client, FallbackMockProvider) or client is None:
      mock_response = build_streaming_mock_sql_response()
      words = mock_response.split(" ")
      for idx, word in enumerate(words):
        yield word + (" " if idx < len(words) - 1 else "")
      return

    is_local_ollama = is_local_ollama_combatant(combatant)
    target_model, effective_messages, effective_max_tokens = OllamaAdapter.prepare_request(
      raw_model_name=str(combatant["model_name"]),
      messages=messages,
      max_tokens=max_tokens,
      is_local_ollama=is_local_ollama,
    )

    live_consumer = stream_live_fn if stream_live_fn is not None else cls.stream_from_live_result

    try:
      override_key = (
        admin_settings.api_keys[combatant["provider"]]
        if (admin_settings and admin_settings.api_keys and combatant["provider"] in admin_settings.api_keys)
        else None
      )
      stream_result = await AnyLlmAdapter.invoke_completion(
        client=client,
        model=target_model,
        messages=effective_messages,
        temperature=temperature,
        max_tokens=effective_max_tokens,
        stream=True,
        override_key=override_key,
        runner_fn=runner_fn,
      )
      async for token in live_consumer(stream_result):
        yield token

    except (httpx.HTTPError, OSError, RuntimeError, ValueError, TypeError, LookupError) as exc:
      logger.warning(f"Streaming failed, falling back to standard generation: {exc}")
      res = await generate_single_fn(
        combatant,
        effective_messages,
        temperature,
        effective_max_tokens,
        None,
        admin_settings,
      )
      if res.error:
        classified_stream_err = error_classifier(
          provider=str(combatant["provider"]),
          model=target_model,
          raw_error=res.error,
        )
        if classified_stream_err.code == ErrorCode.LLM_LOCAL_PROCESS_CRASHED:
          fallback_text = Gemma4SqlProvider(model_name=target_model).generate_sql_response(messages)
        else:
          fallback_text = build_streaming_error_fallback_sql()
      else:
        fallback_text = res.content
      for word in fallback_text.split(" "):
        yield word + " "


__all__ = [
  "StreamQueueItem",
  "TokenStreamer",
  "extract_chunk_delta",
  "pump_stream_to_queue",
]
