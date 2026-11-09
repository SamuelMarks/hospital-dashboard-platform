"""
System Health and Diagnostics Domain Service.

Encapsulates environment inspection, troubleshooting guide assembly,
and system health summary evaluation.
"""

from __future__ import annotations

import asyncio
from datetime import datetime, timezone
import os

from sqlalchemy import func, select
from sqlalchemy.exc import SQLAlchemyError
from sqlalchemy.ext.asyncio import AsyncSession

from app.core.config import BACKEND_ROOT, settings
from app.core.diagnostics import (
  DataDiagnosticState,
  TemplateDiagnosticState,
  check_configuration_hygiene,
  diagnostics_registry,
)
from app.core.result import AppResult, Err, Ok
from app.database.duckdb import DuckDBManager, duckdb_manager, run_in_duckdb_thread
from app.database.postgres import AsyncSessionLocal, engine, validate_postgres_connection
from app.models.template import WidgetTemplate
from app.schemas.json_types import JsonObject, JsonValue
from app.schemas.system import (
  DatabaseSummarySchema,
  DataHealthSchema,
  DiagnosticWarningSchema,
  DuckDbHealthSchema,
  LlmHealthSchema,
  PostgresHealthSchema,
  ReingestResponse,
  SystemDiagnosticsResponse,
  SystemHealthResponse,
  TemplateHealthSchema,
  TroubleshootingStep,
)
from app.services.data_ingestion import DataIngestionService, data_ingestion_service
from app.services.template_seeder import TemplateSeeder

DEFAULT_DATA_DIR = str(BACKEND_ROOT / "data")
REQUIRED_CLINICAL_TABLES: tuple[str, ...] = (
  "hospital_data",
  "Synthetic_hospital_data_transfers",
)


def inspect_data_directory(data_dir: str | None = None) -> tuple[str, bool, list[str]]:
  """
  Inspects the local `data` directory on disk and lists available `.csv` files.

  Args:
      data_dir (str | None): Optional directory path override; defaults to `DEFAULT_DATA_DIR`.

  Returns:
      tuple[str, bool, list[str]]: Tuple of `(data_dir_path, exists_flag, csv_filenames)`.
  """
  target_dir = data_dir if data_dir is not None else DEFAULT_DATA_DIR
  exists = os.path.exists(target_dir)
  data_files = [f for f in os.listdir(target_dir) if f.endswith(".csv")] if exists else []
  return target_dir, exists, data_files


