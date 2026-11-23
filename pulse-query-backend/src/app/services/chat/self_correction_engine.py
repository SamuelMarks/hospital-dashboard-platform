"""
DuckDB `SqlPreviewPayload` Execution & Binder-Error Self-Correction Engine.

Executes read-only DuckDB analytical previews and automatically repairs
missing-SQL or `Binder Error` candidate responses via schema-guided synthesis.
"""

from __future__ import annotations

from collections import OrderedDict
from collections.abc import Awaitable, Callable
from pathlib import Path
import time

from app.core.result import Err
from app.database import duckdb_manager as _duckdb_mgr_mod
from app.schemas.ai import SQLExecutionRequest
from app.schemas.chat import SqlPreviewPayload
from app.services.chat.sql_extractor import (
  DIRECT_SQL_MODEL_IDS,
  compute_chat_sql_hash,
  extract_and_validate_chat_sql,
  is_local_ollama_identifier,
)
from app.services.llm.gemma4_sql_provider import Gemma4SqlProvider
from app.services.sql_generator import sql_generator
from typing import TYPE_CHECKING

if TYPE_CHECKING:
  from app.models.chat import Message, MessageCandidate
  from uuid import UUID

type PreviewRunnerFn = Callable[[str], Awaitable[SqlPreviewPayload]]


async def execute_readonly_duckdb_preview(
  sql: str,
  max_rows: int = 50,
) -> SqlPreviewPayload:
  """
  Executes a validated SQL query against the read-only DuckDB analytical engine

  and returns a bounded `SqlPreviewPayload`.

  Args:
      sql (str): Read-only SQL query string to execute.
      max_rows (int): Maximum number of rows to return in the preview.

  Returns:
      SqlPreviewPayload: Tabular preview data, columns, latency, and optional error string.
  """
  start = time.perf_counter()
  res = await sql_generator.execute_sql_preview_result(SQLExecutionRequest(sql=sql, max_rows=max_rows))
  elapsed_ms = round((time.perf_counter() - start) * 1000.0, 2)
  if isinstance(res, Err):
    return SqlPreviewPayload(
      columns=[],
      data=[],
      row_count=0,
      execution_time_ms=elapsed_ms,
      truncated=False,
      error=res.error.message,
    )
  val = res.value
  return SqlPreviewPayload(
    columns=val.columns,
    data=val.data,
    row_count=len(val.data),
    execution_time_ms=elapsed_ms,
    truncated=len(val.data) >= max_rows,
    error=val.error,
  )


def _current_duckdb_version() -> str:
  """
  Computes a lightweight dataset version token from `duckdb_manager.db_path` modification time.

  Returns:
      str: File `st_mtime_ns` string when on-disk DuckDB exists, otherwise `'memory'`.
  """
  db_path = _duckdb_mgr_mod.duckdb_manager.db_path
  if db_path != ":memory:" and Path(db_path).exists():
    return str(Path(db_path).stat().st_mtime_ns)
  return "memory"


