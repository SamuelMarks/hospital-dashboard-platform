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
import kotlinx.serialization.builtins.nullable
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject

/**
 * Payload for updating an existing clinical alert rule with partial attributes.
 * @property unitCategory Updated unit or department category.
 * @property thresholdPercentage Updated trigger percentage.
 * @property severity Updated severity classification.
 * @property isActive Updated active evaluation flag.
 */
@Serializable(with = AlertRuleUpdate.Codec::class)
data class AlertRuleUpdate(
    /** Updated unit or department category. */
    @SerialName(value = "unit_category") val unitCategory: kotlin.String? = null,
    /** Updated trigger percentage. */
    @SerialName(value = "threshold_percentage") val thresholdPercentage: kotlin.Double? = null,
    /** Updated severity classification. */
    @SerialName(value = "severity") val severity: AlertSeverity? = null,
    /** Updated active evaluation flag. */
    @SerialName(value = "is_active") val isActive: kotlin.Boolean? = null
) {
    /** JSON object codec for [AlertRuleUpdate] eliminating synthetic constructor bitmask branches. */
    object Codec : JsonObjectSerializer<AlertRuleUpdate>(
        "io.healthplatform.pulsequery.api.models.AlertRuleUpdate"
    ) {
        /** Serializer for `unit_category`. */
        private val f0_unitCategorySer = String.serializer().nullable
        /** Serializer for `threshold_percentage`. */
        private val f1_thresholdPercentageSer = Double.serializer().nullable
        /** Serializer for `severity`. */
        private val f2_severitySer = AlertSeverity.serializer().nullable
        /** Serializer for `is_active`. */
        private val f3_isActiveSer = Boolean.serializer().nullable

        /**
         * Decodes a [AlertRuleUpdate] instance from [obj] using [json].
         *
         * @param json Active [Json] configuration.
         * @param obj Parsed JSON object payload.
         * @return Decoded [AlertRuleUpdate] instance.
         */
        override fun fromJsonObject(json: Json, obj: JsonObject): AlertRuleUpdate =
            AlertRuleUpdate(
                unitCategory = obj.optField(json, "unit_category", f0_unitCategorySer, null),
                thresholdPercentage = obj.optField(json, "threshold_percentage", f1_thresholdPercentageSer, null),
                severity = obj.optField(json, "severity", f2_severitySer, null),
                isActive = obj.optField(json, "is_active", f3_isActiveSer, null)
            )

        /**
         * Writes serialized properties of [value] into [writer].
         *
         * @param writer Target [JsonObjectWriter] accumulator.
         * @param value Source [AlertRuleUpdate] instance.
         */
        override fun writeFields(writer: JsonObjectWriter, value: AlertRuleUpdate) {
            writer.put("unit_category", f0_unitCategorySer, value.unitCategory, null)
            writer.put("threshold_percentage", f1_thresholdPercentageSer, value.thresholdPercentage, null)
            writer.put("severity", f2_severitySer, value.severity, null)
            writer.put("is_active", f3_isActiveSer, value.isActive, null)
        }
    }
}
