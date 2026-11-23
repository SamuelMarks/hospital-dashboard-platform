"""Additional tests for chat router edge cases and voting ownership/parentage security."""

from collections.abc import AsyncGenerator
import uuid

from httpx import AsyncClient
import pytest
from sqlalchemy.ext.asyncio import AsyncSession

from app.api.deps import get_current_user
from app.api.routers import chat as chat_router
from app.core.security import create_access_token
from app.main import app
from app.models.chat import Conversation, Message, MessageCandidate
from app.models.user import User
from app.services.llm_client import ArenaResponse, llm_client
from tests.typed_test_doubles import DeterministicArenaSequencer, build_deterministic_combatant


@pytest.fixture
async def chat_user(db_session: AsyncSession) -> AsyncGenerator[User, None]:
  """
  Creates a test user and overrides `get_current_user` for the duration of the test.

  Args:
      db_session (AsyncSession): Active test database session.

  Yields:
      User: Created test user instance.
  """
  user = User(email=f"edge_{uuid.uuid4()}@example.com", hashed_password="pw", is_active=True)
  db_session.add(user)
  await db_session.commit()
  await db_session.refresh(user)

  app.dependency_overrides[get_current_user] = lambda: user
  yield user
  app.dependency_overrides = {}


def test_extract_and_validate_sql_empty_block() -> None:
  """Empty SQL blocks should return None."""
  assert (
    chat_router._extract_and_validate_sql("""```sql

```""")
    is None
  )


def test_extract_and_validate_sql_invalid_sql() -> None:
  """Invalid SQL should return None."""
  assert (
    chat_router._extract_and_validate_sql("""```sql
SELEC * FROM t
```""")
    is None
  )


def test_extract_and_validate_sql_no_match() -> None:
  """Text without sql blocks should return None."""
  assert chat_router._extract_and_validate_sql("Just plain text with no code blocks.") is None


def test_extract_and_validate_sql_empty_string() -> None:
  """Empty string should return None."""
  assert chat_router._extract_and_validate_sql("") is None
  assert chat_router._extract_and_validate_sql(None) is None


def test_extract_and_validate_sql_with_json_and_sql_blocks() -> None:
  """Text with both JSON and SQL blocks should accurately extract the SQL block."""
  mixed_text = """
Here is the schema configuration:
```json
{
  "target": "synthetic_hospital_data"
}
```
And here is your analytical SQL query:
```sql
SELECT Clinical_Service, count(*) FROM synthetic_hospital_data GROUP BY 1;
```
Hope this helps!
"""
  sql = chat_router._extract_and_validate_sql(mixed_text)
  assert sql is not None
  assert "SELECT Clinical_Service" in sql
  assert "json" not in sql.lower()


def test_extract_and_validate_sql_generic_block() -> None:
  """Untagged code blocks that parse as valid SQL should be extracted."""
  text = """
Here is the query:
```
SELECT 1 AS test_val
```
"""
  sql = chat_router._extract_and_validate_sql(text)
  assert sql is not None
  assert "SELECT 1" in sql


def test_extract_and_validate_sql_whitespace_blocks() -> None:
  """Whitespace-only code blocks should be skipped safely."""
  assert (
    chat_router._extract_and_validate_sql("""```sql

 ```""")
    is None
  )
  assert (
    chat_router._extract_and_validate_sql("""```

 ```""")
    is None
  )


def test_extract_and_validate_sql_column_only_blocks() -> None:
  """Blocks with only bare column identifiers should not be returned."""
  assert (
    chat_router._extract_and_validate_sql("""```sql
just_a_col
```""")
    is None
  )
  assert (
    chat_router._extract_and_validate_sql("""```
just_a_col
```""")
    is None
  )


def test_extract_and_validate_sql_multiple_blocks_and_comments() -> None:
  """Skips invalid first SQL block and extracts the first valid DuckDB query with SQL comments."""
  multi_block = """
First an invalid block:
```sql
SELECT FROM WHERE (((
```
Now a valid query with inline comments:
```sql
-- Calculate average length of stay per unit
SELECT Unit, AVG(LOS) AS avg_los
FROM hospital_data
GROUP BY Unit;
```
"""
  extracted = chat_router._extract_and_validate_sql(multi_block)
  assert extracted is not None
  assert "SELECT Unit, AVG(LOS) AS avg_los" in extracted


@pytest.mark.asyncio
async def test_generate_assistant_reply_with_target_models(db_session: AsyncSession, chat_user: User) -> None:
  """
  Tests behavior when specific target models are provided.

  Args:
      db_session (AsyncSession): Isolated async SQLAlchemy database session for the test.
      chat_user (User): Authenticated test user fixture provisioned for chat API operations.
  """
  conv = Conversation(user_id=chat_user.id, title="Test")
  db_session.add(conv)
  await db_session.commit()

  c1, p1 = build_deterministic_combatant("custom/m1", "M1", ["```sql\nSELECT 1 AS target_val;\n```"])
  llm_client.swarm = [c1]
  msg = await chat_router._generate_assistant_reply(db_session, conv.id, target_models=["custom/m1"])

  assert len(msg.candidates) == 1
  assert msg.candidates[0].sql_snippet == "SELECT 1 AS target_val;"
  assert msg.sql_preview is not None
  assert msg.sql_preview.data == [{"target_val": 1}]
  assert len(p1.calls) == 1


@pytest.mark.asyncio
async def test_generate_assistant_reply_empty_response(
  db_session: AsyncSession, chat_user: User, monkeypatch: pytest.MonkeyPatch
) -> None:
  """
  Tests behavior when ZERO models respond within the Arena.

  Args:
      db_session (AsyncSession): Isolated async SQLAlchemy database session for the test.
      chat_user (User): Authenticated test user fixture provisioned for chat API operations.
      monkeypatch (pytest.MonkeyPatch): Pytest monkeypatch fixture for overriding attributes and environment variables.
  """
  conv = Conversation(user_id=chat_user.id, title="Test")
  db_session.add(conv)
  await db_session.commit()

  empty_seq = DeterministicArenaSequencer(batches=[[]])
  monkeypatch.setattr(llm_client, "generate_arena_competition", empty_seq)
  msg = await chat_router._generate_assistant_reply(db_session, conv.id)
  assert len(msg.candidates) == 1
  assert "All providers failed" in msg.candidates[0].content or "no models responded" in msg.candidates[0].content
  assert empty_seq.call_count == 1


