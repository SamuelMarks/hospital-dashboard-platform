"""Tests for Analytics API Router."""

from collections.abc import AsyncGenerator
import uuid
from datetime import UTC, datetime, timedelta

import pytest
from httpx import AsyncClient
from sqlalchemy.ext.asyncio import AsyncSession

from app.api.deps import get_current_user
from app.models.chat import Conversation, Message, MessageCandidate
from app.models.feedback import ExperimentLog, ModelCandidate
from app.models.user import User

ANALYTICS_URL = "/api/v1/analytics/llm"


@pytest.fixture
async def analytics_user(db_session: AsyncSession) -> AsyncGenerator[User, None]:
  """
  Create a user and override auth dependency.

  Args:
      db_session (AsyncSession): Isolated async SQLAlchemy database session for the test.

  Yields:
      AsyncGenerator[User, None]: Persisted analytics `User` instance with active FastAPI auth override.
  """
  user = User(email=f"analytics_{uuid.uuid4()}@example.com", hashed_password="pw", is_active=True)
  db_session.add(user)
  await db_session.commit()
  await db_session.refresh(user)

  from app.main import app

  app.dependency_overrides[get_current_user] = lambda: user
  yield user
  app.dependency_overrides = {}


@pytest.mark.asyncio
async def test_analytics_llm_combines_chat_and_ai(
  client: AsyncClient, analytics_user: User, db_session: AsyncSession
) -> None:
  """
  Ensure analytics endpoint returns chat and AI experiment rows.

  Args:
      client (AsyncClient): HTTPX async test client bound to the FastAPI application.
      analytics_user (User): Persisted user fixture authorized for capacity analytics endpoints.
      db_session (AsyncSession): Isolated async SQLAlchemy database session for the test.
  """
  now = datetime.now(UTC)

  # Chat arena data
  conv = Conversation(user_id=analytics_user.id, title="Chat Arena")
  db_session.add(conv)
  await db_session.commit()

  user_msg = Message(
    conversation_id=conv.id,
    role="user",
    content="How many beds?",
    created_at=now - timedelta(minutes=2),
  )
  assistant_msg = Message(
    conversation_id=conv.id,
    role="assistant",
    content="Multiple options generated.",
    created_at=now - timedelta(minutes=1),
  )
  db_session.add_all([user_msg, assistant_msg])
  await db_session.commit()

  chat_candidate = MessageCandidate(
    message_id=assistant_msg.id,
    model_name="GPT-4o",
    content="```sql SELECT 1```",
    sql_snippet="SELECT 1",
    sql_hash="hash-chat",
    is_selected=True,
  )
  db_session.add(chat_candidate)
  await db_session.commit()

  # AI experiment data
  experiment = ExperimentLog(
    user_id=analytics_user.id,
    prompt_text="AI prompt",
    prompt_strategy="zero-shot",
    created_at=now,
  )
  db_session.add(experiment)
  await db_session.commit()

  ai_candidate = ModelCandidate(
    experiment_id=experiment.id,
    model_identifier="openai/gpt-4o",
    model_tag="GPT-4o",
    generated_sql="SELECT 2",
    sql_hash="hash-ai",
    is_selected=False,
  )
  db_session.add(ai_candidate)
  await db_session.commit()

  res = await client.get(ANALYTICS_URL)
  assert res.status_code == 200
  data = res.json()

  sources = {row["source"] for row in data}
  assert "chat" in sources
  assert "ai" in sources

  chat_row = next(r for r in data if r["source"] == "chat")
  assert chat_row["query_text"] == "How many beds?"
  assert chat_row["conversation_title"] == "Chat Arena"
  assert chat_row["sql_snippet"] == "SELECT 1"

  ai_row = next(r for r in data if r["source"] == "ai")
  assert ai_row["prompt_strategy"] == "zero-shot"
  assert ai_row["query_text"] == "AI prompt"
  assert ai_row["sql_snippet"] == "SELECT 2"


@pytest.mark.asyncio
async def test_get_capacity_alerts_with_configured_rules(
  client: AsyncClient, analytics_user: User, db_session: AsyncSession
) -> None:
  """
  Test capacity alerts endpoint with custom AlertRules and DuckDB mock.

  Args:
      client (AsyncClient): HTTPX async test client bound to the FastAPI application.
      analytics_user (User): Persisted user fixture authorized for capacity analytics endpoints.
      db_session (AsyncSession): Isolated async SQLAlchemy database session for the test.
  """
  _ = analytics_user
  from unittest.mock import MagicMock, patch
  from app.models.alert_rule import AlertRule

  rule = AlertRule(
    unit_category="ICU",
    threshold_percentage=80.0,
    severity="CRITICAL",
    is_active=True,
  )
  db_session.add(rule)
  await db_session.commit()

  mock_cursor = MagicMock()
  mock_cursor.fetchall.return_value = [
    ("ICU", 18, 20),  # 90% >= 80% -> alert triggered
    ("General", 30, 100),  # 30% < 95% -> no alert
  ]
  mock_conn = MagicMock()
  mock_conn.cursor.return_value = mock_cursor

  with patch("app.api.routers.analytics.duckdb_manager.get_readonly_connection_result", return_value=mock_conn):
    res = await client.get("/api/v1/analytics/alerts")
    assert res.status_code == 200
    alerts = res.json()
    assert len(alerts) == 1
    assert alerts[0]["unit_category"] == "ICU"
    assert alerts[0]["occupancy_percentage"] == 90.0
    assert alerts[0]["severity"] == "CRITICAL"


@pytest.mark.asyncio
async def test_get_capacity_alerts_fallback_and_duckdb_exception(client: AsyncClient, analytics_user: User) -> None:
  """
  Test capacity alerts fallback rules and graceful exception handling when DuckDB is inaccessible.

  Args:
      client (AsyncClient): HTTPX async test client bound to the FastAPI application.
      analytics_user (User): Persisted user fixture authorized for capacity analytics endpoints.
  """
  from unittest.mock import patch

  with patch(
    "app.api.routers.analytics.duckdb_manager.get_readonly_connection_result", side_effect=RuntimeError("DB Down")
  ):
    res = await client.get("/api/v1/analytics/alerts")
    assert res.status_code == 200
    assert res.json() == []


@pytest.mark.asyncio
async def test_analytics_service_severity_normalization_and_default_factory(
  db_session: AsyncSession,
) -> None:
  """
  Verifies `_normalize_severity` branches (`CRITICAL`, `INFO`, `WARNING`) and default `conn_factory` fallback.

  Args:
      db_session (AsyncSession): Active test database session.
  """
  from app.core.result import Ok
  from app.models.alert_rule import AlertRule
  from app.services.analytics_service import _normalize_severity, analytics_service

  assert _normalize_severity("CRITICAL") == "CRITICAL"
  assert _normalize_severity("INFO") == "INFO"
  assert _normalize_severity("WARNING") == "WARNING"
  assert _normalize_severity("unknown") == "WARNING"

  db_session.add_all(
    [
      AlertRule(unit_category="StepDown", threshold_percentage=50.0, severity="INFO", is_active=True),
      AlertRule(unit_category="Ward", threshold_percentage=70.0, severity="WARNING", is_active=True),
    ]
  )
  await db_session.commit()

  res = await analytics_service.get_capacity_alerts_result(db=db_session, conn_factory=None)
  assert isinstance(res, Ok)
