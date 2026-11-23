/**
 * @fileoverview Generated OpenAPI artifact for Hospital Analytics Platform.
 */

import { ServiceUnitAssignmentRow } from './service-unit-assignment-row';
import { StaffingShiftAssignmentRow } from './staffing-shift-assignment-row';
import { ServiceUnitConstraint } from './service-unit-constraint';
import { StaffingConstraint } from './staffing-constraint';
import { SurgicalScheduleConstraint } from './surgical-schedule-constraint';
import { DesEvaluationSummary } from './des-evaluation-summary';
import { OptimizationUseCase } from './optimization-use-case';
import { SurgicalBlockAssignmentRow } from './surgical-block-assignment-row';

/**
 * Unified JAX/MPAX optimization result payload across all three clinical use cases.
 */
export interface OptimizationSolutionPayload {
  /** Clinical optimization use case that was solved. */
  use_case: OptimizationUseCase;
  /** Target hospital institution identifier. */
  institution_id?: string;
  /** MPAX primal-dual solver convergence status. */
  solver_status?: string;
  /** Constraint translation and solver dispatch mode (\'llm_structured_json\', \'litert_on_device\', \'explicit_constraints\', or \'deterministic_regex_fallback\'). */
  solver_mode?: string;
  /** Optimal linear-program objective value from MPAX. */
  objective_value: number;
  /** JAX/MPAX solver execution duration in milliseconds. */
  solve_time_ms: number;
  /** Service-unit assignments for Use Case 1. */
  service_unit_assignments?: ServiceUnitAssignmentRow[];
  /** Surgical block assignments for Use Case 2. */
  surgical_schedule_assignments?: SurgicalBlockAssignmentRow[];
  /** Clinician staffing shift assignments for Use Case 3. */
  staffing_assignments?: StaffingShiftAssignmentRow[];
  /** Quantitative JAX DES comparison against the expert baseline. */
  des_evaluation: DesEvaluationSummary;
  /** Active Use Case 1 linear constraints applied during the solve. */
  applied_service_constraints?: ServiceUnitConstraint[];
  /** Active Use Case 2 linear constraints applied during the solve. */
  applied_surgical_constraints?: SurgicalScheduleConstraint[];
  /** Active Use Case 3 linear constraints applied during the solve. */
  applied_staffing_constraints?: StaffingConstraint[];
  /** Clarifying prompts surfaced when a user\'s request is underspecified. */
  clarifying_questions?: string[];
}