@pytest.mark.asyncio
async def test_generate_assistant_reply_empty_content(db_session: AsyncSession, chat_user: User) -> None:
  """
  Tests fallback when an LLM successfully responds but leaves content empty string.

  Args:
      db_session (AsyncSession): Isolated async SQLAlchemy database session for the test.
      chat_user (User): Authenticated test user fixture provisioned for chat API operations.
  """
  conv = Conversation(user_id=chat_user.id, title="Test")
  db_session.add(conv)
  await db_session.commit()

  c_empty, _ = build_deterministic_combatant("custom/m1", "M1", [""])
  llm_client.swarm = [c_empty]
  msg = await chat_router._generate_assistant_reply(db_session, conv.id)
  assert len(msg.candidates) >= 1
  assert "(Empty Response)" in [c.content for c in msg.candidates]


@pytest.mark.asyncio
async def test_generate_assistant_reply_expands_candidates(db_session: AsyncSession, chat_user: User) -> None:
  """
  When fewer than 3 responses are returned, extras should be generated across temperature steps.

  Args:
      db_session (AsyncSession): Isolated async SQLAlchemy database session for the test.
      chat_user (User): Authenticated test user fixture provisioned for chat API operations.
  """
  conv = Conversation(user_id=chat_user.id, title="Test")
  db_session.add(conv)
  await db_session.commit()

  msg = Message(conversation_id=conv.id, role="user", content="Hi")
  db_session.add(msg)
  await db_session.commit()

  c_expand, p_expand = build_deterministic_combatant(
    "custom/m1",
    "Model A",
    [
      "```sql\nSELECT 1 AS v;\n```",
      "```sql\nSELECT 2 AS v;\n```",
      "```sql\nSELECT 3 AS v;\n```",
    ],
  )
  llm_client.swarm = [c_expand]
  assistant_msg = await chat_router._generate_assistant_reply(db_session, conv.id)

  assert assistant_msg is not None
  assert len(assistant_msg.candidates) == 3
  assert [c.sql_snippet for c in assistant_msg.candidates] == [
    "SELECT 1 AS v;",
    "SELECT 2 AS v;",
    "SELECT 3 AS v;",
  ]
  assert len(p_expand.calls) == 3


@pytest.mark.asyncio
async def test_generate_assistant_reply_handles_exception(
  db_session: AsyncSession, chat_user: User, monkeypatch: pytest.MonkeyPatch
) -> None:
  """
  Exceptions during generation should return a fallback response.

  Args:
      db_session (AsyncSession): Isolated async SQLAlchemy database session for the test.
      chat_user (User): Authenticated test user fixture provisioned for chat API operations.
      monkeypatch (pytest.MonkeyPatch): Pytest monkeypatch fixture for overriding attributes and environment variables.
  """
  conv = Conversation(user_id=chat_user.id, title="Test")
  db_session.add(conv)
  await db_session.commit()

  err_seq = DeterministicArenaSequencer(batches=[RuntimeError("boom")])
  monkeypatch.setattr(llm_client, "generate_arena_competition", err_seq)
  assistant_msg = await chat_router._generate_assistant_reply(db_session, conv.id)

  assert assistant_msg is not None
  assert len(assistant_msg.candidates) == 1
  assert "unable to process" in assistant_msg.candidates[0].content.lower()


@pytest.mark.asyncio
async def test_generate_assistant_reply_dedupes_model_names(db_session: AsyncSession, chat_user: User) -> None:
  """
  Duplicate provider names should be made unique.

  Args:
      db_session (AsyncSession): Isolated async SQLAlchemy database session for the test.
      chat_user (User): Authenticated test user fixture provisioned for chat API operations.
  """
  conv = Conversation(user_id=chat_user.id, title="Dupes")
  db_session.add(conv)
  await db_session.commit()

  msg = Message(conversation_id=conv.id, role="user", content="Hi")
  db_session.add(msg)
  await db_session.commit()

  c1, _ = build_deterministic_combatant("custom/m1", "Model A", ["```sql\nSELECT 1 AS a;\n```"])
  c2, _ = build_deterministic_combatant("custom/m2", "Model A", ["```sql\nSELECT 2 AS b;\n```"])
  c3, _ = build_deterministic_combatant("custom/m3", "Model A", ["```sql\nSELECT 3 AS c;\n```"])
  llm_client.swarm = [c1, c2, c3]
  assistant_msg = await chat_router._generate_assistant_reply(db_session, conv.id)

  names = [c.model_name for c in assistant_msg.candidates]
  assert "Model A" in names
  assert "Model A 2" in names
  assert "Model A 3" in names


@pytest.mark.asyncio
async def test_create_conversation_defaults_title(client: AsyncClient, chat_user: User) -> None:
  """
  Missing title/message should default to 'New Chat'.

  Args:
      client (AsyncClient): HTTPX async test client bound to the FastAPI application.
      chat_user (User): Authenticated test user fixture provisioned for chat API operations.
  """
  _ = chat_user
  res = await client.post("/api/v1/conversations/", json={})
  assert res.status_code == 200
  data = res.json()
  assert data["title"] == "New Chat"
  assert data["messages"] == []


@pytest.mark.asyncio
async def test_update_conversation_not_found(client: AsyncClient, chat_user: User) -> None:
  """
  Verifies updating a non-existent conversation returns 404.

  Args:
      client (AsyncClient): HTTPX async test client bound to the FastAPI application.
      chat_user (User): Authenticated test user fixture provisioned for chat API operations.
  """
  _ = chat_user
  res = await client.put(f"/api/v1/conversations/{uuid.uuid4()}", json={"title": "x"})
  assert res.status_code == 404


