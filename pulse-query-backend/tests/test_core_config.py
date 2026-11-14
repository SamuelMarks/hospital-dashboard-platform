"""Tests for application configuration helpers."""

import os
from unittest.mock import patch

from app.core.config import (
  ENV_LIBSCRIPT_PATH,
  ENV_SECRETS_PATH,
  REPO_ENV_LIBSCRIPT_PATH,
  Settings,
)


def test_sqlalchemy_database_uri_builds_expected_url() -> None:
  """Ensure the computed SQLAlchemy URI matches expected formatting and POSTGRES_URL / .env.libscript behavior."""
  old_val = os.environ.get("USE_SQLITE_ALEMBIC")
  if old_val is not None:
    del os.environ["USE_SQLITE_ALEMBIC"]

  env_files = Settings.model_config.get("env_file")
  assert isinstance(env_files, tuple)
  assert str(REPO_ENV_LIBSCRIPT_PATH) in env_files
  assert str(ENV_LIBSCRIPT_PATH) in env_files
  assert env_files.index(str(REPO_ENV_LIBSCRIPT_PATH)) > env_files.index(str(ENV_SECRETS_PATH))

  settings = Settings(
    POSTGRES_SERVER="db.local",
    POSTGRES_USER="alice",
    POSTGRES_PASSWORD="secret",
    POSTGRES_DB="analytics",
    POSTGRES_PORT=5433,
    OLLAMA_MODELS="",
    LLM_LOCAL_MODELS="",
  )

  assert settings.SQLALCHEMY_DATABASE_URI == "postgresql+asyncpg://alice:secret@db.local:5433/analytics"

  s_url_sync = Settings(
    POSTGRES_PASSWORD="password",
    POSTGRES_URL="postgresql://postgres:postgres@127.0.0.1:5432/pulse_query_db",
  )
  assert s_url_sync.SQLALCHEMY_DATABASE_URI == "postgresql+asyncpg://postgres:postgres@127.0.0.1:5432/pulse_query_db"

  s_url_asyncpg = Settings(
    POSTGRES_PASSWORD="postgres",
    POSTGRES_URL="postgresql+asyncpg://postgres:postgres@127.0.0.1:5432/pulse_query_db",
  )
  assert s_url_asyncpg.SQLALCHEMY_DATABASE_URI == "postgresql+asyncpg://postgres:postgres@127.0.0.1:5432/pulse_query_db"

  s_legacy_placeholder = Settings(
    POSTGRES_SERVER="127.0.0.1",
    POSTGRES_USER="postgres",
    POSTGRES_PASSWORD="password",
    POSTGRES_DB="pulse_query_db",
    POSTGRES_PORT=5432,
    POSTGRES_URL=None,
  )
  assert (
    s_legacy_placeholder.SQLALCHEMY_DATABASE_URI == "postgresql+asyncpg://postgres:postgres@127.0.0.1:5432/pulse_query_db"
  )

  if old_val is not None:
    os.environ["USE_SQLITE_ALEMBIC"] = old_val


def test_config_sqlite_alembic_branch() -> None:
  """Tests SQLALCHEMY_DATABASE_URI when USE_SQLITE_ALEMBIC is enabled."""
  with patch.dict(os.environ, {"USE_SQLITE_ALEMBIC": "1"}):
    s = Settings()
    uri = s.SQLALCHEMY_DATABASE_URI
    assert "sqlite" in uri


def test_llm_swarm_defaults_to_empty() -> None:
  """Ensure default behavior is an empty list if no env vars are set."""
  settings = Settings(
    OPENAI_API_KEY=None,
    MISTRAL_API_KEY=None,
    ANTHROPIC_API_KEY=None,
    GEMINI_API_KEY=None,
    GOOGLE_API_KEY=None,
    LLM_LOCAL_MODELS="",
    OLLAMA_MODELS="",
  )

  swarm = settings.LLM_SWARM
  assert len(swarm) == 0


