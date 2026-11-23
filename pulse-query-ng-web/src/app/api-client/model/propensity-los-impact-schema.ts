/**
 * @fileoverview Generated OpenAPI artifact for Hospital Analytics Platform.
 */

export {};

/**
 * Propensity-matched Length of Stay (LOS) impact estimate for Use Case 1.
 */
export interface PropensityLosImpactSchema {
  /** Historical mean length of stay in days. */
  baseline_mean_los_days: number;
  /** Propensity-matched estimated mean LOS after reducing off-service placements. */
  optimized_mean_los_days: number;
  /** Annualized inpatient bed-days saved from on-service care specialization. */
  estimated_patient_days_saved: number;
  /** Estimated additional LOS per off-service admission from propensity matching. */
  off_service_los_penalty_days: number;
}
