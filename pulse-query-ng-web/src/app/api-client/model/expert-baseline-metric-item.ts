/**
 * @fileoverview Generated OpenAPI artifact for Hospital Analytics Platform.
 */

export {};

/**
 * Quantitative comparison of a single operational KPI across Manual Historical,  Expert-Attained Baseline (Gurobi/MPAX reference), and User + LLM MPAX Policy.
 */
export interface ExpertBaselineMetricItem {
  /** Machine-readable operational KPI key. */
  metric_key: string;
  /** Human-readable metric label. */
  label: string;
  /** Measurement unit (e.g., \'patient-days\', \'$/patient-day\'). */
  unit_label: string;
  /** True if lower values represent better clinical or operational performance. */
  lower_is_better?: boolean;
  /** Value under historical unoptimized hospital operations. */
  manual_historical_value: number;
  /** Value attained by the expert optimization baseline. */
  expert_baseline_value: number;
  /** Value attained by the user\'s LLM + JAX/MPAX policy. */
  llm_mpax_value: number;
  /** Percentage improvement of llm_mpax_value over manual_historical_value. */
  improvement_vs_manual_pct: number;
  /** Percentage of the expert baseline improvement captured by the user\'s policy. */
  expert_attainment_pct: number;
}
