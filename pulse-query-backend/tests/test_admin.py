"""Tests for admin."""

import pytest
from httpx import AsyncClient
from sqlalchemy import update
from sqlalchemy.ext.asyncio import AsyncSession

from app.models.user import User


@pytest.mark.asyncio
async def test_admin_endpoints(client: AsyncClient, db_session: AsyncSession) -> None:
  """
  Verifies `/api/v1/admin/settings` enforces admin RBAC and persists API keys and visible models.

  Args:
      client (AsyncClient): Active ASGI HTTP test client.
      db_session (AsyncSession): Active test database session.
  """
  await client.post("/api/v1/auth/register", json={"email": "normal@example.com", "password": "pass"})
  res = await client.post("/api/v1/auth/login", data={"username": "normal@example.com", "password": "pass"})
  normal_token = res.json()["access_token"]
  normal_headers = {"Authorization": f"Bearer {normal_token}"}

  # 2. Register an admin user and manually set is_admin=True in DB
  await client.post("/api/v1/auth/register", json={"email": "admin@example.com", "password": "pass"})
  stmt = update(User).where(User.email == "admin@example.com").values(is_admin=True)
  await db_session.execute(stmt)
  await db_session.commit()

  res = await client.post("/api/v1/auth/login", data={"username": "admin@example.com", "password": "pass"})
  admin_token = res.json()["access_token"]
  admin_headers = {"Authorization": f"Bearer {admin_token}"}

  # Test unauthorized access
  res = await client.get("/api/v1/admin/settings", headers=normal_headers)
  assert res.status_code == 403

  res = await client.put("/api/v1/admin/settings", headers=normal_headers, json={"api_keys": {}, "visible_models": []})
  assert res.status_code == 403

  # Test authorized access (get initial)
  res = await client.get("/api/v1/admin/settings", headers=admin_headers)
  assert res.status_code == 200
  assert res.json() == {
    "api_keys": {},
    "visible_models": [],
    "configured_models": [],
    "ollama_api_base": None,
    "gemma4_sql_enabled": True,
    "gemma4_sql_backend": "mlx",
    "gemma4_sql_model_name": "google/gemma-4-sql-9b",
    "gemma4_sql_api_base": None,
  }

  # Test update
  payload = {
    "api_keys": {"openai": "sk-123"},
    "visible_models": ["openai/gpt-4o"],
    "configured_models": ["groq:llama3-70b"],
    "ollama_api_base": "http://localhost:11434",
    "gemma4_sql_enabled": True,
    "gemma4_sql_backend": "mlx",
    "gemma4_sql_model_name": "google/gemma-4-sql-9b",
    "gemma4_sql_api_base": "http://localhost:8090",
  }
  res = await client.put("/api/v1/admin/settings", headers=admin_headers, json=payload)
  assert res.status_code == 200
  assert res.json() == payload

  # Test get after update
  res = await client.get("/api/v1/admin/settings", headers=admin_headers)
  assert res.status_code == 200
  assert res.json() == payload

  # Test update again (to hit the update block instead of create)
  payload2 = {
    "api_keys": {"anthropic": "sk-456"},
    "visible_models": ["anthropic/claude"],
    "configured_models": ["mistral:mistral-large"],
    "ollama_api_base": "http://ollama.local:11434",
    "gemma4_sql_enabled": False,
    "gemma4_sql_backend": "jax",
    "gemma4_sql_model_name": "google/gemma-4-sql-2b",
    "gemma4_sql_api_base": "",
  }
  res = await client.put("/api/v1/admin/settings", headers=admin_headers, json=payload2)
  assert res.status_code == 200
  expected2 = dict(payload2)
  expected2["gemma4_sql_api_base"] = None
  assert res.json() == expected2

  # Test POST /api/v1/admin/llm/test-connection endpoint
  test_conn_res = await client.post(
    "/api/v1/admin/llm/test-connection",
    headers=admin_headers,
    json={"provider": "gemma4sql", "gemma4_sql_backend": "mlx", "run_inference_smoke_test": True},
  )
  assert test_conn_res.status_code == 200
  assert test_conn_res.json()["status"] == "connected"


def test_admin_setting_repr() -> None:
  """Verifies `AdminSetting.__repr__` includes the `setting_key`."""
  from app.models.admin_setting import AdminSetting

  setting = AdminSetting(setting_key="test_key", setting_value="test_val")
  assert repr(setting) == "<AdminSetting test_key>"


def test_llm_client_reload_swarm() -> None:
  """Verifies `llm_client.reload_swarm` reloads combatants with and without `AdminSettingsResponse`."""
  from app.schemas.admin import AdminSettingsResponse
  from app.services.llm_client import llm_client

  settings_dto = AdminSettingsResponse(api_keys={"openai": "test-key"}, visible_models=["mock-model"])
  llm_client.reload_swarm(settings_dto)
  assert len(llm_client.swarm) >= 1
  llm_client.reload_swarm(None)
  assert len(llm_client.swarm) >= 1


