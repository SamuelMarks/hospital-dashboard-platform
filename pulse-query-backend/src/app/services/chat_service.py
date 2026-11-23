"""
Chat Domain Service Facade Module.

Composes focused single-responsibility chat collaborators:
1. `ConversationRepository`: PostgreSQL ORM queries and staging helpers.
2. `ChatSelfCorrectionEngine`: DuckDB read-only preview validation, caching, and SQL repair.
3. `ChatArenaOrchestrator`: Multi-model Arena dispatch, padding, and candidate deduplication.
4. `MessageLifecycleCoordinator`: Synchronous and PostgreSQL-persisted async message lifecycles.
5. `ChatCandidateVotingService`: Candidate voting and conversation metadata mutations.
6. `ChatStreamingSseController`: Server-Sent Events (`start`, `token`, `done`, `error`) streaming.
"""

from __future__ import annotations

import asyncio
from collections.abc import AsyncGenerator, Awaitable, Callable
from contextlib import AbstractAsyncContextManager

from sqlalchemy.ext.asyncio import AsyncSession

from app.core.result import AppResult, Ok
from app.database.postgres import AsyncSessionLocal
from app.schemas.admin import AdminSettingsResponse
from app.services.admin import get_admin_settings
from app.services.chat.arena_orchestrator import (
  ChatArenaOrchestrator,
  deduplicate_arena_responses,
  enrich_messages_for_treatment_groups,
)
from app.services.chat.candidate_voting_service import ChatCandidateVotingService
from app.services.chat.conversation_repository import ConversationRepository
from app.services.chat.message_lifecycle_coordinator import MessageLifecycleCoordinator
from app.services.chat.self_correction_engine import (
  ChatSelfCorrectionEngine,
  execute_readonly_duckdb_preview,
)
from app.services.chat.sql_extractor import (
  build_chat_system_prompt,
  build_model_identity_sql_block,
  compute_chat_sql_hash,
  extract_and_validate_chat_sql,
  format_markdown_table as _format_markdown_table,
  is_local_ollama_identifier as _is_local_ollama_identifier,
  is_model_identity_query,
)
from app.services.chat.streaming_sse_controller import ChatStreamingSseController
from app.services.llm_client import (
  ArenaResponse,
  LLMArenaClient,
  SwarmCombatantDict,
  llm_client,
  pad_arena_responses,
)
from app.services.schema import SchemaService, schema_service
from app.services.sql_generator import sql_generator
from typing import TYPE_CHECKING

