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
 * Response schema containing the currently configured admin settings.
 * @property apiKeys Map of LLM provider slugs to masked configured API keys.
 * @property visibleModels List of model identifiers visible in the Arena and Widget selectors.
 * @property configuredModels Additional provider/model entries registered for any-llm.
 * @property ollamaApiBase Optional custom Ollama base URL override.
 * @property gemma4SqlEnabled Whether the specialized gemma-4-sql text-to-SQL engine is enabled.
 * @property gemma4SqlBackend Selected gemma-4-sql execution backend ('mlx', 'jax', 'pytorch', 'keras', 'maxtext', 'api').
 * @property gemma4SqlModelName Target gemma-4-sql model identifier.
 * @property gemma4SqlApiBase Optional `gemma-4-sql serve` HTTP endpoint URL.
 */
@Serializable(with = AdminSettingsResponse.Codec::class)
data class AdminSettingsResponse(
    /** Map of LLM provider slugs to masked configured API keys. */
    @SerialName(value = "api_keys") val apiKeys: kotlin.collections.Map<kotlin.String, kotlin.String>? = null,
    /** List of model identifiers visible in the Arena and Widget selectors. */
    @SerialName(value = "visible_models") val visibleModels: kotlin.collections.List<kotlin.String>? = null,
    /** Additional provider/model entries registered for any-llm. */
    @SerialName(value = "configured_models") val configuredModels: kotlin.collections.List<kotlin.String>? = null,
    /** Optional custom Ollama base URL override. */
    @SerialName(value = "ollama_api_base") val ollamaApiBase: kotlin.String? = null,
    /** Whether the specialized gemma-4-sql text-to-SQL engine is enabled. */
    @SerialName(value = "gemma4_sql_enabled") val gemma4SqlEnabled: kotlin.Boolean? = true,
    /** Selected gemma-4-sql execution backend ('mlx', 'jax', 'pytorch', 'keras', 'maxtext', 'api'). */
    @SerialName(value = "gemma4_sql_backend") val gemma4SqlBackend: kotlin.String? = "mlx",
    /** Target gemma-4-sql model identifier. */
    @SerialName(value = "gemma4_sql_model_name") val gemma4SqlModelName: kotlin.String? = "google/gemma-4-sql-9b",
    /** Optional `gemma-4-sql serve` HTTP endpoint URL. */
    @SerialName(value = "gemma4_sql_api_base") val gemma4SqlApiBase: kotlin.String? = null
) {
    /** JSON object codec for [AdminSettingsResponse] eliminating synthetic constructor bitmask branches. */
    object Codec : JsonObjectSerializer<AdminSettingsResponse>(
        "io.healthplatform.pulsequery.api.models.AdminSettingsResponse"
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
         * Decodes a [AdminSettingsResponse] instance from [obj] using [json].
         *
         * @param json Active [Json] configuration.
         * @param obj Parsed JSON object payload.
         * @return Decoded [AdminSettingsResponse] instance.
         */
        override fun fromJsonObject(json: Json, obj: JsonObject): AdminSettingsResponse =
            AdminSettingsResponse(
                apiKeys = obj.optField(json, "api_keys", f0_apiKeysSer, null),
                visibleModels = obj.optField(json, "visible_models", f1_visibleModelsSer, null),
                configuredModels = obj.optField(json, "configured_models", f2_configuredModelsSer, null),
                ollamaApiBase = obj.optField(json, "ollama_api_base", f3_ollamaApiBaseSer, null),
                gemma4SqlEnabled = obj.optField(json, "gemma4_sql_enabled", f4_gemma4SqlEnabledSer, true),
                gemma4SqlBackend = obj.optField(json, "gemma4_sql_backend", f5_gemma4SqlBackendSer, "mlx"),
                gemma4SqlModelName = obj.optField(json, "gemma4_sql_model_name", f6_gemma4SqlModelNameSer, "google/gemma-4-sql-9b"),
                gemma4SqlApiBase = obj.optField(json, "gemma4_sql_api_base", f7_gemma4SqlApiBaseSer, null)
            )

        /**
         * Writes serialized properties of [value] into [writer].
         *
         * @param writer Target [JsonObjectWriter] accumulator.
         * @param value Source [AdminSettingsResponse] instance.
         */
        override fun writeFields(writer: JsonObjectWriter, value: AdminSettingsResponse) {
            writer.put("api_keys", f0_apiKeysSer, value.apiKeys, null)
            writer.put("visible_models", f1_visibleModelsSer, value.visibleModels, null)
            writer.put("configured_models", f2_configuredModelsSer, value.configuredModels, null)
            writer.put("ollama_api_base", f3_ollamaApiBaseSer, value.ollamaApiBase, null)
            writer.put("gemma4_sql_enabled", f4_gemma4SqlEnabledSer, value.gemma4SqlEnabled, true)
            writer.put("gemma4_sql_backend", f5_gemma4SqlBackendSer, value.gemma4SqlBackend, "mlx")
            writer.put("gemma4_sql_model_name", f6_gemma4SqlModelNameSer, value.gemma4SqlModelName, "google/gemma-4-sql-9b")
            writer.put("gemma4_sql_api_base", f7_gemma4SqlApiBaseSer, value.gemma4SqlApiBase, null)
        }
    }
}
