/**
 * @fileoverview Generated OpenAPI artifact for Hospital Analytics Platform.
 */

export {};

/**
 * Mathematical constraint for Use Case 1 (Service-Unit Assignments & Bed-Use Optimization).
 */
export interface ServiceUnitConstraint {
  /** Use Case 1 service-unit linear constraint type. */
  constraint_type: string;
  /** Serialized `service` field (`string`) of `ServiceUnitConstraint`. */
  service?: string | null;
  /** Serialized `unit` field (`string`) of `ServiceUnitConstraint`. */
  unit?: string | null;
  /** Numeric bed count, delta, or capacity bound. */
  value?: number;
  /** Clinical rationale extracted from the leader\'s prompt. */
  rationale?: string;
}
