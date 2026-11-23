"""
SQL Generator Service (Arena Orchestrator).

This module orchestrates the Text-to-SQL generation flow.
It acts as the central hub connecting:
1. The Schema Service (Context Provider).
2. The Prompt Engineering Strategies (Context Formatting).
3. The LLM Client (Inference Execution).
4. The Database (Evaluation & Logging).
"""

import asyncio
from collections.abc import Callable, Mapping
from contextlib import AbstractAsyncContextManager
import logging
from typing import Protocol
from uuid import UUID, uuid4

import duckdb
from sqlalchemy import select
from sqlalchemy.exc import SQLAlchemyError
from sqlalchemy.ext.asyncio import AsyncSession
from sqlalchemy.orm import selectinload

from app.core.result import AppError, AppResult, Err, ErrorCode, Ok
from app.database.duckdb import (
  DuckDBReadableConnectionProtocol,
  duckdb_manager,
  resolve_duckdb_connection_result,
  run_in_duckdb_thread,
)
from app.database.postgres import AsyncSessionLocal
from app.database.unit_of_work import UnitOfWork
from app.models.feedback import ExperimentJob, ExperimentLog, ModelCandidate
from app.models.user import User
from app.schemas.ai import SQLExecutionRequest, SQLExecutionResponse
from app.schemas.execution import SqlRunnerResultDict
from app.schemas.feedback import ExperimentJobResponse, ExperimentResponse, FeedbackUpdate
from app.schemas.json_types import GlobalFilterParams, JsonObject, JsonValue
from app.services.admin import get_admin_settings
from app.services.llm.error_classifier import classify_llm_error
from app.services.llm_client import ArenaResponse, llm_client
from app.services.prompt_engineering.few_shot_rag import FewShotRAGStrategy
from app.services.prompt_engineering.interfaces import PromptStrategy
from app.services.prompt_engineering.macro_cot import MacroCoTStrategy
from app.services.prompt_engineering.zero_shot import ZeroShotStrategy
from app.services.runners.sql import DuckDBCursorProtocol, run_sql_widget
from app.services.schema import schema_service
from app.services.sql_utils import (
  extract_sql_from_markdown,
  process_global_filters as interpolate_global_filters,
  sql_fingerprint,
)

logger = logging.getLogger(__name__)

SqlRunnerPreviewFn = Callable[[DuckDBCursorProtocol, Mapping[str, JsonValue]], SqlRunnerResultDict]
ConnFactoryPreviewFn = Callable[[], AppResult[DuckDBReadableConnectionProtocol] | DuckDBReadableConnectionProtocol]
AsyncSessionFactory = Callable[[], AbstractAsyncContextManager[AsyncSession]]


class ExperimentSessionProtocol(Protocol):
  """Structural protocol representing an async session capable of persisting `ExperimentLog` and `ModelCandidate` items."""

  def add(self, instance: ExperimentLog | ModelCandidate) -> None:
    """
    Stages an `ExperimentLog` or `ModelCandidate` entity in the session.

    Args:
        instance (ExperimentLog | ModelCandidate): Entity to stage.
    """

  async def flush(self) -> None:
    """Flushes pending entities to assign primary keys."""

  async def commit(self) -> None:
    """Commits the current transaction."""

  async def rollback(self) -> None:
    """Rolls back the current transaction."""

  async def refresh(self, instance: ExperimentLog) -> None:
    """
    Refreshes `instance` attributes and relationships.

    Args:
        instance (ExperimentLog): Experiment log entity to refresh.
    """


