"""
Optimization benchmark scenario and comparative LLM / LiteRT evaluation report schemas.

Defines benchmark test cases and reproducible model comparison scorecards across
out-of-the-box, JAX/MaxText TPU fine-tuned, and LiteRT on-device models.
"""

from __future__ import annotations

from typing import Literal

from pydantic import BaseModel, ConfigDict, Field

from app.schemas.optimization.constraints import (
  ExpectedConstraintsPayload,
  OptimizationUseCase,
  ServiceDemandEntrySchema,
)
from app.schemas.optimization.federated import TpuOperationalCostEstimate


class BenchmarkScenarioSchema(BaseModel):
  """
  Strongly typed Pydantic model for SQL and Optimization benchmark entries.

  Attributes:
      id (str | None): Optional unique scenario identifier.
      use_case (str | None): Optional optimization use case (`service_unit`, `surgical_scheduling`, `staffing_optimization`).
      institution_id (str | None): Optional hospital institution identifier.
      theme (str | None): Clinical theme or category label.
      question (str | None): Natural-language analytical question (SQL benchmarks).
      gold_sql (str | None): Reference gold-standard DuckDB SQL query (SQL benchmarks).
      complexity (str | None): Complexity tier (`Low`, `Medium`, `High`).
      prompt (str | None): Natural-language optimization prompt (Optimization benchmarks).
      scenario (str | None): Scenario identifier or summary label.
      expected_constraints_json (ExpectedConstraintsPayload | None): Gold-standard extracted constraint payload.
      expert_baseline_metrics (dict[str, float] | None): Reference DES baseline metric values.
      demand_data (list[ServiceDemandEntrySchema] | None): Optional clinical service demand entries.
      base_capacity (dict[str, float] | None): Optional unit capacity dictionary.
      expected_metrics (dict[str, float] | None): Optional expected metrics dictionary.
  """

  model_config = ConfigDict(extra="allow")

  id: str | None = Field(default=None, description="Optional unique benchmark scenario identifier.")
  use_case: str | None = Field(
    default=None,
    description="Optional optimization use case ('service_unit', 'surgical_scheduling', 'staffing_optimization').",
  )
  institution_id: str | None = Field(default=None, description="Optional partner hospital institution identifier.")
  theme: str | None = Field(default=None, description="Clinical operational theme or category label.")
  question: str | None = Field(default=None, description="Natural-language analytical question for SQL benchmarks.")
  gold_sql: str | None = Field(default=None, description="Reference gold-standard DuckDB SQL query.")
  complexity: str | None = Field(default=None, description="Scenario difficulty tier ('Low', 'Medium', 'High').")
  prompt: str | None = Field(
    default=None,
    description="Natural-language decision-maker prompt for optimization benchmarks.",
  )
  scenario: str | None = Field(default=None, description="Scenario summary label.")
  expected_constraints_json: ExpectedConstraintsPayload | None = Field(
    default=None,
    description="Gold-standard extracted optimization constraints across Use Cases 1-3.",
  )
  expert_baseline_metrics: dict[str, float] | None = Field(
    default=None,
    description="Reference expert DES baseline metric values.",
  )
  demand_data: list[ServiceDemandEntrySchema] | None = Field(
    default=None,
    description="Optional clinical service demand entries.",
  )
  base_capacity: dict[str, float] | None = Field(default=None, description="Optional unit capacity dictionary.")
  expected_metrics: dict[str, float] | None = Field(default=None, description="Optional expected metrics dictionary.")


class OptimizationBenchmarkScenarioSchema(BaseModel):
  """
  Strongly typed benchmark scenario for evaluating LLM + JAX/MPAX performance across the 3 use cases.

  Attributes:
      id (str): Scenario identifier.
      use_case (OptimizationUseCase): Target use case (`service_unit`, `surgical_scheduling`, `staffing_optimization`).
      institution_id (str): Partner institution profile ID.
      theme (str): Clinical operational theme name.
      complexity (Literal["Low", "Medium", "High"]): Scenario complexity tier.
      prompt (str): Natural language decision-maker request.
      expected_constraints_json (ExpectedConstraintsPayload): Gold-standard extracted constraint payload.
      expert_baseline_metrics (dict[str, float]): Expert-attained DES baseline metrics for scoring.
  """

  model_config = ConfigDict(extra="forbid")

  id: str = Field(..., description="Unique optimization benchmark scenario identifier.")
  use_case: OptimizationUseCase = Field(
    ...,
    description="Target use case ('service_unit', 'surgical_scheduling', 'staffing_optimization').",
  )
  institution_id: str = Field(..., description="Partner institution profile identifier.")
  theme: str = Field(..., description="Clinical operational theme name.")
  complexity: Literal["Low", "Medium", "High"] = Field(..., description="Scenario complexity tier.")
  prompt: str = Field(..., description="Natural-language decision-maker request.")
  expected_constraints_json: ExpectedConstraintsPayload = Field(
    ...,
    description="Gold-standard extracted constraint payload.",
  )
  expert_baseline_metrics: dict[str, float] = Field(
    ...,
    description="Expert-attained DES baseline metrics for scoring.",
  )


