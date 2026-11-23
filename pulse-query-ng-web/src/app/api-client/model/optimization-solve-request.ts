/**
 * @fileoverview Generated OpenAPI artifact for Hospital Analytics Platform.
 */

import { ServiceUnitConstraint } from './service-unit-constraint';
import { StaffingConstraint } from './staffing-constraint';
import { SurgicalScheduleConstraint } from './surgical-schedule-constraint';
import { OptimizationUseCase } from './optimization-use-case';

/**
 * Stateless request payload for solving any of the three JAX/MPAX clinical optimization models directly.
 */
export interface OptimizationSolveRequest {
  /** Clinical optimization use case to solve. */
  use_case?: OptimizationUseCase;
  /** Partner hospital institution profile identifier. */
  institution_id?: string;
  /** Serialized `prompt` field (`string`) of `OptimizationSolveRequest`. */
  prompt?: string | null;
  /** LLM or LiteRT model identifier used when translating prompt. */
  model_id?: string;
  /** Explicit Use Case 1 linear constraints. */
  service_constraints?: ServiceUnitConstraint[];
  /** Explicit Use Case 2 linear constraints. */
  surgical_constraints?: SurgicalScheduleConstraint[];
  /** Explicit Use Case 3 linear constraints. */
  staffing_constraints?: StaffingConstraint[];
}