class SQLGeneratorService:
  """
  Service responsible for converting natural language questions into executable SQL

  using a multi-model, multi-strategy approach.
  """

  def __init__(self) -> None:
    """Initialize the generator with the Arena client, Schema service, and local asyncio task retention."""
    self.llm = llm_client
    self.schema_svc = schema_service
    self._arena_job_tasks: dict[UUID, asyncio.Task[None]] = {}

  def _get_strategy_implementation(self, strategy_tag: str) -> PromptStrategy:
    """
    Factory method to resolve the strategy string identifier to a concrete class.

    Args:
        strategy_tag (str): The identifier (e.g., "zero-shot", "cot-macro", "rag-few-shot").

    Returns:
        PromptStrategy: The instantiated strategy object.
    """
    tag = strategy_tag.lower() if strategy_tag else "zero-shot"

    if tag == "cot-macro":
      return MacroCoTStrategy()
    if tag == "rag-few-shot":
      return FewShotRAGStrategy()
    return ZeroShotStrategy()

  async def run_arena_experiment(
    self,
    user_query: str,
    db: AsyncSession | ExperimentSessionProtocol,
    user: User,
    strategy: str = "zero-shot",
    dry_run: bool = False,
  ) -> ExperimentResponse:
    """
    Orchestrates the Text-to-SQL functionality across the Multi-LLM Arena.

    Args:
        user_query (str): The natural language question.
        db (AsyncSession | ExperimentSessionProtocol): Database session for logging.
        user (User): Authenticated user.
        strategy (str): The prompt engineering technique to use.
        dry_run (bool): If True, skips LLM call and returns mock.

    Returns:
        ExperimentResponse: API Model containing candidates.
    """
    strategy_impl = self._get_strategy_implementation(strategy)
    actual_strategy_name = strategy_impl.get_strategy_name()

    schema_context = await asyncio.to_thread(self.schema_svc.get_schema_context_string)
    messages = strategy_impl.build_messages(user_query, schema_context)

    if dry_run:
      logger.info("Dry Run Mode: Skipping LLM Broadcast")
      results = [ArenaResponse("MockModel", "mock/v1", f"SELECT 1; -- {actual_strategy_name}", 10, None)]
    else:
      logger.info(f"Broadcast [{actual_strategy_name}]: '{user_query[:30]}...' to {len(self.llm.swarm)} models.")
      admin_settings = await get_admin_settings(db) if isinstance(db, AsyncSession) else None
      results = await self.llm.generate_arena_competition(
        messages=messages, temperature=0.1, max_tokens=600, admin_settings=admin_settings
      )

    async with UnitOfWork(db) as uow:
      experiment = ExperimentLog(user_id=user.id, prompt_text=user_query, prompt_strategy=actual_strategy_name)
      db.add(experiment)
      await uow.flush()

      for res in results:
        is_success = res.error is None and len(res.content) > 0
        final_sql = extract_sql_from_markdown(res.content) if is_success else ""
        sql_hash = sql_fingerprint(final_sql) if final_sql else None
        error_msg = res.error if res.error else ("Empty Response" if not is_success else None)

        candidate = ModelCandidate(
          experiment_id=experiment.id,
          model_identifier=res.model_identifier,
          model_tag=res.provider_name,
          generated_sql=final_sql,
          sql_hash=sql_hash,
          latency_ms=res.latency_ms,
          is_selected=False,
          execution_success=None,
          error_message=error_msg,
        )
        db.add(candidate)

    await db.refresh(experiment)

    return ExperimentResponse.model_validate(experiment)

  async def generate_sql_for_processor_result(
    self,
    prompt: str,
    processor: str,
    db: AsyncSession,
    strategy: str = "zero-shot",
  ) -> AppResult[str]:
    """
    Generates a read-only SQL query from `prompt` using the specified `processor` (`'SQL'` or LLM model ID).

    Args:
        prompt (str): User-supplied natural language prompt or raw SQL string.
        processor (str): Selected processor (`'SQL'`, `'ollama:<model>'`, or `'<provider>:<model>'`).
        db (AsyncSession): Active async database session for admin settings resolution.
        strategy (str): Prompt engineering strategy tag.

    Returns:
        AppResult[str]: `Ok(sql_string)` on success, or `Err(AppError)` on failure.
    """
    clean_prompt = (prompt or "").strip()
    if not clean_prompt:
      return Err(
        AppError(
          code=ErrorCode.VALIDATION_ERROR,
          message="Natural text prompt cannot be empty.",
          status_code=400,
        )
      )

    clean_proc = (processor or "SQL").strip()
    if not clean_proc or clean_proc.lower() in {"sql", "sql [no model]", "sql/duckdb", "sql:duckdb"}:
      return Ok(extract_sql_from_markdown(clean_prompt))

    strategy_impl = self._get_strategy_implementation(strategy)
    schema_context = await asyncio.to_thread(self.schema_svc.get_schema_context_string)
    messages = strategy_impl.build_messages(clean_prompt, schema_context)
    admin_settings = await get_admin_settings(db)

    results = await self.llm.generate_arena_competition(
      messages=messages,
      temperature=0.0,
      max_tokens=600,
      target_model_ids=[clean_proc],
      admin_settings=admin_settings,
    )
    if not results:
      return Err(
        AppError(
          code=ErrorCode.LLM_PROVIDER_ERROR,
          message=f"Processor '{clean_proc}' is not available or could not be initialized.",
          status_code=400,
        )
      )

    first_res = results[0]
    if first_res.error:
      return Err(
        classify_llm_error(
          provider=first_res.provider_name or clean_proc,
          model=first_res.model_identifier or clean_proc,
          raw_error=first_res.error,
        )
      )

    generated_sql = extract_sql_from_markdown(first_res.content)
    if not generated_sql:
      return Err(
        AppError(
          code=ErrorCode.LLM_PROVIDER_ERROR,
          message=f"Model '{clean_proc}' returned an empty SQL response.",
          status_code=502,
        )
      )
    return Ok(generated_sql)

  async def run_arena_experiment_result(
    self,
    user_query: str,
    db: AsyncSession,
    user: User,
    strategy: str = "zero-shot",
    dry_run: bool = False,
  ) -> AppResult[ExperimentResponse]:
    """
    Executes an Arena Text-to-SQL experiment and returns an explicit `AppResult[ExperimentResponse]`.

    Args:
        user_query (str): Natural language question.
        db (AsyncSession): Database session for logging.
        user (User): Authenticated user.
        strategy (str): Prompt engineering technique identifier.
        dry_run (bool): If True, skips LLM call and returns mock response.

    Returns:
        AppResult[ExperimentResponse]: `Ok(ExperimentResponse)` or `Err(AppError)`.
    """
    if not user_query or not user_query.strip():
      return Err(
        AppError(
          code=ErrorCode.VALIDATION_ERROR,
          message="Prompt cannot be empty.",
          status_code=400,
        )
      )
    try:
      exp = await self.run_arena_experiment(
        user_query=user_query,
        db=db,
        user=user,
        strategy=strategy,
        dry_run=dry_run,
      )
      return Ok(exp)
    except (RuntimeError, SQLAlchemyError, duckdb.Error, OSError, ValueError, TypeError, KeyError) as e:
      if isinstance(e, RuntimeError) and "No LLM providers" in str(e):
        return Err(
          AppError(
            code=ErrorCode.LLM_PROVIDER_ERROR,
            message=str(e),
            status_code=503,
          )
        )
      return Err(
        AppError(
          code=ErrorCode.INTERNAL_ERROR,
          message=f"Arena Generation failed: {e!s}",
          status_code=500,
        )
      )

  async def _upsert_arena_job_state(
    self,
    db: AsyncSession,
    job_id: UUID,
    user_id: UUID,
    user_query: str,
    strategy: str | None,
    status: str,
    experiment_id: UUID | None = None,
    error_message: str | None = None,
  ) -> None:
    """
    Inserts or updates an `ExperimentJob` row in PostgreSQL within a `UnitOfWork` transaction.

    Args:
        db (AsyncSession): Active SQLAlchemy async session.
        job_id (UUID): Target Arena generation job UUID.
        user_id (UUID): Owning user UUID.
        user_query (str): Original natural-language prompt text.
        strategy (str | None): Prompt engineering strategy identifier.
        status (str): Job status (`'pending'`, `'complete'`, or `'failed'`).
        experiment_id (UUID | None): Optional completed `ExperimentLog` UUID.
        error_message (str | None): Optional failure diagnostic text.
    """
    async with UnitOfWork(db):
      existing = (await db.execute(select(ExperimentJob).where(ExperimentJob.id == job_id))).scalars().first()
      if existing is None:
        db.add(
          ExperimentJob(
            id=job_id,
            user_id=user_id,
            status=status,
            prompt_text=user_query,
            prompt_strategy=strategy,
            experiment_id=experiment_id,
            error_message=error_message,
          )
        )
      else:
        existing.status = status
        existing.experiment_id = experiment_id
        existing.error_message = error_message

  async def _run_background_arena_job(
    self,
    job_id: UUID,
    user_query: str,
    user: User,
    strategy: str = "zero-shot",
    dry_run: bool = False,
    session_factory: AsyncSessionFactory | None = None,
  ) -> None:
    """
    Executes an asynchronous Arena SQL experiment in a background task and persists the job outcome in PostgreSQL.

    Args:
        job_id (UUID): Unique job identifier.
        user_query (str): Natural language question.
        user (User): Authenticated user initiating the job.
        strategy (str): Prompt engineering technique identifier.
        dry_run (bool): If True, skips LLM call and returns mock response.
        session_factory (AsyncSessionFactory | None): Optional async database session factory override.
    """
    resolved_factory = session_factory if session_factory is not None else AsyncSessionLocal
    try:
      async with resolved_factory() as bg_db:
        res = await self.run_arena_experiment_result(
          user_query=user_query,
          db=bg_db,
          user=user,
          strategy=strategy,
          dry_run=dry_run,
        )
        if isinstance(res, Ok):
          await self._upsert_arena_job_state(
            db=bg_db,
            job_id=job_id,
            user_id=user.id,
            user_query=user_query,
            strategy=strategy,
            status="complete",
            experiment_id=res.value.id,
            error_message=None,
          )
        else:
          await self._upsert_arena_job_state(
            db=bg_db,
            job_id=job_id,
            user_id=user.id,
            user_query=user_query,
            strategy=strategy,
            status="failed",
            experiment_id=None,
            error_message=res.error.message,
          )
    except (SQLAlchemyError, duckdb.Error, OSError, RuntimeError, ValueError, TypeError) as exc:
      async with resolved_factory() as err_db:
        await self._upsert_arena_job_state(
          db=err_db,
          job_id=job_id,
          user_id=user.id,
          user_query=user_query,
          strategy=strategy,
          status="failed",
          experiment_id=None,
          error_message=str(exc),
        )
    finally:
      self._arena_job_tasks.pop(job_id, None)

  async def create_arena_experiment_job_result(
    self,
    user_query: str,
    user: User,
    db: AsyncSession | None = None,
    strategy: str = "zero-shot",
    dry_run: bool = False,
    session_factory: AsyncSessionFactory | None = None,
  ) -> AppResult[ExperimentJobResponse]:
    """
    Persists a `'pending'` `ExperimentJob` in PostgreSQL, dispatches background Arena generation,

    and returns the `'pending'` `ExperimentJobResponse` immediately.

    Args:
        user_query (str): Natural language question.
        user (User): Authenticated user.
        db (AsyncSession | None): Active request database session (or None to open via `session_factory`).
        strategy (str): Prompt engineering technique identifier.
        dry_run (bool): If True, skips LLM call and returns mock response.
        session_factory (AsyncSessionFactory | None): Optional async database session factory override.

    Returns:
        AppResult[ExperimentJobResponse]: `Ok(ExperimentJobResponse)` with `status='pending'`, or `Err(AppError)`.
    """
    if not user_query or not user_query.strip():
      return Err(
        AppError(
          code=ErrorCode.VALIDATION_ERROR,
          message="Prompt cannot be empty.",
          status_code=400,
        )
      )
    job_id = uuid4()
    resolved_factory = session_factory if session_factory is not None else AsyncSessionLocal
    if db is not None:
      await self._upsert_arena_job_state(
        db=db,
        job_id=job_id,
        user_id=user.id,
        user_query=user_query,
        strategy=strategy,
        status="pending",
      )
    else:
      async with resolved_factory() as init_db:
        await self._upsert_arena_job_state(
          db=init_db,
          job_id=job_id,
          user_id=user.id,
          user_query=user_query,
          strategy=strategy,
          status="pending",
        )

    initial_job = ExperimentJobResponse(job_id=job_id, status="pending", experiment=None, error=None)
    task = asyncio.create_task(
      self._run_background_arena_job(
        job_id=job_id,
        user_query=user_query,
        user=user,
        strategy=strategy,
        dry_run=dry_run,
        session_factory=session_factory,
      )
    )
    self._arena_job_tasks[job_id] = task
    return Ok(initial_job)

  async def _query_arena_job_from_db(
    self,
    db: AsyncSession,
    job_id: UUID,
    user: User,
  ) -> AppResult[ExperimentJobResponse]:
    """
    Loads an `ExperimentJob` and its linked `ExperimentLog` + `ModelCandidate` rows from PostgreSQL.

    Args:
        db (AsyncSession): Active SQLAlchemy async session.
        job_id (UUID): Target Arena job UUID.
        user (User): Authenticated user polling the job.

    Returns:
        AppResult[ExperimentJobResponse]: `Ok(ExperimentJobResponse)` or `Err(AppError)` when missing/unauthorized.
    """
    stmt = (
      select(ExperimentJob)
      .where(ExperimentJob.id == job_id)
      .options(selectinload(ExperimentJob.experiment).selectinload(ExperimentLog.candidates))
    )
    record = (await db.execute(stmt)).scalars().first()
    if record is None or record.user_id != user.id:
      return Err(
        AppError(
          code=ErrorCode.RESOURCE_NOT_FOUND,
          message=f"Arena generation job '{job_id}' not found.",
          status_code=404,
        )
      )
    status_lit = "complete" if record.status == "complete" else ("failed" if record.status == "failed" else "pending")
    exp_payload = ExperimentResponse.model_validate(record.experiment) if record.experiment is not None else None
    return Ok(
      ExperimentJobResponse(
        job_id=record.id,
        status=status_lit,
        experiment=exp_payload,
        error=record.error_message,
      )
    )

  async def get_arena_experiment_job_result(
    self,
    job_id: UUID,
    user: User,
    db: AsyncSession | None = None,
    session_factory: AsyncSessionFactory | None = None,
  ) -> AppResult[ExperimentJobResponse]:
    """
    Retrieves the current status and optional completed `ExperimentResponse` for an Arena generation job from PostgreSQL.

    Args:
        job_id (UUID): Target Arena job UUID.
        user (User): Authenticated user polling the job.
        db (AsyncSession | None): Active request database session (or None to open via `session_factory`).
        session_factory (AsyncSessionFactory | None): Optional async database session factory override.

    Returns:
        AppResult[ExperimentJobResponse]: `Ok(ExperimentJobResponse)` or `Err(AppError)` if not found.
    """
    if db is not None:
      return await self._query_arena_job_from_db(db=db, job_id=job_id, user=user)
    resolved_factory = session_factory if session_factory is not None else AsyncSessionLocal
    async with resolved_factory() as query_db:
      return await self._query_arena_job_from_db(db=query_db, job_id=job_id, user=user)

  async def record_feedback_result(
    self,
    experiment_id: UUID,
    candidate_id: UUID,
    payload: FeedbackUpdate,
    db: AsyncSession,
    user: User,
  ) -> AppResult[ExperimentResponse]:
    """
    Records a user vote and optional execution telemetry for an experiment candidate.

    Args:
        experiment_id (UUID): Parent `ExperimentLog` UUID.
        candidate_id (UUID): Target `ModelCandidate` UUID.
        payload (FeedbackUpdate): Selection state and optional execution telemetry.
        db (AsyncSession): Active async database session.
        user (User): Authenticated user who owns the experiment.

    Returns:
        AppResult[ExperimentResponse]: `Ok(ExperimentResponse)` or `Err(AppError)`.
    """
    stmt = (
      select(ExperimentLog)
      .where(ExperimentLog.id == experiment_id, ExperimentLog.user_id == user.id)
      .options(selectinload(ExperimentLog.candidates))
    )
    exp = (await db.execute(stmt)).scalars().first()
    if exp is None:
      return Err(
        AppError(
          code=ErrorCode.RESOURCE_NOT_FOUND,
          message=f"Experiment '{experiment_id}' not found.",
          status_code=404,
        )
      )

    target_cand = next((c for c in exp.candidates if c.id == candidate_id), None)
    if target_cand is None:
      return Err(
        AppError(
          code=ErrorCode.CANDIDATE_NOT_FOUND,
          message=f"Candidate '{candidate_id}' not found in experiment '{experiment_id}'.",
          status_code=404,
        )
      )

    async with UnitOfWork(db):
      for cand in exp.candidates:
        cand.is_selected = (cand.id == candidate_id) if payload.is_selected else False

      if payload.execution_success is not None:
        target_cand.execution_success = payload.execution_success
      if payload.error_message is not None:
        target_cand.error_message = payload.error_message

    await db.refresh(exp)
    return Ok(ExperimentResponse.model_validate(exp))

  def _execute_preview_sync(
    self,
    runnable_sql: str,
    max_rows: int | None,
    olap_conn: DuckDBReadableConnectionProtocol | None = None,
    conn_factory: ConnFactoryPreviewFn = duckdb_manager.get_readonly_connection_result,
    sql_runner_fn: SqlRunnerPreviewFn = run_sql_widget,
  ) -> SqlRunnerResultDict:
    """
    Synchronously executes a SQL preview query against DuckDB in a worker thread.

    Args:
        runnable_sql (str): Processed SQL string.
        max_rows (int | None): Row limit for the preview.
        olap_conn (DuckDBReadableConnectionProtocol | None): Optional pre-opened DuckDB connection.
        conn_factory (ConnFactoryPreviewFn): Read-only DuckDB connection factory.
        sql_runner_fn (SqlRunnerPreviewFn): SQL runner callable.

    Returns:
        SqlRunnerResultDict: Query execution result dictionary.
    """
    owns_conn = olap_conn is None
    conn: DuckDBReadableConnectionProtocol | None = None
    with duckdb_manager.read_write_lock():
      try:
        if olap_conn is not None:
          conn = olap_conn
        else:
          conn_res = resolve_duckdb_connection_result(conn_factory())
          if isinstance(conn_res, Err):
            return {"data": [], "columns": [], "error": conn_res.error.message}
          conn = conn_res.value
        cursor = conn.cursor()
        return sql_runner_fn(cursor, {"query": runnable_sql, "max_rows": max_rows})
      except (duckdb.Error, OSError, RuntimeError, ValueError, TypeError) as e:
        return {"data": [], "columns": [], "error": str(e)}
      finally:
        if owns_conn and conn:
          conn.close()

  async def execute_sql_preview_result(
    self,
    request: SQLExecutionRequest,
    olap_conn: DuckDBReadableConnectionProtocol | None = None,
    conn_factory: ConnFactoryPreviewFn = duckdb_manager.get_pooled_readonly_connection_result,
    sql_runner_fn: SqlRunnerPreviewFn = run_sql_widget,
  ) -> AppResult[SQLExecutionResponse]:
    """
    Validates, interpolates global filters, and executes a read-only SQL preview query.

    Args:
        request (SQLExecutionRequest): SQL query and optional global filter parameters.
        olap_conn (duckdb.DuckDBPyConnection | None): Optional pre-opened DuckDB connection.
        conn_factory (ConnFactoryPreviewFn): Read-only DuckDB connection factory.
        sql_runner_fn (SqlRunnerPreviewFn): SQL runner callable.

    Returns:
        AppResult[SQLExecutionResponse]: `Ok(SQLExecutionResponse)` or `Err(AppError)` if empty.
    """
    if not request.sql.strip():
      return Err(
        AppError(
          code=ErrorCode.VALIDATION_ERROR,
          message="SQL cannot be empty.",
          status_code=400,
        )
      )

    params_dict: JsonObject = (
      request.global_params.to_dict()
      if isinstance(request.global_params, GlobalFilterParams)
      else dict(request.global_params or {})
    )
    runnable_sql = interpolate_global_filters(request.sql, params_dict)
    res = await run_in_duckdb_thread(
      self._execute_preview_sync,
      runnable_sql,
      request.max_rows,
      olap_conn,
      conn_factory,
      sql_runner_fn,
    )
    return Ok(SQLExecutionResponse(**res))


# Singleton instance
sql_generator = SQLGeneratorService()
