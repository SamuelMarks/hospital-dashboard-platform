/**
 * @fileoverview Generated OpenAPI artifact for Hospital Analytics Platform.
 */

export {};

/**
 * Single row in the Use Case 2 (BEDS & POINTS) Surgical Scheduling MPAX optimization output.
 */
export interface SurgicalBlockAssignmentRow {
  /** Non-cardiovascular (\'BEDS\') or cardiovascular (\'POINTS\') surgical program. */
  program: string;
  /** Elective surgical procedure cohort name. */
  procedure_group: string;
  /** Primary post-operative recovery unit. */
  recovery_unit: string;
  /** Assigned weekday of surgery. */
  day_of_week: string;
  /** Historical number of cases scheduled on this day. */
  baseline_cases: number;
  /** MPAX-smoothed number of cases scheduled on this day. */
  optimized_cases: number;
  /** JAX forecast mean post-operative length of stay in days. */
  expected_postop_los_days: number;
  /** Expected recovery unit bed demand on this day. */
  expected_unit_occupancy: number;
  /** Total recovery unit physical bed capacity. */
  unit_capacity: number;
}
