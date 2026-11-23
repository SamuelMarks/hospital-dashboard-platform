/**
 * @fileoverview Generated OpenAPI artifact for Hospital Analytics Platform.
 */

export {};

/**
 * Annual operational data footprint and Google Cloud TFRC TPU spot-cost estimate  implementing the Cost formula in `MPAX_PROJECT_PLAN_ADDENDUM.md`.
 */
export interface TpuOperationalCostEstimate {
  /** Total licensed inpatient beds. */
  licensed_beds: number;
  /** Annual discrete operational data points (licensed_beds * 365 * 10). */
  annual_discrete_data_points: number;
  /** True when annual discrete points remain under 3,000,000. */
  under_three_million_points_target: boolean;
  /** Estimated annual TPU spot compute hours for MPAX and LoRA refreshes. */
  estimated_tfrc_spot_hours_per_year: number;
  /** Estimated annual GCP storage and TPU compute cost in USD. */
  estimated_annual_gcp_storage_compute_usd: number;
}
