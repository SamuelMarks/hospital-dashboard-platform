/**
 * @fileoverview Generated OpenAPI artifact for Hospital Analytics Platform.
 */

export {};

/**
 * Mathematical constraint for Use Case 2 (Surgical Scheduling — BEDS & POINTS).
 */
export interface SurgicalScheduleConstraint {
  /** Use Case 2 surgical scheduling linear constraint type. */
  constraint_type: string;
  /** Target surgical scheduling program (\'BEDS\', \'POINTS\', or \'ALL\'). */
  program?: string;
  /** Serialized `procedure_group` field (`string`) of `SurgicalScheduleConstraint`. */
  procedure_group?: string | null;
  /** Serialized `recovery_unit` field (`string`) of `SurgicalScheduleConstraint`. */
  recovery_unit?: string | null;
  /** Serialized `day_of_week` field (`string`) of `SurgicalScheduleConstraint`. */
  day_of_week?: string | null;
  /** Numeric cap or bed reservation count. */
  value?: number;
  /** Clinical rationale for the surgical scheduling constraint. */
  rationale?: string;
}
