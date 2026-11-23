/**
 * @fileoverview Generated OpenAPI artifact for Hospital Analytics Platform.
 */

import { ExpertBaselineMetricItem } from './expert-baseline-metric-item';
import { PropensityLosImpactSchema } from './propensity-los-impact-schema';
import { OptimizationUseCase } from './optimization-use-case';

/**
 * JAX Discrete Event Simulation (DES) evaluation summary comparing the user\'s MPAX solution  against the manual hospital baseline and the expert-attained baseline.
 */
export interface DesEvaluationSummary {
  /** Evaluated clinical optimization use case. */
  use_case: OptimizationUseCase;
  /** Number of vectorized JAX Monte Carlo DES trajectories. */
  replications?: number;
  /** Simulated operational horizon in days. */
  horizon_days?: number;
  /** Relative optimality gap (%) versus the expert baseline. */
  overall_expert_gap_pct: number;
  /** Breakdown of primary clinical and financial evaluation metrics. */
  metrics: ExpertBaselineMetricItem[];
  /** Serialized `propensity_los_impact` field (`PropensityLosImpactSchema`) of `DesEvaluationSummary`. */
  propensity_los_impact?: PropensityLosImpactSchema | null;
  /** Serialized `postop_mean_to_median_ratio` field (`number`) of `DesEvaluationSummary`. */
  postop_mean_to_median_ratio?: number | null;
}
