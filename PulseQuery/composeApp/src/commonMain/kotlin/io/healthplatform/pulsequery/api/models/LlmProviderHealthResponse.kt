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
 * Live connection probe result for a single LLM provider/model.
 * @property provider Provider slug ('ollama', 'gemini', 'gemma4sql', 'openai').
 * @property modelId Probed model identifier.
 * @property displayName Friendly UI display label for the model.
 * @property processorType Processor classification category.
 * @property isLocal True if hosted on a local runtime.
 * @property status Connection health status.
 * @property latencyMs Round-trip probe latency in milliseconds.
 * @property message Human-readable connection status summary.
 * @property errorCode Canonical `ErrorCode` string if probe failed.
 * @property remediation Recommended fix command or configuration guidance.
 * @property checkedAt UTC timestamp when the health probe completed.
 */
@Serializable(with = LlmProviderHealthResponse.Codec::class)
data class LlmProviderHealthResponse(
    /** Provider slug ('ollama', 'gemini', 'gemma4sql', 'openai'). */
    @SerialName(value = "provider") @Required val provider: kotlin.String,
    /** Probed model identifier. */
    @SerialName(value = "model_id") @Required val modelId: kotlin.String,
    /** Friendly UI display label for the model. */
    @SerialName(value = "display_name") @Required val displayName: kotlin.String,
    /** Processor classification category. */
    @SerialName(value = "processor_type") val processorType: ProcessorType? = null,
    /** True if hosted on a local runtime. */
    @SerialName(value = "is_local") val isLocal: kotlin.Boolean? = false,
    /** Connection health status. */
    @SerialName(value = "status") val status: LlmConnectionStatus? = null,
    /** Round-trip probe latency in milliseconds. */
    @SerialName(value = "latency_ms") val latencyMs: kotlin.Double? = null,
    /** Human-readable connection status summary. */
    @SerialName(value = "message") val message: kotlin.String? = "Connection healthy",
    /** Canonical `ErrorCode` string if probe failed. */
    @SerialName(value = "error_code") val errorCode: kotlin.String? = null,
    /** Recommended fix command or configuration guidance. */
    @SerialName(value = "remediation") val remediation: kotlin.String? = null,
    /** UTC timestamp when the health probe completed. */
    @SerialName(value = "checked_at") val checkedAt: kotlin.time.Instant? = null
) {
    /** JSON object codec for [LlmProviderHealthResponse] eliminating synthetic constructor bitmask branches. */
    @OptIn(kotlin.time.ExperimentalTime::class)
    object Codec : JsonObjectSerializer<LlmProviderHealthResponse>(
        "io.healthplatform.pulsequery.api.models.LlmProviderHealthResponse"
    ) {
        /** Serializer for `provider`. */
        private val f0_providerSer = String.serializer()
        /** Serializer for `model_id`. */
        private val f1_modelIdSer = String.serializer()
        /** Serializer for `display_name`. */
        private val f2_displayNameSer = String.serializer()
        /** Serializer for `processor_type`. */
        private val f3_processorTypeSer = ProcessorType.serializer().nullable
        /** Serializer for `is_local`. */
        private val f4_isLocalSer = Boolean.serializer().nullable
        /** Serializer for `status`. */
        private val f5_statusSer = LlmConnectionStatus.serializer().nullable
        /** Serializer for `latency_ms`. */
        private val f6_latencyMsSer = Double.serializer().nullable
        /** Serializer for `message`. */
        private val f7_messageSer = String.serializer().nullable
        /** Serializer for `error_code`. */
        private val f8_errorCodeSer = String.serializer().nullable
        /** Serializer for `remediation`. */
        private val f9_remediationSer = String.serializer().nullable
        /** Serializer for `checked_at`. */
        private val f10_checkedAtSer = Instant.serializer().nullable

        /**
         * Decodes a [LlmProviderHealthResponse] instance from [obj] using [json].
         *
         * @param json Active [Json] configuration.
         * @param obj Parsed JSON object payload.
         * @return Decoded [LlmProviderHealthResponse] instance.
         */
        override fun fromJsonObject(json: Json, obj: JsonObject): LlmProviderHealthResponse =
            LlmProviderHealthResponse(
                provider = obj.reqField(json, "provider", f0_providerSer),
                modelId = obj.reqField(json, "model_id", f1_modelIdSer),
                displayName = obj.reqField(json, "display_name", f2_displayNameSer),
                processorType = obj.optField(json, "processor_type", f3_processorTypeSer, null),
                isLocal = obj.optField(json, "is_local", f4_isLocalSer, false),
                status = obj.optField(json, "status", f5_statusSer, null),
                latencyMs = obj.optField(json, "latency_ms", f6_latencyMsSer, null),
                message = obj.optField(json, "message", f7_messageSer, "Connection healthy"),
                errorCode = obj.optField(json, "error_code", f8_errorCodeSer, null),
                remediation = obj.optField(json, "remediation", f9_remediationSer, null),
                checkedAt = obj.optField(json, "checked_at", f10_checkedAtSer, null)
            )

        /**
         * Writes serialized properties of [value] into [writer].
         *
         * @param writer Target [JsonObjectWriter] accumulator.
         * @param value Source [LlmProviderHealthResponse] instance.
         */
        override fun writeFields(writer: JsonObjectWriter, value: LlmProviderHealthResponse) {
            writer.putReq("provider", f0_providerSer, value.provider)
            writer.putReq("model_id", f1_modelIdSer, value.modelId)
            writer.putReq("display_name", f2_displayNameSer, value.displayName)
            writer.put("processor_type", f3_processorTypeSer, value.processorType, null)
            writer.put("is_local", f4_isLocalSer, value.isLocal, false)
            writer.put("status", f5_statusSer, value.status, null)
            writer.put("latency_ms", f6_latencyMsSer, value.latencyMs, null)
            writer.put("message", f7_messageSer, value.message, "Connection healthy")
            writer.put("error_code", f8_errorCodeSer, value.errorCode, null)
            writer.put("remediation", f9_remediationSer, value.remediation, null)
            writer.put("checked_at", f10_checkedAtSer, value.checkedAt, null)
        }
    }
}
