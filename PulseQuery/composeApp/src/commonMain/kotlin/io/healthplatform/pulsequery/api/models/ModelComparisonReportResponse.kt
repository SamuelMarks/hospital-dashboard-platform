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
 * Reproducible comparative model evaluation report and chart dataset (`MPAX_PROJECT_PLAN_ADDENDUM.md`).
 * @property scenarioCount Number of benchmark scenarios evaluated across Use Cases 1, 2, and 3.
 * @property models Ranked model comparison entries for reproducible graphing.
 * @property fineTunedMeanCompositePct Mean composite score across JAX/TPU fine-tuned healthcare models.
 * @property outOfBoxMeanCompositePct Mean composite score across out-of-the-box comparator models.
 * @property fineTunedGainPct Absolute percentage-point gain of fine-tuned models over out-of-the-box baselines.
 * @property maxtextTpuSummary Summary of the JAX MaxText TPU training and Keras compendium configuration.
 * @property referenceHospitalFootprint Reference ~700-bed hospital operational footprint and TPU cost estimate.
 * @property kaggleExportReady True indicating non-PHI benchmark and adapter artifacts are ready for open release.
 */
@Serializable(with = ModelComparisonReportResponse.Codec::class)
data class ModelComparisonReportResponse(
    /** Number of benchmark scenarios evaluated across Use Cases 1, 2, and 3. */
    @SerialName(value = "scenario_count") @Required val scenarioCount: kotlin.Int,
    /** Ranked model comparison entries for reproducible graphing. */
    @SerialName(value = "models") @Required val models: kotlin.collections.List<ModelBenchmarkSummaryItem>,
    /** Mean composite score across JAX/TPU fine-tuned healthcare models. */
    @SerialName(value = "fine_tuned_mean_composite_pct") @Required val fineTunedMeanCompositePct: kotlin.Double,
    /** Mean composite score across out-of-the-box comparator models. */
    @SerialName(value = "out_of_box_mean_composite_pct") @Required val outOfBoxMeanCompositePct: kotlin.Double,
    /** Absolute percentage-point gain of fine-tuned models over out-of-the-box baselines. */
    @SerialName(value = "fine_tuned_gain_pct") @Required val fineTunedGainPct: kotlin.Double,
    /** Summary of the JAX MaxText TPU training and Keras compendium configuration. */
    @SerialName(value = "maxtext_tpu_summary") @Required val maxtextTpuSummary: kotlin.String,
    /** Reference ~700-bed hospital operational footprint and TPU cost estimate. */
    @SerialName(value = "reference_hospital_footprint") @Required val referenceHospitalFootprint: TpuOperationalCostEstimate,
    /** True indicating non-PHI benchmark and adapter artifacts are ready for open release. */
    @SerialName(value = "kaggle_export_ready") val kaggleExportReady: kotlin.Boolean? = true
) {
    /** JSON object codec for [ModelComparisonReportResponse] eliminating synthetic constructor bitmask branches. */
    object Codec : JsonObjectSerializer<ModelComparisonReportResponse>(
        "io.healthplatform.pulsequery.api.models.ModelComparisonReportResponse"
    ) {
        /** Serializer for `scenario_count`. */
        private val f0_scenarioCountSer = Int.serializer()
        /** Serializer for `models`. */
        private val f1_modelsSer = ListSerializer(ModelBenchmarkSummaryItem.serializer())
        /** Serializer for `fine_tuned_mean_composite_pct`. */
        private val f2_fineTunedMeanCompositePctSer = Double.serializer()
        /** Serializer for `out_of_box_mean_composite_pct`. */
        private val f3_outOfBoxMeanCompositePctSer = Double.serializer()
        /** Serializer for `fine_tuned_gain_pct`. */
        private val f4_fineTunedGainPctSer = Double.serializer()
        /** Serializer for `maxtext_tpu_summary`. */
        private val f5_maxtextTpuSummarySer = String.serializer()
        /** Serializer for `reference_hospital_footprint`. */
        private val f6_referenceHospitalFootprintSer = TpuOperationalCostEstimate.serializer()
        /** Serializer for `kaggle_export_ready`. */
        private val f7_kaggleExportReadySer = Boolean.serializer().nullable

        /**
         * Decodes a [ModelComparisonReportResponse] instance from [obj] using [json].
         *
         * @param json Active [Json] configuration.
         * @param obj Parsed JSON object payload.
         * @return Decoded [ModelComparisonReportResponse] instance.
         */
        override fun fromJsonObject(json: Json, obj: JsonObject): ModelComparisonReportResponse =
            ModelComparisonReportResponse(
                scenarioCount = obj.reqField(json, "scenario_count", f0_scenarioCountSer),
                models = obj.reqField(json, "models", f1_modelsSer),
                fineTunedMeanCompositePct = obj.reqField(json, "fine_tuned_mean_composite_pct", f2_fineTunedMeanCompositePctSer),
                outOfBoxMeanCompositePct = obj.reqField(json, "out_of_box_mean_composite_pct", f3_outOfBoxMeanCompositePctSer),
                fineTunedGainPct = obj.reqField(json, "fine_tuned_gain_pct", f4_fineTunedGainPctSer),
                maxtextTpuSummary = obj.reqField(json, "maxtext_tpu_summary", f5_maxtextTpuSummarySer),
                referenceHospitalFootprint = obj.reqField(json, "reference_hospital_footprint", f6_referenceHospitalFootprintSer),
                kaggleExportReady = obj.optField(json, "kaggle_export_ready", f7_kaggleExportReadySer, true)
            )

        /**
         * Writes serialized properties of [value] into [writer].
         *
         * @param writer Target [JsonObjectWriter] accumulator.
         * @param value Source [ModelComparisonReportResponse] instance.
         */
        override fun writeFields(writer: JsonObjectWriter, value: ModelComparisonReportResponse) {
            writer.putReq("scenario_count", f0_scenarioCountSer, value.scenarioCount)
            writer.putReq("models", f1_modelsSer, value.models)
            writer.putReq("fine_tuned_mean_composite_pct", f2_fineTunedMeanCompositePctSer, value.fineTunedMeanCompositePct)
            writer.putReq("out_of_box_mean_composite_pct", f3_outOfBoxMeanCompositePctSer, value.outOfBoxMeanCompositePct)
            writer.putReq("fine_tuned_gain_pct", f4_fineTunedGainPctSer, value.fineTunedGainPct)
            writer.putReq("maxtext_tpu_summary", f5_maxtextTpuSummarySer, value.maxtextTpuSummary)
            writer.putReq("reference_hospital_footprint", f6_referenceHospitalFootprintSer, value.referenceHospitalFootprint)
            writer.put("kaggle_export_ready", f7_kaggleExportReadySer, value.kaggleExportReady, true)
        }
    }
}
