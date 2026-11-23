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
 * JAX Discrete Event Simulation (DES) evaluation summary comparing the user's MPAX solution  against the manual hospital baseline and the expert-attained baseline.
 * @property useCase Evaluated clinical optimization use case.
 * @property overallExpertGapPct Relative optimality gap (%) versus the expert baseline.
 * @property metrics Breakdown of primary clinical and financial evaluation metrics.
 * @property replications Number of vectorized JAX Monte Carlo DES trajectories.
 * @property horizonDays Simulated operational horizon in days.
 * @property propensityLosImpact Propensity-matched LOS estimate (for Use Case 1).
 * @property postopMeanToMedianRatio Post-op admission tail ratio (for Use Case 2).
 */
@Serializable(with = DesEvaluationSummary.Codec::class)
data class DesEvaluationSummary(
    /** Evaluated clinical optimization use case. */
    @SerialName(value = "use_case") @Required val useCase: OptimizationUseCase,
    /** Relative optimality gap (%) versus the expert baseline. */
    @SerialName(value = "overall_expert_gap_pct") @Required val overallExpertGapPct: kotlin.Double,
    /** Breakdown of primary clinical and financial evaluation metrics. */
    @SerialName(value = "metrics") @Required val metrics: kotlin.collections.List<ExpertBaselineMetricItem>,
    /** Number of vectorized JAX Monte Carlo DES trajectories. */
    @SerialName(value = "replications") val replications: kotlin.Int? = Codec.DEFAULT_REPLICATIONS,
    /** Simulated operational horizon in days. */
    @SerialName(value = "horizon_days") val horizonDays: kotlin.Int? = Codec.DEFAULT_HORIZON_DAYS,
    /** Propensity-matched LOS estimate (for Use Case 1). */
    @SerialName(value = "propensity_los_impact") val propensityLosImpact: PropensityLosImpactSchema? = null,
    /** Post-op admission tail ratio (for Use Case 2). */
    @SerialName(value = "postop_mean_to_median_ratio") val postopMeanToMedianRatio: kotlin.Double? = null
) {
    /** JSON object codec for [DesEvaluationSummary] eliminating synthetic constructor bitmask branches. */
    object Codec : JsonObjectSerializer<DesEvaluationSummary>(
        "io.healthplatform.pulsequery.api.models.DesEvaluationSummary"
    ) {
        /** Default value for `replications`. */
        const val DEFAULT_REPLICATIONS = 128
        /** Default value for `horizon_days`. */
        const val DEFAULT_HORIZON_DAYS = 180
        /** Serializer for `use_case`. */
        private val f0_useCaseSer = OptimizationUseCase.serializer()
        /** Serializer for `overall_expert_gap_pct`. */
        private val f1_overallExpertGapPctSer = Double.serializer()
        /** Serializer for `metrics`. */
        private val f2_metricsSer = ListSerializer(ExpertBaselineMetricItem.serializer())
        /** Serializer for `replications`. */
        private val f3_replicationsSer = Int.serializer().nullable
        /** Serializer for `horizon_days`. */
        private val f4_horizonDaysSer = Int.serializer().nullable
        /** Serializer for `propensity_los_impact`. */
        private val f5_propensityLosImpactSer = PropensityLosImpactSchema.serializer().nullable
        /** Serializer for `postop_mean_to_median_ratio`. */
        private val f6_postopMeanToMedianRatioSer = Double.serializer().nullable

        /**
         * Decodes a [DesEvaluationSummary] instance from [obj] using [json].
         *
         * @param json Active [Json] configuration.
         * @param obj Parsed JSON object payload.
         * @return Decoded [DesEvaluationSummary] instance.
         */
        override fun fromJsonObject(json: Json, obj: JsonObject): DesEvaluationSummary =
            DesEvaluationSummary(
                useCase = obj.reqField(json, "use_case", f0_useCaseSer),
                overallExpertGapPct = obj.reqField(json, "overall_expert_gap_pct", f1_overallExpertGapPctSer),
                metrics = obj.reqField(json, "metrics", f2_metricsSer),
                replications = obj.optField(json, "replications", f3_replicationsSer, DEFAULT_REPLICATIONS),
                horizonDays = obj.optField(json, "horizon_days", f4_horizonDaysSer, DEFAULT_HORIZON_DAYS),
                propensityLosImpact = obj.optField(json, "propensity_los_impact", f5_propensityLosImpactSer, null),
                postopMeanToMedianRatio = obj.optField(json, "postop_mean_to_median_ratio", f6_postopMeanToMedianRatioSer, null)
            )

        /**
         * Writes serialized properties of [value] into [writer].
         *
         * @param writer Target [JsonObjectWriter] accumulator.
         * @param value Source [DesEvaluationSummary] instance.
         */
        override fun writeFields(writer: JsonObjectWriter, value: DesEvaluationSummary) {
            writer.putReq("use_case", f0_useCaseSer, value.useCase)
            writer.putReq("overall_expert_gap_pct", f1_overallExpertGapPctSer, value.overallExpertGapPct)
            writer.putReq("metrics", f2_metricsSer, value.metrics)
            writer.put("replications", f3_replicationsSer, value.replications, DEFAULT_REPLICATIONS)
            writer.put("horizon_days", f4_horizonDaysSer, value.horizonDays, DEFAULT_HORIZON_DAYS)
            writer.put("propensity_los_impact", f5_propensityLosImpactSer, value.propensityLosImpact, null)
            writer.put("postop_mean_to_median_ratio", f6_postopMeanToMedianRatioSer, value.postopMeanToMedianRatio, null)
        }
    }
}
