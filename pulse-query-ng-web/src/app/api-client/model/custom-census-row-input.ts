/**
 * @fileoverview Generated OpenAPI model for Hospital Analytics Platform.
 */

/**
 * Single non-PHI unit-by-service patient-day record uploaded by hospital/clinic staff.
 */
export interface CustomCensusRowInput {
  /** Hospital unit label (e.g., `'PCU 350'`). */
  unit: string;
  /** Clinical service name (e.g., `'General Pediatrics'`). */
  service: string;
  /** Total patient days over the reporting window (`>= 0`). */
  patient_days: number;
  /** Physical bed capacity of `unit` (`>= 1`). */
  licensed_beds: number;
  /** Whether `unit` is a designated home unit for `service`. */
  is_home_unit?: boolean;
}