@pytest.mark.asyncio
async def test_delete_conversation_not_found(client: AsyncClient, chat_user: User) -> None:
  """
  Verifies deleting a non-existent conversation returns 404.

  Args:
      client (AsyncClient): HTTPX async test client bound to the FastAPI application.
      chat_user (User): Authenticated test user fixture provisioned for chat API operations.
  """
  _ = chat_user
  res = await client.delete(f"/api/v1/conversations/{uuid.uuid4()}")
  assert res.status_code == 404


@pytest.mark.asyncio
async def test_get_messages_not_found(client: AsyncClient, chat_user: User) -> None:
  """
  Verifies fetching messages for a non-existent conversation returns 404.

  Args:
      client (AsyncClient): HTTPX async test client bound to the FastAPI application.
      chat_user (User): Authenticated test user fixture provisioned for chat API operations.
  """
  _ = chat_user
  res = await client.get(f"/api/v1/conversations/{uuid.uuid4()}/messages")
  assert res.status_code == 404


@pytest.mark.asyncio
async def test_get_messages_success(client: AsyncClient, chat_user: User, db_session: AsyncSession) -> None:
  """
  Verifies fetching messages for an owned conversation returns ordered messages.

  Args:
      client (AsyncClient): HTTPX async test client bound to the FastAPI application.
      chat_user (User): Authenticated test user fixture provisioned for chat API operations.
      db_session (AsyncSession): Isolated async SQLAlchemy database session for the test.
  """
  conv = Conversation(user_id=chat_user.id, title="Messages")
  db_session.add(conv)
  await db_session.commit()

  msg = Message(conversation_id=conv.id, role="assistant", content="Hello")
  db_session.add(msg)
  await db_session.commit()

  res = await client.get(f"/api/v1/conversations/{conv.id}/messages")
  assert res.status_code == 200
  data = res.json()
  assert len(data) == 1
  assert data[0]["content"] == "Hello"


@pytest.mark.asyncio
async def test_send_message_not_found(client: AsyncClient, chat_user: User) -> None:
  """
  Verifies sending a message to a non-existent conversation returns 404.

  Args:
      client (AsyncClient): HTTPX async test client bound to the FastAPI application.
      chat_user (User): Authenticated test user fixture provisioned for chat API operations.
  """
  _ = chat_user
  res = await client.post(f"/api/v1/conversations/{uuid.uuid4()}/messages", json={"content": "hi"})
  assert res.status_code == 404


@pytest.mark.asyncio
async def test_vote_candidate_marks_same_sql_hash(client: AsyncClient, chat_user: User, db_session: AsyncSession) -> None:
  """
  Voting should mark all candidates sharing the same sql_hash.

  Args:
      client (AsyncClient): HTTPX async test client bound to the FastAPI application.
      chat_user (User): Authenticated test user fixture provisioned for chat API operations.
      db_session (AsyncSession): Isolated async SQLAlchemy database session for the test.
  """
  conv = Conversation(user_id=chat_user.id, title="Shared Hash")
  db_session.add(conv)
  await db_session.commit()

  msg = Message(conversation_id=conv.id, role="assistant", content="Pending Vote", sql_snippet=None)
  db_session.add(msg)
  await db_session.commit()

  c1 = MessageCandidate(
    message_id=msg.id,
    model_name="A",
    content="A",
    sql_snippet="SELECT 1",
    sql_hash="same-hash",
    is_selected=False,
  )
  c2 = MessageCandidate(
    message_id=msg.id,
    model_name="B",
    content="B",
    sql_snippet="SELECT 1",
    sql_hash="same-hash",
    is_selected=False,
  )
  db_session.add_all([c1, c2])
  await db_session.commit()

  vote_url = f"/api/v1/conversations/{conv.id}/messages/{msg.id}/vote"
  response = await client.post(vote_url, json={"candidate_id": str(c1.id)})

  assert response.status_code == 200
  data = response.json()
  selected = [c for c in data["candidates"] if c["is_selected"]]
  assert len(selected) == 2


@pytest.mark.asyncio
async def test_vote_candidate_no_sql_hash(client: AsyncClient, chat_user: User, db_session: AsyncSession) -> None:
  """
  Covers the branch when a candidate is missing sql_hash and strictly uses fallback ID.

  Args:
      client (AsyncClient): HTTPX async test client bound to the FastAPI application.
      chat_user (User): Authenticated test user fixture provisioned for chat API operations.
      db_session (AsyncSession): Isolated async SQLAlchemy database session for the test.
  """
  conv = Conversation(user_id=chat_user.id, title="No Hash")
  db_session.add(conv)
  await db_session.commit()

  msg = Message(conversation_id=conv.id, role="assistant", content="Pending Vote", sql_snippet=None)
  db_session.add(msg)
  await db_session.commit()

  c1 = MessageCandidate(
    message_id=msg.id,
    model_name="A",
    content="A",
    sql_snippet=None,
    sql_hash=None,
    is_selected=False,
  )
  db_session.add(c1)
  await db_session.commit()

  vote_url = f"/api/v1/conversations/{conv.id}/messages/{msg.id}/vote"
  response = await client.post(vote_url, json={"candidate_id": str(c1.id)})

  assert response.status_code == 200
  data = response.json()
  assert data["candidates"][0]["is_selected"] is True


