"""
Request-Scoped Unit-of-Work & Transactional Helper Module.

Provides an explicit, re-entrant `UnitOfWork` async context manager and
`transactional_session` helper around SQLAlchemy `AsyncSession` instances so
multi-step service mutations commit atomically at the outermost boundary or
roll back cleanly on error without scattered mid-flow `await db.commit()` calls.
"""

from __future__ import annotations

from contextlib import asynccontextmanager
from dataclasses import dataclass
from typing import Protocol, TYPE_CHECKING


if TYPE_CHECKING:
  from sqlalchemy.ext.asyncio import AsyncSession
  from types import TracebackType
  from collections.abc import AsyncIterator


class TransactionalSessionProtocol(Protocol):
  """Structural protocol representing an async database session supporting `flush`, `commit`, and `rollback`."""

  async def flush(self) -> None:
    """Flushes pending ORM mutations within the current transaction."""

  async def commit(self) -> None:
    """Commits the current transaction."""

  async def rollback(self) -> None:
    """Rolls back the current transaction."""


@dataclass
class _SessionTransactionState:
  """
  Internal per-session nesting state tracked across re-entrant `UnitOfWork` scopes.

  Attributes:
      depth (int): Active re-entrant scope depth (`>= 1` while entered).
      rollback_only (bool): Whether an active scope requested transaction rollback.
  """

  depth: int = 0
  rollback_only: bool = False


_ACTIVE_SESSION_SCOPES: dict[int, _SessionTransactionState] = {}


class UnitOfWork:
  """
  Explicit request-scoped Unit-of-Work managing atomic commit/rollback boundaries

  for an `AsyncSession`.

  Supports safe re-entrancy: nested `UnitOfWork` blocks on the same `AsyncSession`
  flush staged ORM changes on clean exit while deferring the physical `commit()`
  (or `rollback()`) to the outermost scope.
  """

  def __init__(self, session: AsyncSession | TransactionalSessionProtocol) -> None:
    """
    Initializes a `UnitOfWork` bound to `session`.

    Args:
        session (AsyncSession | TransactionalSessionProtocol): Active SQLAlchemy async session.
    """
    self.session = session

  @property
  def depth(self) -> int:
    """
    Returns the current re-entrant nesting depth for `self.session`.

    Returns:
        int: Nesting depth (`0` when outside an active `UnitOfWork` scope).
    """
    state = _ACTIVE_SESSION_SCOPES.get(id(self.session))
    return state.depth if state is not None else 0

  def mark_rollback_only(self) -> None:
    """
    Marks the active unit-of-work for rollback upon exiting the outermost scope,

    even when returning a typed `Err(AppError)` instead of raising an exception.
    """
    state = _ACTIVE_SESSION_SCOPES.get(id(self.session))
    if state is not None:
      state.rollback_only = True

  async def flush(self) -> None:
    """Flushes pending ORM mutations to assign primary keys/defaults within the active transaction."""
    await self.session.flush()

  async def __aenter__(self) -> UnitOfWork:
    """
    Enters a transactional unit-of-work scope for `self.session`.

    Returns:
        UnitOfWork: Entered `UnitOfWork` instance.
    """
    key = id(self.session)
    state = _ACTIVE_SESSION_SCOPES.get(key)
    if state is None:
      state = _SessionTransactionState(depth=1, rollback_only=False)
      _ACTIVE_SESSION_SCOPES[key] = state
    else:
      state.depth += 1
    return self

  async def __aexit__(
    self,
    exc_type: type[BaseException] | None,
    exc_val: BaseException | None,
    exc_tb: TracebackType | None,
  ) -> None:
    """
    Exits the transactional scope, flushing nested scopes or committing/rolling back

    at the outermost boundary.

    Args:
        exc_type (type[BaseException] | None): Exception class if an error escaped the block.
        exc_val (BaseException | None): Exception instance if an error escaped the block.
        exc_tb (TracebackType | None): Exception traceback if an error escaped the block.
    """
    _ = exc_val, exc_tb
    key = id(self.session)
    state = _ACTIVE_SESSION_SCOPES[key]
    if exc_type is not None:
      state.rollback_only = True

    state.depth -= 1
    if state.depth > 0:
      if not state.rollback_only:
        await self.session.flush()
      return

    _ACTIVE_SESSION_SCOPES.pop(key, None)
    if state.rollback_only:
      await self.session.rollback()
    else:
      await self.session.commit()


@asynccontextmanager
async def transactional_session(session: AsyncSession | TransactionalSessionProtocol) -> AsyncIterator[UnitOfWork]:
  """
  Async context manager yielding an active `UnitOfWork` for `session`.

  Args:
      session (AsyncSession | TransactionalSessionProtocol): Active SQLAlchemy async session.

  Yields:
      UnitOfWork: Request-scoped transactional unit-of-work wrapper.
  """
  async with UnitOfWork(session) as uow:
    yield uow


__all__ = [
  "TransactionalSessionProtocol",
  "UnitOfWork",
  "transactional_session",
]
