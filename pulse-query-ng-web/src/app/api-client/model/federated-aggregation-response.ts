/**
 * @fileoverview Generated OpenAPI model for Hospital Analytics Platform.
 */
import { FederatedNodeContributionSchema } from './federated-node-contribution-schema';

/**
 * Result of privacy-preserving multi-institutional Federated Averaging (`FedAvg` + Gaussian DP).
 */
export interface FederatedAggregationResponse {
  /** Partner hospital IDs included in the aggregation round. */
  participating_institutions: string[];
  /** Sum of licensed inpatient beds across participating institutions. */
  total_hospital_beds_covered: number;
  /** Applied Differential Privacy epsilon budget. */
  dp_epsilon: number;
  /** Applied Differential Privacy delta bound. */
  dp_delta: number;
  /** Calibrated Gaussian mechanism standard deviation applied to aggregated priors. */
  noise_sigma: number;
  /** Privacy-preserving consensus post-op/inpatient LOS priors (days). */
  aggregated_los_priors_days: number[];
  /** Consensus Winter/Spring-Fall/Summer seasonal multipliers. */
  aggregated_seasonal_multipliers: number[];
  /** Guaranteed True because only aggregate operational priors are exchanged. */
  zero_phi_verified?: boolean;
  /** Per-institution weight and norm diagnostics. */
  node_contributions: FederatedNodeContributionSchema[];
}
