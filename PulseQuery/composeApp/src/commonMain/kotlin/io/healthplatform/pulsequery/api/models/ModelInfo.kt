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
 * Information about a configured LLM or SQL processor in the platform.
 * @property id Unique processor identifier (e.g. 'SQL', 'ollama/llama3', 'openai/gpt-4o').
 * @property name Human-readable display label (e.g. 'SQL [no model]', 'GPT-4o').
 * @property provider Provider slug ('sql', 'ollama', 'openai', 'gemini', 'gemma4sql').
 * @property isLocal True if the processor executes locally without external cloud calls.
 * @property processorType High-level processor category ('SQL', 'OLLAMA', 'ANY_LLM', 'GEMMA_4_SQL', or 'GEMINI').
 * @property status Current connection health status of the model or provider.
 * @property latencyMs Last measured probe or generation latency in milliseconds.
 * @property errorMessage Diagnostic error message when status is unhealthy.
 * @property remediation Actionable remediation advice when status is unhealthy.
 * @property supportsSqlGeneration True if the processor translates natural-language prompts into SQL.
 * @property supportsStreaming True if the processor supports incremental SSE token streaming.
 * @property backendEngine Underlying execution engine (e.g. `'duckdb'`, `'mlx'`, `'jax'`, `'any-llm'`).
 */
@Serializable(with = ModelInfo.Codec::class)
data class ModelInfo(
    /** Unique processor identifier (e.g. 'SQL', 'ollama/llama3', 'openai/gpt-4o'). */
    @SerialName(value = "id") @Required val id: kotlin.String,
    /** Human-readable display label (e.g. 'SQL [no model]', 'GPT-4o'). */
    @SerialName(value = "name") @Required val name: kotlin.String,
    /** Provider slug ('sql', 'ollama', 'openai', 'gemini', 'gemma4sql'). */
    @SerialName(value = "provider") @Required val provider: kotlin.String,
    /** True if the processor executes locally without external cloud calls. */
    @SerialName(value = "is_local") @Required val isLocal: kotlin.Boolean,
    /** High-level processor category ('SQL', 'OLLAMA', 'ANY_LLM', 'GEMMA_4_SQL', or 'GEMINI'). */
    @SerialName(value = "processor_type") val processorType: ProcessorType? = null,
    /** Current connection health status of the model or provider. */
    @SerialName(value = "status") val status: LlmConnectionStatus? = null,
    /** Last measured probe or generation latency in milliseconds. */
    @SerialName(value = "latency_ms") val latencyMs: kotlin.Double? = null,
    /** Diagnostic error message when status is unhealthy. */
    @SerialName(value = "error_message") val errorMessage: kotlin.String? = null,
    /** Actionable remediation advice when status is unhealthy. */
    @SerialName(value = "remediation") val remediation: kotlin.String? = null,
    /** True if the processor translates natural-language prompts into SQL. */
    @SerialName(value = "supports_sql_generation") val supportsSqlGeneration: kotlin.Boolean? = true,
    /** True if the processor supports incremental SSE token streaming. */
    @SerialName(value = "supports_streaming") val supportsStreaming: kotlin.Boolean? = true,
    /** Underlying execution engine (e.g. `'duckdb'`, `'mlx'`, `'jax'`, `'any-llm'`). */
    @SerialName(value = "backend_engine") val backendEngine: kotlin.String? = null
) {
    /** JSON object codec for [ModelInfo] eliminating synthetic constructor bitmask branches. */
    object Codec : JsonObjectSerializer<ModelInfo>(
        "io.healthplatform.pulsequery.api.models.ModelInfo"
    ) {
        /** Serializer for `id`. */
        private val f0_idSer = String.serializer()
        /** Serializer for `name`. */
        private val f1_nameSer = String.serializer()
        /** Serializer for `provider`. */
        private val f2_providerSer = String.serializer()
        /** Serializer for `is_local`. */
        private val f3_isLocalSer = Boolean.serializer()
        /** Serializer for `processor_type`. */
        private val f4_processorTypeSer = ProcessorType.serializer().nullable
        /** Serializer for `status`. */
        private val f5_statusSer = LlmConnectionStatus.serializer().nullable
        /** Serializer for `latency_ms`. */
        private val f6_latencyMsSer = Double.serializer().nullable
        /** Serializer for `error_message`. */
        private val f7_errorMessageSer = String.serializer().nullable
        /** Serializer for `remediation`. */
        private val f8_remediationSer = String.serializer().nullable
        /** Serializer for `supports_sql_generation`. */
        private val f9_supportsSqlGenerationSer = Boolean.serializer().nullable
        /** Serializer for `supports_streaming`. */
        private val f10_supportsStreamingSer = Boolean.serializer().nullable
        /** Serializer for `backend_engine`. */
        private val f11_backendEngineSer = String.serializer().nullable

        /**
         * Decodes a [ModelInfo] instance from [obj] using [json].
         *
         * @param json Active [Json] configuration.
         * @param obj Parsed JSON object payload.
         * @return Decoded [ModelInfo] instance.
         */
        override fun fromJsonObject(json: Json, obj: JsonObject): ModelInfo =
            ModelInfo(
                id = obj.reqField(json, "id", f0_idSer),
                name = obj.reqField(json, "name", f1_nameSer),
                provider = obj.reqField(json, "provider", f2_providerSer),
                isLocal = obj.reqField(json, "is_local", f3_isLocalSer),
                processorType = obj.optField(json, "processor_type", f4_processorTypeSer, null),
                status = obj.optField(json, "status", f5_statusSer, null),
                latencyMs = obj.optField(json, "latency_ms", f6_latencyMsSer, null),
                errorMessage = obj.optField(json, "error_message", f7_errorMessageSer, null),
                remediation = obj.optField(json, "remediation", f8_remediationSer, null),
                supportsSqlGeneration = obj.optField(json, "supports_sql_generation", f9_supportsSqlGenerationSer, true),
                supportsStreaming = obj.optField(json, "supports_streaming", f10_supportsStreamingSer, true),
                backendEngine = obj.optField(json, "backend_engine", f11_backendEngineSer, null)
            )

        /**
         * Writes serialized properties of [value] into [writer].
         *
         * @param writer Target [JsonObjectWriter] accumulator.
         * @param value Source [ModelInfo] instance.
         */
        override fun writeFields(writer: JsonObjectWriter, value: ModelInfo) {
            writer.putReq("id", f0_idSer, value.id)
            writer.putReq("name", f1_nameSer, value.name)
            writer.putReq("provider", f2_providerSer, value.provider)
            writer.putReq("is_local", f3_isLocalSer, value.isLocal)
            writer.put("processor_type", f4_processorTypeSer, value.processorType, null)
            writer.put("status", f5_statusSer, value.status, null)
            writer.put("latency_ms", f6_latencyMsSer, value.latencyMs, null)
            writer.put("error_message", f7_errorMessageSer, value.errorMessage, null)
            writer.put("remediation", f8_remediationSer, value.remediation, null)
            writer.put("supports_sql_generation", f9_supportsSqlGenerationSer, value.supportsSqlGeneration, true)
            writer.put("supports_streaming", f10_supportsStreamingSer, value.supportsStreaming, true)
            writer.put("backend_engine", f11_backendEngineSer, value.backendEngine, null)
        }
    }
}
