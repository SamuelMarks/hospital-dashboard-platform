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
 * Schema for LLM swarm configuration and readiness.
 * @property providersCount Number of configured LLM providers.
 * @property mockMode True if running in mock/fallback AI mode.
 * @property models List of active model display names.
 * @property providerStatuses Live connection statuses for configured LLM providers.
 */
@Serializable(with = LlmHealthSchema.Codec::class)
data class LlmHealthSchema(
    /** Number of configured LLM providers. */
    @SerialName(value = "providers_count") @Required val providersCount: kotlin.Int,
    /** True if running in mock/fallback AI mode. */
    @SerialName(value = "mock_mode") @Required val mockMode: kotlin.Boolean,
    /** List of active model display names. */
    @SerialName(value = "models") val models: kotlin.collections.List<kotlin.String>? = null,
    /** Live connection statuses for configured LLM providers. */
    @SerialName(value = "provider_statuses") val providerStatuses: kotlin.collections.List<LlmProviderHealthResponse>? = null
) {
    /** JSON object codec for [LlmHealthSchema] eliminating synthetic constructor bitmask branches. */
    object Codec : JsonObjectSerializer<LlmHealthSchema>(
        "io.healthplatform.pulsequery.api.models.LlmHealthSchema"
    ) {
        /** Serializer for `providers_count`. */
        private val f0_providersCountSer = Int.serializer()
        /** Serializer for `mock_mode`. */
        private val f1_mockModeSer = Boolean.serializer()
        /** Serializer for `models`. */
        private val f2_modelsSer = ListSerializer(String.serializer()).nullable
        /** Serializer for `provider_statuses`. */
        private val f3_providerStatusesSer = ListSerializer(LlmProviderHealthResponse.serializer()).nullable

        /**
         * Decodes a [LlmHealthSchema] instance from [obj] using [json].
         *
         * @param json Active [Json] configuration.
         * @param obj Parsed JSON object payload.
         * @return Decoded [LlmHealthSchema] instance.
         */
        override fun fromJsonObject(json: Json, obj: JsonObject): LlmHealthSchema =
            LlmHealthSchema(
                providersCount = obj.reqField(json, "providers_count", f0_providersCountSer),
                mockMode = obj.reqField(json, "mock_mode", f1_mockModeSer),
                models = obj.optField(json, "models", f2_modelsSer, null),
                providerStatuses = obj.optField(json, "provider_statuses", f3_providerStatusesSer, null)
            )

        /**
         * Writes serialized properties of [value] into [writer].
         *
         * @param writer Target [JsonObjectWriter] accumulator.
         * @param value Source [LlmHealthSchema] instance.
         */
        override fun writeFields(writer: JsonObjectWriter, value: LlmHealthSchema) {
            writer.putReq("providers_count", f0_providersCountSer, value.providersCount)
            writer.putReq("mock_mode", f1_mockModeSer, value.mockMode)
            writer.put("models", f2_modelsSer, value.models, null)
            writer.put("provider_statuses", f3_providerStatusesSer, value.providerStatuses, null)
        }
    }
}
