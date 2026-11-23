"""
Message Lifecycle Coordinator for Conversational Analytics.

Coordinates synchronous and asynchronous (`async_poll=True`) message lifecycles,
persisting all message status transitions (`'pending'`, `'complete'`, `'failed'`)
in PostgreSQL `messages` so multi-worker status polling never relies on process-local
job state, while retaining strong local `asyncio.Task` references until completion.
"""

from __future__ import annotations

import asyncio
from collections.abc import Awaitable, Callable
from contextlib import AbstractAsyncContextManager
from datetime import UTC, datetime
import logging

from sqlalchemy.ext.asyncio import AsyncSession

from app.core.result import AppResult, Err, Ok
from app.database.unit_of_work import UnitOfWork
from app.schemas.admin import AdminSettingsResponse
from app.schemas.chat import (
  ConversationCreate,
  MessageCreate,
  MessageResponse,
)
from app.services.chat.arena_orchestrator import ChatArenaOrchestrator, build_candidate_entities
from app.services.chat.sql_extractor import DIRECT_SQL_MODEL_IDS, build_chat_system_prompt
from app.services.llm.any_llm_adapter import ArenaResponse
from typing import TYPE_CHECKING

if TYPE_CHECKING:
  from app.services.schema import SchemaService
  from app.services.llm_client import LLMArenaClient
  from app.services.chat.streaming_sse_controller import PreviewDispatchFn as PreviewFn
  from app.services.chat.self_correction_engine import ChatSelfCorrectionEngine
  from app.services.chat.conversation_repository import ConversationRepository
  from app.models.user import User
  from app.models.chat import Conversation, Message
  from uuid import UUID

logger = logging.getLogger(__name__)

AdminSettingsFn = Callable[[AsyncSession], Awaitable[AdminSettingsResponse]]
AsyncSessionFactory = Callable[[], AbstractAsyncContextManager[AsyncSession]]
PadArenaFn = Callable[..., Awaitable[list[ArenaResponse]]]


