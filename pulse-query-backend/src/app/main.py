"""
Main Application Entry Point.

(Updated to include Chat Router registration)
"""

import asyncio
from collections.abc import AsyncIterator
from contextlib import asynccontextmanager
import logging
import os
from pathlib import Path

import duckdb
from fastapi import FastAPI, Request, status
from fastapi.middleware.cors import CORSMiddleware
from fastapi.responses import JSONResponse
from fastapi.staticfiles import StaticFiles

from app.api.routers import (
  admin,
  admin_users,
  ai,
  alert_rules,
  analytics,
  auth,
  benchmarks,
  chat,
  dashboards,
  execution,
  optimization,
  schema,
  system,
  templates,
  ws,
)
from app.core.config import settings
from app.core.diagnostics import check_configuration_hygiene, diagnostics_registry
from app.database.duckdb import duckdb_manager
from app.database.duckdb_init import init_duckdb_on_startup
from app.database.postgres import (
  Base,
  DatabaseConfigurationError,
  engine,
  ensure_schema_columns,
  validate_postgres_connection,
)
from app.models import register_orm_models
from app.services.data_ingestion import data_ingestion_service
from app.services.template_seeder import TemplateSeeder
from sqlalchemy.exc import SQLAlchemyError

register_orm_models()


async def _background_ingest_loop(interval_minutes: int) -> None:
  """
  Periodically triggers DuckDB CSV re-ingestion on a worker thread in the background.

  Args:
      interval_minutes (int): Ingestion loop frequency in minutes.
  """
  while True:
    try:
      await asyncio.sleep(interval_minutes * 60)
      await asyncio.to_thread(data_ingestion_service.ingest_all_csvs)
    except asyncio.CancelledError:
      break
    except (duckdb.Error, OSError, RuntimeError, ValueError, TypeError) as exc:
      logger.exception("Background DuckDB CSV ingestion failed")
      diagnostics_registry.add_warning(
        code="DUCKDB_BACKGROUND_INGEST_FAILED",
        message=f"Scheduled DuckDB CSV re-ingestion failed: {exc}",
        severity="warning",
        remediation="Verify CSV source files and DuckDB write permissions via POST /api/v1/system/reingest.",
      )


@asynccontextmanager
async def lifespan(_app: FastAPI) -> AsyncIterator[None]:
  """
  Lifespan context manager for the FastAPI application.

  Args:
      _app (FastAPI): The FastAPI application instance.

  Yields:
      None: Control back to the ASGI server while running.
  """
  # 0. Settings Hygiene
  check_configuration_hygiene(settings)

  # 1. Postgres Initialization (Keys/Schema)
  await validate_postgres_connection(raise_on_error=False)
  try:
    async with engine.begin() as conn:
      await conn.run_sync(Base.metadata.create_all)
      await conn.run_sync(ensure_schema_columns)
  except (SQLAlchemyError, OSError, RuntimeError, ValueError, DatabaseConfigurationError) as pg_err:
    logger.critical(f"❌ PostgreSQL schema initialization failed on startup: {pg_err}")
    diagnostics_registry.add_warning(
      code="POSTGRES_SCHEMA_INIT_FAILED",
      message=f"PostgreSQL schema initialization failed on startup: {pg_err}",
      severity="critical",
      remediation="Run 'uv run alembic upgrade head' and verify PostgreSQL connection settings.",
    )

  # 2. DuckDB Auto-Ingestion (Data Layer offloaded from event loop)
  duckdb_manager.validate_duckdb_storage()
  await asyncio.to_thread(data_ingestion_service.ingest_all_csvs)

  # 3. Seed Content (Template Registry)
  await TemplateSeeder.seed_defaults()

  # 4. DuckDB Initialization (Macros/Functions offloaded from event loop)
  await asyncio.to_thread(init_duckdb_on_startup)
  duckdb_manager.validate_duckdb_storage()

  # 5. Optional Background Re-ingestion Scheduler
  ingest_task = None
  if settings.AUTO_INGEST_INTERVAL_MINUTES > 0:
    ingest_task = asyncio.create_task(_background_ingest_loop(settings.AUTO_INGEST_INTERVAL_MINUTES))

  yield

  if ingest_task is not None:
    ingest_task.cancel()

  duckdb_manager.close_readonly_pool()
  await engine.dispose()


app = FastAPI(
  title=settings.PROJECT_NAME,
  openapi_url=f"{settings.API_V1_STR}/openapi.json",
  description="Backend API for the Hospital Analytics Platform.",
  lifespan=lifespan,
)

app.add_middleware(
  CORSMiddleware,
  allow_origins=settings.parsed_cors_origins,
  allow_credentials=True,
  allow_methods=["*"],
  allow_headers=["*"],
)


