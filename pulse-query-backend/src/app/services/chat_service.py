"""
Chat Domain Service Facade Module.

Composes focused single-responsibility chat collaborators (`ConversationRepository`,
`ChatSelfCorrectionEngine`, `ChatArenaOrchestrator`, and `sql_extractor`) with
request-scoped `UnitOfWork` transaction boundaries for conversational analytics.
"""

from __future__ import annotations

import asyncio
from collections.abc import AsyncGenerator, Awaitable, Callable
from contextlib import AbstractAsyncContextManager
from datetime import UTC, datetime
import json
import logging
from uuid import UUID

import httpx
from sqlalchemy.exc import SQLAlchemyError
from sqlalchemy.ext.asyncio import AsyncSession

from app.core.result import AppResult, Err, Ok
from app.database.postgres import AsyncSessionLocal
from app.database.unit_of_work import UnitOfWork
from app.models.chat import Conversation, Message, MessageCandidate
from app.models.user import User
from app.schemas.admin import AdminSettingsResponse
from app.schemas.chat import (
  ConversationCreate,
  ConversationUpdate,
  MessageCreate,
  MessageResponse,
  MessageVoteRequest,
  SqlPreviewPayload,
)
from app.services.admin import get_admin_settings
from app.services.chat.arena_orchestrator import (
  ChatArenaOrchestrator,
  build_candidate_entities,
  deduplicate_arena_responses,
  enrich_messages_for_treatment_groups,
  resolve_combatant_identifier as _resolve_combatant_identifier,
)
from app.services.chat.conversation_repository import ConversationRepository
from app.services.chat.self_correction_engine import (
  ChatSelfCorrectionEngine,
  execute_readonly_duckdb_preview,
)
from app.services.chat.sql_extractor import (
  DIRECT_SQL_MODEL_IDS as _DIRECT_SQL_MODEL_IDS,
  build_chat_system_prompt,
  build_model_identity_sql_block,
  compute_chat_sql_hash,
  extract_and_validate_chat_sql,
  format_markdown_table as _format_markdown_table,
  is_local_ollama_identifier as _is_local_ollama_identifier,
  is_model_identity_query,
)
from app.services.llm.error_classifier import classify_llm_error
from app.services.llm_client import (
  ArenaResponse,
  Gemma4SqlProvider,
  LLMArenaClient,
  SwarmCombatantDict,
  llm_client,
  pad_arena_responses,
)
from app.services.schema import SchemaService, schema_service
from app.services.sql_generator import sql_generator

logger = logging.getLogger(__name__)

AdminSettingsFn = Callable[[AsyncSession], Awaitable[AdminSettingsResponse]]
AsyncSessionFactory = Callable[[], AbstractAsyncContextManager[AsyncSession]]


async def _dispatch_preview(sql: str, max_rows: int = 50) -> SqlPreviewPayload:
  """
  Forwards DuckDB preview execution through module-scoped `execute_readonly_duckdb_preview`.

  Args:
      sql (str): Read-only SQL query string.
      max_rows (int): Maximum rows to fetch.

  Returns:
      SqlPreviewPayload: Bounded DuckDB preview payload.
  """
  return await execute_readonly_duckdb_preview(sql, max_rows=max_rows)


