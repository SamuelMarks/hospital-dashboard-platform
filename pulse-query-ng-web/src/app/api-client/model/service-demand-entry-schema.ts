/**
 * @fileoverview Generated OpenAPI artifact for Hospital Analytics Platform.
 */

export {};

/**
 * Typed inpatient clinical service demand entry used in optimization benchmark scenarios.
 */
export interface ServiceDemandEntrySchema {
  /** Clinical service name. */
  service: string;
  /** Expected patient days demanded over the planning window. */
  patient_days?: number;
  /** Serialized `home_unit` field (`string`) of `ServiceDemandEntrySchema`. */
  home_unit?: string | null;
}
