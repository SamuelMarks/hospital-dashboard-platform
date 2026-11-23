"""API router for serving benchmark datasets and real-time execution progress telemetry."""

import asyncio
from collections.abc import AsyncGenerator
import logging
from pathlib import Path
from typing import Annotated

from fastapi import APIRouter, Depends
from fastapi.responses import StreamingResponse
from pydantic import BaseModel, Field

from app.api.routers.admin import require_admin
from app.core.result import unwrap_or_raise_http
from app.models.user import User
from app.services.benchmark_telemetry_service import (
  DATA_DIR,
  BenchmarkScenarioSchema,
  BenchmarkTelemetryService,
  BenchmarkTelemetryStateDict,
  OptimizationBenchmarkScenarioEntry,
  SqlBenchmarkEntry,
  benchmark_telemetry_service,
  read_benchmark_json_file as _read_json_file,
  update_benchmark_progress,
)

logger = logging.getLogger(__name__)
router = APIRouter()


class BenchmarkProgressUpdateRequest(BaseModel):
  """
  Request payload for updating active benchmark execution progress telemetry.

  Attributes:
      active (bool): True while a benchmark evaluation run is actively executing.
      completed (int): Number of benchmark scenarios evaluated so far.
      total (int): Total benchmark scenarios scheduled in the active run.
      current_model (str): Identifier of the model currently being evaluated.
      current_status (str): Human-readable step or status message.
      eta_seconds (int): Estimated seconds remaining until completion.
  """

  active: bool = Field(..., description="True while a benchmark evaluation run is actively executing.")
  completed: int = Field(..., description="Number of benchmark scenarios evaluated so far.")
  total: int = Field(..., description="Total benchmark scenarios scheduled in the active run.")
  current_model: str = Field(..., description="Identifier of the model currently being evaluated.")
  current_status: str = Field(..., description="Human-readable step or status message.")
  eta_seconds: int = Field(default=0, description="Estimated seconds remaining until completion.")


@router.get("/sql", response_model=list[BenchmarkScenarioSchema], response_model_exclude_unset=True)
async def get_sql_benchmarks() -> list[BenchmarkScenarioSchema]:
  """
  Returns the gold standard text-to-SQL benchmarks.

  Returns:
      list[BenchmarkScenarioSchema]: Parsed benchmark list from benchmark_gold.json.
  """
  file_path = Path(DATA_DIR) / "benchmark_gold.json"
  res = await asyncio.to_thread(_read_json_file, file_path, "SQL benchmarks not found.")
  return unwrap_or_raise_http(res)


@router.get("/optimization", response_model=list[BenchmarkScenarioSchema], response_model_exclude_unset=True)
async def get_optimization_benchmarks() -> list[BenchmarkScenarioSchema]:
  """
  Returns the gold-standard Hospital Operations Optimization benchmarks across

  Use Case 1 (`service_unit`), Use Case 2 (`surgical_scheduling`), and Use Case 3 (`staffing_optimization`).

  Returns:
      list[BenchmarkScenarioSchema]: Parsed optimization benchmark scenario items.
  """
  file_path = Path(DATA_DIR) / "optimization_benchmarks.json"
  res = await asyncio.to_thread(_read_json_file, file_path, "Optimization benchmarks not found.")
  return unwrap_or_raise_http(res)


@router.post("/progress", response_model=BenchmarkTelemetryStateDict)
async def post_benchmark_progress(
  payload: BenchmarkProgressUpdateRequest,
  current_user: Annotated[User, Depends(require_admin)],
) -> BenchmarkTelemetryStateDict:
  """
  Updates the benchmark progress telemetry state (Admin only).

  Args:
      payload (BenchmarkProgressUpdateRequest): Telemetry progress fields.
      current_user (User): Authenticated administrator.

  Returns:
      BenchmarkTelemetryStateDict: Updated telemetry state snapshot.
  """
  logger.debug(f"Updating benchmark progress for admin={current_user.id}")
  update_benchmark_progress(
    active=payload.active,
    completed=payload.completed,
    total=payload.total,
    current_model=payload.current_model,
    current_status=payload.current_status,
    eta_seconds=payload.eta_seconds,
  )
  return benchmark_telemetry_service.state


@router.get("/progress")
async def stream_benchmark_progress(poll_interval_seconds: float = 0.0) -> StreamingResponse:
  """
  Server-Sent Events (SSE) endpoint providing real-time telemetry on active benchmark runs.

  Args:
      poll_interval_seconds (float): Optional delay after emitting a telemetry frame.

  Returns:
      StreamingResponse: SSE stream emitting live benchmark progress events.
  """

  async def progress_generator() -> AsyncGenerator[str, None]:
    """
    Asynchronous event generator yielding SSE messages.

    Yields:
        str: Serialized SSE data payload.
    """
    nl = chr(10)
    data_str = benchmark_telemetry_service.snapshot_json()
    yield f"data: {data_str}{nl}{nl}"
    if poll_interval_seconds > 0:
      await asyncio.sleep(poll_interval_seconds)

  return StreamingResponse(
    progress_generator(),
    media_type="text/event-stream",
    headers={"Cache-Control": "no-cache", "Connection": "keep-alive"},
  )


__all__ = [
  "DATA_DIR",
  "BenchmarkProgressUpdateRequest",
  "BenchmarkScenarioSchema",
  "BenchmarkTelemetryService",
  "OptimizationBenchmarkScenarioEntry",
  "SqlBenchmarkEntry",
  "benchmark_telemetry_service",
  "get_optimization_benchmarks",
  "get_sql_benchmarks",
  "post_benchmark_progress",
  "router",
  "stream_benchmark_progress",
  "update_benchmark_progress",
]
