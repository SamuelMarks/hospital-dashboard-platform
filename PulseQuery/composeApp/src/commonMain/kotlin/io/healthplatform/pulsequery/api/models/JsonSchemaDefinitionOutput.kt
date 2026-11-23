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
 * Strongly typed JSON Schema Draft-7 object definition for template parameters.
 * @property type JSON Schema root container type, defaulting to 'object'.
 * @property properties Map of parameter names to property schemas.
 * @property required List of required parameter names.
 */
@Serializable(with = JsonSchemaDefinitionOutput.Codec::class)
data class JsonSchemaDefinitionOutput(
    /** JSON Schema root container type, defaulting to 'object'. */
    @SerialName(value = "type") val type: kotlin.String? = "object",
    /** Map of parameter names to property schemas. */
    @SerialName(value = "properties") val properties: kotlin.collections.Map<kotlin.String, JsonSchemaProperty>? = null,
    /** List of required parameter names. */
    @SerialName(value = "required") val required: kotlin.collections.List<kotlin.String>? = null
) {
    /** JSON object codec for [JsonSchemaDefinitionOutput] eliminating synthetic constructor bitmask branches. */
    object Codec : JsonObjectSerializer<JsonSchemaDefinitionOutput>(
        "io.healthplatform.pulsequery.api.models.JsonSchemaDefinitionOutput"
    ) {
        /** Serializer for `type`. */
        private val f0_typeSer = String.serializer().nullable
        /** Serializer for `properties`. */
        private val f1_propertiesSer = MapSerializer(String.serializer(), JsonSchemaProperty.serializer()).nullable
        /** Serializer for `required`. */
        private val f2_requiredSer = ListSerializer(String.serializer()).nullable

        /**
         * Decodes a [JsonSchemaDefinitionOutput] instance from [obj] using [json].
         *
         * @param json Active [Json] configuration.
         * @param obj Parsed JSON object payload.
         * @return Decoded [JsonSchemaDefinitionOutput] instance.
         */
        override fun fromJsonObject(json: Json, obj: JsonObject): JsonSchemaDefinitionOutput =
            JsonSchemaDefinitionOutput(
                type = obj.optField(json, "type", f0_typeSer, "object"),
                properties = obj.optField(json, "properties", f1_propertiesSer, null),
                required = obj.optField(json, "required", f2_requiredSer, null)
            )

        /**
         * Writes serialized properties of [value] into [writer].
         *
         * @param writer Target [JsonObjectWriter] accumulator.
         * @param value Source [JsonSchemaDefinitionOutput] instance.
         */
        override fun writeFields(writer: JsonObjectWriter, value: JsonSchemaDefinitionOutput) {
            writer.put("type", f0_typeSer, value.type, "object")
            writer.put("properties", f1_propertiesSer, value.properties, null)
            writer.put("required", f2_requiredSer, value.required, null)
        }
    }
}
