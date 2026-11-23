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
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.builtins.MapSerializer
import kotlinx.serialization.builtins.nullable
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject

/**
 * Request schema for updating admin settings.
 * @property apiKeys Map of LLM provider slugs to updated API keys.
 * @property visibleModels Updated list of visible model identifiers.
 * @property configuredModels Optional list of `any-llm` model identifiers (`provider/model`).
 * @property ollamaApiBase Optional custom Ollama base URL override.
 * @property gemma4SqlEnabled Optional toggle for `gemma-4-sql`.
 * @property gemma4SqlBackend Optional `gemma-4-sql` backend override.
 * @property gemma4SqlModelName Optional `gemma-4-sql` model identifier override.
 * @property gemma4SqlApiBase Optional `gemma-4-sql serve` endpoint override.
 */
@Serializable(with = AdminSettingsUpdateRequest.Codec::class)
data class AdminSettingsUpdateRequest(
    /** Map of LLM provider slugs to updated API keys. */
    @SerialName(value = "api_keys") val apiKeys: kotlin.collections.Map<kotlin.String, kotlin.String>? = null,
    /** Updated list of visible model identifiers. */
    @SerialName(value = "visible_models") val visibleModels: kotlin.collections.List<kotlin.String>? = null,
    /** Optional list of `any-llm` model identifiers (`provider/model`). */
    @SerialName(value = "configured_models") val configuredModels: kotlin.collections.List<kotlin.String>? = null,
    /** Optional custom Ollama base URL override. */
    @SerialName(value = "ollama_api_base") val ollamaApiBase: kotlin.String? = null,
    /** Optional toggle for `gemma-4-sql`. */
    @SerialName(value = "gemma4_sql_enabled") val gemma4SqlEnabled: kotlin.Boolean? = null,
    /** Optional `gemma-4-sql` backend override. */
    @SerialName(value = "gemma4_sql_backend") val gemma4SqlBackend: kotlin.String? = null,
    /** Optional `gemma-4-sql` model identifier override. */
    @SerialName(value = "gemma4_sql_model_name") val gemma4SqlModelName: kotlin.String? = null,
    /** Optional `gemma-4-sql serve` endpoint override. */
    @SerialName(value = "gemma4_sql_api_base") val gemma4SqlApiBase: kotlin.String? = null
) {
    /** JSON object codec for [AdminSettingsUpdateRequest] eliminating synthetic constructor bitmask branches. */
    object Codec : JsonObjectSerializer<AdminSettingsUpdateRequest>(
        "io.healthplatform.pulsequery.api.models.AdminSettingsUpdateRequest"
    ) {
        /** Serializer for `api_keys`. */
        private val f0_apiKeysSer = MapSerializer(String.serializer(), String.serializer()).nullable
        /** Serializer for `visible_models`. */
        private val f1_visibleModelsSer = ListSerializer(String.serializer()).nullable
        /** Serializer for `configured_models`. */
        private val f2_configuredModelsSer = ListSerializer(String.serializer()).nullable
        /** Serializer for `ollama_api_base`. */
        private val f3_ollamaApiBaseSer = String.serializer().nullable
        /** Serializer for `gemma4_sql_enabled`. */
        private val f4_gemma4SqlEnabledSer = Boolean.serializer().nullable
        /** Serializer for `gemma4_sql_backend`. */
        private val f5_gemma4SqlBackendSer = String.serializer().nullable
        /** Serializer for `gemma4_sql_model_name`. */
        private val f6_gemma4SqlModelNameSer = String.serializer().nullable
        /** Serializer for `gemma4_sql_api_base`. */
        private val f7_gemma4SqlApiBaseSer = String.serializer().nullable

        /**
         * Decodes a [AdminSettingsUpdateRequest] instance from [obj] using [json].
         *
         * @param json Active [Json] configuration.
         * @param obj Parsed JSON object payload.
         * @return Decoded [AdminSettingsUpdateRequest] instance.
         */
        override fun fromJsonObject(json: Json, obj: JsonObject): AdminSettingsUpdateRequest =
            AdminSettingsUpdateRequest(
                apiKeys = obj.optField(json, "api_keys", f0_apiKeysSer, null),
                visibleModels = obj.optField(json, "visible_models", f1_visibleModelsSer, null),
                configuredModels = obj.optField(json, "configured_models", f2_configuredModelsSer, null),
                ollamaApiBase = obj.optField(json, "ollama_api_base", f3_ollamaApiBaseSer, null),
                gemma4SqlEnabled = obj.optField(json, "gemma4_sql_enabled", f4_gemma4SqlEnabledSer, null),
                gemma4SqlBackend = obj.optField(json, "gemma4_sql_backend", f5_gemma4SqlBackendSer, null),
                gemma4SqlModelName = obj.optField(json, "gemma4_sql_model_name", f6_gemma4SqlModelNameSer, null),
                gemma4SqlApiBase = obj.optField(json, "gemma4_sql_api_base", f7_gemma4SqlApiBaseSer, null)
            )

        /**
         * Writes serialized properties of [value] into [writer].
         *
         * @param writer Target [JsonObjectWriter] accumulator.
         * @param value Source [AdminSettingsUpdateRequest] instance.
         */
        override fun writeFields(writer: JsonObjectWriter, value: AdminSettingsUpdateRequest) {
            writer.put("api_keys", f0_apiKeysSer, value.apiKeys, null)
            writer.put("visible_models", f1_visibleModelsSer, value.visibleModels, null)
            writer.put("configured_models", f2_configuredModelsSer, value.configuredModels, null)
            writer.put("ollama_api_base", f3_ollamaApiBaseSer, value.ollamaApiBase, null)
            writer.put("gemma4_sql_enabled", f4_gemma4SqlEnabledSer, value.gemma4SqlEnabled, null)
            writer.put("gemma4_sql_backend", f5_gemma4SqlBackendSer, value.gemma4SqlBackend, null)
            writer.put("gemma4_sql_model_name", f6_gemma4SqlModelNameSer, value.gemma4SqlModelName, null)
            writer.put("gemma4_sql_api_base", f7_gemma4SqlApiBaseSer, value.gemma4SqlApiBase, null)
        }
    }
}