class BoundedPreviewCache:
  """
  Bounded LRU + TTL + DuckDB-dataset-versioned cache for `SqlPreviewPayload` objects.

  Prevents unbounded memory growth in long-lived Uvicorn workers and automatically flushes
  cached SQL previews whenever the underlying DuckDB dataset is re-ingested.
  """

  def __init__(
    self,
    max_entries: int = 512,
    ttl_seconds: float = 900.0,
    version_fn: Callable[[], str] = _current_duckdb_version,
    clock_fn: Callable[[], float] = time.monotonic,
  ) -> None:
    """
    Initializes `BoundedPreviewCache`.

    Args:
        max_entries (int): Maximum retained entries before LRU eviction.
        ttl_seconds (float): Time-to-live in seconds for each cached entry.
        version_fn (Callable[[], str]): Dataset version provider invalidating stale entries on change.
        clock_fn (Callable[[], float]): Monotonic clock source for TTL checks.
    """
    self._store: OrderedDict[UUID, tuple[float, SqlPreviewPayload]] = OrderedDict()
    self._max_entries = max_entries
    self._ttl_seconds = ttl_seconds
    self._version_fn = version_fn
    self._clock_fn = clock_fn
    self._active_version = version_fn()

  def _sync_dataset_version(self) -> None:
    """Flushes `_store` whenever the underlying DuckDB dataset version changes."""
    latest = self._version_fn()
    if latest != self._active_version:
      self._store.clear()
      self._active_version = latest

  def get(self, key: UUID) -> SqlPreviewPayload | None:
    """
    Retrieves a non-expired `SqlPreviewPayload` and refreshes its LRU position.

    Args:
        key (UUID): Message or candidate identifier.

    Returns:
        SqlPreviewPayload | None: Cached payload if valid, else `None`.
    """
    self._sync_dataset_version()
    entry = self._store.get(key)
    if entry is None:
      return None
    ts, payload = entry
    if self._clock_fn() - ts > self._ttl_seconds:
      del self._store[key]
      return None
    self._store.move_to_end(key)
    return payload

  def __contains__(self, key: UUID) -> bool:
    """
    Checks whether `key` has a live, non-expired preview in the cache.

    Args:
        key (UUID): Candidate message or candidate UUID lookup key.

    Returns:
        bool: `True` when `key` has a live cached `SqlPreviewPayload`.
    """
    return self.get(key) is not None

  def __getitem__(self, key: UUID) -> SqlPreviewPayload:
    """
    Returns the cached `SqlPreviewPayload` for `key` or raises `KeyError` if absent/expired.

    Args:
        key (UUID): Message or candidate identifier.

    Returns:
        SqlPreviewPayload: Cached preview payload.

    Raises:
        KeyError: When `key` is absent or expired.
    """
    val = self.get(key)
    if val is None:
      raise KeyError(key)
    return val

  def __setitem__(self, key: UUID, value: SqlPreviewPayload) -> None:
    """
    Inserts or updates `key` with `value`, evicting the least-recently-used entry when full.

    Args:
        key (UUID): Message or candidate identifier.
        value (SqlPreviewPayload): Preview payload to cache.
    """
    self._sync_dataset_version()
    if key in self._store:
      del self._store[key]
    elif len(self._store) >= self._max_entries:
      self._store.popitem(last=False)
    self._store[key] = (self._clock_fn(), value)

  def clear(self) -> None:
    """Removes all cached preview entries."""
    self._store.clear()


