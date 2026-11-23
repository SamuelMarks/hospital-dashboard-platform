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
import kotlin.time.Instant

/**
 * Response model representing a persisted clinical alert rule.
 * @property unitCategory Target hospital unit or department category.
 * @property thresholdPercentage Bed occupancy trigger percentage (1.0-100.0).
 * @property id Unique database UUID of the alert rule.
 * @property createdAt UTC timestamp when the alert rule was registered.
 * @property severity Alert severity classification.
 * @property isActive Whether the alert rule is actively evaluated.
 */
@Serializable(with = AlertRuleResponse.Codec::class)
data class AlertRuleResponse(
    /** Target hospital unit or department category. */
    @SerialName(value = "unit_category") @Required val unitCategory: kotlin.String,
    /** Bed occupancy trigger percentage (1.0-100.0). */
    @SerialName(value = "threshold_percentage") @Required val thresholdPercentage: kotlin.Double,
    /** Unique database UUID of the alert rule. */
    @SerialName(value = "id") @Required val id: kotlin.String,
    /** UTC timestamp when the alert rule was registered. */
    @SerialName(value = "created_at") @Required val createdAt: kotlin.time.Instant,
    /** Alert severity classification. */
    @SerialName(value = "severity") val severity: AlertSeverity? = null,
    /** Whether the alert rule is actively evaluated. */
    @SerialName(value = "is_active") val isActive: kotlin.Boolean? = true
) {
    /** JSON object codec for [AlertRuleResponse] eliminating synthetic constructor bitmask branches. */
    @OptIn(kotlin.time.ExperimentalTime::class)
    object Codec : JsonObjectSerializer<AlertRuleResponse>(
        "io.healthplatform.pulsequery.api.models.AlertRuleResponse"
    ) {
        /** Serializer for `unit_category`. */
        private val f0_unitCategorySer = String.serializer()
        /** Serializer for `threshold_percentage`. */
        private val f1_thresholdPercentageSer = Double.serializer()
        /** Serializer for `id`. */
        private val f2_idSer = String.serializer()
        /** Serializer for `created_at`. */
        private val f3_createdAtSer = Instant.serializer()
        /** Serializer for `severity`. */
        private val f4_severitySer = AlertSeverity.serializer().nullable
        /** Serializer for `is_active`. */
        private val f5_isActiveSer = Boolean.serializer().nullable

        /**
         * Decodes a [AlertRuleResponse] instance from [obj] using [json].
         *
         * @param json Active [Json] configuration.
         * @param obj Parsed JSON object payload.
         * @return Decoded [AlertRuleResponse] instance.
         */
        override fun fromJsonObject(json: Json, obj: JsonObject): AlertRuleResponse =
            AlertRuleResponse(
                unitCategory = obj.reqField(json, "unit_category", f0_unitCategorySer),
                thresholdPercentage = obj.reqField(json, "threshold_percentage", f1_thresholdPercentageSer),
                id = obj.reqField(json, "id", f2_idSer),
                createdAt = obj.reqField(json, "created_at", f3_createdAtSer),
                severity = obj.optField(json, "severity", f4_severitySer, null),
                isActive = obj.optField(json, "is_active", f5_isActiveSer, true)
            )

        /**
         * Writes serialized properties of [value] into [writer].
         *
         * @param writer Target [JsonObjectWriter] accumulator.
         * @param value Source [AlertRuleResponse] instance.
         */
        override fun writeFields(writer: JsonObjectWriter, value: AlertRuleResponse) {
            writer.putReq("unit_category", f0_unitCategorySer, value.unitCategory)
            writer.putReq("threshold_percentage", f1_thresholdPercentageSer, value.thresholdPercentage)
            writer.putReq("id", f2_idSer, value.id)
            writer.putReq("created_at", f3_createdAtSer, value.createdAt)
            writer.put("severity", f4_severitySer, value.severity, null)
            writer.put("is_active", f5_isActiveSer, value.isActive, true)
        }
    }
}
