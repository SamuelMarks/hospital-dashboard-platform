/**
 * @fileoverview Generated OpenAPI artifact for Hospital Analytics Platform.
 */

import { ModelBenchmarkSummaryItem } from './model-benchmark-summary-item';
import { TpuOperationalCostEstimate } from './tpu-operational-cost-estimate';

/**
 * Reproducible comparative model evaluation report and chart dataset (`MPAX_PROJECT_PLAN_ADDENDUM.md`).
 */
export interface ModelComparisonReportResponse {
  /** Number of benchmark scenarios evaluated across Use Cases 1, 2, and 3. */
  scenario_count: number;
  /** Ranked model comparison entries for reproducible graphing. */
  models: ModelBenchmarkSummaryItem[];
  /** Mean composite score across JAX/TPU fine-tuned healthcare models. */
  fine_tuned_mean_composite_pct: number;
  /** Mean composite score across out-of-the-box comparator models. */
  out_of_box_mean_composite_pct: number;
  /** Absolute percentage-point gain of fine-tuned models over out-of-the-box baselines. */
  fine_tuned_gain_pct: number;
  /** Summary of the JAX MaxText TPU training and Keras compendium configuration. */
  maxtext_tpu_summary: string;
  /** Reference ~700-bed hospital operational footprint and TPU cost estimate. */
  reference_hospital_footprint: TpuOperationalCostEstimate;
  /** True indicating non-PHI benchmark and adapter artifacts are ready for open release. */
  kaggle_export_ready?: boolean;
}
