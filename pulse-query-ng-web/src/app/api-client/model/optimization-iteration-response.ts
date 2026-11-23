/**
 * @fileoverview Generated OpenAPI artifact for Hospital Analytics Platform.
 */

import { OptimizationSolutionPayload } from './optimization-solution-payload';

/**
 * Response representing a completed conversational optimization iteration.
 */
export interface OptimizationIterationResponse {
  /** Unique iteration UUID string. */
  id: string;
  /** Parent optimization session UUID string. */
  session_id: string;
  /** 1-based sequential turn index. */
  turn_index: number;
  /** Submitted user prompt. */
  user_prompt: string;
  /** Serialized `quick_action_id` field (`string`) of `OptimizationIterationResponse`. */
  quick_action_id?: string | null;
  /** Model identifier that translated constraints and explained the solution. */
  model_id: string;
  /** Transparent, clinician-friendly explanation of the MPAX optimization result. */
  assistant_explanation: string;
  /** Suggested next-step prompts for iterative refinement. */
  follow_up_suggestions?: string[];
  /** Clarifying questions surfaced when user specifications are ambiguous. */
  clarifying_questions?: string[];
  /** Deterministic JAX/MPAX solution and DES baseline evaluation. */
  solution: OptimizationSolutionPayload;
  /** End-to-end turn execution time in milliseconds. */
  latency_ms: number;
  /** UTC turn completion timestamp. */
  created_at: string;
}
