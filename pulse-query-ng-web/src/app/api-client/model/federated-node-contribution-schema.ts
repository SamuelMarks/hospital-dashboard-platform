/**
 * @fileoverview Generated OpenAPI artifact for Hospital Analytics Platform.
 */

export {};

/**
 * Non-PHI parameter contribution summary from a single partner hospital federated node.
 */
export interface FederatedNodeContributionSchema {
  /** Partner hospital identifier. */
  institution_id: string;
  /** Concise hospital display name. */
  short_name: string;
  /** Total licensed inpatient beds weighting the federated average. */
  licensed_beds: number;
  /** Normalized aggregation weight in (0, 1]. */
  sample_weight: number;
  /** L2 norm of local LOS/seasonal prior vector after DP clipping. */
  clipped_l2_norm: number;
}