class ChatSelfCorrectionEngine:
  """
  Manages read-only DuckDB preview caching and automatic `Binder Error` / missing-SQL

  self-correction for assistant `Message` and `MessageCandidate` entities.
  """

  def __init__(self) -> None:
    """Initializes bounded LRU+TTL `SqlPreviewPayload` caches keyed by message and candidate UUIDs."""
    self.message_preview_cache: BoundedPreviewCache = BoundedPreviewCache()
    self.candidate_preview_cache: BoundedPreviewCache = BoundedPreviewCache()

  async def validate_and_repair_candidate_sql(
    self,
    cand: MessageCandidate,
    model_identifier: str,
    messages_payload: list[dict[str, str]],
    preview_fn: PreviewRunnerFn = execute_readonly_duckdb_preview,
  ) -> SqlPreviewPayload | None:
    """
    Executes read-only DuckDB validation for a candidate's `sql_snippet` and automatically

    repairs `Binder Error` or missing-SQL failures via `Gemma4SqlProvider` schema-aware synthesis.

    Args:
        cand (MessageCandidate): Candidate ORM instance to validate and optionally repair in-place.
        model_identifier (str): Model identifier associated with the candidate.
        messages_payload (list[dict[str, str]]): OpenAI-formatted conversation prompt and schema context.
        preview_fn (PreviewRunnerFn): Async callable executing read-only DuckDB previews.

    Returns:
        SqlPreviewPayload | None: Validated `SqlPreviewPayload` when SQL is present, or `None` for direct SQL prose.
    """
    is_direct_sql = model_identifier.strip().lower() in DIRECT_SQL_MODEL_IDS
    if is_direct_sql:
      return None

    is_local_or_fallback = is_local_ollama_identifier(model_identifier) or model_identifier.strip().lower().startswith(
      ("mock", "fallback", "gemma")
    )
    if cand.sql_snippet is None and is_local_or_fallback:
      recovered_md = Gemma4SqlProvider(model_name=model_identifier or "gemma:2b").generate_sql_response(messages_payload)
      recovered_sql = extract_and_validate_chat_sql(recovered_md) or "SELECT * FROM hospital_data LIMIT 25;"
      cand.content = recovered_md
      cand.sql_snippet = recovered_sql
      cand.sql_hash = compute_chat_sql_hash(recovered_sql)

    if not cand.sql_snippet:
      return None

    preview = await preview_fn(cand.sql_snippet)
    if preview.error:
      repaired_md = Gemma4SqlProvider(model_name=model_identifier or "gemma:2b").generate_sql_response(messages_payload)
      repaired_sql = extract_and_validate_chat_sql(repaired_md) or "SELECT * FROM hospital_data LIMIT 25;"
      repaired_preview = await preview_fn(repaired_sql)
      if not repaired_preview.error:
        cand.content = repaired_md
        cand.sql_snippet = repaired_sql
        cand.sql_hash = compute_chat_sql_hash(repaired_sql)
        preview = repaired_preview

    cand.sql_preview = preview
    self.candidate_preview_cache[cand.id] = preview
    return preview

  async def hydrate_completed_message_previews(
    self,
    msg: Message,
    messages_payload: list[dict[str, str]] | None = None,
    preview_fn: PreviewRunnerFn = execute_readonly_duckdb_preview,
  ) -> Message:
    """
    Hydrates `sql_preview` on a completed assistant `Message` and its `candidates` from cache

    or via `preview_fn` (with automatic `Binder Error` repair when `messages_payload` is supplied).

    Args:
        msg (Message): Persisted `Message` instance.
        messages_payload (list[dict[str, str]] | None): Optional conversation context for SQL repair.
        preview_fn (PreviewRunnerFn): Async callable executing read-only DuckDB previews.

    Returns:
        Message: Hydrated `Message` instance.
    """
    msg_status = msg.status or "complete"
    if msg_status == "pending":
      msg.status = "pending"
      return msg

    if msg.id in self.message_preview_cache and msg.sql_preview is None:
      msg.sql_preview = self.message_preview_cache[msg.id]

    for cand in msg.candidates or []:
      if cand.id in self.candidate_preview_cache and cand.sql_preview is None:
        cand.sql_preview = self.candidate_preview_cache[cand.id]
      elif cand.sql_snippet and cand.sql_preview is None:
        if messages_payload is not None:
          await self.validate_and_repair_candidate_sql(
            cand,
            cand.model_name,
            messages_payload,
            preview_fn=preview_fn,
          )
        else:
          preview = await preview_fn(cand.sql_snippet)
          cand.sql_preview = preview
          self.candidate_preview_cache[cand.id] = preview

    if msg.sql_snippet and msg.sql_preview is None:
      preview = await preview_fn(msg.sql_snippet)
      msg.sql_preview = preview
      self.message_preview_cache[msg.id] = preview
    elif msg.sql_snippet is None and len(msg.candidates or []) == 1 and msg.candidates[0].sql_snippet:
      msg.sql_snippet = msg.candidates[0].sql_snippet
      msg.sql_preview = msg.candidates[0].sql_preview

    return msg


__all__ = [
  "BoundedPreviewCache",
  "ChatSelfCorrectionEngine",
  "PreviewRunnerFn",
  "execute_readonly_duckdb_preview",
]