@pytest.mark.asyncio
async def test_vote_candidate_rejects_cross_message_and_user_role_tampering(
  client: AsyncClient, chat_user: User, db_session: AsyncSession
) -> None:
  """
  Verifies voting on a candidate from another message or on a user-role message returns 404 without mutating state.

  Args:
      client (AsyncClient): HTTPX async test client bound to the FastAPI application.
      chat_user (User): Authenticated test user fixture provisioned for chat API operations.
      db_session (AsyncSession): Isolated async SQLAlchemy database session for the test.
  """
  conv = Conversation(user_id=chat_user.id, title="Security Check")
  db_session.add(conv)
  await db_session.flush()

  user_msg = Message(conversation_id=conv.id, role="user", content="Original User Question")
  msg1 = Message(conversation_id=conv.id, role="assistant", content="Original Assistant 1")
  msg2 = Message(conversation_id=conv.id, role="assistant", content="Original Assistant 2")
  db_session.add_all([user_msg, msg1, msg2])
  await db_session.flush()

  cand_msg2 = MessageCandidate(
    message_id=msg2.id,
    model_name="M2",
    content="Foreign Candidate Content",
    sql_snippet="SELECT 999",
    is_selected=False,
  )
  db_session.add(cand_msg2)
  await db_session.commit()

  # Attempt to vote on msg1 using cand_msg2 (belongs to msg2) -> must return 404
  res_cross = await client.post(
    f"/api/v1/conversations/{conv.id}/messages/{msg1.id}/vote",
    json={"candidate_id": str(cand_msg2.id)},
  )
  assert res_cross.status_code == 404

  await db_session.refresh(msg1)
  assert msg1.content == "Original Assistant 1"

  # Attempt to vote on user_msg (role == 'user') -> must return 404
  res_user_role = await client.post(
    f"/api/v1/conversations/{conv.id}/messages/{user_msg.id}/vote",
    json={"candidate_id": str(cand_msg2.id)},
  )
  assert res_user_role.status_code == 404


@pytest.mark.asyncio
async def test_send_message_success(client: AsyncClient, chat_user: User, db_session: AsyncSession) -> None:
  """
  Sending a message should return an assistant reply with validated SQL previews.

  Args:
      client (AsyncClient): HTTPX async test client bound to the FastAPI application.
      chat_user (User): Authenticated test user fixture provisioned for chat API operations.
      db_session (AsyncSession): Isolated async SQLAlchemy database session for the test.
  """
  conv = Conversation(user_id=chat_user.id, title="Chat")
  db_session.add(conv)
  await db_session.commit()

  c1, _ = build_deterministic_combatant("custom/m1", "Model A", ["```sql\nSELECT 1 AS a;\n```"])
  c2, _ = build_deterministic_combatant("custom/m2", "Model B", ["```sql\nSELECT 2 AS b;\n```"])
  c3, _ = build_deterministic_combatant("custom/m3", "Model C", ["```sql\nSELECT 3 AS c;\n```"])
  llm_client.swarm = [c1, c2, c3]

  res = await client.post(f"/api/v1/conversations/{conv.id}/messages", json={"content": "hello"})

  assert res.status_code == 200
  data = res.json()
  assert data["role"] == "assistant"
  assert len(data["candidates"]) == 3
  assert data["candidates"][0]["sql_snippet"] == "SELECT 1 AS a;"


@pytest.mark.asyncio
async def test_vote_candidate_not_found_cases(client: AsyncClient, chat_user: User, db_session: AsyncSession) -> None:
  """
  Covers conversation, message, and candidate not found branches and asserts exact `AppError.code` values.

  Args:
      client (AsyncClient): HTTPX async test client bound to the FastAPI application.
      chat_user (User): Authenticated test user fixture provisioned for chat API operations.
      db_session (AsyncSession): Isolated async SQLAlchemy database session for the test.
  """
  from app.core.result import Err, ErrorCode
  from app.schemas.chat import MessageVoteRequest
  from app.services.chat_service import chat_service

  owned_missing = await chat_service.get_owned_conversation_result(uuid.uuid4(), chat_user, db_session)
  assert isinstance(owned_missing, Err)
  assert owned_missing.error.code == ErrorCode.CONVERSATION_NOT_FOUND

  missing_conv_res = await chat_service.vote_candidate_result(
    uuid.uuid4(),
    uuid.uuid4(),
    MessageVoteRequest(candidate_id=uuid.uuid4()),
    chat_user,
    db_session,
  )
  assert isinstance(missing_conv_res, Err)
  assert missing_conv_res.error.code == ErrorCode.CONVERSATION_NOT_FOUND

  res_missing_conv = await client.post(
    f"/api/v1/conversations/{uuid.uuid4()}/messages/{uuid.uuid4()}/vote", json={"candidate_id": str(uuid.uuid4())}
  )
  assert res_missing_conv.status_code == 404

  conv = Conversation(user_id=chat_user.id, title="Test")
  db_session.add(conv)
  await db_session.commit()

  missing_msg_res = await chat_service.vote_candidate_result(
    conv.id,
    uuid.uuid4(),
    MessageVoteRequest(candidate_id=uuid.uuid4()),
    chat_user,
    db_session,
  )
  assert isinstance(missing_msg_res, Err)
  assert missing_msg_res.error.code == ErrorCode.MESSAGE_NOT_FOUND

  res_missing_msg = await client.post(
    f"/api/v1/conversations/{conv.id}/messages/{uuid.uuid4()}/vote", json={"candidate_id": str(uuid.uuid4())}
  )
  assert res_missing_msg.status_code == 404

  msg = Message(conversation_id=conv.id, role="assistant", content="Pending")
  db_session.add(msg)
  await db_session.commit()
  await db_session.refresh(msg)

  missing_cand_res = await chat_service.vote_candidate_result(
    conv.id,
    msg.id,
    MessageVoteRequest(candidate_id=uuid.uuid4()),
    chat_user,
    db_session,
  )
  assert isinstance(missing_cand_res, Err)
  assert missing_cand_res.error.code == ErrorCode.CANDIDATE_NOT_FOUND

  res_missing_candidate = await client.post(
    f"/api/v1/conversations/{conv.id}/messages/{msg.id}/vote", json={"candidate_id": str(uuid.uuid4())}
  )
  assert res_missing_candidate.status_code == 404


