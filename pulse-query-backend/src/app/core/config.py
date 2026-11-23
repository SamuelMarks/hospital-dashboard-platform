"""
Application configuration.

Loads settings from environment variables and provides computed properties
used across the backend (database URLs, LLM swarm configuration, etc.).
"""

import os
from pathlib import Path
from typing import Self, TypedDict

from pydantic import model_validator
from pydantic_settings import BaseSettings, SettingsConfigDict

# Calculate absolute path to .env file (Root of backend)
# File structure: pulse-query-backend/src/app/core/config.py
# .parents[0] = core
# .parents[1] = app
# .parents[2] = src
# .parents[3] = backend  <-- The distinct root where .env lives
BACKEND_ROOT = Path(__file__).resolve().parents[3]
REPO_ROOT = BACKEND_ROOT.parent
REPO_ENV_PATH = REPO_ROOT / ".env"
REPO_ENV_SECRETS_PATH = REPO_ROOT / ".env.secrets"
REPO_ENV_LIBSCRIPT_PATH = REPO_ROOT / ".env.libscript"
ENV_PATH = BACKEND_ROOT / ".env"
ENV_SECRETS_PATH = BACKEND_ROOT / ".env.secrets"
ENV_LIBSCRIPT_PATH = BACKEND_ROOT / ".env.libscript"


class SwarmConfigDict(TypedDict):
  """
  Typed dictionary representing a normalized LLM provider entry in `Settings.LLM_SWARM`.

  Attributes:
      provider (str): Provider slug (`openai`, `gemini`, `mistral`, `anthropic`).
      model (str): Model identifier string.
      api_key (str | None): Configured API key or None.
      api_base (str | None): Optional custom API base URL.
      name (str): Human-friendly display label for the Arena UI.
      model_name (str): Target model identifier passed to completion calls.
      is_local (bool): True if hosted on a local inference endpoint.
  """

  provider: str
  model: str
  api_key: str | None
  api_base: str | None
  name: str
  model_name: str
  is_local: bool


# Provider-specific display name rules mapped by (provider_or_none, substring_match) -> display_name
_KNOWN_DISPLAY_NAMES: tuple[tuple[str | None, str, str], ...] = (
  (None, "gemma:2b", "Gemma 2B (google/gemma-2b)"),
  (None, "gemma-4-e4b", "Gemma 4 E4B (google/gemma-4-E4B)"),
  (None, "gemma4:e4b", "Gemma 4 E4B (google/gemma-4-E4B)"),
  (None, "phi4-mini", "Phi-4 Mini Flash Reasoning (microsoft/Phi-4-mini-flash-reasoning)"),
  (None, "phi-4-mini-flash-reasoning", "Phi-4 Mini Flash Reasoning (microsoft/Phi-4-mini-flash-reasoning)"),
  (None, "llama3.2:1b", "Llama 3.2 1B (meta-llama/Llama-3.2-1B)"),
  (None, "llama-3.2-1b", "Llama 3.2 1B (meta-llama/Llama-3.2-1B)"),
  (None, "deepseek-r1", "DeepSeek R1"),
  (None, "deepseek-coder", "DeepSeek Coder"),
  (None, "qwen2.5-coder", "Qwen 2.5 Coder"),
  ("openai", "gpt-4o", "GPT-4o"),
  ("mistral", "mistral-large", "Mistral Large"),
  ("anthropic", "claude-3-opus", "Claude 3 Opus"),
  ("gemini", "gemini-2.5-pro", "Gemini 2.5 Pro"),
  ("gemini", "gemini-2.5-flash", "Gemini 2.5 Flash"),
  ("gemini", "gemini-1.5-pro", "Gemini 1.5 Pro"),
  ("gemma4sql", "gemma-4-sql", "Gemma-4-SQL (9B)"),
)