class SystemDiagnosticsService:
  """
  Domain service providing system health summaries and environment diagnostics.
  """

  async def _query_template_count(self, db: AsyncSession | None = None) -> int:
    """
    Queries the total number of seeded widget templates in PostgreSQL.

    If the initial count is `0`, triggers `TemplateSeeder.seed_defaults` once and
    re-counts before reporting an empty template table. If a pooled connection raises
    `SQLAlchemyError`, disposes the engine pool (`await engine.dispose()`) and retries
    once with a fresh connection.

    Args:
        db (AsyncSession | None): Optional active database session.

    Returns:
        int: Count of widget templates in the database, falling back to registry state if unreachable.
    """
    if db is not None:
      res = await db.execute(select(func.count()).select_from(WidgetTemplate))
      count = int(res.scalar_one_or_none() or 0)
      if count == 0:
        await TemplateSeeder.seed_defaults(db=db)
        res_seeded = await db.execute(select(func.count()).select_from(WidgetTemplate))
        count = int(res_seeded.scalar_one_or_none() or 0)
      return count

    try:
      async with AsyncSessionLocal() as session:
        res = await session.execute(select(func.count()).select_from(WidgetTemplate))
        count = int(res.scalar_one_or_none() or 0)
        if count == 0:
          await TemplateSeeder.seed_defaults(db=session)
          res_seeded = await session.execute(select(func.count()).select_from(WidgetTemplate))
          count = int(res_seeded.scalar_one_or_none() or 0)
        return count
    except SQLAlchemyError:
      await engine.dispose()
      try:
        async with AsyncSessionLocal() as retry_session:
          res_retry = await retry_session.execute(select(func.count()).select_from(WidgetTemplate))
          return int(res_retry.scalar_one_or_none() or 0)
      except (SQLAlchemyError, OSError, RuntimeError, ValueError, TypeError):
        return int(diagnostics_registry.template_status.templates_loaded)
    except (OSError, RuntimeError, ValueError, TypeError):
      return int(diagnostics_registry.template_status.templates_loaded)

  async def get_health_summary(
    self,
    db: AsyncSession | None = None,
    require_populated: bool = True,
  ) -> SystemHealthResponse:
    """
    Evaluates live health across PostgreSQL, DuckDB, clinical datasets, and templates.

    Args:
        db (AsyncSession | None): Optional database session for template count inspection.
        require_populated (bool): If True, empty datasets or templates mark status as 'unhealthy'.

    Returns:
        SystemHealthResponse: Aggregated system health summary.
    """
    check_configuration_hygiene(settings)
    pg_status = await validate_postgres_connection(raise_on_error=False)
    duck_status = await run_in_duckdb_thread(duckdb_manager.validate_duckdb_storage)
    resolved_jaeb = settings.resolve_jaeb_duckdb_path()
    duck_status.setdefault("jaeb_duckdb_path", resolved_jaeb)
    duck_status.setdefault("jaeb_attached", bool(resolved_jaeb))

    pg_ok = pg_status.get("status") == "connected"
    duck_ok = duck_status.get("status") == "ready"

    raw_tables = duck_status.get("tables")
    row_counts: dict[str, int] = (
      {str(k): int(v) for k, v in raw_tables.items() if isinstance(v, (int, float)) and not isinstance(v, bool)}
      if isinstance(raw_tables, dict)
      else {}
    )
    if "synthetic_hospital_data_transfers" in row_counts and "Synthetic_hospital_data_transfers" not in row_counts:
      row_counts["Synthetic_hospital_data_transfers"] = row_counts["synthetic_hospital_data_transfers"]
    elif "Synthetic_hospital_data_transfers" in row_counts and "synthetic_hospital_data_transfers" not in row_counts:
      row_counts["synthetic_hospital_data_transfers"] = row_counts["Synthetic_hospital_data_transfers"]

    unique_lower_counts: dict[str, int] = {}
    for table_name, count in row_counts.items():
      key = table_name.lower()
      unique_lower_counts[key] = max(unique_lower_counts.get(key, 0), max(count, 0))

    tables_list = list(row_counts.keys())
    table_count = len(unique_lower_counts)
    total_rows = sum(unique_lower_counts.values())
    has_required_tables = all(req in tables_list and row_counts.get(req, 0) > 0 for req in REQUIRED_CLINICAL_TABLES)

    if not duck_ok:
      dataset_status = "critical"
    elif table_count == 0 or total_rows == 0 or not has_required_tables:
      dataset_status = "empty"
    else:
      dataset_status = "ready"

    missing_files_list: list[str] = list(diagnostics_registry.data_status.missing_files)
    dataset_health = DataHealthSchema(
      status=dataset_status,
      table_count=table_count,
      tables=tables_list,
      has_default_data=bool(diagnostics_registry.data_status.has_default_data or row_counts.get("hospital_data", 0) > 0),
      fallback_generated=bool(diagnostics_registry.data_status.fallback_generated),
      missing_files=missing_files_list,
      row_counts=row_counts,
    )

    if not pg_ok:
      template_status = "critical"
      template_count = 0
    else:
      template_count = await self._query_template_count(db=db)
      template_status = "empty" if template_count == 0 else "ready"

    template_health = TemplateHealthSchema(
      status=template_status,
      template_count=template_count,
      templates_loaded=template_count,
      has_templates=template_count > 0,
      missing_file=bool(diagnostics_registry.template_status.missing_file),
    )

    diagnostics_registry.data_status = DataDiagnosticState(
      status=dataset_health.status,
      table_count=dataset_health.table_count,
      tables=list(dataset_health.tables),
      has_default_data=dataset_health.has_default_data,
      fallback_generated=dataset_health.fallback_generated,
      missing_files=list(dataset_health.missing_files),
      row_counts=dict(dataset_health.row_counts),
    )
    diagnostics_registry.template_status = TemplateDiagnosticState(
      status=template_health.status,
      template_count=template_health.template_count,
      templates_loaded=template_health.templates_loaded,
      has_templates=template_health.has_templates,
      missing_file=template_health.missing_file,
    )

    if not pg_ok or not duck_ok or template_health.status == "critical" or dataset_health.status == "critical":
      overall_status = "critical"
    elif dataset_health.status == "empty" or template_health.status == "empty":
      overall_status = "unhealthy" if require_populated else "degraded"
    else:
      overall_status = "healthy"

    return SystemHealthResponse(
      status=overall_status,
      overall_status=overall_status,
      timestamp=datetime.now(timezone.utc).isoformat(),
      database=DatabaseSummarySchema(postgres=pg_ok, duckdb=duck_ok),
      postgres=PostgresHealthSchema.model_validate(pg_status),
      duckdb=DuckDbHealthSchema.model_validate(duck_status),
      data=dataset_health,
      datasets=dataset_health,
      templates=template_health,
      llm=LlmHealthSchema.model_validate(diagnostics_registry.llm_status.to_dict()),
      warnings=[DiagnosticWarningSchema.model_validate(w.to_dict()) for w in diagnostics_registry.warnings],
    )

  async def build_diagnostics_response(self, db: AsyncSession | None = None) -> SystemDiagnosticsResponse:
    """
    Refreshes database and configuration health states and builds a `SystemDiagnosticsResponse`.

    Args:
        db (AsyncSession | None): Optional database session for template inspection.

    Returns:
        SystemDiagnosticsResponse: Detailed diagnostic summary with copyable fix commands.
    """
    health_summary = await self.get_health_summary(db=db, require_populated=True)
    data_dir, data_dir_exists, data_files = await asyncio.to_thread(inspect_data_directory)

    csv_values: list[JsonValue] = [str(f) for f in data_files]
    provider_values: list[JsonValue] = [str(item["provider"]) for item in settings.LLM_SWARM]
    environment_checks: JsonObject = {
      "postgres_server": settings.POSTGRES_SERVER,
      "postgres_port": settings.POSTGRES_PORT,
      "postgres_database": settings.POSTGRES_DB,
      "postgres_user": settings.POSTGRES_USER,
      "duckdb_path": settings.DUCKDB_PATH,
      "jaeb_duckdb_path": health_summary.duckdb.jaeb_duckdb_path,
      "jaeb_attached": health_summary.duckdb.jaeb_attached,
      "data_directory": data_dir,
      "data_directory_exists": data_dir_exists,
      "detected_csv_files": csv_values,
      "secret_key_is_default": settings.SECRET_KEY == "CHANGEME_IN_PROD_SUPER_SECRET_KEY",
      "configured_llm_providers": provider_values,
    }

    troubleshooting_guides: list[TroubleshootingStep] = [
      TroubleshootingStep(
        title="Start PostgreSQL Database Container",
        command="docker compose up -d postgres",
        description="Starts the local PostgreSQL container using Docker Compose with standard default credentials.",
      ),
      TroubleshootingStep(
        title="Verify PostgreSQL Accessibility",
        command=f"pg_isready -h {settings.POSTGRES_SERVER} -p {settings.POSTGRES_PORT} -U {settings.POSTGRES_USER}",
        description="Tests network connectivity and readiness of the PostgreSQL server instance.",
      ),
      TroubleshootingStep(
        title="Ingest Default Clinical Hospital Data",
        command="python scripts/ingest.py",
        description="Loads all CSV datasets from pulse-query-backend/data/ into the DuckDB OLAP database.",
      ),
      TroubleshootingStep(
        title="Start Backend Development Server",
        command="cd pulse-query-backend && uvicorn app.main:app --reload",
        description="Spins up the FastAPI backend application with live hot-reloading.",
      ),
    ]

    return SystemDiagnosticsResponse(
      health=health_summary,
      environment_checks=environment_checks,
      troubleshooting_guides=troubleshooting_guides,
    )

  async def get_health_summary_result(
    self,
    db: AsyncSession | None = None,
    require_populated: bool = True,
  ) -> AppResult[SystemHealthResponse]:
    """
    Evaluates live system health and wraps the response in `AppResult[SystemHealthResponse]`.

    Args:
        db (AsyncSession | None): Optional database session for template count inspection.
        require_populated (bool): If True, empty datasets or templates mark status as 'unhealthy'.

    Returns:
        AppResult[SystemHealthResponse]: `Ok(SystemHealthResponse)`.
    """
    return Ok(await self.get_health_summary(db=db, require_populated=require_populated))

  get_system_health_result = get_health_summary_result

  async def build_diagnostics_response_result(
    self,
    db: AsyncSession | None = None,
  ) -> AppResult[SystemDiagnosticsResponse]:
    """
    Builds the detailed `SystemDiagnosticsResponse` wrapped in `AppResult[SystemDiagnosticsResponse]`.

    Args:
        db (AsyncSession | None): Optional database session for template inspection.

    Returns:
        AppResult[SystemDiagnosticsResponse]: `Ok(SystemDiagnosticsResponse)`.
    """
    return Ok(await self.build_diagnostics_response(db=db))

  async def run_reingest_result(
    self,
    ingestion_svc: DataIngestionService = data_ingestion_service,
    duck_mgr: DuckDBManager = duckdb_manager,
  ) -> AppResult[ReingestResponse]:
    """
    Executes DuckDB CSV dataset re-ingestion on a worker thread and returns an `AppResult[ReingestResponse]`.

    Args:
        ingestion_svc (DataIngestionService): Data ingestion service instance.
        duck_mgr (DuckDBManager): DuckDB connection manager instance.

    Returns:
        AppResult[ReingestResponse]: `Ok(ReingestResponse)` on success, or `Err(AppError)` on ingestion failure.
    """
    ingest_res = await run_in_duckdb_thread(ingestion_svc.ingest_all_csvs_result)
    if isinstance(ingest_res, Err):
      return ingest_res
    storage_status = await run_in_duckdb_thread(duck_mgr.validate_duckdb_storage)
    raw_tables = storage_status.get("tables")
    tables: dict[str, int] = (
      {str(k): int(v) for k, v in raw_tables.items() if isinstance(v, (int, float)) and not isinstance(v, bool)}
      if isinstance(raw_tables, dict)
      else {}
    )
    return Ok(
      ReingestResponse(
        success=storage_status.get("status") != "error",
        message=f"Ingestion completed. {len(tables)} tables indexed.",
        tables=tables,
      )
    )


system_diagnostics_service = SystemDiagnosticsService()
