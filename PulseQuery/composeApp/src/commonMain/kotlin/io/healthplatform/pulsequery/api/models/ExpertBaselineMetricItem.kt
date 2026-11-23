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
import kotlinx.serialization.builtins.nullable
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject

/**
 * Quantitative comparison of a single operational KPI across Manual Historical,  Expert-Attained Baseline (Gurobi/MPAX reference), and User + LLM MPAX Policy.
 * @property metricKey Machine-readable operational KPI key.
 * @property label Human-readable metric label.
 * @property unitLabel Measurement unit (e.g., 'patient-days', '$/patient-day').
 * @property manualHistoricalValue Value under historical unoptimized hospital operations.
 * @property expertBaselineValue Value attained by the expert optimization baseline.
 * @property llmMpaxValue Value attained by the user's LLM + JAX/MPAX policy.
 * @property improvementVsManualPct Percentage improvement of llm_mpax_value over manual_historical_value.
 * @property expertAttainmentPct Percentage of the expert baseline improvement captured by the user's policy.
 * @property lowerIsBetter True if lower values represent better clinical or operational performance.
 */
@Serializable(with = ExpertBaselineMetricItem.Codec::class)
data class ExpertBaselineMetricItem(
    /** Machine-readable operational KPI key. */
    @SerialName(value = "metric_key") @Required val metricKey: kotlin.String,
    /** Human-readable metric label. */
    @SerialName(value = "label") @Required val label: kotlin.String,
    /** Measurement unit (e.g., 'patient-days', '$/patient-day'). */
    @SerialName(value = "unit_label") @Required val unitLabel: kotlin.String,
    /** Value under historical unoptimized hospital operations. */
    @SerialName(value = "manual_historical_value") @Required val manualHistoricalValue: kotlin.Double,
    /** Value attained by the expert optimization baseline. */
    @SerialName(value = "expert_baseline_value") @Required val expertBaselineValue: kotlin.Double,
    /** Value attained by the user's LLM + JAX/MPAX policy. */
    @SerialName(value = "llm_mpax_value") @Required val llmMpaxValue: kotlin.Double,
    /** Percentage improvement of llm_mpax_value over manual_historical_value. */
    @SerialName(value = "improvement_vs_manual_pct") @Required val improvementVsManualPct: kotlin.Double,
    /** Percentage of the expert baseline improvement captured by the user's policy. */
    @SerialName(value = "expert_attainment_pct") @Required val expertAttainmentPct: kotlin.Double,
    /** True if lower values represent better clinical or operational performance. */
    @SerialName(value = "lower_is_better") val lowerIsBetter: kotlin.Boolean? = true
) {
    /** JSON object codec for [ExpertBaselineMetricItem] eliminating synthetic constructor bitmask branches. */
    object Codec : JsonObjectSerializer<ExpertBaselineMetricItem>(
        "io.healthplatform.pulsequery.api.models.ExpertBaselineMetricItem"
    ) {
        /** Serializer for `metric_key`. */
        private val f0_metricKeySer = String.serializer()
        /** Serializer for `label`. */
        private val f1_labelSer = String.serializer()
        /** Serializer for `unit_label`. */
        private val f2_unitLabelSer = String.serializer()
        /** Serializer for `manual_historical_value`. */
        private val f3_manualHistoricalValueSer = Double.serializer()
        /** Serializer for `expert_baseline_value`. */
        private val f4_expertBaselineValueSer = Double.serializer()
        /** Serializer for `llm_mpax_value`. */
        private val f5_llmMpaxValueSer = Double.serializer()
        /** Serializer for `improvement_vs_manual_pct`. */
        private val f6_improvementVsManualPctSer = Double.serializer()
        /** Serializer for `expert_attainment_pct`. */
        private val f7_expertAttainmentPctSer = Double.serializer()
        /** Serializer for `lower_is_better`. */
        private val f8_lowerIsBetterSer = Boolean.serializer().nullable

        /**
         * Decodes a [ExpertBaselineMetricItem] instance from [obj] using [json].
         *
         * @param json Active [Json] configuration.
         * @param obj Parsed JSON object payload.
         * @return Decoded [ExpertBaselineMetricItem] instance.
         */
        override fun fromJsonObject(json: Json, obj: JsonObject): ExpertBaselineMetricItem =
            ExpertBaselineMetricItem(
                metricKey = obj.reqField(json, "metric_key", f0_metricKeySer),
                label = obj.reqField(json, "label", f1_labelSer),
                unitLabel = obj.reqField(json, "unit_label", f2_unitLabelSer),
                manualHistoricalValue = obj.reqField(json, "manual_historical_value", f3_manualHistoricalValueSer),
                expertBaselineValue = obj.reqField(json, "expert_baseline_value", f4_expertBaselineValueSer),
                llmMpaxValue = obj.reqField(json, "llm_mpax_value", f5_llmMpaxValueSer),
                improvementVsManualPct = obj.reqField(json, "improvement_vs_manual_pct", f6_improvementVsManualPctSer),
                expertAttainmentPct = obj.reqField(json, "expert_attainment_pct", f7_expertAttainmentPctSer),
                lowerIsBetter = obj.optField(json, "lower_is_better", f8_lowerIsBetterSer, true)
            )

        /**
         * Writes serialized properties of [value] into [writer].
         *
         * @param writer Target [JsonObjectWriter] accumulator.
         * @param value Source [ExpertBaselineMetricItem] instance.
         */
        override fun writeFields(writer: JsonObjectWriter, value: ExpertBaselineMetricItem) {
            writer.putReq("metric_key", f0_metricKeySer, value.metricKey)
            writer.putReq("label", f1_labelSer, value.label)
            writer.putReq("unit_label", f2_unitLabelSer, value.unitLabel)
            writer.putReq("manual_historical_value", f3_manualHistoricalValueSer, value.manualHistoricalValue)
            writer.putReq("expert_baseline_value", f4_expertBaselineValueSer, value.expertBaselineValue)
            writer.putReq("llm_mpax_value", f5_llmMpaxValueSer, value.llmMpaxValue)
            writer.putReq("improvement_vs_manual_pct", f6_improvementVsManualPctSer, value.improvementVsManualPct)
            writer.putReq("expert_attainment_pct", f7_expertAttainmentPctSer, value.expertAttainmentPct)
            writer.put("lower_is_better", f8_lowerIsBetterSer, value.lowerIsBetter, true)
        }
    }
}
