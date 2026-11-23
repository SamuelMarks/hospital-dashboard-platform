/**
 * @fileoverview Generated OpenAPI artifact for Hospital Analytics Platform.
 */

import { OptimizationUseCase } from './optimization-use-case';

/**
 * Payload for submitting the structured qualitative & quantitative UX evaluation survey  mandated in `[Technical_addendum]_MPAX_PROJECT_PLAN.md`.
 */
export interface OptimizationSurveyCreate {
  /** Serialized `session_id` field (`string`) of `OptimizationSurveyCreate`. */
  session_id?: string | null;
  /** Evaluated optimization use case. */
  use_case?: OptimizationUseCase;
  /** Clinical or operational role of the respondent. */
  role_category?: string;
  /** 1-5 rating comparing against the manual graduate-student email loop. */
  score_vs_manual_process: number;
  /** 1-5 rating comparing against other hospital workflow technology. */
  score_vs_other_workflow_tech: number;
  /** 1-5 rating of result transparency and clinical interpretability. */
  interpretability_score: number;
  /** Free-text feedback on workflow impact and suggested improvements. */
  qualitative_feedback?: string;
}