@pytest.mark.asyncio
async def test_chat_conversation_creation_title_variants(
  client: AsyncClient,
  chat_user: User,
  db_session: AsyncSession,
  monkeypatch: pytest.MonkeyPatch,
) -> None:
  """
  Verifies conversation title derivation across empty, short, long, and explicit title payloads.

  Args:
      client (AsyncClient): HTTPX async test client bound to the FastAPI application.
      chat_user (User): Authenticated test user fixture provisioned for chat API operations.
      db_session (AsyncSession): Isolated async SQLAlchemy database session for the test.
      monkeypatch (pytest.MonkeyPatch): Pytest monkeypatch fixture for overriding attributes and environment variables.
  """
  headers = {"Authorization": f"Bearer {create_access_token(chat_user.id)}"}
  conv = Conversation(user_id=chat_user.id, title="Test")
  db_session.add(conv)
  await db_session.commit()

  msg_sys = Message(conversation_id=conv.id, role="system", content="sys")
  msg_usr = Message(conversation_id=conv.id, role="user", content="usr")
  db_session.add_all([msg_sys, msg_usr])
  await db_session.commit()

  title_seq = DeterministicArenaSequencer(
    batches=[[ArenaResponse("m1", "m1-v", "```sql\nSELECT 1 AS title_ok;\n```", 100, None)], []],
    repeat_last=False,
  )
  monkeypatch.setattr(llm_client, "generate_arena_competition", title_seq)

  r0 = await client.post("/api/v1/chat/", json={"message": "Hi", "conversation_id": str(conv.id)}, headers=headers)
  assert r0.status_code == 200

  r1 = await client.post("/api/v1/conversations/", json={"title": "", "message": "First message"}, headers=headers)
  assert r1.status_code == 200
  assert r1.json()["title"] == "First message"

  r2 = await client.post(
    "/api/v1/conversations/",
    json={
      "title": "",
      "message": "This is a long message that exceeds forty characters in length to test truncation.",
    },
    headers=headers,
  )
  assert r2.status_code == 200
  assert r2.json()["title"].endswith("...")

  r3 = await client.post(
    "/api/v1/conversations/", json={"title": "Custom Title", "message": "Custom Message"}, headers=headers
  )
  assert r3.status_code == 200
  assert r3.json()["title"] == "Custom Title"

  r4 = await client.post("/api/v1/conversations/", json={"title": "Empty", "message": ""}, headers=headers)
  assert r4.status_code == 200
  assert r4.json()["title"] == "Empty"

  # Verify local Ollama ad-hoc reply recovers fallback SQL and populates sql_snippet and sql_preview
  from app.services import chat_service as chat_service_mod
  from app.services.chat_service import _is_local_ollama_identifier, chat_service

  assert _is_local_ollama_identifier(None) is False
  assert _is_local_ollama_identifier("ollama:gemma:2b") is True

  prose_seq = DeterministicArenaSequencer(
    batches=[
      [
        ArenaResponse(
          provider_name="Ollama: gemma:2b",
          model_identifier="ollama:gemma:2b",
          content="Plain prose without SQL block",
          latency_ms=12,
          error=None,
          is_fallback=True,
        )
      ]
    ]
  )
  monkeypatch.setattr(chat_service_mod, "pad_arena_responses", prose_seq)
  local_msg = await chat_service.generate_assistant_reply(
    db=db_session,
    conversation_id=conv.id,
    target_models=["ollama:gemma:2b"],
  )
  assert local_msg.sql_snippet is not None
  assert "FROM hospital_data" in local_msg.sql_snippet
  assert local_msg.sql_preview is not None
  assert len(local_msg.candidates) == 1
  assert local_msg.candidates[0].sql_preview is not None

  sql_seq = DeterministicArenaSequencer(
    batches=[
      [
        ArenaResponse(
          provider_name="Ollama: llama3.2:1b",
          model_identifier="ollama:llama3.2:1b",
          content="```sql\nSELECT 1 AS ok;\n```",
          latency_ms=8,
          error=None,
          is_fallback=False,
        )
      ]
    ]
  )
  monkeypatch.setattr(chat_service_mod, "pad_arena_responses", sql_seq)
  local_sql_msg = await chat_service.generate_assistant_reply(
    db=db_session,
    conversation_id=conv.id,
    target_models=["ollama:llama3.2:1b"],
  )
  assert local_sql_msg.sql_snippet == "SELECT 1 AS ok;"
  assert local_sql_msg.sql_preview is not None


