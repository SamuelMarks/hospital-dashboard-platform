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

import io.healthplatform.pulsequery.api.infrastructure.JsonObjectSerializer
import io.healthplatform.pulsequery.api.infrastructure.JsonObjectWriter
import io.healthplatform.pulsequery.api.infrastructure.optField
import io.healthplatform.pulsequery.api.infrastructure.reqField
import kotlinx.serialization.Required
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.builtins.nullable
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject

/**
 * Result of privacy-preserving multi-institutional Federated Averaging (`FedAvg` + Gaussian DP).
 * @property participatingInstitutions Partner hospital IDs included in the aggregation round.
 * @property totalHospitalBedsCovered Sum of licensed inpatient beds across participating institutions.
 * @property dpEpsilon Applied Differential Privacy epsilon budget.
 * @property dpDelta Applied Differential Privacy delta bound.
 * @property noiseSigma Calibrated Gaussian mechanism standard deviation applied to aggregated priors.
 * @property aggregatedLosPriorsDays Privacy-preserving consensus post-op/inpatient LOS priors in days.
 * @property aggregatedSeasonalMultipliers Consensus Winter/Spring-Fall/Summer seasonal demand multipliers.
 * @property nodeContributions Per-institution aggregation weights and clipped L2 norm diagnostics.
 * @property zeroPhiVerified True verifying that only non-PHI aggregate operational priors were exchanged.
 */
@Serializable(with = FederatedAggregationResponse.Codec::class)
data class FederatedAggregationResponse(
    /** Partner hospital IDs included in the aggregation round. */
    @SerialName(value = "participating_institutions") @Required val participatingInstitutions: kotlin.collections.List<kotlin.String>,
    /** Sum of licensed inpatient beds across participating institutions. */
    @SerialName(value = "total_hospital_beds_covered") @Required val totalHospitalBedsCovered: kotlin.Int,
    /** Applied Differential Privacy epsilon budget. */
    @SerialName(value = "dp_epsilon") @Required val dpEpsilon: kotlin.Double,
    /** Applied Differential Privacy delta bound. */
    @SerialName(value = "dp_delta") @Required val dpDelta: kotlin.Double,
    /** Calibrated Gaussian mechanism standard deviation applied to aggregated priors. */
    @SerialName(value = "noise_sigma") @Required val noiseSigma: kotlin.Double,
    /** Privacy-preserving consensus post-op/inpatient LOS priors in days. */
    @SerialName(value = "aggregated_los_priors_days") @Required val aggregatedLosPriorsDays: kotlin.collections.List<kotlin.Double>,
    /** Consensus Winter/Spring-Fall/Summer seasonal demand multipliers. */
    @SerialName(value = "aggregated_seasonal_multipliers") @Required val aggregatedSeasonalMultipliers: kotlin.collections.List<kotlin.Double>,
    /** Per-institution aggregation weights and clipped L2 norm diagnostics. */
    @SerialName(value = "node_contributions") @Required val nodeContributions: kotlin.collections.List<FederatedNodeContributionSchema>,
    /** True verifying that only non-PHI aggregate operational priors were exchanged. */
    @SerialName(value = "zero_phi_verified") val zeroPhiVerified: kotlin.Boolean? = true
) {
    /** JSON object codec for [FederatedAggregationResponse] eliminating synthetic constructor bitmask branches. */
    object Codec : JsonObjectSerializer<FederatedAggregationResponse>(
        "io.healthplatform.pulsequery.api.models.FederatedAggregationResponse"
    ) {
        /** Serializer for `participating_institutions`. */
        private val f0_participatingInstitutionsSer = ListSerializer(String.serializer())
        /** Serializer for `total_hospital_beds_covered`. */
        private val f1_totalHospitalBedsCoveredSer = Int.serializer()
        /** Serializer for `dp_epsilon`. */
        private val f2_dpEpsilonSer = Double.serializer()
        /** Serializer for `dp_delta`. */
        private val f3_dpDeltaSer = Double.serializer()
        /** Serializer for `noise_sigma`. */
        private val f4_noiseSigmaSer = Double.serializer()
        /** Serializer for `aggregated_los_priors_days`. */
        private val f5_aggregatedLosPriorsDaysSer = ListSerializer(Double.serializer())
        /** Serializer for `aggregated_seasonal_multipliers`. */
        private val f6_aggregatedSeasonalMultipliersSer = ListSerializer(Double.serializer())
        /** Serializer for `node_contributions`. */
        private val f7_nodeContributionsSer = ListSerializer(FederatedNodeContributionSchema.serializer())
        /** Serializer for `zero_phi_verified`. */
        private val f8_zeroPhiVerifiedSer = Boolean.serializer().nullable

        /**
         * Decodes a [FederatedAggregationResponse] instance from [obj] using [json].
         *
         * @param json Active [Json] configuration.
         * @param obj Parsed JSON object payload.
         * @return Decoded [FederatedAggregationResponse] instance.
         */
        override fun fromJsonObject(json: Json, obj: JsonObject): FederatedAggregationResponse =
            FederatedAggregationResponse(
                participatingInstitutions = obj.reqField(json, "participating_institutions", f0_participatingInstitutionsSer),
                totalHospitalBedsCovered = obj.reqField(json, "total_hospital_beds_covered", f1_totalHospitalBedsCoveredSer),
                dpEpsilon = obj.reqField(json, "dp_epsilon", f2_dpEpsilonSer),
                dpDelta = obj.reqField(json, "dp_delta", f3_dpDeltaSer),
                noiseSigma = obj.reqField(json, "noise_sigma", f4_noiseSigmaSer),
                aggregatedLosPriorsDays = obj.reqField(json, "aggregated_los_priors_days", f5_aggregatedLosPriorsDaysSer),
                aggregatedSeasonalMultipliers = obj.reqField(json, "aggregated_seasonal_multipliers", f6_aggregatedSeasonalMultipliersSer),
                nodeContributions = obj.reqField(json, "node_contributions", f7_nodeContributionsSer),
                zeroPhiVerified = obj.optField(json, "zero_phi_verified", f8_zeroPhiVerifiedSer, true)
            )

        /**
         * Writes serialized properties of [value] into [writer].
         *
         * @param writer Target [JsonObjectWriter] accumulator.
         * @param value Source [FederatedAggregationResponse] instance.
         */
        override fun writeFields(writer: JsonObjectWriter, value: FederatedAggregationResponse) {
            writer.putReq("participating_institutions", f0_participatingInstitutionsSer, value.participatingInstitutions)
            writer.putReq("total_hospital_beds_covered", f1_totalHospitalBedsCoveredSer, value.totalHospitalBedsCovered)
            writer.putReq("dp_epsilon", f2_dpEpsilonSer, value.dpEpsilon)
            writer.putReq("dp_delta", f3_dpDeltaSer, value.dpDelta)
            writer.putReq("noise_sigma", f4_noiseSigmaSer, value.noiseSigma)
            writer.putReq("aggregated_los_priors_days", f5_aggregatedLosPriorsDaysSer, value.aggregatedLosPriorsDays)
            writer.putReq("aggregated_seasonal_multipliers", f6_aggregatedSeasonalMultipliersSer, value.aggregatedSeasonalMultipliers)
            writer.putReq("node_contributions", f7_nodeContributionsSer, value.nodeContributions)
            writer.put("zero_phi_verified", f8_zeroPhiVerifiedSer, value.zeroPhiVerified, true)
        }
    }
}
