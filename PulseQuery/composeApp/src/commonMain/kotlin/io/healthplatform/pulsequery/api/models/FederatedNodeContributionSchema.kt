/**
 * Generated OpenAPI Multiplatform model definitions for PulseQuery.
 */
@file:Suppress(
    "REDUNDANT_CALL_OF_CONVERSION_METHOD",
    "UNNECESSARY_SAFE_CALL",
    "ArrayInDataClass",
    "EnumEntryName",
    "RemoveRedundantQualifierName",
    "UnusedImport",
    "EnumNaming"
)

package io.healthplatform.pulsequery.api.models

import kotlinx.serialization.Required
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Non-PHI parameter contribution summary from a single partner hospital federated node.
 * @property institutionId Partner hospital identifier.
 * @property shortName Concise hospital display name.
 * @property licensedBeds Total licensed inpatient beds weighting the federated average.
 * @property sampleWeight Normalized aggregation weight in (0, 1].
 * @property clippedL2Norm L2 norm of local LOS/seasonal prior vector after DP clipping.
 */
@Serializable
data class FederatedNodeContributionSchema(
    /** Partner hospital identifier. */
    @SerialName(value = "institution_id") @Required val institutionId: kotlin.String,
    /** Concise hospital display name. */
    @SerialName(value = "short_name") @Required val shortName: kotlin.String,
    /** Total licensed inpatient beds weighting the federated average. */
    @SerialName(value = "licensed_beds") @Required val licensedBeds: kotlin.Int,
    /** Normalized aggregation weight in (0, 1]. */
    @SerialName(value = "sample_weight") @Required val sampleWeight: kotlin.Double,
    /** L2 norm of local LOS/seasonal prior vector after DP clipping. */
    @SerialName(value = "clipped_l2_norm") @Required val clippedL2Norm: kotlin.Double
)