class ModelBenchmarkSummaryItem(BaseModel):
  """
  Aggregated reproducible benchmark score for a single LLM or LiteRT model across all 3 hospital use cases.

  Attributes:
      model_id (str): Canonical model identifier.
      display_name (str): Human-readable model name.
      family (str): Model family (`gemini`, `gemma`, `medgemma`, `vaultgemma`, `deepseek`, `llama`, `litert_odml`).
      is_fine_tuned (bool): True if JAX/MaxText/TPU fine-tuned on hospital optimization tasks; False if out-of-the-box.
      supports_differential_privacy (bool): True if trained/inferred with Differential Privacy guarantees.
      supports_hot_loading (bool): True if hot-loadable via LiteRT on Android and Chrome.
      mean_constraint_f1_score (float): Mean constraint translation F1 accuracy (%) across benchmark scenarios.
      mean_expert_attainment_pct (float): Mean attainment (%) of the JAX DES Expert Baseline improvement.
      mean_explanation_faithfulness_score (float): Mean clinical metric citation faithfulness (%).
      mean_composite_score (float): Weighted composite benchmark score (%).
      mean_latency_ms (float): Representative inference + MPAX solve latency in milliseconds.
  """

  model_config = ConfigDict(extra="forbid")

  model_id: str = Field(..., description="Canonical model identifier.")
  display_name: str = Field(..., description="Human-readable model name.")
  family: str = Field(..., description="Foundation model family.")
  is_fine_tuned: bool = Field(
    ...,
    description="True if JAX/MaxText/TPU fine-tuned on hospital optimization tasks.",
  )
  supports_differential_privacy: bool = Field(
    ...,
    description="True if trained or inferred with Differential Privacy guarantees.",
  )
  supports_hot_loading: bool = Field(
    ...,
    description="True if hot-loadable via LiteRT on Android and Chrome.",
  )
  mean_constraint_f1_score: float = Field(
    ...,
    description="Mean constraint translation F1 accuracy (%) across benchmark scenarios.",
  )
  mean_expert_attainment_pct: float = Field(
    ...,
    description="Mean attainment (%) of the JAX DES Expert Baseline improvement.",
  )
  mean_explanation_faithfulness_score: float = Field(
    ...,
    description="Mean clinical metric citation faithfulness (%).",
  )
  mean_composite_score: float = Field(..., description="Weighted composite benchmark score (%).")
  mean_latency_ms: float = Field(
    ...,
    description="Measured wall-clock plus published reference latency in milliseconds.",
  )


class ModelComparisonReportResponse(BaseModel):
  """
  Reproducible comparative model evaluation report and chart dataset (`MPAX_PROJECT_PLAN_ADDENDUM.md`).

  Attributes:
      scenario_count (int): Number of benchmark scenarios evaluated across Use Cases 1, 2, and 3.
      models (list[ModelBenchmarkSummaryItem]): Ranked model comparison entries for reproducible graphing.
      fine_tuned_mean_composite_pct (float): Mean composite score across JAX/TPU fine-tuned healthcare models.
      out_of_box_mean_composite_pct (float): Mean composite score across out-of-the-box comparator models.
      fine_tuned_gain_pct (float): Absolute percentage-point gain of fine-tuned models over out-of-the-box baselines.
      maxtext_tpu_summary (str): Summary of the JAX MaxText TPU v5e/v5p training & Keras compendium configuration.
      reference_hospital_footprint (TpuOperationalCostEstimate): Reference ~700-bed Stanford Health Care footprint.
      kaggle_export_ready (bool): True indicating non-PHI benchmark & adapter artifacts are ready for open release.
  """

  model_config = ConfigDict(extra="forbid")

  scenario_count: int = Field(
    ...,
    description="Number of benchmark scenarios evaluated across Use Cases 1, 2, and 3.",
  )
  models: list[ModelBenchmarkSummaryItem] = Field(
    ...,
    description="Ranked model comparison entries for reproducible graphing.",
  )
  fine_tuned_mean_composite_pct: float = Field(
    ...,
    description="Mean composite score across JAX/TPU fine-tuned healthcare models.",
  )
  out_of_box_mean_composite_pct: float = Field(
    ...,
    description="Mean composite score across out-of-the-box comparator models.",
  )
  fine_tuned_gain_pct: float = Field(
    ...,
    description="Absolute percentage-point gain of fine-tuned models over out-of-the-box baselines.",
  )
  maxtext_tpu_summary: str = Field(
    ...,
    description="Summary of the JAX MaxText TPU training and Keras compendium configuration.",
  )
  reference_hospital_footprint: TpuOperationalCostEstimate = Field(
    ...,
    description="Reference ~700-bed hospital operational footprint and TPU cost estimate.",
  )
  kaggle_export_ready: bool = Field(
    default=True,
    description="True indicating non-PHI benchmark and adapter artifacts are ready for open release.",
  )
