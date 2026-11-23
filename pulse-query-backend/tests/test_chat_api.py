"""
Integration Tests for Chat API Router (`/api/v1/conversations`).

Exercises full conversation creation, multi-model Arena candidate generation via
strongly typed `DeterministicLLMProviderClient` doubles (`tests/typed_test_doubles.py`),
Markdown SQL extraction, `sqlglot` AST validation, real DuckDB `SqlPreviewPayload`
execution, candidate voting, renaming, and deletion without `MagicMock` or `AsyncMock`.
"""

from __future__ import annotations

import uuid

import pytest

from app.api.deps import get_current_user
from app.models.chat import Conversation, Message, MessageCandidate
from app.models.user import User
from app.services.llm_client import llm_client
from tests.typed_test_doubles import build_deterministic_combatant
from typing import TYPE_CHECKING

if TYPE_CHECKING:
  from sqlalchemy.ext.asyncio import AsyncSession
  from httpx import AsyncClient

CONVERSATIONS_URL = "/api/v1/conversations"


@pytest.fixture
async def mock_user_auth(db_session: AsyncSession) -> User:
  """
  Creates a persisted user and binds `get_current_user` for Chat API integration tests.

  Args:
      db_session (AsyncSession): Isolated async database session fixture.

  Returns:
      User: Persisted authenticated test user.
  """
  user_id = uuid.uuid4()
  mock_user = User(id=user_id, email=f"chat_tester_{user_id}@test.com", hashed_password="x", is_active=True)
  db_session.add(mock_user)
  await db_session.commit()
  await db_session.refresh(mock_user)

  from app.main import app

  app.dependency_overrides[get_current_user] = lambda: mock_user
  return mock_user


@pytest.mark.asyncio
async def test_create_conversation_candidates_flow(client: AsyncClient, mock_user_auth: User) -> None:
  """
  Verifies creating a conversation dispatches across 3 deterministic LLM providers.

  Exercises full SQL extraction, `sqlglot` AST validation, and read-only DuckDB previews.

  Args:
      client (AsyncClient): ASGI HTTP test client.
      mock_user_auth (User): Authenticated user fixture.
  """
  _ = mock_user_auth
  nl = chr(10)
  c1, p1 = build_deterministic_combatant("custom/m1", "Model A", [f"```sql{nl}SELECT 10 AS icu_beds;{nl}```"])
  c2, p2 = build_deterministic_combatant("custom/m2", "Model B", [f"```sql{nl}SELECT 20 AS nicu_beds;{nl}```"])
  c3, p3 = build_deterministic_combatant("custom/m3", "Model C", [f"```sql{nl}SELECT 30 AS picu_beds;{nl}```"])
  llm_client.swarm = [c1, c2, c3]

  response = await client.post(f"{CONVERSATIONS_URL}/", json={"message": "Analyze ICU"}, follow_redirects=True)

  assert response.status_code == 200
  data = response.json()
  assistant_msg = data["messages"][1]
  assert len(assistant_msg["candidates"]) == 3
  assert assistant_msg["candidates"][0]["sql_snippet"] == "SELECT 10 AS icu_beds;"
  assert assistant_msg["candidates"][1]["sql_snippet"] == "SELECT 20 AS nicu_beds;"
  assert assistant_msg["candidates"][2]["sql_snippet"] == "SELECT 30 AS picu_beds;"
  assert assistant_msg["candidates"][0]["sql_preview"]["data"] == [{"icu_beds": 10}]
  assert len(p1.calls) == 1
  assert len(p2.calls) == 1
  assert len(p3.calls) == 1


@pytest.mark.asyncio
async def test_create_conversation_with_target_models(client: AsyncClient, mock_user_auth: User) -> None:
  """
  Verifies `target_models` filters Arena execution strictly to the requested combatant.

  Executes the candidate's validated SQL query against DuckDB.

  Args:
      client (AsyncClient): ASGI HTTP test client.
      mock_user_auth (User): Authenticated user fixture.
  """
  _ = mock_user_auth
  nl = chr(10)
  c1, p1 = build_deterministic_combatant("custom/custom-1", "Custom Model", [f"```sql{nl}SELECT 42 AS census;{nl}```"])
  c2, p2 = build_deterministic_combatant("custom/unused-2", "Unused Model", [f"```sql{nl}SELECT 99 AS census;{nl}```"])
  llm_client.swarm = [c1, c2]

  response = await client.post(
    f"{CONVERSATIONS_URL}/",
    json={"message": "Show census", "target_models": ["custom/custom-1"]},
    follow_redirects=True,
  )

  assert response.status_code == 200
  body = response.json()
  assistant_msg = body["messages"][1]
  assert len(assistant_msg["candidates"]) == 1
  assert assistant_msg["candidates"][0]["sql_snippet"] == "SELECT 42 AS census;"
  assert assistant_msg["sql_preview"]["data"] == [{"census": 42}]
  assert len(p1.calls) == 1
  assert len(p2.calls) == 0


