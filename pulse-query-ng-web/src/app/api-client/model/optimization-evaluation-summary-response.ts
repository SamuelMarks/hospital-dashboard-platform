/**
 * @fileoverview Generated OpenAPI artifact for Hospital Analytics Platform.
 */

import { OptimizationSurveyResponse } from './optimization-survey-response';

/**
 * Aggregated quantitative (DES Expert Baseline) and qualitative (User Survey) evaluation metrics.
 */
export interface OptimizationEvaluationSummaryResponse {
  /** Total optimization sessions created. */
  total_sessions: number;
  /** Total conversational MPAX iterations executed. */
  total_iterations: number;
  /** Average optimality gap (%) relative to the expert baseline. */
  mean_expert_baseline_gap_pct: number;
  /** Total qualitative user experience surveys submitted. */
  survey_count: number;
  /** Mean 1-5 rating comparing against the manual graduate-student loop. */
  mean_score_vs_manual_process: number;
  /** Mean 1-5 rating comparing against other hospital workflow technology. */
  mean_score_vs_other_workflow_tech: number;
  /** Mean 1-5 rating of result transparency and interpretability. */
  mean_interpretability_score: number;
  /** Most recent survey submissions. */
  recent_surveys?: OptimizationSurveyResponse[];
}