if TYPE_CHECKING:
  from app.schemas.chat import (
    ConversationCreate,
    ConversationUpdate,
    MessageCreate,
    MessageResponse,
    MessageVoteRequest,
    SqlPreviewPayload,
  )
  from app.models.user import User
  from app.models.chat import Conversation, Message, MessageCandidate
  from uuid import UUID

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
  """Lean domain service facade composing lifecycle, voting, and SSE streaming collaborators."""

  def __init__(
    self,
    repository: ConversationRepository | None = None,
    self_correction: ChatSelfCorrectionEngine | None = None,
    arena_orchestrator: ChatArenaOrchestrator | None = None,
    voting_service: ChatCandidateVotingService | None = None,
    lifecycle_coordinator: MessageLifecycleCoordinator | None = None,
    streaming_controller: ChatStreamingSseController | None = None,
  ) -> None:
    """
    Initializes `ChatService` via explicit composition of single-responsibility collaborators.

    Args:
        repository (ConversationRepository | None): Optional repository collaborator override.
        self_correction (ChatSelfCorrectionEngine | None): Optional self-correction collaborator override.
        arena_orchestrator (ChatArenaOrchestrator | None): Optional arena orchestrator collaborator override.
        voting_service (ChatCandidateVotingService | None): Optional candidate voting collaborator override.
        lifecycle_coordinator (MessageLifecycleCoordinator | None): Optional message lifecycle coordinator override.
        streaming_controller (ChatStreamingSseController | None): Optional SSE streaming controller override.
    """
    self.repository = repository if repository is not None else ConversationRepository()
    self.self_correction = self_correction if self_correction is not None else ChatSelfCorrectionEngine()
    self.arena_orchestrator = arena_orchestrator if arena_orchestrator is not None else ChatArenaOrchestrator()
    self.voting_service = voting_service if voting_service is not None else ChatCandidateVotingService(self.repository)
    self.lifecycle_coordinator = (
      lifecycle_coordinator
      if lifecycle_coordinator is not None
      else MessageLifecycleCoordinator(self.repository, self.self_correction, self.arena_orchestrator)
    )
    self.streaming_controller = (
      streaming_controller
      if streaming_controller is not None
      else ChatStreamingSseController(self.repository, self.arena_orchestrator)
    )
    self._pending_message_tasks = self.lifecycle_coordinator.active_tasks
    self._message_preview_cache = self.self_correction.message_preview_cache
    self._candidate_preview_cache = self.self_correction.candidate_preview_cache

  async def _validate_and_repair_candidate_sql(
    self, cand: MessageCandidate, model_identifier: str, messages_payload: list[dict[str, str]]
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
      cand=cand, model_identifier=model_identifier, messages_payload=messages_payload, preview_fn=_dispatch_preview
    )

  async def _build_direct_sql_arena_response(self, messages_payload: list[dict[str, str]]) -> ArenaResponse:
    """
    Delegates direct DuckDB SQL candidate execution to `self.arena_orchestrator`.

    Args:
        messages_payload (list[dict[str, str]]): Conversation messages ending with user SQL.

    Returns:
        ArenaResponse: Direct SQL execution candidate response.
    """
    return await self.arena_orchestrator.build_direct_sql_arena_response(
      messages_payload=messages_payload, preview_fn=_dispatch_preview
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
    Delegates AI interaction loop and atomic `MessageCandidate` persistence to `self.lifecycle_coordinator`.

    Args:
        db (AsyncSession): Active transactional database session.
        conversation_id (UUID): Target conversation UUID.
        history_limit (int): Maximum number of prior turns to include.
        target_models (list[str] | None): Optional list of specific model IDs to query.
        arena_client (LLMArenaClient): LLM Arena client instance.
        schema_svc (SchemaService): Schema service instance.
        admin_settings_fn (AdminSettingsFn): Async callable returning admin settings.
        existing_assistant_msg (Message | None): Optional pre-created placeholder assistant message.

    Returns:
        Message: Persisted assistant `Message` instance with loaded `candidates`.
    """
    return await self.lifecycle_coordinator.generate_assistant_reply(
      db=db,
      conversation_id=conversation_id,
      history_limit=history_limit,
      target_models=target_models,
      arena_client=arena_client,
      schema_svc=schema_svc,
      admin_settings_fn=admin_settings_fn,
      pad_fn=pad_arena_responses,
      preview_fn=_dispatch_preview,
      existing_assistant_msg=existing_assistant_msg,
    )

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
    Delegates background assistant generation and PostgreSQL `messages.status` updates to `self.lifecycle_coordinator`.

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
    await self.lifecycle_coordinator.run_background_assistant_generation(
      conversation_id=conversation_id,
      assistant_msg_id=assistant_msg_id,
      resolved_factory=resolved_factory,
      reply_runner_fn=lambda bg_db, placeholder: self.generate_assistant_reply(
        db=bg_db,
        conversation_id=conversation_id,
        target_models=target_models,
        arena_client=arena_client,
        schema_svc=schema_svc,
        admin_settings_fn=admin_settings_fn,
        existing_assistant_msg=placeholder,
      ),
    )

  def _spawn_background_assistant_generation(
    self,
    conversation_id: UUID,
    assistant_msg_id: UUID,
    target_models: list[str] | None = None,
    session_factory: AsyncSessionFactory | None = None,
  ) -> asyncio.Task[None]:
    """
    Spawns an `asyncio.Task` retaining a local strong reference until PostgreSQL status update completes.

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
    self.lifecycle_coordinator.active_tasks[assistant_msg_id] = task
    return task

  async def _hydrate_completed_message_previews(
    self, msg: Message, messages_payload: list[dict[str, str]] | None = None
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
      msg=msg, messages_payload=messages_payload, preview_fn=_dispatch_preview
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
    return Ok(
      await self.generate_assistant_reply(
        db=db,
        conversation_id=conversation_id,
        history_limit=history_limit,
        target_models=target_models,
        arena_client=arena_client,
        schema_svc=schema_svc,
        admin_settings_fn=admin_settings_fn,
      )
    )

  async def list_conversations_result(
    self, current_user: User, db: AsyncSession, limit: int = 50, offset: int = 0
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
    return await self.repository.list_conversations_result(current_user=current_user, db=db, limit=limit, offset=offset)

  async def create_conversation_result(
    self,
    payload: ConversationCreate,
    current_user: User,
    db: AsyncSession,
    reply_fn: Callable[..., Awaitable[Message]] | None = None,
    session_factory: AsyncSessionFactory | None = None,
  ) -> AppResult[Conversation]:
    """
    Delegates conversation creation and optional initial message execution to `self.lifecycle_coordinator`.

    Args:
        payload (ConversationCreate): Creation payload (`title`, `message`, `target_models`, `async_poll`).
        current_user (User): Authenticated owner.
        db (AsyncSession): Active database session.
        reply_fn (Callable[..., Awaitable[Message]] | None): Optional reply generator override.
        session_factory (AsyncSessionFactory | None): Optional async database session factory.

    Returns:
        AppResult[Conversation]: `Ok(conversation)` with loaded `messages` and `candidates`.
    """
    generator = reply_fn if reply_fn is not None else self.generate_assistant_reply
    return await self.lifecycle_coordinator.create_conversation_result(
      payload=payload,
      current_user=current_user,
      db=db,
      reply_fn=generator,
      spawn_bg_fn=lambda cid, mid, t_models: self._spawn_background_assistant_generation(
        conversation_id=cid, assistant_msg_id=mid, target_models=t_models, session_factory=session_factory
      ),
      preview_fn=_dispatch_preview,
    )

  async def get_owned_conversation_result(
    self, conversation_id: UUID, current_user: User, db: AsyncSession, accept_language: str | None = None
  ) -> AppResult[Conversation]:
    """
    Fetches a conversation owned by `current_user`, returning an explicit `AppResult`.

    Args:
        conversation_id (UUID): Target conversation UUID.
        current_user (User): Authenticated user.
        db (AsyncSession): Active database session.
        accept_language (str | None): Optional HTTP `Accept-Language` header for localized errors.

    Returns:
        AppResult[Conversation]: `Ok(Conversation)` if found and owned, else `Err(AppError)`.
    """
    return await self.repository.get_owned_conversation_result(
      conversation_id=conversation_id, current_user=current_user, db=db, accept_language=accept_language
    )

  async def update_conversation_result(
    self, conversation_id: UUID, payload: ConversationUpdate, current_user: User, db: AsyncSession
  ) -> AppResult[Conversation]:
    """
    Delegates conversation title updates to `self.voting_service`.

    Args:
        conversation_id (UUID): Target conversation UUID.
        payload (ConversationUpdate): Title update payload.
        current_user (User): Authenticated user.
        db (AsyncSession): Active database session.

    Returns:
        AppResult[Conversation]: `Ok(Conversation)` or `Err(AppError)`.
    """
    return await self.voting_service.update_conversation_result(conversation_id, payload, current_user, db)

  async def delete_conversation_result(
    self, conversation_id: UUID, current_user: User, db: AsyncSession
  ) -> AppResult[bool]:
    """
    Delegates cascading conversation deletion to `self.voting_service`.

    Args:
        conversation_id (UUID): Target conversation UUID.
        current_user (User): Authenticated user.
        db (AsyncSession): Active database session.

    Returns:
        AppResult[bool]: `Ok(True)` if deleted, else `Err(AppError)`.
    """
    return await self.voting_service.delete_conversation_result(conversation_id, current_user, db)

  async def get_messages_result(
    self, conversation_id: UUID, current_user: User, db: AsyncSession
  ) -> AppResult[list[Message]]:
    """
    Delegates ordered message listing and preview hydration to `self.lifecycle_coordinator`.

    Args:
        conversation_id (UUID): Target conversation UUID.
        current_user (User): Authenticated user.
        db (AsyncSession): Active database session.

    Returns:
        AppResult[list[Message]]: `Ok(messages)` or `Err(AppError)`.
    """
    return await self.lifecycle_coordinator.get_messages_result(
      conversation_id=conversation_id, current_user=current_user, db=db, preview_fn=_dispatch_preview
    )

  get_conversation_messages_result = get_messages_result

  async def get_message_result(
    self, conversation_id: UUID, message_id: UUID, current_user: User, db: AsyncSession
  ) -> AppResult[MessageResponse]:
    """
    Delegates PostgreSQL single-message status polling to `self.lifecycle_coordinator`.

    Args:
        conversation_id (UUID): Target conversation UUID.
        message_id (UUID): Target message UUID.
        current_user (User): Authenticated user owning the conversation.
        db (AsyncSession): Active database session.

    Returns:
        AppResult[MessageResponse]: `Ok(MessageResponse)` or `Err(AppError)`.
    """
    return await self.lifecycle_coordinator.get_message_result(
      conversation_id=conversation_id,
      message_id=message_id,
      current_user=current_user,
      db=db,
      schema_svc=schema_service,
      preview_fn=_dispatch_preview,
    )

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
    Delegates synchronous/async message submission to `self.lifecycle_coordinator`.

    Args:
        conversation_id (UUID): Target conversation UUID.
        payload (MessageCreate): User message payload.
        current_user (User): Authenticated user.
        db (AsyncSession): Active database session.
        reply_fn (Callable[..., Awaitable[Message]] | None): Optional reply generator override.
        session_factory (AsyncSessionFactory | None): Optional async database session factory.

    Returns:
        AppResult[Message]: `Ok(assistant_message)` or `Err(AppError)`.
    """
    generator = reply_fn if reply_fn is not None else self.generate_assistant_reply
    return await self.lifecycle_coordinator.send_message_result(
      conversation_id=conversation_id,
      payload=payload,
      current_user=current_user,
      db=db,
      reply_fn=generator,
      spawn_bg_fn=lambda cid, mid, t_models: self._spawn_background_assistant_generation(
        conversation_id=cid, assistant_msg_id=mid, target_models=t_models, session_factory=session_factory
      ),
    )

  async def vote_candidate_result(
    self, conversation_id: UUID, message_id: UUID, payload: MessageVoteRequest, current_user: User, db: AsyncSession
  ) -> AppResult[Message]:
    """
    Delegates candidate voting to `self.voting_service`.

    Args:
        conversation_id (UUID): Target conversation UUID.
        message_id (UUID): Target assistant message UUID.
        payload (MessageVoteRequest): Selected candidate UUID payload.
        current_user (User): Authenticated user.
        db (AsyncSession): Active database session.

    Returns:
        AppResult[Message]: `Ok(updated_message)` or `Err(AppError)`.
    """
    return await self.voting_service.vote_candidate_result(conversation_id, message_id, payload, current_user, db)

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
    Delegates SSE stream context preparation to `self.streaming_controller`.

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
    return await self.streaming_controller.prepare_stream_context_result(
      conversation_id, current_user, db, history_limit, schema_svc, admin_settings_fn
    )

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
    Delegates SSE token streaming and final message persistence to `self.streaming_controller`.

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
    async for frame in self.streaming_controller.stream_conversation_events(
      conversation_id, messages_payload, admin_settings, db, model_id, arena_client, _dispatch_preview
    ):
      yield frame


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
