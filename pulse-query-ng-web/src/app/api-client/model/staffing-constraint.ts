/**
 * @fileoverview Generated OpenAPI artifact for Hospital Analytics Platform.
 */

export {};

/**
 * Mathematical constraint for Use Case 3 (Physician & Nurse Scheduling Optimization).
 */
export interface StaffingConstraint {
  /** Use Case 3 clinician staffing linear constraint type. */
  constraint_type: string;
  /** Serialized `unit` field (`string`) of `StaffingConstraint`. */
  unit?: string | null;
  /** Clinical provider category (\'RN\', \'MD\', \'NP_PA\', \'FLOAT_RN\'). */
  provider_role?: string;
  /** Numeric ratio, shift cap, or seasonal multiplier. */
  value?: number;
  /** Clinical burnout or productivity rationale. */
  rationale?: string;
}
