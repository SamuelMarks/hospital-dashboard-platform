/**
 * Generated OpenAPI model for privacy-preserving Federated Averaging responses.
 */
package io.healthplatform.pulsequery.api.models

import kotlinx.serialization.Required
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Result of privacy-preserving multi-institutional Federated Averaging (`FedAvg` + Gaussian DP).
 *
 * @property participatingInstitutions Partner hospital IDs included in the aggregation round.
 * @property totalHospitalBedsCovered Sum of licensed inpatient beds across participating institutions.
 * @property dpEpsilon Applied Differential Privacy epsilon budget.
 * @property dpDelta Applied Differential Privacy delta bound.
 * @property noiseSigma Calibrated Gaussian mechanism standard deviation.
 * @property aggregatedLosPriorsDays Consensus post-op/inpatient LOS priors (days).
 * @property aggregatedSeasonalMultipliers Consensus Winter/Spring-Fall/Summer multipliers.
 * @property nodeContributions Per-institution weight and norm diagnostics.
 * @property zeroPhiVerified Guaranteed True because only aggregate operational priors are exchanged.
 */
@Serializable
data class FederatedAggregationResponse(
    @SerialName(value = "participating_institutions") @Required val participatingInstitutions: kotlin.collections.List<kotlin.String>,
    @SerialName(value = "total_hospital_beds_covered") @Required val totalHospitalBedsCovered: kotlin.Int,
    @SerialName(value = "dp_epsilon") @Required val dpEpsilon: kotlin.Double,
    @SerialName(value = "dp_delta") @Required val dpDelta: kotlin.Double,
    @SerialName(value = "noise_sigma") @Required val noiseSigma: kotlin.Double,
    @SerialName(value = "aggregated_los_priors_days") @Required val aggregatedLosPriorsDays: kotlin.collections.List<kotlin.Double>,
    @SerialName(value = "aggregated_seasonal_multipliers") @Required val aggregatedSeasonalMultipliers: kotlin.collections.List<kotlin.Double>,
    @SerialName(value = "node_contributions") @Required val nodeContributions: kotlin.collections.List<FederatedNodeContributionSchema>,
    @SerialName(value = "zero_phi_verified") val zeroPhiVerified: kotlin.Boolean? = true
)
