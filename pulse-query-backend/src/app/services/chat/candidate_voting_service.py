"""
Candidate Voting & Conversation Mutation Service for Conversational Analytics.

Handles user candidate voting (`vote_candidate_result`), conversation title updates,
and cascading conversation deletions within atomic `UnitOfWork` scopes.
"""

from __future__ import annotations


from app.core.result import AppResult, Err, Ok
from app.database.unit_of_work import UnitOfWork
from typing import TYPE_CHECKING

if TYPE_CHECKING:
  from app.services.chat.conversation_repository import ConversationRepository
  from app.schemas.chat import ConversationUpdate, MessageVoteRequest
  from app.models.user import User
  from app.models.chat import Conversation, Message
  from sqlalchemy.ext.asyncio import AsyncSession
  from uuid import UUID


class ChatCandidateVotingService:
  """Single-responsibility service coordinating candidate vote selection and conversation metadata mutations."""

  def __init__(self, repository: ConversationRepository) -> None:
    """
    Initializes `ChatCandidateVotingService` with its `ConversationRepository` collaborator.

    Args:
        repository (ConversationRepository): Conversation and candidate persistence repository.
    """
    self.repository = repository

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
    conv_res = await self.repository.get_owned_conversation_result(
      conversation_id=conversation_id,
      current_user=current_user,
      db=db,
    )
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
    conv_res = await self.repository.get_owned_conversation_result(
      conversation_id=conversation_id,
      current_user=current_user,
      db=db,
    )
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
    conv_res = await self.repository.get_owned_conversation_result(
      conversation_id=conversation_id,
      current_user=current_user,
      db=db,
    )
    if isinstance(conv_res, Err):
      return conv_res

    async with UnitOfWork(db):
      await db.delete(conv_res.value)
    return Ok(True)


__all__ = ["ChatCandidateVotingService"]
