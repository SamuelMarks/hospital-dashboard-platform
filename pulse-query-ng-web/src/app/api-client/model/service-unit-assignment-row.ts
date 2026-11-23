/**
 * @fileoverview Generated OpenAPI artifact for Hospital Analytics Platform.
 */

export {};

/**
 * Single row in the Use Case 1 Service-Unit Assignment MPAX optimization output.
 */
export interface ServiceUnitAssignmentRow {
  /** Clinical service name. */
  service: string;
  /** Hospital unit name. */
  unit: string;
  /** True if unit is a designated specialized home unit for service. */
  is_home_unit: boolean;
  /** Historical manual patient days assigned to this (service, unit) pair. */
  baseline_patient_days: number;
  /** Expert Gurobi/MPAX reference patient days. */
  expert_baseline_patient_days: number;
  /** User + LLM iterative MPAX optimized patient days. */
  optimized_patient_days: number;
  /** Integer beds dedicated to service on unit. */
  allocated_beds: number;
  /** Change in patient days (optimized_patient_days - baseline_patient_days). */
  delta_patient_days: number;
}
