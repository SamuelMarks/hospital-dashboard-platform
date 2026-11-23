/**
 * @fileoverview Generated OpenAPI artifact for Hospital Analytics Platform.
 */

export {};

/**
 * Real-time capacity alert triggered when unit occupancy exceeds configured thresholds.
 */
export interface BedCapacityAlert {
  /** Hospital unit or department category triggering the alert. */
  unit_category: string;
  /** Current inpatient headcount in the unit. */
  current_census: number;
  /** Staffed physical bed capacity of the unit. */
  max_capacity: number;
  /** Computed bed occupancy percentage. */
  occupancy_percentage: number;
  /** Configured rule trigger threshold percentage. */
  threshold_percentage: number;
  /** Triggered alert severity classification. */
  severity: string;
  /** Actionable human-readable capacity alert message. */
  message: string;
  /** UTC timestamp when the alert was evaluated. */
  timestamp: string;
}
