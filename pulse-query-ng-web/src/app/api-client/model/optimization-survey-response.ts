/**
 * @fileoverview Generated OpenAPI artifact for Hospital Analytics Platform.
 */

import { OptimizationUseCase } from './optimization-use-case';

/**
 * Persisted user survey record returned by the API.
 */
export interface OptimizationSurveyResponse {
  /** Survey UUID string. */
  id: string;
  /** Respondent user UUID string. */
  user_id: string;
  /** Serialized `session_id` field (`string`) of `OptimizationSurveyResponse`. */
  session_id?: string | null;
  /** Evaluated optimization use case. */
  use_case: OptimizationUseCase;
  /** Respondent role category. */
  role_category: string;
  /** 1-5 rating comparing against the manual graduate-student email loop. */
  score_vs_manual_process: number;
  /** 1-5 rating comparing against other hospital workflow technology. */
  score_vs_other_workflow_tech: number;
  /** 1-5 rating of clinical interpretability. */
  interpretability_score: number;
  /** Respondent\'s qualitative comments. */
  qualitative_feedback: string;
  /** UTC survey submission timestamp. */
  created_at: string;
}