@app.exception_handler(duckdb.CatalogException)
async def duckdb_catalog_exception_handler(_request: Request, exc: duckdb.CatalogException) -> JSONResponse:
  """
  Catches DuckDB catalog errors (e.g., missing tables or columns) and returns structured diagnostics.

  Args:
      _request (Request): Active HTTP request.
      exc (duckdb.CatalogException): Caught catalog exception.

  Returns:
      JSONResponse: Standardized error payload with remediation suggestions.
  """
  return JSONResponse(
    status_code=status.HTTP_404_NOT_FOUND,
    content={
      "code": "TABLE_NOT_FOUND",
      "message": "The requested analytics table or column does not exist in DuckDB.",
      "detail": str(exc),
      "remediation_hint": "Verify table name or ingest missing CSV datasets via POST /api/v1/system/reingest.",
    },
  )


@app.exception_handler(duckdb.DatabaseError)
async def duckdb_database_exception_handler(_request: Request, exc: duckdb.DatabaseError) -> JSONResponse:
  """
  Catches general DuckDB storage or engine errors and returns structured diagnostics.

  Args:
      _request (Request): Active HTTP request.
      exc (duckdb.DatabaseError): Caught database exception.

  Returns:
      JSONResponse: Standardized error payload with remediation suggestions.
  """
  return JSONResponse(
    status_code=status.HTTP_500_INTERNAL_SERVER_ERROR,
    content={
      "code": "DATABASE_ERROR",
      "message": "An analytics database engine error occurred.",
      "detail": str(exc),
      "remediation_hint": "Check DuckDB file permissions or storage lock states.",
    },
  )


app.include_router(auth.router, prefix=f"{settings.API_V1_STR}/auth", tags=["auth"])
app.include_router(dashboards.router, prefix=f"{settings.API_V1_STR}/dashboards", tags=["dashboards"])
app.include_router(execution.router, prefix=f"{settings.API_V1_STR}/dashboards", tags=["execution"])
app.include_router(ai.router, prefix=f"{settings.API_V1_STR}/ai", tags=["ai"])
app.include_router(templates.router, prefix=f"{settings.API_V1_STR}/templates", tags=["templates"])
app.include_router(optimization.router, prefix=f"{settings.API_V1_STR}/optimization", tags=["optimization"])
app.include_router(schema.router, prefix=f"{settings.API_V1_STR}/schema", tags=["schema"])
# Register Chat Router
app.include_router(chat.router, prefix=f"{settings.API_V1_STR}/conversations", tags=["chat"])
app.include_router(chat.router, prefix=f"{settings.API_V1_STR}/chat", tags=["chat"])
# Register Analytics Router
app.include_router(analytics.router, prefix=f"{settings.API_V1_STR}/analytics", tags=["analytics"])
app.include_router(alert_rules.router, prefix=f"{settings.API_V1_STR}/analytics/alert-rules", tags=["alert-rules"])
app.include_router(ws.router, prefix=f"{settings.API_V1_STR}/ws", tags=["collaboration"])
# Register Admin Router
app.include_router(admin.router, prefix=f"{settings.API_V1_STR}/admin", tags=["admin"])
app.include_router(admin_users.router, prefix=f"{settings.API_V1_STR}/admin/users", tags=["admin-users"])
app.include_router(benchmarks.router, prefix=f"{settings.API_V1_STR}/benchmarks", tags=["benchmarks"])
app.include_router(system.router, prefix=f"{settings.API_V1_STR}/system", tags=["system"])

logger = logging.getLogger(__name__)


def root() -> dict[str, str]:
  """
  Health check endpoint for the API root.

  Returns:
      dict[str, str]: Welcome status message dictionary.
  """
  return {"message": "Hospital Analytics Platform API is running"}


def setup_static_files(app_instance: FastAPI, dist_candidates: list[Path] | None = None) -> None:
  """Configure static file serving if DEBUG is enabled and build assets exist.

  Args:
      app_instance (FastAPI): The FastAPI application instance to configure.
      dist_candidates (list[Path] | None): Optional candidate build directories to inspect.
  """
  if os.environ.get("DEBUG"):
    candidates = (
      dist_candidates
      if dist_candidates is not None
      else [
        Path(__file__).resolve().parents[3] / "pulse-query-ng-web" / "dist" / "pulse-query-ng-web" / "browser",
        Path(__file__).resolve().parents[3] / "pulse-query-ng-web" / "dist" / "pulse-query-ng-web",
        Path(__file__).resolve().parents[3] / "pulse-query-ng-web" / "dist",
      ]
    )
    dist_path = next((p for p in candidates if p.exists()), None)
    if dist_path:
      logger.info("DEBUG mode enabled. Serving static frontend from %s", dist_path)
      app_instance.mount("/", StaticFiles(directory=str(dist_path), html=True), name="static")
      return
    logger.warning("DEBUG mode enabled but static dist folder not found.")
  app_instance.add_api_route("/", root, methods=["GET"])


setup_static_files(app)