def test_llm_swarm_exhaustive_parsing() -> None:
  """
  Provides exhaustive coverage to hit all branches of internal `_resolve_model_display_name`

  and `_parse_model_entries` within the Settings class.
  """
  settings = Settings(
    LLM_LOCAL_MODELS="just-model-id,  ,",
    OPENAI_API_KEY="x",
    OPENAI_MODELS="",
    GEMINI_API_KEY="x",
    GEMINI_MODELS="gemini-1.5-pro",
    OLLAMA_MODELS=(
      "deepseek-r1,deepseek-coder:base,qwen2.5-coder,gpt-4o,mistral-large,claude-3-opus,local-model,custom-id|Local DS"
    ),
    MISTRAL_API_KEY="x",
    MISTRAL_MODELS="mistral-large",
    ANTHROPIC_API_KEY="x",
    ANTHROPIC_MODELS="claude-3-opus",
  )

  swarm = settings.LLM_SWARM
  names = {item["name"] for item in swarm}

  assert "Local DS" in names
  assert "Local LLM: DeepSeek R1" in names
  assert "Local LLM: DeepSeek Coder" in names
  assert "Local LLM: Qwen 2.5 Coder" in names
  assert "Local LLM: GPT-4o" in names
  assert "Local LLM: Mistral Large" in names
  assert "Local LLM: Claude 3 Opus" in names
  assert "Local Model" in names
  assert "just-model-id" in [m["model_name"] for m in swarm]
  assert "GPT-4o" in names
  assert "Gemini 1.5 Pro" in names


def test_llm_swarm_mixed_provider_mapping() -> None:
  """Verify robust mapping across different providers."""
  settings = Settings(
    LLM_LOCAL_MODELS="gemma:2b|Model 0",
    GEMINI_API_KEY="fake-key",
    GEMINI_MODELS="gemini-1.5-pro|Model 1",
    OPENAI_API_KEY=None,
    MISTRAL_API_KEY=None,
    ANTHROPIC_API_KEY=None,
    OLLAMA_MODELS="",
  )

  swarm = settings.LLM_SWARM

  m0 = next((s for s in swarm if s["name"] == "Model 0"), None)
  assert m0 is not None
  assert m0["provider"] == "openai"
  assert m0["model_name"] == "gemma:2b"

  m1 = next((s for s in swarm if s["name"] == "Model 1"), None)
  assert m1 is not None
  assert m1["provider"] == "gemini"
  assert m1["model_name"] == "gemini-1.5-pro"


def test_llm_swarm_auto_ollama_fallback() -> None:
  """Verify that OLLAMA_MODELS and OLLAMA_MODEL_LIST fields are picked up while ignoring filesystem paths."""
  from app.core.config import _is_filesystem_path, _parse_model_entries

  assert _is_filesystem_path("") is False
  assert _is_filesystem_path("/mnt/data/ollama_models") is True
  assert _is_filesystem_path("\\mnt\\data\\ollama_models") is True
  assert _is_filesystem_path("C:\\ollama_models") is True
  assert _is_filesystem_path("gemma:2b") is False
  assert _parse_model_entries("/mnt/data/ollama_models, |ignored, qwen2:0.5b|Qwen Tiny") == [("qwen2:0.5b", "Qwen Tiny")]

  settings = Settings(
    OLLAMA_MODEL_LIST="",
    OLLAMA_MODELS="/mnt/data/ollama_models, qwen2:0.5b|Qwen Tiny",
    OPENAI_API_KEY=None,
    MISTRAL_API_KEY=None,
    ANTHROPIC_API_KEY=None,
    GEMINI_API_KEY=None,
    GOOGLE_API_KEY=None,
    LLM_LOCAL_MODELS="",
  )

  swarm = settings.LLM_SWARM
  assert len(swarm) == 1
  assert swarm[0]["model_name"] == "qwen2:0.5b"
  assert "Qwen Tiny" in swarm[0]["name"]


