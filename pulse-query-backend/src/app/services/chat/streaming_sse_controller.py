"""
Server-Sent Events (SSE) Streaming Controller for Conversational Analytics.

Validates conversation ownership, prepares DuckDB schema-enriched message payloads,
streams `start` / `token` / `done` / `error` SSE frames, and persists streamed
assistant messages atomically.
"""

from __future__ import annotations

import asyncio
from collections.abc import AsyncGenerator, Awaitable, Callable
from datetime import UTC, datetime
import json
import logging
from typing import Protocol, TYPE_CHECKING

import httpx
from sqlalchemy.exc import SQLAlchemyError
from sqlalchemy.ext.asyncio import AsyncSession

from app.core.result import AppResult, Err, Ok
from app.database.unit_of_work import UnitOfWork
from app.schemas.admin import AdminSettingsResponse
from app.services.chat.arena_orchestrator import (
  ChatArenaOrchestrator,
  enrich_messages_for_treatment_groups,
  resolve_combatant_identifier,
)
from app.services.chat.sql_extractor import (
  DIRECT_SQL_MODEL_IDS,
  build_chat_system_prompt,
  build_model_identity_sql_block,
  extract_and_validate_chat_sql,
  is_local_ollama_identifier,
  is_model_identity_query,
)
from app.services.llm.error_classifier import classify_llm_error
from app.services.llm_client import Gemma4SqlProvider, LLMArenaClient

if TYPE_CHECKING:
  from uuid import UUID
  from app.services.schema import SchemaService
  from app.models.user import User
  from app.schemas.chat import SqlPreviewPayload
  from app.services.chat.conversation_repository import ConversationRepository

logger = logging.getLogger(__name__)

AdminSettingsFn = Callable[[AsyncSession], Awaitable[AdminSettingsResponse]]


class PreviewDispatchFn(Protocol):
  """Callable protocol for read-only DuckDB SQL preview dispatch supporting optional `max_rows`."""

  def __call__(self, sql: str, max_rows: int = 50) -> Awaitable[SqlPreviewPayload]:
    """
    Executes `sql` as a read-only DuckDB preview.

    Args:
        sql (str): Read-only SQL statement.
        max_rows (int): Maximum rows to fetch.

    Returns:
        Awaitable[SqlPreviewPayload]: Preview execution payload.
    """


