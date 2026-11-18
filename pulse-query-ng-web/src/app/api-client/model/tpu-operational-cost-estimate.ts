/**
 * @fileoverview Generated OpenAPI model for Hospital Analytics Platform.
 */

/**
 * Annual operational data footprint and Google Cloud TFRC TPU spot-cost estimate.
 */
export interface TpuOperationalCostEstimate {
  /** Total licensed inpatient beds. */
  licensed_beds: number;
  /** `licensed_beds * 365 * 10` discrete operational data points per year. */
  annual_discrete_data_points: number;
  /** True when `< 3,000,000` discrete points/yr. */
  under_three_million_points_target: boolean;
  /** Estimated annual TPU spot compute hours for MPAX + LoRA refreshes. */
  estimated_tfrc_spot_hours_per_year: number;
  /** Estimated annual cloud compute/storage cost in USD. */
  estimated_annual_gcp_storage_compute_usd: number;
}
