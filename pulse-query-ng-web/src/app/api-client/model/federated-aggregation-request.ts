/**
 * @fileoverview Generated OpenAPI model for Hospital Analytics Platform.
 */

/**
 * Request payload for running a privacy-preserving Federated Learning + Differential Privacy round.
 */
export interface FederatedAggregationRequest {
  /** Participating partner hospital IDs. */
  institution_ids?: string[];
  /** Differential privacy budget epsilon (`> 0`). */
  dp_epsilon?: number;
  /** Differential privacy failure probability delta in `(0, 1)`. */
  dp_delta?: number;
  /** Maximum L2 sensitivity norm applied to each institution's local prior vector. */
  clip_norm?: number;
}