@pytest.mark.asyncio
async def test_async_poll_and_binder_error_self_correction_and_treatment_group_prompt(
  client: AsyncClient,
  chat_user: User,
  db_session: AsyncSession,
) -> None:
  """
  Verifies:

  1. Exact prompt 'Show patient count, average age, and total severe hypoglycemia events grouped by treatment group.'
     with `ollama:gemma:2b` produces zero `Binder Error` and valid DuckDB preview results.
  2. Automatic `Binder Error` self-correction in `ChatService._validate_and_repair_candidate_sql`.
  3. Async message creation (`async_poll=True`) and polling `GET /api/v1/conversations/{id}/messages/{msg_id}`
     from `status == "pending"` to `status == "complete"`.
  4. Background task error handling and cache hydration branches in `ChatService`.

  Args:
      client (AsyncClient): HTTPX async test client bound to the FastAPI application.
      chat_user (User): Authenticated test user fixture provisioned for chat API operations.
      db_session (AsyncSession): Isolated async SQLAlchemy database session for the test.
  """
  import asyncio
  from collections.abc import AsyncIterator
  from contextlib import asynccontextmanager
  from app.core.result import Ok
  from app.database.duckdb_init import init_duckdb_on_startup
  from app.schemas.chat import ConversationCreate, MessageCreate, SqlPreviewPayload
  from app.services.chat_service import ChatService, chat_service
  from app.services.data_ingestion import data_ingestion_service
  from app.services.llm.gemma4_sql_provider import (
    _parse_schema_tables_and_columns,
    _table_has_columns,
    synthesize_schema_aware_duckdb_sql,
  )

  await asyncio.to_thread(data_ingestion_service.ingest_all_csvs)
  await asyncio.to_thread(init_duckdb_on_startup)

  # 1. Schema parser and column ownership checks
  ddl_schema = (
    "Table: visits [visits]\n"
    "- visit_id (VARCHAR)\n"
    "- patient_id (VARCHAR)\n"
    "CREATE TABLE IF NOT EXISTS custom_tbl (col_a INT, col_b VARCHAR)\n"
  )
  parsed_map = _parse_schema_tables_and_columns(ddl_schema)
  assert _table_has_columns(parsed_map, "visits", ("visit_id", "patient_id")) is True
  assert _table_has_columns(parsed_map, "visits", ("clinical_service",)) is False
  assert _table_has_columns(parsed_map, "nonexistent", ("visit_id",)) is False
  assert _table_has_columns(parsed_map, "custom_tbl", ("col_a",)) is True

  # Mean age prompt without length of stay
  age_sql = synthesize_schema_aware_duckdb_sql("What is the average age of patients?", ddl_schema, "gemma:2b")
  assert "AVG(TRY_CAST(age AS DOUBLE))" in age_sql

  # Mean LOS when table in schema_map lacks Clinical_Service falls back to Hospital_Service
  los_fallback_sql = synthesize_schema_aware_duckdb_sql(
    "What is the average length of stay?",
    "Table: hospital_data [hospital_data]\n- Hospital_Service (VARCHAR)\n- Length_of_Stay (DOUBLE)\n",
    "gemma:2b",
  )
  assert "SELECT Hospital_Service" in los_fallback_sql

  # Exact user prompt from production bug report
  exact_prompt = "Show patient count, average age, and total severe hypoglycemia events grouped by treatment group."
  synthesized_exact = synthesize_schema_aware_duckdb_sql(exact_prompt, ddl_schema, "ollama:gemma:2b")
  assert "GROUP BY treatment_group" in synthesized_exact
  assert "Clinical_Service" not in synthesized_exact

  # 2. Automatic Binder Error self-correction when an LLM emits invalid SQL referencing Clinical_Service on a narrow query
  conv = Conversation(user_id=chat_user.id, title="Binder Self-Correction")
  db_session.add(conv)
  await db_session.commit()

  user_q = Message(conversation_id=conv.id, role="user", content=exact_prompt, status="complete")
  db_session.add(user_q)
  await db_session.commit()

  bad_binder_sql = (
    "```sql\n"
    "SELECT Clinical_Service, Location, COUNT(*) FROM (SELECT visit_id, patient_id FROM visits) "
    "GROUP BY Clinical_Service, Location;\n"
    "```"
  )
  from app.services import chat_service as chat_service_mod

  binder_combatant, _ = build_deterministic_combatant(
    "ollama/gemma:2b", "Ollama: gemma:2b", [bad_binder_sql], provider="ollama"
  )
  llm_client.swarm = [binder_combatant]
  repaired_msg = await chat_service.generate_assistant_reply(
    db=db_session,
    conversation_id=conv.id,
    target_models=["ollama:gemma:2b"],
    arena_client=llm_client,
  )
  assert repaired_msg.status == "complete"
  assert repaired_msg.sql_snippet is not None
  assert "GROUP BY treatment_group" in repaired_msg.sql_snippet
  assert repaired_msg.sql_preview is not None
  assert repaired_msg.sql_preview.error is None
  assert repaired_msg.sql_preview.row_count > 0

  # Test _validate_and_repair_candidate_sql when candidate has no SQL and is not local/fallback,
  # and when repaired SQL still fails preview
  svc_instance = ChatService()
  cand_no_sql = MessageCandidate(
    id=uuid.uuid4(),
    message_id=repaired_msg.id,
    model_name="CloudModel",
    content="No SQL here",
    sql_snippet=None,
    is_selected=False,
  )
  assert await svc_instance._validate_and_repair_candidate_sql(cand_no_sql, "openai:gpt-4o", []) is None
  assert await svc_instance._validate_and_repair_candidate_sql(cand_no_sql, "SQL", []) is None

  cand_unrepairable = MessageCandidate(
    id=uuid.uuid4(),
    message_id=repaired_msg.id,
    model_name="ollama:gemma:2b",
    content="```sql\nSELECT bad_col FROM nonexistent_tbl;\n```",
    sql_snippet="SELECT bad_col FROM nonexistent_tbl;",
    is_selected=False,
  )

  async def _always_binder_error(_sql: str, max_rows: int = 50) -> SqlPreviewPayload:
    """
    Returns a deterministic `Binder Error` `SqlPreviewPayload`.

    Args:
        _sql (str): Ignored SQL query string accepted by the preview test double.
        max_rows (int): Maximum number of preview rows requested from DuckDB.

    Returns:
        SqlPreviewPayload: Synthetic `SqlPreviewPayload` containing a DuckDB Binder Error.
    """
    _ = max_rows
    return SqlPreviewPayload(columns=[], rows=[], row_count=0, error="Binder Error")

  with pytest.MonkeyPatch.context() as mp:
    mp.setattr(chat_service_mod, "execute_readonly_duckdb_preview", _always_binder_error)
    unrep_preview = await svc_instance._validate_and_repair_candidate_sql(
      cand_unrepairable,
      "ollama:gemma:2b",
      [{"role": "user", "content": exact_prompt}],
    )
    assert unrep_preview is not None
    assert unrep_preview.error == "Binder Error"

  # 3. Async polling workflow on POST /api/v1/conversations and POST /api/v1/conversations/{id}/messages
  from tests.conftest import TestingAsyncSessionLocal

  @asynccontextmanager
  async def _test_session_factory() -> AsyncIterator[AsyncSession]:
    """
    Yields an independent `TestingAsyncSessionLocal` session for background generation.

    Yields:
        AsyncIterator[AsyncSession]: Independent async SQLAlchemy session bound to the test SQLite engine.
    """
    async with TestingAsyncSessionLocal() as bg_session:
      yield bg_session

  gate = asyncio.Event()
  delayed_seq = DeterministicArenaSequencer(
    batches=[
      [
        ArenaResponse(
          provider_name="Ollama: gemma:2b",
          model_identifier="ollama:gemma:2b",
          content=f"```sql\n{synthesized_exact}\n```",
          latency_ms=10,
          error=None,
        )
      ]
    ],
    gate=gate,
  )
  with pytest.MonkeyPatch.context() as mp:
    mp.setattr(chat_service_mod, "AsyncSessionLocal", _test_session_factory)
    mp.setattr(chat_service_mod, "pad_arena_responses", delayed_seq)
    conv_async_res = await chat_service.create_conversation_result(
      payload=ConversationCreate(
        title="Async Conv",
        message=exact_prompt,
        target_models=["ollama:gemma:2b"],
        async_poll=True,
      ),
      current_user=chat_user,
      db=db_session,
      session_factory=_test_session_factory,
    )
    assert isinstance(conv_async_res, Ok)
    async_conv = conv_async_res.value
    pending_msg = async_conv.messages[-1]
    assert pending_msg.status == "pending"

    # Polling while pending returns status='pending' immediately
    poll_pending_http = await client.get(f"/api/v1/conversations/{async_conv.id}/messages/{pending_msg.id}")
    assert poll_pending_http.status_code == 200
    assert poll_pending_http.json()["status"] == "pending"

    list_pending_http = await client.get(f"/api/v1/conversations/{async_conv.id}/messages")
    assert list_pending_http.status_code == 200
    assert list_pending_http.json()[-1]["status"] == "pending"

    # Release background generation gate and wait for task
    gate.set()
    bg_task = chat_service._pending_message_tasks.get(pending_msg.id)
    assert bg_task is not None
    await bg_task

    # Poll completed message via HTTP endpoint
    poll_done_http = await client.get(f"/api/v1/conversations/{async_conv.id}/messages/{pending_msg.id}")
    assert poll_done_http.status_code == 200
    done_data = poll_done_http.json()
    assert done_data["status"] == "complete"
    assert done_data["sql_snippet"] is not None
    assert done_data["sql_preview"]["error"] is None
    assert done_data["sql_preview"]["row_count"] > 0

    # Test send_message_result with async_poll=True
    send_async_res = await chat_service.send_message_result(
      conversation_id=async_conv.id,
      payload=MessageCreate(content=exact_prompt, target_models=["ollama:gemma:2b"], async_poll=True),
      current_user=chat_user,
      db=db_session,
      session_factory=_test_session_factory,
    )
    assert isinstance(send_async_res, Ok)
    sent_pending = send_async_res.value
    assert sent_pending.status == "pending"
    bg_task2 = chat_service._pending_message_tasks.get(sent_pending.id)
    assert bg_task2 is not None
    await bg_task2

    # Clear in-memory preview caches to cover uncached hydration paths in get_message_result & get_messages_result
    chat_service._message_preview_cache.clear()
    chat_service._candidate_preview_cache.clear()
    await db_session.refresh(sent_pending, ["candidates"])
    for c in sent_pending.candidates:
      c.sql_preview = None
    sent_pending.sql_preview = None
    sent_pending.sql_snippet = None
    await db_session.commit()

    hydrated_single = await chat_service.get_message_result(
      conversation_id=async_conv.id,
      message_id=sent_pending.id,
      current_user=chat_user,
      db=db_session,
    )
    assert isinstance(hydrated_single, Ok)
    assert hydrated_single.value.status == "complete"
    assert hydrated_single.value.sql_preview is not None

    # Also test get_messages_result when candidate preview is uncached (messages_payload=None branch)
    chat_service._message_preview_cache.clear()
    chat_service._candidate_preview_cache.clear()
    await db_session.refresh(sent_pending, ["candidates"])
    for c in sent_pending.candidates:
      c.sql_preview = None
    sent_pending.sql_preview = None
    list_hydrated = await chat_service.get_messages_result(async_conv.id, chat_user, db_session)
    assert isinstance(list_hydrated, Ok)

    # Also test _hydrate_completed_message_previews when msg.id is in _message_preview_cache and cand.id is in _candidate_preview_cache
    for c in sent_pending.candidates:
      c.sql_preview = None
    sent_pending.sql_preview = None
    await chat_service._hydrate_completed_message_previews(sent_pending)
    assert sent_pending.sql_preview is not None

    # Also test _hydrate_completed_message_previews when msg.sql_snippet is None and msg.id not in _message_preview_cache
    chat_service._message_preview_cache.clear()
    sent_pending.sql_preview = None
    sent_pending.sql_snippet = None
    await chat_service._hydrate_completed_message_previews(sent_pending)
    assert sent_pending.sql_snippet is not None
    assert sent_pending.sql_preview is not None

    # Verify BoundedPreviewCache LRU eviction, TTL expiry, dataset version invalidation, and KeyError
    from unittest.mock import patch
    from app.schemas.chat import SqlPreviewPayload
    from app.services.chat.self_correction_engine import BoundedPreviewCache, _current_duckdb_version

    assert isinstance(_current_duckdb_version(), str)
    fake_now = [100.0]
    fake_ver = ["v1"]
    bcache = BoundedPreviewCache(
      max_entries=2,
      ttl_seconds=10.0,
      version_fn=lambda: fake_ver[0],
      clock_fn=lambda: fake_now[0],
    )
    sample_prev = SqlPreviewPayload(columns=["c"], data=[], row_count=0, execution_time_ms=1.0, truncated=False)
    k1, k2, k3 = uuid.uuid4(), uuid.uuid4(), uuid.uuid4()
    bcache[k1] = sample_prev
    bcache[k1] = sample_prev  # overwrite existing key branch
    bcache[k2] = sample_prev
    bcache[k3] = sample_prev  # evicts k1 (LRU)
    assert k1 not in bcache
    assert bcache[k2] == sample_prev
    with pytest.raises(KeyError):
      _ = bcache[k1]
    fake_now[0] = 120.0  # expire TTL
    assert k2 not in bcache
    bcache[k3] = sample_prev
    fake_ver[0] = "v2"  # dataset version bump flushes cache
    assert k3 not in bcache
    with patch("app.database.duckdb_manager.duckdb_manager.db_path", ":memory:"):
      assert _current_duckdb_version() == "memory"


