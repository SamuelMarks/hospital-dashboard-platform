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
 * Request payload to verify connectivity and optional 1-token inference for an LLM provider/model.
 * @property provider Provider slug ('ollama', 'gemini', 'gemma4sql', 'openai').
 * @property modelId Target model identifier to verify.
 * @property apiKey Optional API key override to test before saving.
 * @property apiBase Optional custom API base URL override to test.
 * @property gemma4SqlBackend Optional `gemma-4-sql` backend engine (`'mlx'`, `'jax'`, `'pytorch'`, `'api'`).
 * @property runInferenceSmokeTest True to execute a minimal 1-token inference smoke test.
 */
@Serializable(with = LlmConnectionTestRequest.Codec::class)
data class LlmConnectionTestRequest(
    /** Provider slug ('ollama', 'gemini', 'gemma4sql', 'openai'). */
    @SerialName(value = "provider") @Required val provider: kotlin.String,
    /** Target model identifier to verify. */
    @SerialName(value = "model_id") val modelId: kotlin.String? = null,
    /** Optional API key override to test before saving. */
    @SerialName(value = "api_key") val apiKey: kotlin.String? = null,
    /** Optional custom API base URL override to test. */
    @SerialName(value = "api_base") val apiBase: kotlin.String? = null,
    /** Optional `gemma-4-sql` backend engine (`'mlx'`, `'jax'`, `'pytorch'`, `'api'`). */
    @SerialName(value = "gemma4_sql_backend") val gemma4SqlBackend: kotlin.String? = null,
    /** True to execute a minimal 1-token inference smoke test. */
    @SerialName(value = "run_inference_smoke_test") val runInferenceSmokeTest: kotlin.Boolean? = false
) {
    /** JSON object codec for [LlmConnectionTestRequest] eliminating synthetic constructor bitmask branches. */
    object Codec : JsonObjectSerializer<LlmConnectionTestRequest>(
        "io.healthplatform.pulsequery.api.models.LlmConnectionTestRequest"
    ) {
        /** Serializer for `provider`. */
        private val f0_providerSer = String.serializer()
        /** Serializer for `model_id`. */
        private val f1_modelIdSer = String.serializer().nullable
        /** Serializer for `api_key`. */
        private val f2_apiKeySer = String.serializer().nullable
        /** Serializer for `api_base`. */
        private val f3_apiBaseSer = String.serializer().nullable
        /** Serializer for `gemma4_sql_backend`. */
        private val f4_gemma4SqlBackendSer = String.serializer().nullable
        /** Serializer for `run_inference_smoke_test`. */
        private val f5_runInferenceSmokeTestSer = Boolean.serializer().nullable

        /**
         * Decodes a [LlmConnectionTestRequest] instance from [obj] using [json].
         *
         * @param json Active [Json] configuration.
         * @param obj Parsed JSON object payload.
         * @return Decoded [LlmConnectionTestRequest] instance.
         */
        override fun fromJsonObject(json: Json, obj: JsonObject): LlmConnectionTestRequest =
            LlmConnectionTestRequest(
                provider = obj.reqField(json, "provider", f0_providerSer),
                modelId = obj.optField(json, "model_id", f1_modelIdSer, null),
                apiKey = obj.optField(json, "api_key", f2_apiKeySer, null),
                apiBase = obj.optField(json, "api_base", f3_apiBaseSer, null),
                gemma4SqlBackend = obj.optField(json, "gemma4_sql_backend", f4_gemma4SqlBackendSer, null),
                runInferenceSmokeTest = obj.optField(json, "run_inference_smoke_test", f5_runInferenceSmokeTestSer, false)
            )

        /**
         * Writes serialized properties of [value] into [writer].
         *
         * @param writer Target [JsonObjectWriter] accumulator.
         * @param value Source [LlmConnectionTestRequest] instance.
         */
        override fun writeFields(writer: JsonObjectWriter, value: LlmConnectionTestRequest) {
            writer.putReq("provider", f0_providerSer, value.provider)
            writer.put("model_id", f1_modelIdSer, value.modelId, null)
            writer.put("api_key", f2_apiKeySer, value.apiKey, null)
            writer.put("api_base", f3_apiBaseSer, value.apiBase, null)
            writer.put("gemma4_sql_backend", f4_gemma4SqlBackendSer, value.gemma4SqlBackend, null)
            writer.put("run_inference_smoke_test", f5_runInferenceSmokeTestSer, value.runInferenceSmokeTest, false)
        }
    }
}
