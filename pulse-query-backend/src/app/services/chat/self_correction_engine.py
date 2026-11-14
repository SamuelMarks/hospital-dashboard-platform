"""
DuckDB `SqlPreviewPayload` Execution & Binder-Error Self-Correction Engine.

Executes read-only DuckDB analytical previews and automatically repairs
missing-SQL or `Binder Error` candidate responses via schema-guided synthesis.
"""

from __future__ import annotations

from collections.abc import Awaitable, Callable
import time
from uuid import UUID

from app.core.result import Err
from app.models.chat import Message, MessageCandidate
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


class ChatSelfCorrectionEngine:
  """
  Manages read-only DuckDB preview caching and automatic `Binder Error` / missing-SQL

  self-correction for assistant `Message` and `MessageCandidate` entities.
  """

  def __init__(self) -> None:
    """Initializes in-memory `SqlPreviewPayload` caches keyed by message and candidate UUIDs."""
    self.message_preview_cache: dict[UUID, SqlPreviewPayload] = {}
    self.candidate_preview_cache: dict[UUID, SqlPreviewPayload] = {}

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
  "ChatSelfCorrectionEngine",
  "PreviewRunnerFn",
  "execute_readonly_duckdb_preview",
]