class MessageLifecycleCoordinator:
  """
  Single-responsibility coordinator managing assistant reply generation, PostgreSQL

  placeholder lifecycle transitions, and conversation/message read-write flows.
  """

  def __init__(
    self,
    repository: ConversationRepository,
    self_correction: ChatSelfCorrectionEngine,
    arena_orchestrator: ChatArenaOrchestrator,
  ) -> None:
    """
    Initializes `MessageLifecycleCoordinator` with its persistence, repair, and arena collaborators.

    Args:
        repository (ConversationRepository): Conversation and message ORM repository.
        self_correction (ChatSelfCorrectionEngine): DuckDB SQL validation and repair engine.
        arena_orchestrator (ChatArenaOrchestrator): Multi-model Arena response collector.
    """
    self.repository = repository
    self.self_correction = self_correction
    self.arena_orchestrator = arena_orchestrator
    self.active_tasks: dict[UUID, asyncio.Task[None]] = {}

  async def generate_assistant_reply(
    self,
    db: AsyncSession,
    conversation_id: UUID,
    history_limit: int,
    target_models: list[str] | None,
    arena_client: LLMArenaClient,
    schema_svc: SchemaService,
    admin_settings_fn: AdminSettingsFn,
    pad_fn: PadArenaFn,
    preview_fn: PreviewFn,
    existing_assistant_msg: Message | None = None,
  ) -> Message:
    """
    Orchestrates the AI interaction loop with Arena Voting and persists `MessageCandidate`

    records atomically within a `UnitOfWork` scope.

    Args:
        db (AsyncSession): Active transactional database session.
        conversation_id (UUID): Target conversation UUID.
        history_limit (int): Maximum number of prior turns to include.
        target_models (list[str] | None): Optional list of specific model IDs to query.
        arena_client (LLMArenaClient): LLM Arena client instance.
        schema_svc (SchemaService): Schema service instance.
        admin_settings_fn (AdminSettingsFn): Async callable returning admin settings.
        pad_fn (PadArenaFn): Arena padding callable.
        preview_fn (PreviewFn): Read-only DuckDB preview callable.
        existing_assistant_msg (Message | None): Optional pre-created placeholder assistant message (`status='pending'`).

    Returns:
        Message: Persisted assistant `Message` instance with loaded `candidates`.
    """
    exclude_id = existing_assistant_msg.id if existing_assistant_msg is not None else None
    history_objs = await self.repository.load_recent_history(
      conversation_id=conversation_id,
      db=db,
      history_limit=history_limit,
      exclude_message_id=exclude_id,
    )

    schema_context = await asyncio.to_thread(schema_svc.get_schema_context_string)
    system_prompt = build_chat_system_prompt(schema_context)
    messages_payload: list[dict[str, str]] = [
      {"role": "system", "content": system_prompt},
      *({"role": msg.role, "content": msg.content} for msg in history_objs),
    ]

    admin_settings = await admin_settings_fn(db)
    responses = await self.arena_orchestrator.collect_arena_responses(
      messages_payload=messages_payload,
      target_models=target_models,
      admin_settings=admin_settings,
      arena_client=arena_client,
      pad_fn=pad_fn,
      preview_fn=preview_fn,
    )

    is_single_direct_sql = len(responses) == 1 and responses[0].model_identifier.strip().lower() in DIRECT_SQL_MODEL_IDS
    initial_content = (
      responses[0].content if is_single_direct_sql else "Multiple options generated. Please select the best response."
    )

    now = datetime.now(UTC)
    async with UnitOfWork(db):
      assistant_msg = await self.repository.stage_assistant_reply_and_touch_conversation(
        db=db,
        conversation_id=conversation_id,
        initial_content=initial_content,
        now=now,
        existing_assistant_msg=existing_assistant_msg,
      )
      candidate_entities = build_candidate_entities(assistant_msg.id, responses)
      self.repository.add_candidates(db, candidate_entities)
      final_msg = await self.repository.reload_message_with_candidates(
        message_id=assistant_msg.id,
        db=db,
        fallback_msg=assistant_msg,
      )

      for res, cand in zip(responses, final_msg.candidates, strict=False):
        model_key = res.model_identifier if not res.is_fallback else f"fallback:{res.model_identifier}"
        await self.self_correction.validate_and_repair_candidate_sql(
          cand=cand,
          model_identifier=model_key,
          messages_payload=messages_payload,
          preview_fn=preview_fn,
        )

      if len(final_msg.candidates) == 1 and final_msg.candidates[0].sql_snippet:
        final_msg.sql_snippet = final_msg.candidates[0].sql_snippet
        final_msg.sql_preview = final_msg.candidates[0].sql_preview
        self.self_correction.message_preview_cache[final_msg.id] = self.self_correction.candidate_preview_cache[
          final_msg.candidates[0].id
        ]

    return final_msg

  async def run_background_assistant_generation(
    self,
    conversation_id: UUID,
    assistant_msg_id: UUID,
    resolved_factory: AsyncSessionFactory,
    reply_runner_fn: Callable[[AsyncSession, Message], Awaitable[Message]],
  ) -> None:
    """
    Executes asynchronous assistant reply generation in an independent PostgreSQL session,

    transitioning `messages.status` from `'pending'` to `'complete'` or `'failed'`.

    Args:
        conversation_id (UUID): Target conversation UUID.
        assistant_msg_id (UUID): Placeholder assistant message UUID.
        resolved_factory (AsyncSessionFactory): Database session factory creating isolated async sessions.
        reply_runner_fn (Callable[[AsyncSession, Message], Awaitable[Message]]): Bound reply generator.
    """
    try:
      async with resolved_factory() as bg_db:
        placeholder = await self.repository.load_pending_placeholder(conversation_id, assistant_msg_id, bg_db)
        if placeholder is None:
          return
        await reply_runner_fn(bg_db, placeholder)
    except Exception as exc:
      logger.exception(f"Background assistant generation failed for message {assistant_msg_id}")
      try:
        async with resolved_factory() as err_db, UnitOfWork(err_db):
          await self.repository.mark_placeholder_failed(
            assistant_msg_id=assistant_msg_id,
            error_message=f"Assistant generation failed: {exc!s}",
            db=err_db,
          )
      except Exception:
        logger.exception(f"Failed recording background error state for {assistant_msg_id}")
    finally:
      self.active_tasks.pop(assistant_msg_id, None)

  async def create_conversation_result(
    self,
    payload: ConversationCreate,
    current_user: User,
    db: AsyncSession,
    reply_fn: Callable[..., Awaitable[Message]],
    spawn_bg_fn: Callable[[UUID, UUID, list[str] | None], asyncio.Task[None]],
    preview_fn: PreviewFn,
  ) -> AppResult[Conversation]:
    """
    Creates a new conversation and seeds the optional initial turn synchronously or via PostgreSQL `status='pending'`.

    Args:
        payload (ConversationCreate): Creation payload (`title`, `message`, `target_models`, `async_poll`).
        current_user (User): Authenticated owner.
        db (AsyncSession): Active database session.
        reply_fn (Callable[..., Awaitable[Message]]): Synchronous assistant reply generator.
        spawn_bg_fn (Callable[[UUID, UUID, list[str] | None], asyncio.Task[None]]): Background task spawner.
        preview_fn (PreviewFn): Read-only DuckDB preview callable.

    Returns:
        AppResult[Conversation]: `Ok(conversation)` with loaded `messages` and `candidates`.
    """
    now = datetime.now(UTC)
    pending_assistant: Message | None = None

    async with UnitOfWork(db):
      conv = await self.repository.stage_new_conversation(payload, current_user, db, now)
      if payload.message:
        self.repository.stage_user_message(conv.id, payload.message, db, now)
        if payload.async_poll:
          pending_assistant = self.repository.stage_pending_assistant_message(conv.id, db, now)
        else:
          await db.flush()
          await reply_fn(db, conv.id, target_models=payload.target_models)

    if pending_assistant is not None:
      await db.refresh(pending_assistant)
      spawn_bg_fn(conv.id, pending_assistant.id, payload.target_models)

    loaded = await self.repository.load_conversation_with_messages(conv.id, db, conv)
    for msg in loaded.messages:
      if msg.role == "assistant":
        await self.self_correction.hydrate_completed_message_previews(msg=msg, preview_fn=preview_fn)
    return Ok(loaded)

  async def get_messages_result(
    self,
    conversation_id: UUID,
    current_user: User,
    db: AsyncSession,
    preview_fn: PreviewFn,
  ) -> AppResult[list[Message]]:
    """
    Returns ordered messages and candidates for `conversation_id`, hydrating completed DuckDB previews.

    Args:
        conversation_id (UUID): Target conversation UUID.
        current_user (User): Authenticated user.
        db (AsyncSession): Active database session.
        preview_fn (PreviewFn): Read-only DuckDB preview callable.

    Returns:
        AppResult[list[Message]]: `Ok(messages)` or `Err(AppError)`.
    """
    conv_res = await self.repository.get_owned_conversation_result(
      conversation_id=conversation_id,
      current_user=current_user,
      db=db,
    )
    if isinstance(conv_res, Err):
      return conv_res

    messages = await self.repository.list_conversation_messages(conversation_id, db)
    for msg in messages:
      if msg.role == "assistant":
        await self.self_correction.hydrate_completed_message_previews(msg=msg, preview_fn=preview_fn)
    return Ok(messages)

  async def get_message_result(
    self,
    conversation_id: UUID,
    message_id: UUID,
    current_user: User,
    db: AsyncSession,
    schema_svc: SchemaService,
    preview_fn: PreviewFn,
  ) -> AppResult[MessageResponse]:
    """
    Queries a single `Message` from PostgreSQL for multi-worker status polling (`pending`, `complete`, `failed`).

    Args:
        conversation_id (UUID): Target conversation UUID.
        message_id (UUID): Target message UUID.
        current_user (User): Authenticated user owning the conversation.
        db (AsyncSession): Active database session.
        schema_svc (SchemaService): Schema context provider.
        preview_fn (PreviewFn): Read-only DuckDB preview callable.

    Returns:
        AppResult[MessageResponse]: `Ok(MessageResponse)` or `Err(AppError)`.
    """
    conv_res = await self.repository.get_owned_conversation_result(
      conversation_id=conversation_id,
      current_user=current_user,
      db=db,
    )
    if isinstance(conv_res, Err):
      return conv_res

    msg_res = await self.repository.get_message_with_candidates_result(conversation_id, message_id, db)
    if isinstance(msg_res, Err):
      return msg_res
    msg_obj = msg_res.value

    if msg_obj.status == "pending":
      return Ok(MessageResponse.model_validate(msg_obj))

    hist_objs = await self.repository.load_recent_history(
      conversation_id=conversation_id,
      db=db,
      history_limit=10,
      exclude_message_id=msg_obj.id,
    )
    schema_context = await asyncio.to_thread(schema_svc.get_schema_context_string)
    system_prompt = build_chat_system_prompt(schema_context)
    messages_payload: list[dict[str, str]] = [
      {"role": "system", "content": system_prompt},
      *({"role": h_msg.role, "content": h_msg.content} for h_msg in hist_objs),
    ]

    async with UnitOfWork(db):
      await self.self_correction.hydrate_completed_message_previews(
        msg=msg_obj,
        messages_payload=messages_payload,
        preview_fn=preview_fn,
      )
    return Ok(MessageResponse.model_validate(msg_obj))

  async def send_message_result(
    self,
    conversation_id: UUID,
    payload: MessageCreate,
    current_user: User,
    db: AsyncSession,
    reply_fn: Callable[..., Awaitable[Message]],
    spawn_bg_fn: Callable[[UUID, UUID, list[str] | None], asyncio.Task[None]],
  ) -> AppResult[Message]:
    """
    Appends a user message to `conversation_id` and generates assistant candidates synchronously or asynchronously.

    Args:
        conversation_id (UUID): Target conversation UUID.
        payload (MessageCreate): User message payload.
        current_user (User): Authenticated user.
        db (AsyncSession): Active database session.
        reply_fn (Callable[..., Awaitable[Message]]): Synchronous assistant reply generator.
        spawn_bg_fn (Callable[[UUID, UUID, list[str] | None], asyncio.Task[None]]): Background task spawner.

    Returns:
        AppResult[Message]: `Ok(assistant_message)` or `Err(AppError)`.
    """
    conv_res = await self.repository.get_owned_conversation_result(
      conversation_id=conversation_id,
      current_user=current_user,
      db=db,
    )
    if isinstance(conv_res, Err):
      return conv_res

    conv = conv_res.value
    now = datetime.now(UTC)

    if payload.async_poll:
      async with UnitOfWork(db):
        self.repository.stage_user_message(conversation_id, payload.content, db, now)
        conv.updated_at = now
        pending_assistant = self.repository.stage_pending_assistant_message(conversation_id, db, now)
      await db.refresh(pending_assistant)
      pending_assistant.candidates = []
      spawn_bg_fn(conversation_id, pending_assistant.id, payload.target_models)
      return Ok(pending_assistant)

    async with UnitOfWork(db):
      self.repository.stage_user_message(conversation_id, payload.content, db, now)
      conv.updated_at = now
      await db.flush()
      reply = await reply_fn(db, conversation_id, target_models=payload.target_models)
    return Ok(reply)


__all__ = ["AdminSettingsFn", "AsyncSessionFactory", "MessageLifecycleCoordinator"]
