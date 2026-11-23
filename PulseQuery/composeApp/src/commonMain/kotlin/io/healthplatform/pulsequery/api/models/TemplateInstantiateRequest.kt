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
import kotlinx.serialization.builtins.MapSerializer
import kotlinx.serialization.builtins.nullable
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject

/**
 * Request payload for instantiating a SQL template with user-supplied parameters.
 * @property parameters Key-value parameter overrides to substitute into {{placeholders}}.
 */
@Serializable(with = TemplateInstantiateRequest.Codec::class)
data class TemplateInstantiateRequest(
    /** Key-value parameter overrides to substitute into {{placeholders}}. */
    @SerialName(value = "parameters") val parameters: kotlin.collections.Map<kotlin.String, JsonValueInput>? = null
) {
    /** JSON object codec for [TemplateInstantiateRequest] eliminating synthetic constructor bitmask branches. */
    object Codec : JsonObjectSerializer<TemplateInstantiateRequest>(
        "io.healthplatform.pulsequery.api.models.TemplateInstantiateRequest"
    ) {
        /** Serializer for `parameters`. */
        private val f0_parametersSer = MapSerializer(String.serializer(), JsonElement.serializer()).nullable

        /**
         * Decodes a [TemplateInstantiateRequest] instance from [obj] using [json].
         *
         * @param json Active [Json] configuration.
         * @param obj Parsed JSON object payload.
         * @return Decoded [TemplateInstantiateRequest] instance.
         */
        override fun fromJsonObject(json: Json, obj: JsonObject): TemplateInstantiateRequest =
            TemplateInstantiateRequest(
                parameters = obj.optField(json, "parameters", f0_parametersSer, null)
            )

        /**
         * Writes serialized properties of [value] into [writer].
         *
         * @param writer Target [JsonObjectWriter] accumulator.
         * @param value Source [TemplateInstantiateRequest] instance.
         */
        override fun writeFields(writer: JsonObjectWriter, value: TemplateInstantiateRequest) {
            writer.put("parameters", f0_parametersSer, value.parameters, null)
        }
    }
}