def _is_filesystem_path(candidate: str) -> bool:
  """
  Checks whether a raw model configuration token is a filesystem directory path

  (such as `/mnt/data/ollama_models` or `C:/ollama_models`) rather than a model identifier.

  Args:
      candidate (str): Raw model string to inspect.

  Returns:
      bool: True if `candidate` looks like a filesystem path.
  """
  trimmed = candidate.strip()
  if not trimmed:
    return False
  if trimmed.startswith(("/", "\\", "./", "../", ".\\", "..\\")):
    return True
  win_drive_min_len = 3
  return len(trimmed) >= win_drive_min_len and trimmed[1] == ":" and trimmed[2] in {"/", "\\"}


def _parse_model_entries(raw_csv: str, fallback: list[str] | None = None) -> list[tuple[str, str]]:
  """
  Parses comma-separated model identifiers and optional display names (`id|label`),

  ignoring accidental filesystem path entries (e.g. `OLLAMA_MODELS=/mnt/data/ollama_models`).

  Args:
      raw_csv (str): Comma-separated string of model definitions.
      fallback (list[str] | None): Optional default model list if `raw_csv` is empty.

  Returns:
      list[tuple[str, str]]: List of `(model_id, display_label)` tuples.
  """
  raw = raw_csv.strip()
  if not raw:
    return [(m, m) for m in fallback] if fallback else []

  parsed: list[tuple[str, str]] = []
  for part in raw.split(","):
    clean = part.strip()
    if not clean:
      continue
    if "|" in clean:
      mid, name = [seg.strip() for seg in clean.split("|", 1)]
    else:
      mid, name = clean, clean
    if not mid or _is_filesystem_path(mid):
      continue
    parsed.append((mid, name))
  return parsed


def _resolve_model_display_name(
  provider: str, model_id: str, raw_name: str, local: bool = False, include_model: bool = True
) -> str:
  """
  Resolves a human-friendly display label for an LLM provider and model identifier.

  Args:
      provider (str): Provider slug (e.g., `openai`, `anthropic`, `gemini`).
      model_id (str): Raw model identifier string.
      raw_name (str): User-supplied label or raw model identifier.
      local (bool): Whether the model is hosted on a local inference endpoint.
      include_model (bool): Whether to prefix local models with `Local LLM:`.

  Returns:
      str: Standardized display name for the Arena UI.
  """
  if raw_name != model_id and raw_name.strip() != "":
    return raw_name

  model_lower = model_id.lower()
  final_name: str | None = None
  for req_provider, substr, label in _KNOWN_DISPLAY_NAMES:
    if substr in model_lower and (req_provider is None or req_provider == provider):
      final_name = label
      break

  if final_name is None:
    final_name = "Local Model" if (local and model_id == "local-model") else model_id.replace("-", " ").title()

  if local and include_model and not final_name.startswith("Local"):
    return f"Local LLM: {final_name}"

  return final_name


_MIN_PROD_SECRET_KEY_LEN = 32


class SecretKeyConfigurationError(ValueError):
  """Raised when a non-local deployment configures a weak or default `SECRET_KEY`."""

  def __init__(self) -> None:
    """Initializes the error with the production secret key requirement message."""
    super().__init__(
      "Production and staging deployments require a cryptographically strong SECRET_KEY (>= 32 characters)."
    )


