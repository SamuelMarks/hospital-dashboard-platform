"""
Chat Conversation & Message Repository Module.

Encapsulates PostgreSQL CRUD queries, strict ownership verification, candidate
persistence, and candidate voting mutations without premature mid-flow `db.commit()`
calls so callers control atomic transaction boundaries via `UnitOfWork`.
"""

from __future__ import annotations


from sqlalchemy import and_, desc, select, update
from sqlalchemy.orm import lazyload, selectinload

from app.core.i18n import get_translated_message
from app.core.result import AppError, AppResult, Err, ErrorCode, Ok
from app.models.chat import Conversation, Message, MessageCandidate
from typing import TYPE_CHECKING

if TYPE_CHECKING:
  from app.schemas.chat import ConversationCreate, MessageVoteRequest
  from app.models.user import User
  from sqlalchemy.ext.asyncio import AsyncSession
  from uuid import UUID
  from datetime import datetime
  from collections.abc import Sequence


class ConversationRepository:
  """
  Single-responsibility PostgreSQL repository for `Conversation`, `Message`,

  and `MessageCandidate` entities.

  Stages ORM changes and flushes keys as needed without issuing mid-flow
  `await db.commit()` calls.
  """

  async def list_conversations_result(
    self,
    current_user: User,
    db: AsyncSession,
    limit: int = 50,
    offset: int = 0,
  ) -> AppResult[list[Conversation]]:
    """
    Lists recent conversations owned by `current_user`.

    Args:
        current_user (User): Authenticated user.
        db (AsyncSession): Active database session.
        limit (int): Maximum number of conversations to return.
        offset (int): Pagination offset.

    Returns:
        AppResult[list[Conversation]]: `Ok(conversations)` ordered newest first.
    """
    stmt = (
      select(Conversation)
      .where(Conversation.user_id == current_user.id)
      .options(lazyload(Conversation.messages))
      .order_by(desc(Conversation.updated_at))
      .offset(offset)
      .limit(limit)
    )
    result = await db.execute(stmt)
    return Ok(list(result.scalars().all()))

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
    result = await db.execute(
      select(Conversation).where(Conversation.id == conversation_id, Conversation.user_id == current_user.id)
    )
    conv = result.scalars().first()
    if not conv:
      msg = get_translated_message(accept_language, "error.conversation_not_found", "Conversation not found")
      return Err(AppError(code=ErrorCode.CONVERSATION_NOT_FOUND, message=msg, status_code=404))
    return Ok(conv)

  async def stage_new_conversation(
    self,
    payload: ConversationCreate,
    current_user: User,
    db: AsyncSession,
    now: datetime,
  ) -> Conversation:
    """
    Creates and flushes a new `Conversation` entity without committing.

    Args:
        payload (ConversationCreate): Creation payload (`title`, `message`).
        current_user (User): Authenticated owner.
        db (AsyncSession): Active transactional database session.
        now (datetime): UTC creation timestamp.

    Returns:
        Conversation: Flushed `Conversation` ORM entity with assigned primary key.
    """
    title = payload.title
    if not title:
      if payload.message:
        max_auto_title_len = 40
        title = (
          payload.message[:max_auto_title_len].strip() + "..."
          if len(payload.message) > max_auto_title_len
          else payload.message
        )
      else:
        title = "New Chat"

    conv = Conversation(user_id=current_user.id, title=title, created_at=now, updated_at=now)
    db.add(conv)
    await db.flush()
    return conv

  def stage_user_message(
    self,
    conversation_id: UUID,
    content: str,
    db: AsyncSession,
    now: datetime,
  ) -> Message:
    """
    Stages a completed user `Message` entity on `db` without committing.

    Args:
        conversation_id (UUID): Parent conversation UUID.
        content (str): User prompt text.
        db (AsyncSession): Active transactional database session.
        now (datetime): UTC creation timestamp.

    Returns:
        Message: Staged user `Message` ORM entity.
    """
    user_msg = Message(
      conversation_id=conversation_id,
      role="user",
      content=content,
      status="complete",
      created_at=now,
    )
    db.add(user_msg)
    return user_msg

  def stage_pending_assistant_message(
    self,
    conversation_id: UUID,
    db: AsyncSession,
    now: datetime,
  ) -> Message:
    """
    Stages a placeholder assistant `Message` (`status='pending'`) for background polling.

    Args:
        conversation_id (UUID): Parent conversation UUID.
        db (AsyncSession): Active transactional database session.
        now (datetime): UTC creation timestamp.

    Returns:
        Message: Staged pending assistant `Message` ORM entity.
    """
    pending_assistant = Message(
      conversation_id=conversation_id,
      role="assistant",
      content="",
      status="pending",
      sql_snippet=None,
      created_at=now,
    )
    db.add(pending_assistant)
    return pending_assistant

  async def load_conversation_with_messages(
    self,
    conversation_id: UUID,
    db: AsyncSession,
    fallback_conv: Conversation,
  ) -> Conversation:
    """
    Reloads `conversation_id` with eagerly loaded `messages` and `candidates`.

    Args:
        conversation_id (UUID): Target conversation UUID.
        db (AsyncSession): Active database session.
        fallback_conv (Conversation): Fallback ORM entity if reload returns None.

    Returns:
        Conversation: Loaded `Conversation` ORM entity.
    """
    stmt = (
      select(Conversation)
      .where(Conversation.id == conversation_id)
      .options(selectinload(Conversation.messages).selectinload(Message.candidates))
    )
    reloaded = (await db.execute(stmt)).scalars().first()
    return reloaded if reloaded is not None else fallback_conv

  async def load_recent_history(
    self,
    conversation_id: UUID,
    db: AsyncSession,
    history_limit: int,
    exclude_message_id: UUID | None = None,
  ) -> list[Message]:
    """
    Loads chronological non-pending message history up to `history_limit` turns.

    Args:
        conversation_id (UUID): Target conversation UUID.
        db (AsyncSession): Active database session.
        history_limit (int): Maximum number of historical turns to return.
        exclude_message_id (UUID | None): Optional placeholder message UUID to exclude.

    Returns:
        list[Message]: Ordered list of prior `Message` entities.
    """
    stmt = (
      select(Message)
      .where(Message.conversation_id == conversation_id)
      .order_by(desc(Message.created_at))
      .limit(history_limit + 1)
    )
    raw_history = (await db.execute(stmt)).scalars().all()[::-1]
    return [
      m for m in raw_history if (exclude_message_id is None or m.id != exclude_message_id) and m.status != "pending"
    ][-history_limit:]

  async def stage_assistant_reply_and_touch_conversation(
    self,
    db: AsyncSession,
    conversation_id: UUID,
    initial_content: str,
    now: datetime,
    existing_assistant_msg: Message | None = None,
  ) -> Message:
    """
    Creates or updates the assistant `Message` entity, flushes its primary key,

    and updates the parent `Conversation.updated_at` timestamp without committing.

    Args:
        db (AsyncSession): Active transactional database session.
        conversation_id (UUID): Parent conversation UUID.
        initial_content (str): Assistant summary text.
        now (datetime): UTC completion timestamp.
        existing_assistant_msg (Message | None): Optional pre-created placeholder message.

    Returns:
        Message: Flushed assistant `Message` entity with assigned primary key.
    """
    if existing_assistant_msg is not None:
      assistant_msg = existing_assistant_msg
      assistant_msg.content = initial_content
      assistant_msg.status = "complete"
      assistant_msg.sql_snippet = None
    else:
      assistant_msg = Message(
        conversation_id=conversation_id,
        role="assistant",
        content=initial_content,
        status="complete",
        sql_snippet=None,
        created_at=now,
      )
      db.add(assistant_msg)
    await db.flush()
    await db.execute(update(Conversation).where(Conversation.id == conversation_id).values(updated_at=now))
    return assistant_msg

  def add_candidates(self, db: AsyncSession, candidates: Sequence[MessageCandidate]) -> None:
    """
    Stages a sequence of `MessageCandidate` entities on `db` without committing.

    Args:
        db (AsyncSession): Active transactional database session.
        candidates (Sequence[MessageCandidate]): Candidate ORM entities to add.
    """
    for cand in candidates:
      db.add(cand)

  async def reload_message_with_candidates(
    self,
    message_id: UUID,
    db: AsyncSession,
    fallback_msg: Message,
  ) -> Message:
    """
    Flushes pending candidate rows and reloads `message_id` with eager `candidates`.

    Args:
        message_id (UUID): Target assistant message UUID.
        db (AsyncSession): Active database session.
        fallback_msg (Message): Fallback message instance if reload returns None.

    Returns:
        Message: Reloaded `Message` instance with populated `candidates`.
    """
    await db.flush()
    reload_stmt = (
      select(Message)
      .where(Message.id == message_id)
      .options(selectinload(Message.candidates))
      .execution_options(populate_existing=True)
    )
    reloaded = (await db.execute(reload_stmt)).scalars().first()
    final_msg = reloaded if reloaded is not None else fallback_msg
    final_msg.status = "complete"
    return final_msg

  async def list_conversation_messages(
    self,
    conversation_id: UUID,
    db: AsyncSession,
  ) -> list[Message]:
    """
    Loads all messages and candidates for `conversation_id` ordered chronologically.

    Args:
        conversation_id (UUID): Target conversation UUID.
        db (AsyncSession): Active database session.

    Returns:
        list[Message]: Chronologically ordered `Message` ORM instances.
    """
    msg_result = await db.execute(
      select(Message)
      .where(Message.conversation_id == conversation_id)
      .options(selectinload(Message.candidates))
      .order_by(Message.created_at)
      .execution_options(populate_existing=True)
    )
    return list(msg_result.scalars().all())

  async def get_message_with_candidates_result(
    self,
    conversation_id: UUID,
    message_id: UUID,
    db: AsyncSession,
    assistant_only: bool = False,
  ) -> AppResult[Message]:
    """
    Loads a single `Message` (and its `candidates`) belonging to `conversation_id`.

    Args:
        conversation_id (UUID): Parent conversation UUID.
        message_id (UUID): Target message UUID.
        db (AsyncSession): Active database session.
        assistant_only (bool): When True, restricts lookup to `role == 'assistant'`.

    Returns:
        AppResult[Message]: `Ok(Message)` if found, else `Err(AppError)` with 404 status.
    """
    predicates = [Message.id == message_id, Message.conversation_id == conversation_id]
    if assistant_only:
      predicates.append(Message.role == "assistant")

    msg_stmt = (
      select(Message)
      .where(and_(*predicates))
      .options(selectinload(Message.candidates))
      .execution_options(populate_existing=True)
    )
    msg_obj = (await db.execute(msg_stmt)).scalars().first()
    if msg_obj is None:
      msg_err = get_translated_message(None, "error.message_not_found", "Message not found")
      return Err(AppError(code=ErrorCode.MESSAGE_NOT_FOUND, message=msg_err, status_code=404))
    return Ok(msg_obj)

  def find_vote_target_result(
    self,
    msg_obj: Message,
    payload: MessageVoteRequest,
  ) -> AppResult[MessageCandidate]:
    """
    Validates that `payload.candidate_id` belongs to `msg_obj.candidates`.

    Args:
        msg_obj (Message): Loaded assistant `Message` with `candidates`.
        payload (MessageVoteRequest): Vote payload specifying `candidate_id`.

    Returns:
        AppResult[MessageCandidate]: `Ok(target_candidate)` if found, else `Err(AppError)` with 404 status.
    """
    target_candidate = next((c for c in msg_obj.candidates if c.id == payload.candidate_id), None)
    if target_candidate is None:
      cand_msg = get_translated_message(None, "error.candidate_not_found", "Candidate not found")
      return Err(AppError(code=ErrorCode.CANDIDATE_NOT_FOUND, message=cand_msg, status_code=404))
    return Ok(target_candidate)

  def apply_candidate_vote(
    self,
    msg_obj: Message,
    target_candidate: MessageCandidate,
  ) -> Message:
    """
    Applies a validated candidate vote in-memory on `msg_obj` without committing.

    Args:
        msg_obj (Message): Loaded assistant `Message` with `candidates`.
        target_candidate (MessageCandidate): Validated winning candidate belonging to `msg_obj`.

    Returns:
        Message: Updated `msg_obj` instance.
    """
    winning_content = target_candidate.content or ""
    winning_sql = target_candidate.sql_snippet or None
    winning_hash = target_candidate.sql_hash

    for cand in msg_obj.candidates:
      if winning_hash:
        cand.is_selected = cand.sql_hash == winning_hash
      else:
        cand.is_selected = cand.id == target_candidate.id

    msg_obj.content = winning_content
    msg_obj.sql_snippet = winning_sql
    return msg_obj

  def stage_streamed_assistant_message(
    self,
    conversation_id: UUID,
    full_text: str,
    sql_snippet: str | None,
    db: AsyncSession,
    now: datetime,
  ) -> Message:
    """
    Stages a completed SSE-streamed assistant `Message` entity without committing.

    Args:
        conversation_id (UUID): Parent conversation UUID.
        full_text (str): Full streamed response text.
        sql_snippet (str | None): Validated SQL snippet, if present.
        db (AsyncSession): Active transactional database session.
        now (datetime): UTC timestamp.

    Returns:
        Message: Staged assistant `Message` entity.
    """
    assistant_msg = Message(
      conversation_id=conversation_id,
      role="assistant",
      content=full_text,
      sql_snippet=sql_snippet,
      created_at=now,
    )
    db.add(assistant_msg)
    return assistant_msg

  async def load_pending_placeholder(
    self,
    conversation_id: UUID,
    assistant_msg_id: UUID,
    db: AsyncSession,
  ) -> Message | None:
    """
    Loads a pending placeholder assistant `Message` for background generation.

    Args:
        conversation_id (UUID): Parent conversation UUID.
        assistant_msg_id (UUID): Placeholder assistant message UUID.
        db (AsyncSession): Background database session.

    Returns:
        Message | None: Loaded placeholder `Message` or `None` if deleted.
    """
    stmt = (
      select(Message)
      .where(Message.id == assistant_msg_id, Message.conversation_id == conversation_id)
      .options(selectinload(Message.candidates))
    )
    return (await db.execute(stmt)).scalars().first()

  async def mark_placeholder_failed(
    self,
    assistant_msg_id: UUID,
    error_message: str,
    db: AsyncSession,
  ) -> None:
    """
    Transitions a placeholder `Message` to `status='failed'` when background generation errors.

    Args:
        assistant_msg_id (UUID): Placeholder assistant message UUID.
        error_message (str): Formatted failure reason.
        db (AsyncSession): Error-recovery database session.
    """
    err_stmt = select(Message).where(Message.id == assistant_msg_id)
    err_msg = (await db.execute(err_stmt)).scalars().first()
    if err_msg is not None:
      err_msg.status = "failed"
      err_msg.content = error_message


__all__ = [
  "ConversationRepository",
]
