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
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.builtins.nullable
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject

/**
 * Request payload for running a privacy-preserving Federated Learning + Differential Privacy round.
 * @property institutionIds Participating partner hospital IDs (defaults to all enabled nodes when empty).
 * @property dpEpsilon Differential privacy budget epsilon (> 0).
 * @property dpDelta Differential privacy failure probability delta in (0, 1).
 * @property clipNorm Maximum L2 sensitivity norm applied to each institution's local prior vector.
 */
@Serializable(with = FederatedAggregationRequest.Codec::class)
data class FederatedAggregationRequest(
    /** Participating partner hospital IDs (defaults to all enabled nodes when empty). */
    @SerialName(value = "institution_ids") val institutionIds: kotlin.collections.List<kotlin.String>? = null,
    /** Differential privacy budget epsilon (> 0). */
    @SerialName(value = "dp_epsilon") val dpEpsilon: kotlin.Double? = Codec.DEFAULT_DP_EPSILON,
    /** Differential privacy failure probability delta in (0, 1). */
    @SerialName(value = "dp_delta") val dpDelta: kotlin.Double? = Codec.DEFAULT_DP_DELTA,
    /** Maximum L2 sensitivity norm applied to each institution's local prior vector. */
    @SerialName(value = "clip_norm") val clipNorm: kotlin.Double? = Codec.DEFAULT_CLIP_NORM
) {
    /** JSON object codec for [FederatedAggregationRequest] eliminating synthetic constructor bitmask branches. */
    object Codec : JsonObjectSerializer<FederatedAggregationRequest>(
        "io.healthplatform.pulsequery.api.models.FederatedAggregationRequest"
    ) {
        /** Default value for `dp_epsilon`. */
        const val DEFAULT_DP_EPSILON = 2.0
        /** Default value for `dp_delta`. */
        const val DEFAULT_DP_DELTA = 1.0E-5
        /** Default value for `clip_norm`. */
        const val DEFAULT_CLIP_NORM = 8.0
        /** Serializer for `institution_ids`. */
        private val f0_institutionIdsSer = ListSerializer(String.serializer()).nullable
        /** Serializer for `dp_epsilon`. */
        private val f1_dpEpsilonSer = Double.serializer().nullable
        /** Serializer for `dp_delta`. */
        private val f2_dpDeltaSer = Double.serializer().nullable
        /** Serializer for `clip_norm`. */
        private val f3_clipNormSer = Double.serializer().nullable

        /**
         * Decodes a [FederatedAggregationRequest] instance from [obj] using [json].
         *
         * @param json Active [Json] configuration.
         * @param obj Parsed JSON object payload.
         * @return Decoded [FederatedAggregationRequest] instance.
         */
        override fun fromJsonObject(json: Json, obj: JsonObject): FederatedAggregationRequest =
            FederatedAggregationRequest(
                institutionIds = obj.optField(json, "institution_ids", f0_institutionIdsSer, null),
                dpEpsilon = obj.optField(json, "dp_epsilon", f1_dpEpsilonSer, DEFAULT_DP_EPSILON),
                dpDelta = obj.optField(json, "dp_delta", f2_dpDeltaSer, DEFAULT_DP_DELTA),
                clipNorm = obj.optField(json, "clip_norm", f3_clipNormSer, DEFAULT_CLIP_NORM)
            )

        /**
         * Writes serialized properties of [value] into [writer].
         *
         * @param writer Target [JsonObjectWriter] accumulator.
         * @param value Source [FederatedAggregationRequest] instance.
         */
        override fun writeFields(writer: JsonObjectWriter, value: FederatedAggregationRequest) {
            writer.put("institution_ids", f0_institutionIdsSer, value.institutionIds, null)
            writer.put("dp_epsilon", f1_dpEpsilonSer, value.dpEpsilon, DEFAULT_DP_EPSILON)
            writer.put("dp_delta", f2_dpDeltaSer, value.dpDelta, DEFAULT_DP_DELTA)
            writer.put("clip_norm", f3_clipNormSer, value.clipNorm, DEFAULT_CLIP_NORM)
        }
    }
}