class Settings(BaseSettings):
  """
  Strongly-typed configuration settings for the backend.

  Attributes:
      PROJECT_NAME (str): Display name of the FastAPI application in OpenAPI metadata.
      API_V1_STR (str): URL prefix mounted for all v1 REST API routers.
      ENVIRONMENT (str): Deployment environment name (`local`, `test`, `staging`, `prod`).
      ALLOW_SYNTHETIC_LLM_FALLBACK (bool): Explicit opt-in flag permitting synthetic SQL fallback in non-production environments.
      SECRET_KEY (str): Symmetric HMAC signing secret for JWT tokens.
      ALGORITHM (str): JWS signing algorithm identifier (default `HS256`).
      ACCESS_TOKEN_EXPIRE_MINUTES (int): Lifetime of issued JWT access tokens in minutes.
      POSTGRES_SERVER (str): PostgreSQL server hostname.
      POSTGRES_USER (str): PostgreSQL authentication username.
      POSTGRES_PASSWORD (str): PostgreSQL authentication password.
      POSTGRES_DB (str): Target PostgreSQL database name.
      POSTGRES_PORT (int): PostgreSQL TCP port number.
      POSTGRES_URL (str | None): Optional full PostgreSQL connection URI override.
      DUCKDB_PATH (str): Filesystem path to the DuckDB OLAP database file.
      AUTO_INGEST_INTERVAL_MINUTES (int): Background CSV re-ingestion interval in minutes (`0` disables periodic polling).
      T1D_JAEB_DIR (str): Base directory searched for the read-only Jaeb T1D DuckDB dataset.
      T1D_DB_SEARCH_DIR (str): Colon- or semicolon-delimited fallback search directories for `t1d.duckdb`.
      JAEB_DUCKDB_PATH (str): Explicit candidate path to the read-only Jaeb T1D `.duckdb` file.
      BACKEND_CORS_ORIGINS (list[str] | str): Allowed CORS origin URLs as a list or comma-separated string.
      CACHE_TTL_SECONDS (int): Default time-to-live in seconds for cached widget execution payloads.
      CACHE_MAX_ENTRIES (int): Maximum number of entries retained in bounded in-memory caches.
      CACHE_MAX_ITEM_SIZE (int): Maximum serialized payload size in bytes eligible for caching.
      SMTP_HOST (str | None): Optional SMTP server hostname for password-reset emails.
      SMTP_PORT (int): Outbound SMTP TCP port number.
      SMTP_USER (str | None): Optional SMTP authentication username.
      SMTP_PASSWORD (str | None): Optional SMTP authentication password.
      SMTP_TLS (bool): Whether STARTTLS encryption is enabled for SMTP connections.
      EMAILS_FROM_EMAIL (str): Sender email address used on outbound transactional emails.
      FRONTEND_URL (str): Public base URL of the web application used in password-reset links.
      LLM_TIMEOUT_SECONDS (int): Per-request timeout in seconds for upstream LLM completion calls.
      LLM_LOCAL_URL (str): OpenAI-compatible local inference server base URL.
      LLM_LOCAL_API_KEY (str): Bearer token sent to the local OpenAI-compatible inference server.
      LLM_LOCAL_MODELS (str): Comma-separated model identifiers served by `LLM_LOCAL_URL`.
      OLLAMA_HOST (str): Base URL of the local or remote Ollama server.
      DEFAULT_OLLAMA_MODEL (str): Default Ollama model tag used when none is specified.
      OLLAMA_MODEL_LIST (str): Legacy comma-separated list of configured Ollama model tags.
      OLLAMA_MODELS (str): Comma-separated list of Ollama model tags exposed in the Arena.
      OLLAMA_MAX_CONCURRENT_REQUESTS (int): Semaphore limit governing concurrent Ollama completions.
      OLLAMA_AUTO_FANOUT_ALL_TAGS (bool): Whether Arena requests automatically fan out across all installed Ollama tags.
      GEMMA4_SQL_ENABLED (bool): Whether the specialized `gemma-4-sql` text-to-SQL provider is enabled.
      GEMMA4_SQL_BACKEND (str): Execution backend for `gemma-4-sql` (`mlx`, `jax`, `pytorch`, `keras`, `maxtext`, `api`).
      GEMMA4_SQL_MODEL_NAME (str): HuggingFace or local model identifier for `gemma-4-sql`.
      GEMMA4_SQL_API_BASE (str | None): Optional HTTP endpoint URL when `GEMMA4_SQL_BACKEND='api'`.
      GEMMA4_SQL_BEAM_WIDTH (int): Beam-search decoding width used by `gemma-4-sql`.
      GEMMA4_SQL_MAX_LENGTH (int): Maximum generated SQL token length for `gemma-4-sql`.
      GEMMA4_SQL_SHOW_CONFIDENCE (bool): Whether token log-probability confidence annotations are emitted.
      GEMMA4_SQL_ENABLE_DUCKDB_UDF (bool): Whether the `gemma4_sql(...)` scalar UDF is registered in DuckDB.
      OPENAI_API_KEY (str | None): Optional OpenAI API key for cloud Arena models.
      OPENAI_MODELS (str): Comma-separated OpenAI model identifiers enabled in `LLM_SWARM`.
      GEMINI_API_KEY (str | None): Optional Google Gemini API key.
      GOOGLE_API_KEY (str | None): Optional fallback Google API key alias for Gemini models.
      GOOGLE_GEMINI_BASE_URL (str | None): Optional custom Gemini API base URL override.
      GEMINI_MODELS (str): Comma-separated Google Gemini model identifiers enabled in `LLM_SWARM`.
      MISTRAL_API_KEY (str | None): Optional Mistral AI API key.
      MISTRAL_MODELS (str): Comma-separated Mistral model identifiers enabled in `LLM_SWARM`.
      ANTHROPIC_API_KEY (str | None): Optional Anthropic API key.
      ANTHROPIC_MODELS (str): Comma-separated Anthropic Claude model identifiers enabled in `LLM_SWARM`.
  """

  PROJECT_NAME: str = "Hospital Analytics Platform"
  API_V1_STR: str = "/api/v1"
  ENVIRONMENT: str = "local"
  ALLOW_SYNTHETIC_LLM_FALLBACK: bool = False

  def is_synthetic_llm_fallback_allowed(self) -> bool:
    """
    Determines whether synthetic `FallbackMockProvider` SQL responses may be returned

    when no live cloud or local LLM provider is configured. Always `False` in `prod` / `production`.

    Returns:
        bool: `True` only when `ALLOW_SYNTHETIC_LLM_FALLBACK` is enabled in a non-production environment.
    """
    return bool(self.ALLOW_SYNTHETIC_LLM_FALLBACK) and self.ENVIRONMENT.strip().lower() not in {
      "prod",
      "production",
    }

  # Security
  SECRET_KEY: str = "CHANGEME_IN_PROD_SUPER_SECRET_KEY"
  ALGORITHM: str = "HS256"
  ACCESS_TOKEN_EXPIRE_MINUTES: int = 60

  @model_validator(mode="after")
  def _validate_production_secret_key(self) -> Self:
    """
    Fails fast on startup if a non-local deployment uses the default or weak (<32 char) JWT `SECRET_KEY`.

    Returns:
        Self: Validated `Settings` instance.

    Raises:
        SecretKeyConfigurationError: When `ENVIRONMENT` is `prod`, `production`, or `staging` with a default or short `SECRET_KEY`.
    """
    env_norm = self.ENVIRONMENT.strip().lower()
    if env_norm in {"prod", "production", "staging"} and (
      self.SECRET_KEY == "CHANGEME_IN_PROD_SUPER_SECRET_KEY" or len(self.SECRET_KEY.strip()) < _MIN_PROD_SECRET_KEY_LEN
    ):
      raise SecretKeyConfigurationError
    return self

  # PostgreSQL async database connection settings
  POSTGRES_SERVER: str = "localhost"
  POSTGRES_USER: str = "postgres"
  POSTGRES_PASSWORD: str = "postgres"
  POSTGRES_DB: str = "pulse_query_db"
  POSTGRES_PORT: int = 5432
  POSTGRES_URL: str | None = None

  # DuckDB analytical engine settings
  DUCKDB_PATH: str = "hospital_analytics.duckdb"
  AUTO_INGEST_INTERVAL_MINUTES: int = 0
  T1D_JAEB_DIR: str = "/mnt/data/t1d"
  T1D_DB_SEARCH_DIR: str = "/mnt/data/t1d:/Volumes/TOSHIBA_EXT/stanford/t1d"
  JAEB_DUCKDB_PATH: str = "/mnt/data/t1d/jaeb/t1d.duckdb"

  def resolve_jaeb_duckdb_path(self) -> str | None:
    """
    Resolves the filesystem path to an existing, non-empty Jaeb T1D DuckDB database file.

    Searches `self.JAEB_DUCKDB_PATH`, `${self.T1D_JAEB_DIR}/jaeb/t1d.duckdb`,
    `${self.T1D_JAEB_DIR}/t1d.duckdb`, and colon/semicolon-separated entries in
    `self.T1D_DB_SEARCH_DIR` for an existing, non-empty `.duckdb` file on disk.

    Returns:
        str | None: Path to the resolved Jaeb `.duckdb` file, or `None` if not found.
    """
    candidates: list[str] = []
    if self.JAEB_DUCKDB_PATH.strip():
      candidates.append(self.JAEB_DUCKDB_PATH.strip())
    if self.T1D_JAEB_DIR.strip():
      base_dir = self.T1D_JAEB_DIR.strip().rstrip("/\\")
      candidates.append(os.path.join(base_dir, "jaeb", "t1d.duckdb"))
      candidates.append(os.path.join(base_dir, "t1d.duckdb"))
    for raw_entry in self.T1D_DB_SEARCH_DIR.replace(";", ":").split(":"):
      entry = raw_entry.strip()
      if not entry:
        continue
      if entry.lower().endswith(".duckdb"):
        candidates.append(entry)
      else:
        clean_entry = entry.rstrip("/\\")
        candidates.append(os.path.join(clean_entry, "jaeb", "t1d.duckdb"))
        candidates.append(os.path.join(clean_entry, "t1d.duckdb"))

    seen: set[str] = set()
    for candidate in candidates:
      if candidate in seen:
        continue
      seen.add(candidate)
      p = Path(candidate)
      if p.is_file() and p.stat().st_size > 0:
        return str(p)
    return None

  # --- CORS Configuration ---
  BACKEND_CORS_ORIGINS: list[str] | str = [
    "http://localhost:4200",
    "http://localhost:8000",
    "http://127.0.0.1:4200",
    "http://127.0.0.1:8000",
  ]

  @property
  def parsed_cors_origins(self) -> list[str]:
    """
    Returns validated list of permitted CORS origin strings.

    Returns:
        list[str]: Trimmed list of allowed origin URLs.
    """
    if isinstance(self.BACKEND_CORS_ORIGINS, str):
      return [origin.strip() for origin in self.BACKEND_CORS_ORIGINS.split(",") if origin.strip()]
    return [str(origin).strip() for origin in self.BACKEND_CORS_ORIGINS if str(origin).strip()]

  # --- Caching Settings ---
  CACHE_TTL_SECONDS: int = 300
  CACHE_MAX_ENTRIES: int = 1000
  CACHE_MAX_ITEM_SIZE: int = 5_000_000

  # --- Email / SMTP Settings ---
  SMTP_HOST: str | None = None
  SMTP_PORT: int = 587
  SMTP_USER: str | None = None
  SMTP_PASSWORD: str | None = None
  SMTP_TLS: bool = True
  EMAILS_FROM_EMAIL: str = "noreply@hospital-platform.local"
  FRONTEND_URL: str = "http://localhost:4200"

  # --- LLM Configuration Fields ---
  LLM_TIMEOUT_SECONDS: int = 60

  # Local Custom
  LLM_LOCAL_URL: str = "http://localhost:11434/v1"
  LLM_LOCAL_API_KEY: str = "EMPTY"
  LLM_LOCAL_MODELS: str = ""

  # Ollama auto-detected endpoint settings
  OLLAMA_HOST: str = "http://localhost:11434/v1"
  DEFAULT_OLLAMA_MODEL: str = "gemma:2b"
  OLLAMA_MODEL_LIST: str = ""
  OLLAMA_MODELS: str = ""
  OLLAMA_MAX_CONCURRENT_REQUESTS: int = 1
  OLLAMA_AUTO_FANOUT_ALL_TAGS: bool = False

  # gemma-4-sql integration settings
  GEMMA4_SQL_ENABLED: bool = False
  GEMMA4_SQL_BACKEND: str = "mlx"
  GEMMA4_SQL_MODEL_NAME: str = "google/gemma-4-sql-9b"
  GEMMA4_SQL_API_BASE: str | None = None
  GEMMA4_SQL_BEAM_WIDTH: int = 3
  GEMMA4_SQL_MAX_LENGTH: int = 256
  GEMMA4_SQL_SHOW_CONFIDENCE: bool = True
  GEMMA4_SQL_ENABLE_DUCKDB_UDF: bool = True

  # Cloud Providers
  OPENAI_API_KEY: str | None = None
  OPENAI_MODELS: str = ""

  GEMINI_API_KEY: str | None = None
  GOOGLE_API_KEY: str | None = None
  GOOGLE_GEMINI_BASE_URL: str | None = None
  GEMINI_MODELS: str = ""

  MISTRAL_API_KEY: str | None = None
  MISTRAL_MODELS: str = ""

  ANTHROPIC_API_KEY: str | None = None
  ANTHROPIC_MODELS: str = ""

  @property
  def SQLALCHEMY_DATABASE_URI(self) -> str:
    """
    Constructs the async PostgreSQL (or SQLite test override) connection string.

    When `POSTGRES_URL` is configured with `postgresql://` or `postgresql+asyncpg://`
    and `POSTGRES_PASSWORD` is unset, default (`"postgres"`), or the legacy template
    placeholder (`"password"`), normalizes `POSTGRES_URL` to use the `postgresql+asyncpg://`
    driver. Also normalizes the legacy `"password"` placeholder to `"postgres"`.

    Returns:
        str: SQLAlchemy async database URI.
    """
    if os.environ.get("USE_SQLITE_ALEMBIC") == "1":
      return "sqlite+aiosqlite:///e2e_test.db"
    raw_url = (self.POSTGRES_URL or "").strip()
    explicit_discrete_pg = bool(
      self.model_fields_set & {"POSTGRES_SERVER", "POSTGRES_USER", "POSTGRES_PASSWORD", "POSTGRES_DB", "POSTGRES_PORT"}
    )
    explicit_url = "POSTGRES_URL" in self.model_fields_set
    if raw_url.startswith(("postgresql://", "postgresql+asyncpg://")) and (explicit_url or not explicit_discrete_pg):
      if raw_url.startswith("postgresql://"):
        return f"postgresql+asyncpg://{raw_url[len('postgresql://') :]}"
      return raw_url
    effective_password = (
      "postgres" if (not self.POSTGRES_PASSWORD or self.POSTGRES_PASSWORD == "password") else self.POSTGRES_PASSWORD
    )
    return f"postgresql+asyncpg://{self.POSTGRES_USER}:{effective_password}@{self.POSTGRES_SERVER}:{self.POSTGRES_PORT}/{self.POSTGRES_DB}"

  def _append_swarm_group(
    self,
    swarm: list[SwarmConfigDict],
    provider: str,
    models: list[tuple[str, str]],
    api_key: str | None,
    api_base: str | None,
    local: bool = False,
  ) -> None:
    """
    Appends normalized model configuration dictionaries to the active `swarm` list.

    Args:
        swarm (list[SwarmConfigDict]): Target swarm list to mutate.
        provider (str): Provider identifier string.
        models (list[tuple[str, str]]): List of `(model_id, display_label)` pairs.
        api_key (str | None): Provider API key if applicable.
        api_base (str | None): Custom base URL override if applicable.
        local (bool): True if the endpoint is a local server.
    """
    for model_id, display_label in models:
      final_name = _resolve_model_display_name(provider, model_id, display_label, local=local, include_model=True)
      swarm.append(
        {
          "provider": provider,
          "model": model_id,
          "api_key": api_key,
          "api_base": api_base,
          "name": final_name,
          "model_name": model_id,
          "is_local": local,
        }
      )

  @property
  def LLM_SWARM(self) -> list[SwarmConfigDict]:
    """
    Compiles the configuration for all active LLM providers.

    Parses definitions for local execution and cloud APIs, standardizing tags for the Arena.

    Returns:
        list[SwarmConfigDict]: List of active LLM provider configurations.
    """
    swarm: list[SwarmConfigDict] = []

    provider_specs: list[tuple[bool, str, str, list[str], str | None, str | None, bool]] = [
      (
        bool(self.LLM_LOCAL_MODELS.strip()),
        "openai",
        self.LLM_LOCAL_MODELS,
        [],
        self.LLM_LOCAL_API_KEY,
        self.LLM_LOCAL_URL,
        True,
      ),
      (bool(self.OPENAI_API_KEY), "openai", self.OPENAI_MODELS, ["gpt-4o"], self.OPENAI_API_KEY, None, False),
      (
        bool(self.GEMINI_API_KEY or self.GOOGLE_API_KEY),
        "gemini",
        self.GEMINI_MODELS,
        ["gemini-1.5-pro"],
        self.GEMINI_API_KEY or self.GOOGLE_API_KEY,
        self.GOOGLE_GEMINI_BASE_URL,
        False,
      ),
      (
        bool((self.OLLAMA_MODEL_LIST or self.OLLAMA_MODELS).strip()),
        "openai",
        self.OLLAMA_MODEL_LIST.strip() or self.OLLAMA_MODELS,
        [],
        "ollama",
        self.OLLAMA_HOST,
        True,
      ),
      (
        bool(self.MISTRAL_API_KEY),
        "mistral",
        self.MISTRAL_MODELS,
        ["mistral-large-latest"],
        self.MISTRAL_API_KEY,
        None,
        False,
      ),
      (
        bool(self.ANTHROPIC_API_KEY),
        "anthropic",
        self.ANTHROPIC_MODELS,
        ["claude-3-opus-20240229"],
        self.ANTHROPIC_API_KEY,
        None,
        False,
      ),
      (
        bool(self.GEMMA4_SQL_ENABLED),
        "gemma4sql",
        self.GEMMA4_SQL_MODEL_NAME,
        ["google/gemma-4-sql-9b"],
        self.GEMMA4_SQL_BACKEND,
        self.GEMMA4_SQL_API_BASE,
        True,
      ),
    ]

    for enabled, provider, raw_models, fallback, api_key, api_base, is_local in provider_specs:
      if enabled:
        models = _parse_model_entries(raw_models, fallback)
        self._append_swarm_group(swarm, provider, models, api_key, api_base, local=is_local)

    return swarm

  def get_provider_api_key(self, provider: str) -> str | None:
    """
    Returns the configured environment API key for a provider slug (`'openai'`, `'gemini'`, `'anthropic'`, `'mistral'`).

    Args:
        provider (str): Provider slug name.

    Returns:
        str | None: Configured API key or None.
    """
    prov_lower = provider.lower().strip()
    key_map: dict[str, str | None] = {
      "openai": self.OPENAI_API_KEY,
      "gemini": self.GEMINI_API_KEY or self.GOOGLE_API_KEY,
      "google": self.GOOGLE_API_KEY or self.GEMINI_API_KEY,
      "anthropic": self.ANTHROPIC_API_KEY,
      "mistral": self.MISTRAL_API_KEY,
    }
    return key_map.get(prov_lower)

  model_config = SettingsConfigDict(
    env_file=(
      str(REPO_ENV_PATH),
      str(REPO_ENV_SECRETS_PATH),
      str(ENV_PATH),
      str(ENV_SECRETS_PATH),
      str(REPO_ENV_LIBSCRIPT_PATH),
      str(ENV_LIBSCRIPT_PATH),
    ),
    case_sensitive=True,
    extra="ignore",
  )


settings = Settings()