@pytest.mark.asyncio
async def test_generation_stops_on_total_failure(client: AsyncClient, mock_user_auth: User) -> None:
  """
  Verifies the Arena circuit breaker when all providers fail on the initial attempt.

  Ensures `pad_arena_responses` does NOT retry/expand and records classified failure markdown.

  Args:
      client (AsyncClient): ASGI HTTP test client.
      mock_user_auth (User): Authenticated user fixture.
  """
  _ = mock_user_auth
  c_err, p_err = build_deterministic_combatant("custom/mX", "Model X", [RuntimeError("404 Not Found")])
  llm_client.swarm = [c_err]

  response = await client.post(f"{CONVERSATIONS_URL}/", json={"message": "Bad Config"})

  assert response.status_code == 200
  candidates = response.json()["messages"][1]["candidates"]
  assert len(candidates) == 1
  assert "Generation Failed" in candidates[0]["content"]
  assert len(p_err.calls) == 1


@pytest.mark.asyncio
async def test_vote_candidate_flow(client: AsyncClient, mock_user_auth: User, db_session: AsyncSession) -> None:
  """
  Verifies voting selects a candidate and promotes its content and `sql_snippet`.

  Also checks that the response includes eagerly loaded `candidates`.

  Args:
      client (AsyncClient): ASGI HTTP test client.
      mock_user_auth (User): Authenticated user fixture.
      db_session (AsyncSession): Isolated async database session fixture.
  """
  conv = Conversation(user_id=mock_user_auth.id, title="Vote Chat")
  db_session.add(conv)
  await db_session.commit()

  msg = Message(conversation_id=conv.id, role="assistant", content="Pending Vote", sql_snippet=None)
  db_session.add(msg)
  await db_session.commit()

  cand = MessageCandidate(
    message_id=msg.id,
    model_name="Winner",
    content="Winning Content",
    sql_snippet="SELECT 1 AS win;",
    is_selected=False,
    sql_hash="win-hash",
  )
  db_session.add(cand)
  await db_session.commit()
  await db_session.refresh(cand)

  vote_url = f"{CONVERSATIONS_URL}/{conv.id}/messages/{msg.id}/vote"
  response = await client.post(vote_url, json={"candidate_id": str(cand.id)})

  assert response.status_code == 200
  data = response.json()
  assert data["content"] == "Winning Content"
  assert data["sql_snippet"] == "SELECT 1 AS win;"

  target = next(c for c in data["candidates"] if c["id"] == str(cand.id))
  assert target["is_selected"] is True


@pytest.mark.asyncio
async def test_rename_and_delete_conversation(
  client: AsyncClient, mock_user_auth: User, db_session: AsyncSession
) -> None:
  """
  Verifies renaming and deleting a conversation via REST endpoints.

  Args:
      client (AsyncClient): ASGI HTTP test client.
      mock_user_auth (User): Authenticated user fixture.
      db_session (AsyncSession): Isolated async database session fixture.
  """
  conv = Conversation(user_id=mock_user_auth.id, title="Original Title")
  db_session.add(conv)
  await db_session.commit()

  res_put = await client.put(f"{CONVERSATIONS_URL}/{conv.id}", json={"title": "New Title"})
  assert res_put.status_code == 200
  assert res_put.json()["title"] == "New Title"

  res_del = await client.delete(f"{CONVERSATIONS_URL}/{conv.id}")
  assert res_del.status_code == 204

  res_list = await client.get(f"{CONVERSATIONS_URL}/")
  assert len(res_list.json()) == 0


def test_ensure_utc_datetime_naive_and_aware_serialization() -> None:
  """Verifies `ensure_utc_datetime` normalizes naive timestamps to `'Z'` while preserving aware offsets."""
  from datetime import UTC, datetime

  from app.schemas.chat import ConversationDetail
  from app.schemas.json_types import ensure_utc_datetime

  aware_dt = datetime(2026, 11, 20, 6, 0, 0, tzinfo=UTC)
  naive_dt = aware_dt.replace(tzinfo=None)
  assert ensure_utc_datetime(naive_dt) == aware_dt
  assert ensure_utc_datetime(aware_dt) == aware_dt

  detail = ConversationDetail(
    id=uuid.uuid4(),
    user_id=uuid.uuid4(),
    title="SQLite UTC Check",
    created_at=naive_dt,
    updated_at=aware_dt,
    messages=[],
  )
  dumped = detail.model_dump(mode="json")
  assert str(dumped["created_at"]).endswith("Z")
  assert str(dumped["updated_at"]).endswith("Z")
