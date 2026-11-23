/**
 * @fileoverview Generated OpenAPI artifact for Hospital Analytics Platform.
 */

import { OptimizationSolutionPayload } from './optimization-solution-payload';
import { OptimizationIterationResponse } from './optimization-iteration-response';
import { OptimizationUseCase } from './optimization-use-case';

/**
 * Full state of an iterative Hospital Optimization session including its history of turns.
 */
export interface OptimizationSessionResponse {
  /** Session UUID string. */
  id: string;
  /** Owner user UUID string. */
  user_id: string;
  /** Session optimization use case. */
  use_case: OptimizationUseCase;
  /** Partner hospital institution identifier. */
  institution_id: string;
  /** Session display title. */
  title: string;
  /** Serialized `latest_solution` field (`OptimizationSolutionPayload`) of `OptimizationSessionResponse`. */
  latest_solution?: OptimizationSolutionPayload | null;
  /** Chronological list of conversational optimization turns. */
  iterations?: OptimizationIterationResponse[];
  /** UTC session creation timestamp. */
  created_at: string;
  /** UTC session last update timestamp. */
  updated_at: string;
}