class ChatService:
  """
  Domain service orchestrating conversational persistence, candidate voting,

  direct read-only DuckDB execution, and LLM Arena candidate generation via
  `ConversationRepository`, `ChatSelfCorrectionEngine`, `ChatArenaOrchestrator`,
  and atomic `UnitOfWork` scopes.
  """

  def __init__(
    self,
    repository: ConversationRepository | None = None,
    self_correction: ChatSelfCorrectionEngine | None = None,
    arena_orchestrator: ChatArenaOrchestrator | None = None,
  ) -> None:
    """
    Initializes `ChatService` with single-responsibility collaborators and background task tracking.

    Args:
        repository (ConversationRepository | None): Optional repository collaborator override.
        self_correction (ChatSelfCorrectionEngine | None): Optional self-correction collaborator override.
        arena_orchestrator (ChatArenaOrchestrator | None): Optional arena orchestrator collaborator override.
    """
    self.repository = repository if repository is not None else ConversationRepository()
    self.self_correction = self_correction if self_correction is not None else ChatSelfCorrectionEngine()
    self.arena_orchestrator = arena_orchestrator if arena_orchestrator is not None else ChatArenaOrchestrator()
    self._pending_message_tasks: dict[UUID, asyncio.Task[None]] = {}
    self._message_preview_cache = self.self_correction.message_preview_cache
    self._candidate_preview_cache = self.self_correction.candidate_preview_cache

  async def _validate_and_repair_candidate_sql(
    self,
    cand: MessageCandidate,
    model_identifier: str,
    messages_payload: list[dict[str, str]],
  ) -> SqlPreviewPayload | None:
    """
    Delegates candidate DuckDB validation and binder-error repair to `self.self_correction`.

    Args:
        cand (MessageCandidate): Candidate ORM instance.
        model_identifier (str): Associated model identifier.
        messages_payload (list[dict[str, str]]): Prompt + schema history messages.

    Returns:
        SqlPreviewPayload | None: Validated `SqlPreviewPayload` or `None` for direct SQL prose.
    """
    return await self.self_correction.validate_and_repair_candidate_sql(
      cand=cand,
      model_identifier=model_identifier,
      messages_payload=messages_payload,
      preview_fn=_dispatch_preview,
    )

  async def _build_direct_sql_arena_response(
    self,
    messages_payload: list[dict[str, str]],
  ) -> ArenaResponse:
    """
    Delegates direct DuckDB SQL candidate execution to `self.arena_orchestrator`.

    Args:
        messages_payload (list[dict[str, str]]): Conversation messages ending with user SQL.

    Returns:
        ArenaResponse: Direct SQL execution candidate response.
    """
    return await self.arena_orchestrator.build_direct_sql_arena_response(
      messages_payload=messages_payload,
      preview_fn=_dispatch_preview,
    )

  async def _collect_arena_responses(
    self,
    messages_payload: list[dict[str, str]],
    target_models: list[str] | None,
    admin_settings: AdminSettingsResponse | None,
    arena_client: LLMArenaClient,
  ) -> list[ArenaResponse]:
    """
    Delegates multi-LLM Arena collection and padding to `self.arena_orchestrator`.

    Args:
        messages_payload (list[dict[str, str]]): OpenAI-formatted conversation history.
        target_models (list[str] | None): Optional list of model IDs to query.
        admin_settings (AdminSettingsResponse | None): Active admin settings configuration.
        arena_client (LLMArenaClient): LLM Arena client instance.

    Returns:
        list[ArenaResponse]: Non-empty list of candidate responses.
    """
    return await self.arena_orchestrator.collect_arena_responses(
      messages_payload=messages_payload,
      target_models=target_models,
      admin_settings=admin_settings,
      arena_client=arena_client,
      pad_fn=pad_arena_responses,
      preview_fn=_dispatch_preview,
    )

  async def generate_assistant_reply(
    self,
    db: AsyncSession,
    conversation_id: UUID,
    history_limit: int = 10,
    target_models: list[str] | None = None,
    arena_client: LLMArenaClient = llm_client,
    schema_svc: SchemaService = schema_service,
    admin_settings_fn: AdminSettingsFn = get_admin_settings,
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
    responses = await self._collect_arena_responses(messages_payload, target_models, admin_settings, arena_client)

    is_single_direct_sql = len(responses) == 1 and responses[0].model_identifier.strip().lower() in _DIRECT_SQL_MODEL_IDS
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
        await self._validate_and_repair_candidate_sql(cand, model_key, messages_payload)

      if len(final_msg.candidates) == 1 and final_msg.candidates[0].sql_snippet:
        final_msg.sql_snippet = final_msg.candidates[0].sql_snippet
        final_msg.sql_preview = final_msg.candidates[0].sql_preview
        self._message_preview_cache[final_msg.id] = self._candidate_preview_cache[final_msg.candidates[0].id]

    return final_msg

  async def _run_background_assistant_generation(
    self,
    conversation_id: UUID,
    assistant_msg_id: UUID,
    target_models: list[str] | None = None,
    session_factory: AsyncSessionFactory | None = None,
    arena_client: LLMArenaClient = llm_client,
    schema_svc: SchemaService = schema_service,
    admin_settings_fn: AdminSettingsFn = get_admin_settings,
  ) -> None:
    """
    Executes asynchronous assistant reply generation in a background task using an independent

    database session, transitioning the placeholder `Message` from `status='pending'` to
    `status='complete'` (or `status='failed'` on unhandled exception).

    Args:
        conversation_id (UUID): Target conversation UUID.
        assistant_msg_id (UUID): Placeholder assistant message UUID.
        target_models (list[str] | None): Optional target model identifiers.
        session_factory (AsyncSessionFactory | None): Optional async database session factory override.
        arena_client (LLMArenaClient): LLM Arena client instance.
        schema_svc (SchemaService): Schema service instance.
        admin_settings_fn (AdminSettingsFn): Async callable returning admin settings.
    """
    resolved_factory = session_factory if session_factory is not None else AsyncSessionLocal
    try:
      async with resolved_factory() as bg_db:
        placeholder = await self.repository.load_pending_placeholder(conversation_id, assistant_msg_id, bg_db)
        if placeholder is None:
          return
        await self.generate_assistant_reply(
          db=bg_db,
          conversation_id=conversation_id,
          target_models=target_models,
          arena_client=arena_client,
          schema_svc=schema_svc,
          admin_settings_fn=admin_settings_fn,
          existing_assistant_msg=placeholder,
        )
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
      self._pending_message_tasks.pop(assistant_msg_id, None)

  def _spawn_background_assistant_generation(
    self,
    conversation_id: UUID,
    assistant_msg_id: UUID,
    target_models: list[str] | None = None,
    session_factory: AsyncSessionFactory | None = None,
  ) -> asyncio.Task[None]:
    """
    Spawns and registers an `asyncio.Task` running `_run_background_assistant_generation`.

    Args:
        conversation_id (UUID): Target conversation UUID.
        assistant_msg_id (UUID): Placeholder assistant message UUID.
        target_models (list[str] | None): Optional target model identifiers.
        session_factory (AsyncSessionFactory | None): Optional async database session factory override.

    Returns:
        asyncio.Task[None]: Created background asyncio task.
    """
    task = asyncio.create_task(
      self._run_background_assistant_generation(
        conversation_id=conversation_id,
        assistant_msg_id=assistant_msg_id,
        target_models=target_models,
        session_factory=session_factory,
      )
    )
    self._pending_message_tasks[assistant_msg_id] = task
    return task

  async def _hydrate_completed_message_previews(
    self,
    msg: Message,
    messages_payload: list[dict[str, str]] | None = None,
  ) -> Message:
    """
    Delegates preview hydration on completed `Message` records to `self.self_correction`.

    Args:
        msg (Message): Persisted `Message` instance.
        messages_payload (list[dict[str, str]] | None): Optional conversation context for SQL repair.

    Returns:
        Message: Hydrated `Message` instance.
    """
    return await self.self_correction.hydrate_completed_message_previews(
      msg=msg,
      messages_payload=messages_payload,
      preview_fn=_dispatch_preview,
    )

  async def generate_assistant_reply_result(
    self,
    db: AsyncSession,
    conversation_id: UUID,
    history_limit: int = 10,
    target_models: list[str] | None = None,
    arena_client: LLMArenaClient = llm_client,
    schema_svc: SchemaService = schema_service,
    admin_settings_fn: AdminSettingsFn = get_admin_settings,
  ) -> AppResult[Message]:
    """
    Executes `generate_assistant_reply` and returns the persisted assistant `Message` wrapped in `AppResult[Message]`.

    Args:
        db (AsyncSession): Active transactional database session.
        conversation_id (UUID): Target conversation UUID.
        history_limit (int): Maximum number of prior turns to include.
        target_models (list[str] | None): Optional list of specific model IDs to query.
        arena_client (LLMArenaClient): LLM Arena client instance.
        schema_svc (SchemaService): Schema service instance.
        admin_settings_fn (AdminSettingsFn): Async callable returning admin settings.

    Returns:
        AppResult[Message]: `Ok(assistant_message)` with loaded `candidates`.
    """
    msg = await self.generate_assistant_reply(
      db=db,
      conversation_id=conversation_id,
      history_limit=history_limit,
      target_models=target_models,
      arena_client=arena_client,
      schema_svc=schema_svc,
      admin_settings_fn=admin_settings_fn,
    )
    return Ok(msg)

  async def list_conversations_result(
    self,
    current_user: User,
    db: AsyncSession,
    limit: int = 50,
    offset: int = 0,
  ) -> AppResult[list[Conversation]]:
    """
    Lists recent conversations owned by `current_user` wrapped in `AppResult`.

    Args:
        current_user (User): Authenticated user.
        db (AsyncSession): Active database session.
        limit (int): Maximum number of conversations to return.
        offset (int): Pagination offset.

    Returns:
        AppResult[list[Conversation]]: `Ok(conversations)` ordered newest first.
    """
    return await self.repository.list_conversations_result(
      current_user=current_user,
      db=db,
      limit=limit,
      offset=offset,
    )

  async def create_conversation_result(
    self,
    payload: ConversationCreate,
    current_user: User,
    db: AsyncSession,
    reply_fn: Callable[..., Awaitable[Message]] | None = None,
    session_factory: AsyncSessionFactory | None = None,
  ) -> AppResult[Conversation]:
    """
    Creates a new conversation and optionally seeds the initial user message and assistant reply

    atomically within a single request-scoped `UnitOfWork`.

    Args:
        payload (ConversationCreate): Creation payload (`title`, `message`, `target_models`, `async_poll`).
        current_user (User): Authenticated owner.
        db (AsyncSession): Active database session.
        reply_fn (Callable[..., Awaitable[Message]] | None): Optional reply generator override.
        session_factory (AsyncSessionFactory | None): Optional async database session factory for background generation.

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
          generator = reply_fn if reply_fn is not None else self.generate_assistant_reply
          await generator(db, conv.id, target_models=payload.target_models)

    if pending_assistant is not None:
      await db.refresh(pending_assistant)
      self._spawn_background_assistant_generation(
        conversation_id=conv.id,
        assistant_msg_id=pending_assistant.id,
        target_models=payload.target_models,
        session_factory=session_factory,
      )

    loaded = await self.repository.load_conversation_with_messages(conv.id, db, conv)
    for msg in loaded.messages:
      if msg.role == "assistant":
        await self._hydrate_completed_message_previews(msg)
    return Ok(loaded)

  async def get_owned_conversation_result(
    self,
    conversation_id: UUID,
    current_user: User,
    db: AsyncSession,
    accept_language: str | None = None,
  ) -> AppResult[Conversation]:
    """
    Fetches a conversation owned by `current_user`, returning an explicit `AppResult`.

    Args:
        conversation_id (UUID): Target conversation UUID.
        current_user (User): Authenticated user.
        db (AsyncSession): Active database session.
        accept_language (str | None): Optional HTTP `Accept-Language` header for localized error messages.

    Returns:
        AppResult[Conversation]: `Ok(Conversation)` if found and owned, else `Err(AppError)`.
    """
    return await self.repository.get_owned_conversation_result(
      conversation_id=conversation_id,
      current_user=current_user,
      db=db,
      accept_language=accept_language,
    )

  async def update_conversation_result(
    self,
    conversation_id: UUID,
    payload: ConversationUpdate,
    current_user: User,
    db: AsyncSession,
  ) -> AppResult[Conversation]:
    """
    Updates the title of an existing conversation owned by `current_user`.

    Args:
        conversation_id (UUID): Target conversation UUID.
        payload (ConversationUpdate): Title update payload.
        current_user (User): Authenticated user.
        db (AsyncSession): Active database session.

    Returns:
        AppResult[Conversation]: `Ok(Conversation)` or `Err(AppError)`.
    """
    conv_res = await self.get_owned_conversation_result(conversation_id, current_user, db)
    if isinstance(conv_res, Err):
      return conv_res

    conv = conv_res.value
    async with UnitOfWork(db):
      conv.title = payload.title
    await db.refresh(conv)
    return Ok(conv)

  async def delete_conversation_result(
    self,
    conversation_id: UUID,
    current_user: User,
    db: AsyncSession,
  ) -> AppResult[bool]:
    """
    Deletes a conversation and cascades to its messages and candidates.

    Args:
        conversation_id (UUID): Target conversation UUID.
        current_user (User): Authenticated user.
        db (AsyncSession): Active database session.

    Returns:
        AppResult[bool]: `Ok(True)` if deleted, else `Err(AppError)`.
    """
    conv_res = await self.get_owned_conversation_result(conversation_id, current_user, db)
    if isinstance(conv_res, Err):
      return conv_res

    async with UnitOfWork(db):
      await db.delete(conv_res.value)
    return Ok(True)

  async def get_messages_result(
    self,
    conversation_id: UUID,
    current_user: User,
    db: AsyncSession,
  ) -> AppResult[list[Message]]:
    """
    Returns ordered messages and candidates for a conversation owned by `current_user`,

    hydrating `status` and `sql_preview` on completed messages.

    Args:
        conversation_id (UUID): Target conversation UUID.
        current_user (User): Authenticated user.
        db (AsyncSession): Active database session.

    Returns:
        AppResult[list[Message]]: `Ok(messages)` or `Err(AppError)`.
    """
    conv_res = await self.get_owned_conversation_result(conversation_id, current_user, db)
    if isinstance(conv_res, Err):
      return conv_res

    messages = await self.repository.list_conversation_messages(conversation_id, db)
    for msg in messages:
      if msg.role == "assistant":
        await self._hydrate_completed_message_previews(msg)
    return Ok(messages)

  get_conversation_messages_result = get_messages_result

  async def get_message_result(
    self,
    conversation_id: UUID,
    message_id: UUID,
    current_user: User,
    db: AsyncSession,
  ) -> AppResult[MessageResponse]:
    """
    Queries a single `Message` (and its `candidates`) within `conversation_id` for status polling.

    Args:
        conversation_id (UUID): Target conversation UUID.
        message_id (UUID): Target message UUID.
        current_user (User): Authenticated user owning the conversation.
        db (AsyncSession): Active database session.

    Returns:
        AppResult[MessageResponse]: `Ok(MessageResponse)` or `Err(AppError)`.
    """
    conv_res = await self.get_owned_conversation_result(conversation_id, current_user, db)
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
    schema_context = await asyncio.to_thread(schema_service.get_schema_context_string)
    system_prompt = build_chat_system_prompt(schema_context)
    messages_payload: list[dict[str, str]] = [
      {"role": "system", "content": system_prompt},
      *({"role": h_msg.role, "content": h_msg.content} for h_msg in hist_objs),
    ]

    async with UnitOfWork(db):
      await self._hydrate_completed_message_previews(msg_obj, messages_payload=messages_payload)
    return Ok(MessageResponse.model_validate(msg_obj))

  async def send_message_result(
    self,
    conversation_id: UUID,
    payload: MessageCreate,
    current_user: User,
    db: AsyncSession,
    reply_fn: Callable[..., Awaitable[Message]] | None = None,
    session_factory: AsyncSessionFactory | None = None,
  ) -> AppResult[Message]:
    """
    Appends a user message to `conversation_id` and generates assistant candidates synchronously

    or asynchronously within an atomic `UnitOfWork` scope.

    Args:
        conversation_id (UUID): Target conversation UUID.
        payload (MessageCreate): User message payload.
        current_user (User): Authenticated user.
        db (AsyncSession): Active database session.
        reply_fn (Callable[..., Awaitable[Message]] | None): Optional reply generator override.
        session_factory (AsyncSessionFactory | None): Optional async database session factory for background generation.

    Returns:
        AppResult[Message]: `Ok(assistant_message)` or `Err(AppError)`.
    """
    conv_res = await self.get_owned_conversation_result(conversation_id, current_user, db)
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
      self._spawn_background_assistant_generation(
        conversation_id=conversation_id,
        assistant_msg_id=pending_assistant.id,
        target_models=payload.target_models,
        session_factory=session_factory,
      )
      return Ok(pending_assistant)

    async with UnitOfWork(db):
      self.repository.stage_user_message(conversation_id, payload.content, db, now)
      conv.updated_at = now
      await db.flush()
      generator = reply_fn if reply_fn is not None else self.generate_assistant_reply
      reply = await generator(db, conversation_id, target_models=payload.target_models)
    return Ok(reply)

  async def vote_candidate_result(
    self,
    conversation_id: UUID,
    message_id: UUID,
    payload: MessageVoteRequest,
    current_user: User,
    db: AsyncSession,
  ) -> AppResult[Message]:
    """
    Records a user's vote for a candidate belonging to `message_id` inside `conversation_id`.

    Args:
        conversation_id (UUID): Target conversation UUID.
        message_id (UUID): Target assistant message UUID.
        payload (MessageVoteRequest): Selected candidate UUID payload.
        current_user (User): Authenticated user.
        db (AsyncSession): Active database session.

    Returns:
        AppResult[Message]: `Ok(updated_message)` or `Err(AppError)`.
    """
    conv_res = await self.get_owned_conversation_result(conversation_id, current_user, db)
    if isinstance(conv_res, Err):
      return conv_res

    msg_res = await self.repository.get_message_with_candidates_result(
      conversation_id=conversation_id,
      message_id=message_id,
      db=db,
      assistant_only=True,
    )
    if isinstance(msg_res, Err):
      return msg_res

    target_res = self.repository.find_vote_target_result(msg_res.value, payload)
    if isinstance(target_res, Err):
      return target_res

    async with UnitOfWork(db):
      updated = self.repository.apply_candidate_vote(msg_res.value, target_res.value)
    return Ok(updated)

  async def prepare_stream_context_result(
    self,
    conversation_id: UUID,
    current_user: User,
    db: AsyncSession,
    history_limit: int = 10,
    schema_svc: SchemaService = schema_service,
    admin_settings_fn: AdminSettingsFn = get_admin_settings,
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
    conv_res = await self.get_owned_conversation_result(conversation_id, current_user, db)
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
    model_id: str | None = None,
    arena_client: LLMArenaClient = llm_client,
  ) -> AsyncGenerator[str, None]:
    """
    Streams Server-Sent Events (`start`, `token`, `done`, or `error`) for a conversation.

    Persists the final assistant `Message` inside a `UnitOfWork` transaction.

    Args:
        conversation_id (UUID): Target conversation UUID.
        messages_payload (list[dict[str, str]]): OpenAI-formatted prompt and history messages.
        admin_settings (AdminSettingsResponse | None): Active admin settings configuration.
        db (AsyncSession): Active database session for persisting the final message.
        model_id (str | None): Optional target model identifier.
        arena_client (LLMArenaClient): LLM Arena client instance.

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
      if model_id and model_id.strip().lower() in _DIRECT_SQL_MODEL_IDS:
        direct_res = await self._build_direct_sql_arena_response(messages_payload)
        for word in direct_res.content.split(" "):
          token_str = word + " "
          accumulated.append(token_str)
          payload = json.dumps({"event": "token", "token": token_str})
          yield f"data: {payload}{nl}{nl}"
      elif is_model_identity_query(latest_user_msg):
        active_id = (
          model_id.strip()
          if model_id and model_id.strip()
          else (_resolve_combatant_identifier(arena_client.swarm[0]) if arena_client.swarm else "unknown")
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
    if sql is None and _is_local_ollama_identifier(model_id):
      recovered_md = Gemma4SqlProvider(model_name=model_id or "gemma:2b").generate_sql_response(messages_payload)
      full_text = f"{full_text}{nl}{nl}{recovered_md}" if full_text.strip() else recovered_md
      sql = extract_and_validate_chat_sql(full_text)
    preview_obj: SqlPreviewPayload | None = None
    if sql:
      preview_obj = await execute_readonly_duckdb_preview(sql)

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


chat_service = ChatService()

__all__ = [
  "AdminSettingsFn",
  "AsyncSessionFactory",
  "ChatService",
  "SwarmCombatantDict",
  "_format_markdown_table",
  "_is_local_ollama_identifier",
  "build_chat_system_prompt",
  "build_model_identity_sql_block",
  "chat_service",
  "compute_chat_sql_hash",
  "deduplicate_arena_responses",
  "enrich_messages_for_treatment_groups",
  "execute_readonly_duckdb_preview",
  "extract_and_validate_chat_sql",
  "is_model_identity_query",
  "sql_generator",
]
