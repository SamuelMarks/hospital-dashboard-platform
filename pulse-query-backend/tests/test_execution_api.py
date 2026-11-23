"""
End-to-End Integration Tests for the Execution API Router (`/api/v1/dashboards/{id}/refresh`).

Exercises real SQLAlchemy ORM persistence (`User`, `Dashboard`, `Widget`), real DuckDB OLAP
query execution (`run_sql_widget`), real outbound `httpx` HTTP transport (`respx` wire-level
stubbing via `run_http_widget` with Bearer token forwarding), and ownership/RBAC enforcement
without mocking internal application services or database sessions.
"""

from __future__ import annotations

import uuid

import duckdb
from httpx import AsyncClient, Response
import pytest
import respx

from app.core import security
from app.database.duckdb import duckdb_manager
from app.models.dashboard import Dashboard, Widget
from app.models.user import User
from app.services.cache_service import cache_service
from app.services.runners.http import close_shared_http_client
from typing import TYPE_CHECKING

if TYPE_CHECKING:
  from sqlalchemy.ext.asyncio import AsyncSession
  from pathlib import Path


@pytest.mark.asyncio
async def test_refresh_dashboard_end_to_end_integration(
  client: AsyncClient,
  db_session: AsyncSession,
  tmp_path: Path,
  monkeypatch: pytest.MonkeyPatch,
) -> None:
  """
  Verifies `POST /api/v1/dashboards/{dashboard_id}/refresh` against real SQLite/PostgreSQL

  entities, a real DuckDB analytics table, and wire-level `respx` HTTP widget execution.

  Args:
      client (AsyncClient): ASGI HTTP client wired to the test database session.
      db_session (AsyncSession): Active async SQLAlchemy session.
      tmp_path (Path): Temporary directory for the isolated DuckDB file.
      monkeypatch (pytest.MonkeyPatch): Pytest monkeypatch fixture.
  """
  cache_service.clear()

  # 1. Seed real DuckDB analytics table on disk
  duck_file = tmp_path / "exec_integration.duckdb"
  raw_conn = duckdb.connect(str(duck_file))
  raw_conn.execute("CREATE TABLE clinical_census (unit VARCHAR, occupied_beds INTEGER)")
  raw_conn.execute("INSERT INTO clinical_census VALUES ('PICU', 24), ('CVICU', 18)")
  raw_conn.close()
  monkeypatch.setattr(duckdb_manager, "db_path", str(duck_file))

  # 2. Persist real User, Dashboard, and mixed SQL / HTTP / TEXT / Unknown Widgets
  owner = User(
    id=uuid.uuid4(),
    email=f"exec_owner_{uuid.uuid4()}@stanford.edu",
    hashed_password=security.get_password_hash("StrongPass!123"),
    is_active=True,
  )
  db_session.add(owner)
  await db_session.flush()

  dashboard = Dashboard(
    id=uuid.uuid4(),
    name="ICU Live Telemetry",
    owner_id=owner.id,
  )
  db_session.add(dashboard)
  await db_session.flush()

  sql_widget = Widget(
    id=uuid.uuid4(),
    dashboard_id=dashboard.id,
    title="Unit Bed Occupancy",
    type="SQL",
    visualization="bar",
    config={"query": "SELECT unit, occupied_beds FROM clinical_census ORDER BY occupied_beds DESC"},
  )
  http_widget = Widget(
    id=uuid.uuid4(),
    dashboard_id=dashboard.id,
    title="External Staffing Feed",
    type="HTTP",
    visualization="metric",
    config={
      "url": "https://api.example.com/v1/staffing",
      "method": "GET",
      "forward_auth": True,
    },
  )
  text_widget = Widget(
    id=uuid.uuid4(),
    dashboard_id=dashboard.id,
    title="Shift Handoff Notes",
    type="TEXT",
    visualization="markdown",
    config={"content": "## Morning Handoff"},
  )
  unknown_widget = Widget(
    id=uuid.uuid4(),
    dashboard_id=dashboard.id,
    title="Unsupported Legacy Widget",
    type="ALIEN_TECH",
    visualization="table",
    config={},
  )
  db_session.add_all([sql_widget, http_widget, text_widget, unknown_widget])
  await db_session.commit()

  access_token = security.create_access_token(subject=owner.id)
  await close_shared_http_client()

  # 3. Intercept outbound HTTP widget call at the transport layer via respx
  with respx.mock(assert_all_called=True) as respx_router:
    staffing_route = respx_router.get("https://api.example.com/v1/staffing").mock(
      return_value=Response(200, json={"on_duty_rns": 42})
    )

    response = await client.post(
      f"/api/v1/dashboards/{dashboard.id}/refresh",
      headers={"Authorization": f"Bearer {access_token}"},
      json={},
    )

  await close_shared_http_client()

  assert response.status_code == 200
  payload = response.json()

  # Verify real DuckDB SQL execution rows and columns
  sql_res = payload[str(sql_widget.id)]
  assert sql_res["error"] is None
  assert sql_res["columns"] == ["unit", "occupied_beds"]
  assert sql_res["data"] == [
    {"unit": "PICU", "occupied_beds": 24},
    {"unit": "CVICU", "occupied_beds": 18},
  ]

  # Verify real HTTP execution + forwarded Authorization Bearer token
  assert staffing_route.called
  forwarded_auth = staffing_route.calls.last.request.headers.get("Authorization")
  assert forwarded_auth == f"Bearer {access_token}"
  http_res = payload[str(http_widget.id)]
  assert http_res["error"] is None
  assert http_res["data"] == {"on_duty_rns": 42}

  # Verify TEXT widget and graceful error reporting on unknown widget type
  text_res = payload[str(text_widget.id)]
  assert text_res["error"] is None
  assert text_res["status"] == "success"

  unknown_res = payload[str(unknown_widget.id)]
  assert "Unknown widget type" in unknown_res["error"]


@pytest.mark.asyncio
async def test_refresh_dashboard_not_found_and_unauthorized_owner(
  client: AsyncClient,
  db_session: AsyncSession,
) -> None:
  """
  Verifies 404 behavior when refreshing a non-existent dashboard or another user's private dashboard.

  Args:
      client (AsyncClient): ASGI HTTP client wired to the test database session.
      db_session (AsyncSession): Active async SQLAlchemy session.
  """
  owner = User(
    id=uuid.uuid4(),
    email=f"priv_owner_{uuid.uuid4()}@stanford.edu",
    hashed_password="pw",
    is_active=True,
  )
  outsider = User(
    id=uuid.uuid4(),
    email=f"outsider_{uuid.uuid4()}@stanford.edu",
    hashed_password="pw",
    is_active=True,
  )
  db_session.add_all([owner, outsider])
  await db_session.flush()

  private_dash = Dashboard(id=uuid.uuid4(), name="Private Board", owner_id=owner.id)
  db_session.add(private_dash)
  await db_session.commit()

  outsider_token = security.create_access_token(subject=outsider.id)
  headers = {"Authorization": f"Bearer {outsider_token}"}

  missing_res = await client.post(f"/api/v1/dashboards/{uuid.uuid4()}/refresh", headers=headers)
  assert missing_res.status_code == 404

  forbidden_res = await client.post(f"/api/v1/dashboards/{private_dash.id}/refresh", headers=headers)
  assert forbidden_res.status_code == 404
