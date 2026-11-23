/**
 * @fileoverview Generated OpenAPI artifact for Hospital Analytics Platform.
 */

export {};

/**
 * Single row in the Use Case 3 (Physician & Nurse Scheduling) MPAX optimization output.
 */
export interface StaffingShiftAssignmentRow {
  /** Hospital unit name. */
  unit: string;
  /** Seasonal and weekday demand window label. */
  season_window: string;
  /** Scheduled core unit RN FTE shifts per day. */
  scheduled_core_rns: number;
  /** Cross-unit float pool RN FTE shifts allocated. */
  scheduled_float_rns: number;
  /** Scheduled attending or fellow physician shifts. */
  scheduled_physicians: number;
  /** Expected non-voluntary overtime shifts per week. */
  unexpected_overtime_shifts: number;
  /** Expected low-census administrative A-days per week. */
  administrative_a_days: number;
  /** Total RN staffing cost per patient day in USD. */
  staffing_cost_per_patient_day: number;
  /** Estimated net revenue minus staffing cost per patient day in USD. */
  net_margin_contribution: number;
}