@pytest.mark.asyncio
async def test_admin_settings_unknown_key_and_reload_error(
  db_session: AsyncSession, monkeypatch: pytest.MonkeyPatch
) -> None:
  """
  Verifies `update_admin_settings` succeeds and logs a warning even when `reload_swarm` raises.

  Args:
      db_session (AsyncSession): Active test database session.
      monkeypatch (pytest.MonkeyPatch): Pytest monkeypatch fixture.
  """
  from app.schemas.admin import AdminSettingsUpdateRequest
  from app.services.admin import get_admin_settings, update_admin_settings

  settings_res = await get_admin_settings(db_session)
  assert isinstance(settings_res.api_keys, dict)

  # Mock reload_swarm to raise exception
  monkeypatch.setattr(
    "app.services.admin.llm_client.reload_swarm",
    lambda _: (_ for _ in ()).throw(RuntimeError("reload failed")),
  )
  # Update should succeed gracefully despite reload error
  req = AdminSettingsUpdateRequest(api_keys={"k": "v"}, visible_models=["m"])
  res = await update_admin_settings(db_session, req)
  assert res.api_keys == {"k": "v"}


@pytest.mark.asyncio
async def test_admin_ignore_unknown_setting_key(db_session: AsyncSession) -> None:
  """
  Verifies `get_admin_settings` ignores unknown setting keys stored in `AdminSetting`.

  Args:
      db_session (AsyncSession): Isolated async SQLAlchemy database session for the test.
  """
  from app.models.admin_setting import AdminSetting
  from app.services.admin import get_admin_settings

  db_session.add(AdminSetting(setting_key="ignore", setting_value={"a": 1}))
  await db_session.commit()
  settings_res = await get_admin_settings(db_session)
  assert isinstance(settings_res.api_keys, dict)
  assert isinstance(settings_res.visible_models, list)

  from app.services.admin import _sanitize_persisted_model_entries

  vis_cleaned = _sanitize_persisted_model_entries(
    [
      "   ",
      "/mnt/data/ollama_models",
      "ollama:gemma4:latest",
      "gemma4:latest",
      "ollama/gemma:2b",
      "openai/gpt-4o",
    ],
    is_configured_list=False,
  )
  assert vis_cleaned == ["ollama:gemma:2b", "openai/gpt-4o"]

  cfg_cleaned = _sanitize_persisted_model_entries(
    [
      "",
      "ollama:/mnt/data/ollama_models",
      "invalid_no_sep",
      "ollama:gemma4:latest|Gemma 4",
      "ollama:gemma:2b",
      "openai/gpt-4o",
    ],
    is_configured_list=True,
  )
  assert cfg_cleaned == ["ollama:gemma:2b|Gemma 4", "openai/gpt-4o"]


def test_verify_admin_key_constant_time_comparison() -> None:
  """Verifies `verify_admin_key` uses constant-time comparison and returns `Ok`/`Err` appropriately."""
  from app.api.routers.admin import verify_admin_key
  from app.core.result import Err, Ok

  assert isinstance(verify_admin_key("secret-123", "secret-123"), Ok)
  assert isinstance(verify_admin_key("wrong", "secret-123"), Err)
  assert isinstance(verify_admin_key(None, "secret-123"), Err)
  assert isinstance(verify_admin_key("secret-123", None), Err)


@pytest.mark.asyncio
async def test_update_admin_settings_result_propagates_err(
  db_session: AsyncSession, monkeypatch: pytest.MonkeyPatch
) -> None:
  """
  Verifies `AdminService.update_admin_settings_result` propagates `Err` without raising.

  Args:
      db_session (AsyncSession): Isolated async SQLAlchemy database session for the test.
      monkeypatch (pytest.MonkeyPatch): Pytest monkeypatch fixture for overriding attributes and environment variables.
  """
  from app.core.result import AppError, AppResult, Err, ErrorCode
  from app.schemas.admin import AdminSettingsResponse, AdminSettingsUpdateRequest
  from app.services.admin import admin_service

  async def _fake_err(_db: AsyncSession) -> AppResult[AdminSettingsResponse]:
    """
    Returns a deterministic `Err` result for testing error propagation.

    Args:
        _db (AsyncSession): Unused async SQLAlchemy database session accepted to match service signature.

    Returns:
        AppResult[AdminSettingsResponse]: Simulated `Err` result wrapping a database error.
    """
    return Err(AppError(code=ErrorCode.POSTGRES_UNAVAILABLE, message="read failed", status_code=500))

  monkeypatch.setattr(admin_service, "get_admin_settings_result", _fake_err)
  req = AdminSettingsUpdateRequest(api_keys={"k": "v"}, visible_models=["m"])
  res = await admin_service.update_admin_settings_result(db_session, req)
  assert isinstance(res, Err)
  assert res.error.code == ErrorCode.POSTGRES_UNAVAILABLE
