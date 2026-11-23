/**
 * @fileoverview Generated OpenAPI artifact for Hospital Analytics Platform.
 */

import { OptimizationUseCase } from './optimization-use-case';

/**
 * Request payload to create a new iterative Hospital Optimization session.
 */
export interface OptimizationSessionCreate {
  /** Clinical optimization use case (\'service_unit\', \'surgical_scheduling\', or \'staffing_optimization\'). */
  use_case?: OptimizationUseCase;
  /** Partner hospital institution profile identifier. */
  institution_id?: string;
  /** Serialized `title` field (`string`) of `OptimizationSessionCreate`. */
  title?: string | null;
  /** Serialized `initial_prompt` field (`string`) of `OptimizationSessionCreate`. */
  initial_prompt?: string | null;
  /** Default LLM or LiteRT model identifier for the session. */
  model_id?: string;
}