def test_cors_origins_parsing() -> None:
  """Test parsing of CORS origins from both list and comma-separated string formats."""
  settings_list = Settings(
    BACKEND_CORS_ORIGINS=["http://localhost:4200", "https://dashboard.hospital.org"],
    OLLAMA_MODELS="",
    LLM_LOCAL_MODELS="",
  )
  assert settings_list.parsed_cors_origins == ["http://localhost:4200", "https://dashboard.hospital.org"]

  settings_str = Settings(
    BACKEND_CORS_ORIGINS="http://localhost:3000, https://hospital.org , , http://localhost:4200",
    OLLAMA_MODELS="",
    LLM_LOCAL_MODELS="",
  )
  assert settings_str.parsed_cors_origins == [
    "http://localhost:3000",
    "https://hospital.org",
    "http://localhost:4200",
  ]


def test_resolve_jaeb_duckdb_path(tmp_path: os.PathLike[str]) -> None:
  """
  Verify `Settings.resolve_jaeb_duckdb_path` across existing, empty, and non-existent paths.

  Args:
      tmp_path (os.PathLike[str]): Temporary filesystem directory unique to the current test invocation.
  """
  from pathlib import Path

  base = Path(tmp_path)
  jaeb_dir = base / "t1d" / "jaeb"
  jaeb_dir.mkdir(parents=True)

  # 1. Non-existent or empty settings return None
  s_missing = Settings(
    JAEB_DUCKDB_PATH="",
    T1D_JAEB_DIR="",
    T1D_DB_SEARCH_DIR=f"{base / 'missing1'} ; : {base / 'missing2.duckdb'}",
  )
  assert s_missing.resolve_jaeb_duckdb_path() is None

  # 2. Empty 0-byte file is ignored
  empty_db = jaeb_dir / "t1d.duckdb"
  empty_db.write_bytes(b"")
  s_empty = Settings(
    JAEB_DUCKDB_PATH=str(empty_db),
    T1D_JAEB_DIR=str(base / "t1d"),
    T1D_DB_SEARCH_DIR=f"{base / 't1d'};{empty_db}",
  )
  assert s_empty.resolve_jaeb_duckdb_path() is None

  # 3. Non-empty file found via T1D_JAEB_DIR / T1D_DB_SEARCH_DIR
  empty_db.write_bytes(b"DUCKDB_HEADER_BYTES")
  s_found_dir = Settings(
    JAEB_DUCKDB_PATH=str(base / "nonexistent.duckdb"),
    T1D_JAEB_DIR=str(base / "t1d"),
    T1D_DB_SEARCH_DIR="",
  )
  assert s_found_dir.resolve_jaeb_duckdb_path() == str(empty_db)

  # 4. Found via direct .duckdb entry in T1D_DB_SEARCH_DIR
  direct_db = base / "custom_jaeb.duckdb"
  direct_db.write_bytes(b"DUCKDB_CUSTOM")
  s_found_search = Settings(
    JAEB_DUCKDB_PATH="",
    T1D_JAEB_DIR="",
    T1D_DB_SEARCH_DIR=f" ; {direct_db} : {base / 'other_dir'}",
  )
  assert s_found_search.resolve_jaeb_duckdb_path() == str(direct_db)


def test_production_secret_key_validator_and_explicit_postgres_url() -> None:
  """Verify fail-fast production `SECRET_KEY` validation and explicit `POSTGRES_URL` precedence."""
  import pytest
  from pydantic import ValidationError

  with pytest.raises(ValidationError, match="SECRET_KEY"):
    Settings(ENVIRONMENT="production", SECRET_KEY="CHANGEME_IN_PROD_SUPER_SECRET_KEY")

  with pytest.raises(ValidationError, match="SECRET_KEY"):
    Settings(ENVIRONMENT="staging", SECRET_KEY="too_short_key")

  strong_prod = Settings(
    ENVIRONMENT="production",
    SECRET_KEY="a" * 40,
    POSTGRES_PASSWORD="custom_prod_password",
    POSTGRES_URL="postgresql://prod_user:custom_prod_password@prod-db.internal:5432/prod_db",
  )
  assert (
    strong_prod.SQLALCHEMY_DATABASE_URI
    == "postgresql+asyncpg://prod_user:custom_prod_password@prod-db.internal:5432/prod_db"
  )
