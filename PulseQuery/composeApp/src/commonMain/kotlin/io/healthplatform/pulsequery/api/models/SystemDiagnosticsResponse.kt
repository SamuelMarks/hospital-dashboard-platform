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
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject

/**
 * Schema for comprehensive system diagnostics and troubleshooting guides.
 * @property health Current system health summary.
 * @property environmentChecks Strongly typed runtime environment diagnostic checks.
 * @property troubleshootingGuides Curated troubleshooting steps.
 */
@Serializable(with = SystemDiagnosticsResponse.Codec::class)
data class SystemDiagnosticsResponse(
    /** Current system health summary. */
    @SerialName(value = "health") @Required val health: SystemHealthResponse,
    /** Strongly typed runtime environment diagnostic checks. */
    @SerialName(value = "environment_checks") val environmentChecks: EnvironmentChecksSchema? = null,
    /** Curated troubleshooting steps. */
    @SerialName(value = "troubleshooting_guides") val troubleshootingGuides: kotlin.collections.List<TroubleshootingStep>? = null
) {
    /** JSON object codec for [SystemDiagnosticsResponse] eliminating synthetic constructor bitmask branches. */
    object Codec : JsonObjectSerializer<SystemDiagnosticsResponse>(
        "io.healthplatform.pulsequery.api.models.SystemDiagnosticsResponse"
    ) {
        /** Serializer for `health`. */
        private val f0_healthSer = SystemHealthResponse.serializer()
        /** Serializer for `environment_checks`. */
        private val f1_environmentChecksSer = EnvironmentChecksSchema.serializer().nullable
        /** Serializer for `troubleshooting_guides`. */
        private val f2_troubleshootingGuidesSer = ListSerializer(TroubleshootingStep.serializer()).nullable

        /**
         * Decodes a [SystemDiagnosticsResponse] instance from [obj] using [json].
         *
         * @param json Active [Json] configuration.
         * @param obj Parsed JSON object payload.
         * @return Decoded [SystemDiagnosticsResponse] instance.
         */
        override fun fromJsonObject(json: Json, obj: JsonObject): SystemDiagnosticsResponse =
            SystemDiagnosticsResponse(
                health = obj.reqField(json, "health", f0_healthSer),
                environmentChecks = obj.optField(json, "environment_checks", f1_environmentChecksSer, null),
                troubleshootingGuides = obj.optField(json, "troubleshooting_guides", f2_troubleshootingGuidesSer, null)
            )

        /**
         * Writes serialized properties of [value] into [writer].
         *
         * @param writer Target [JsonObjectWriter] accumulator.
         * @param value Source [SystemDiagnosticsResponse] instance.
         */
        override fun writeFields(writer: JsonObjectWriter, value: SystemDiagnosticsResponse) {
            writer.putReq("health", f0_healthSer, value.health)
            writer.put("environment_checks", f1_environmentChecksSer, value.environmentChecks, null)
            writer.put("troubleshooting_guides", f2_troubleshootingGuidesSer, value.troubleshootingGuides, null)
        }
    }
}
