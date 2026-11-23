/**
 * @fileoverview Generated OpenAPI artifact for Hospital Analytics Platform.
 */

export {};

/**
 * Describes a partner hospital institution profile and its non-PHI operational baseline parameters.
 */
export interface InstitutionProfileSchema {
  /** Canonical partner hospital identifier (e.g., \'stanford_childrens\'). */
  institution_id: string;
  /** Full official hospital name. */
  name: string;
  /** Concise UI display name for the hospital. */
  short_name: string;
  /** Pediatric or adult academic medical center classification. */
  hospital_type: string;
  /** Total licensed inpatient beds across modeled units. */
  total_licensed_beds: number;
  /** Default physical bed capacity per clinical unit. */
  unit_capacities: Record<string, number>;
  /** Modeled inpatient clinical services. */
  clinical_services: string[];
  /** Designated specialized home units for each clinical service. */
  home_unit_map: Record<string, string[]>;
  /** Supported surgical scheduling programs (e.g., [\'BEDS\', \'POINTS\']). */
  surgical_programs: string[];
  /** Whether privacy-preserving federated parameter sharing is active. */
  federated_node_enabled?: boolean;
}