class ChatStreamingSseController:
  """Single-responsibility controller managing SSE context preparation and token streaming."""

  def __init__(
    self,
    repository: ConversationRepository,
    arena_orchestrator: ChatArenaOrchestrator,
  ) -> None:
    """
    Initializes `ChatStreamingSseController` with its repository and arena orchestrator collaborators.

    Args:
        repository (ConversationRepository): Conversation persistence repository.
        arena_orchestrator (ChatArenaOrchestrator): Direct SQL and multi-model orchestrator.
    """
    self.repository = repository
    self.arena_orchestrator = arena_orchestrator

  async def prepare_stream_context_result(
    self,
    conversation_id: UUID,
    current_user: User,
    db: AsyncSession,
    history_limit: int,
    schema_svc: SchemaService,
    admin_settings_fn: AdminSettingsFn,
  ) -> AppResult[tuple[list[dict[str, str]], AdminSettingsResponse]]:
    """
    Validates conversation ownership and builds the LLM message payload and admin settings for SSE streaming.

    Args:
        conversation_id (UUID): Target conversation UUID.
        current_user (User): Authenticated user owning the conversation.
        db (AsyncSession): Active database session.
        history_limit (int): Maximum number of historical turns to include.
        schema_svc (SchemaService): Schema service instance.
        admin_settings_fn (AdminSettingsFn): Async callable returning admin settings.

    Returns:
        AppResult[tuple[list[dict[str, str]], AdminSettingsResponse]]: `Ok((messages_payload, admin_settings))` or `Err`.
    """
    conv_res = await self.repository.get_owned_conversation_result(
      conversation_id=conversation_id,
      current_user=current_user,
      db=db,
    )
    if isinstance(conv_res, Err):
      return conv_res

    history = await self.repository.load_recent_history(conversation_id, db, history_limit)
    schema_context = await asyncio.to_thread(schema_svc.get_schema_context_string)
    system_prompt = build_chat_system_prompt(schema_context)
    messages_payload: list[dict[str, str]] = [
      {"role": "system", "content": system_prompt},
      *({"role": msg.role, "content": msg.content} for msg in history if msg.role in ["user", "assistant"]),
    ]

    admin_settings = await admin_settings_fn(db)
    return Ok((messages_payload, admin_settings))

  async def stream_conversation_events(
    self,
    conversation_id: UUID,
    messages_payload: list[dict[str, str]],
    admin_settings: AdminSettingsResponse | None,
    db: AsyncSession,
    model_id: str | None,
    arena_client: LLMArenaClient,
    preview_fn: PreviewDispatchFn,
  ) -> AsyncGenerator[str, None]:
    """
    Streams Server-Sent Events (`start`, `token`, `done`, or `error`) for a conversation

    and persists the completed assistant `Message` inside a `UnitOfWork` transaction.

    Args:
        conversation_id (UUID): Target conversation UUID.
        messages_payload (list[dict[str, str]]): OpenAI-formatted prompt and history messages.
        admin_settings (AdminSettingsResponse | None): Active admin settings configuration.
        db (AsyncSession): Active database session for persisting the final message.
        model_id (str | None): Optional target model identifier.
        arena_client (LLMArenaClient): LLM Arena client instance.
        preview_fn (PreviewDispatchFn): Read-only DuckDB preview executor callable.

    Yields:
        str: Formatted SSE event frames (`start`, `token`, `done`, or `error`).
    """
    nl = chr(10)
    start_payload = json.dumps({"event": "start", "conversation_id": str(conversation_id)})
    yield f"data: {start_payload}{nl}{nl}"

    accumulated: list[str] = []
    user_msgs = [m.get("content", "") for m in messages_payload if m.get("role") == "user"]
    latest_user_msg = (user_msgs[-1] if user_msgs else "").strip()
    try:
      if model_id and model_id.strip().lower() in DIRECT_SQL_MODEL_IDS:
        direct_res = await self.arena_orchestrator.build_direct_sql_arena_response(
          messages_payload=messages_payload,
          preview_fn=preview_fn,
        )
        for word in direct_res.content.split(" "):
          token_str = word + " "
          accumulated.append(token_str)
          payload = json.dumps({"event": "token", "token": token_str})
          yield f"data: {payload}{nl}{nl}"
      elif is_model_identity_query(latest_user_msg):
        active_id = (
          model_id.strip()
          if model_id and model_id.strip()
          else (resolve_combatant_identifier(arena_client.swarm[0]) if arena_client.swarm else "unknown")
        )
        identity_sql = build_model_identity_sql_block(active_id, active_id)
        for word in identity_sql.split(" "):
          token_str = word + " "
          accumulated.append(token_str)
          payload = json.dumps({"event": "token", "token": token_str})
          yield f"data: {payload}{nl}{nl}"
      else:
        enriched_messages = enrich_messages_for_treatment_groups(messages_payload)
        async for token in arena_client.stream_tokens(
          messages=enriched_messages,
          model_id=model_id,
          admin_settings=admin_settings,
        ):
          accumulated.append(token)
          payload = json.dumps({"event": "token", "token": token})
          yield f"data: {payload}{nl}{nl}"
    except (httpx.HTTPError, SQLAlchemyError, RuntimeError, ValueError, TypeError, OSError) as exc:
      logger.exception(f"SSE token streaming failed for conversation {conversation_id}")
      classified = classify_llm_error(provider=model_id or "llm", model=model_id or "default", raw_error=exc)
      err_payload = json.dumps(
        {
          "event": "error",
          "error": str(exc),
          "code": str(classified.code),
          "remediation": str(classified.details.get("remediation") or ""),
        }
      )
      yield f"data: {err_payload}{nl}{nl}"
      return

    full_text = "".join(accumulated)
    sql = extract_and_validate_chat_sql(full_text)
    if sql is None and is_local_ollama_identifier(model_id):
      recovered_md = Gemma4SqlProvider(model_name=model_id or "gemma:2b").generate_sql_response(messages_payload)
      full_text = f"{full_text}{nl}{nl}{recovered_md}" if full_text.strip() else recovered_md
      sql = extract_and_validate_chat_sql(full_text)
    preview_obj: SqlPreviewPayload | None = None
    if sql:
      preview_obj = await preview_fn(sql)

    now = datetime.now(UTC)
    async with UnitOfWork(db):
      assistant_msg = self.repository.stage_streamed_assistant_message(
        conversation_id=conversation_id,
        full_text=full_text,
        sql_snippet=sql,
        db=db,
        now=now,
      )
    await db.refresh(assistant_msg)
    assistant_msg.sql_preview = preview_obj

    done_payload = json.dumps(
      {
        "event": "done",
        "message_id": str(assistant_msg.id),
        "content": full_text,
        "sql_snippet": sql,
        "sql_preview": preview_obj.model_dump() if preview_obj is not None else None,
      }
    )
    yield f"data: {done_payload}{nl}{nl}"


__all__ = ["AdminSettingsFn", "ChatStreamingSseController", "PreviewDispatchFn"]
