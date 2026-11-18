/**
 * Generated OpenAPI model for privacy-preserving Federated Learning round requests.
 */
package io.healthplatform.pulsequery.api.models

import kotlinx.serialization.Required
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Request payload for running a privacy-preserving Federated Learning + Differential Privacy round.
 *
 * @property dpEpsilon Differential privacy budget epsilon (`> 0`).
 * @property institutionIds Participating partner hospital IDs.
 * @property dpDelta Differential privacy failure probability delta in `(0, 1)`.
 * @property clipNorm Maximum L2 sensitivity norm applied to each institution's local prior vector.
 */
@Serializable
data class FederatedAggregationRequest(
    @SerialName(value = "dp_epsilon") @Required val dpEpsilon: kotlin.Double,
    @SerialName(value = "institution_ids") val institutionIds: kotlin.collections.List<kotlin.String>? = null,
    @SerialName(value = "dp_delta") val dpDelta: kotlin.Double? = null,
    @SerialName(value = "clip_norm") val clipNorm: kotlin.Double? = null
)
