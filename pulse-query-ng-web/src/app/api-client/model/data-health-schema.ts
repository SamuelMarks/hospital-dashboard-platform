/**
 * @fileoverview Generated OpenAPI artifact for Hospital Analytics Platform.
 */

export {};

/**
 * Schema for clinical dataset health and availability.
 */
export interface DataHealthSchema {
  /** Dataset readiness status: ready, empty, or critical. */
  status?: string;
  /** Total number of clinical dataset tables. */
  table_count?: number;
  /** List of available clinical dataset tables. */
  tables?: string[];
  /** True if default hospital_data.csv was found. */
  has_default_data: boolean;
  /** True if synthetic fallback sample data was generated. */
  fallback_generated: boolean;
  /** List of expected files not found. */
  missing_files?: string[];
  /** Row count per ingested dataset. */
  row_counts?: Record<string, number>;
}