@pytest.mark.asyncio
async def test_background_assistant_generation_error_recovery_branches(
  chat_user: User,
  db_session: AsyncSession,
) -> None:
  """
  Verifies error branches for `get_message_result` and `_run_background_assistant_generation`.

  Args:
      chat_user (User): Authenticated test user fixture provisioned for chat API operations.
      db_session (AsyncSession): Isolated async SQLAlchemy database session for the test.
  """
  from collections.abc import AsyncIterator
  from contextlib import asynccontextmanager
  from app.core.result import Err
  from app.schemas.admin import AdminSettingsResponse
  from app.services.chat_service import chat_service
  from tests.conftest import TestingAsyncSessionLocal

  @asynccontextmanager
  async def _test_session_factory() -> AsyncIterator[AsyncSession]:
    """
    Yields an independent `TestingAsyncSessionLocal` session for background generation.

    Yields:
        AsyncIterator[AsyncSession]: Independent async SQLAlchemy session bound to the test SQLite engine.
    """
    async with TestingAsyncSessionLocal() as bg_session:
      yield bg_session

  conv = Conversation(user_id=chat_user.id, title="Error Recovery Conv")
  db_session.add(conv)
  await db_session.commit()

  missing_conv_msg = await chat_service.get_message_result(uuid.uuid4(), uuid.uuid4(), chat_user, db_session)
  assert isinstance(missing_conv_msg, Err)
  missing_msg_only = await chat_service.get_message_result(conv.id, uuid.uuid4(), chat_user, db_session)
  assert isinstance(missing_msg_only, Err)

  await chat_service._run_background_assistant_generation(
    conversation_id=conv.id,
    assistant_msg_id=uuid.uuid4(),
    session_factory=_test_session_factory,
  )

  fail_placeholder = Message(conversation_id=conv.id, role="assistant", content="", status="pending")
  db_session.add(fail_placeholder)
  await db_session.commit()
  await db_session.refresh(fail_placeholder)

  async def _crash_settings_1(_db: AsyncSession) -> AdminSettingsResponse:
    """
    Raises `RuntimeError` to trigger background error recovery.

    Args:
        _db (AsyncSession): Unused async SQLAlchemy database session accepted to match service signature.

    Returns:
        AdminSettingsResponse: Never returns normally; raises `RuntimeError` to test failure recovery.

    Raises:
        RuntimeError: Simulated `RuntimeError` raised intentionally to verify error handling.
    """
    raise RuntimeError("LLM crash")

  await chat_service._run_background_assistant_generation(
    conversation_id=conv.id,
    assistant_msg_id=fail_placeholder.id,
    session_factory=_test_session_factory,
    admin_settings_fn=_crash_settings_1,
  )
  await db_session.refresh(fail_placeholder)
  assert fail_placeholder.status == "failed"
  assert "LLM crash" in fail_placeholder.content

  async def _delete_and_crash(
    db: AsyncSession,
    conversation_id: uuid.UUID,
    target_models: list[str] | None = None,
    arena_client: None = None,
    schema_svc: None = None,
    admin_settings_fn: None = None,
    existing_assistant_msg: Message | None = None,
  ) -> Message:
    """
    Deletes `existing_assistant_msg` and raises `RuntimeError`.

    Args:
        db (AsyncSession): Active database connection or async session passed to the target callable.
        conversation_id (uuid.UUID): Target conversation UUID.
        target_models (list[str] | None): Optional list of Arena model identifiers to query.
        arena_client (None): Optional LLM Arena client override.
        schema_svc (None): Optional DuckDB schema inspection service override.
        admin_settings_fn (None): Optional async callback resolving administrative LLM settings.
        existing_assistant_msg (Message | None): Optional pre-staged pending assistant Message ORM entity.

    Returns:
        Message: Never returns normally; deletes conversation then raises `RuntimeError`.

    Raises:
        RuntimeError: Simulated `RuntimeError` raised intentionally to verify error handling.
    """
    _ = conversation_id, target_models, arena_client, schema_svc, admin_settings_fn
    if existing_assistant_msg is not None:
      await db.delete(existing_assistant_msg)
      await db.commit()
    raise RuntimeError("Deleted mid-run")

  with pytest.MonkeyPatch.context() as mp:
    mp.setattr(chat_service, "generate_assistant_reply", _delete_and_crash)
    await chat_service._run_background_assistant_generation(
      conversation_id=conv.id,
      assistant_msg_id=fail_placeholder.id,
      session_factory=_test_session_factory,
    )

  fail_placeholder2 = Message(conversation_id=conv.id, role="assistant", content="", status="pending")
  db_session.add(fail_placeholder2)
  await db_session.commit()
  await db_session.refresh(fail_placeholder2)

  call_idx = 0

  @asynccontextmanager
  async def _failing_err_session_factory() -> AsyncIterator[AsyncSession]:
    """
    Succeeds on first session open, raises on error recovery session open.

    Yields:
        AsyncIterator[AsyncSession]: Async session on first call, then raises `RuntimeError` on error-recording retry.

    Raises:
        RuntimeError: Simulated `RuntimeError` raised intentionally to verify error handling.
    """
    nonlocal call_idx
    call_idx += 1
    if call_idx > 1:
      raise RuntimeError("DB recovery connection failed")
    async with TestingAsyncSessionLocal() as bg_session:
      yield bg_session

  async def _crash_settings_3(_db: AsyncSession) -> AdminSettingsResponse:
    """
    Raises `RuntimeError` when recovery session open will also fail.

    Args:
        _db (AsyncSession): Unused async SQLAlchemy database session accepted to match service signature.

    Returns:
        AdminSettingsResponse: Never returns normally; raises `RuntimeError` during settings lookup.

    Raises:
        RuntimeError: Simulated `RuntimeError` raised intentionally to verify error handling.
    """
    raise RuntimeError("LLM crash 3")

  await chat_service._run_background_assistant_generation(
    conversation_id=conv.id,
    assistant_msg_id=fail_placeholder2.id,
    session_factory=_failing_err_session_factory,
    admin_settings_fn=_crash_settings_3,
  )
