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
import kotlinx.serialization.builtins.nullable
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive

/**
 * Typed JSON Schema Draft-7 property definition for dynamic template form parameters.
 * @property type JSON Schema primitive type ('string', 'number', 'integer', 'boolean').
 * @property title Human-readable field label.
 * @property description Field helper text.
 * @property default Default parameter value when omitted.
 * @property `enum` Optional enumerated allowed values.
 * @property minimum Optional inclusive numeric lower bound.
 * @property maximum Optional inclusive numeric upper bound.
 */
@Serializable(with = JsonSchemaProperty.Codec::class)
data class JsonSchemaProperty(
    /** JSON Schema primitive type ('string', 'number', 'integer', 'boolean'). */
    @SerialName(value = "type") val type: kotlin.String? = "string",
    /** Human-readable field label. */
    @SerialName(value = "title") val title: kotlin.String? = null,
    /** Field helper text. */
    @SerialName(value = "description") val description: kotlin.String? = null,
    /** Default parameter value when omitted. */
    @SerialName(value = "default") val default: JsonPrimitive? = null,
    /** Optional enumerated allowed values. */
    @SerialName(value = "enum") val `enum`: kotlin.collections.List<JsonPrimitive>? = null,
    /** Optional inclusive numeric lower bound. */
    @SerialName(value = "minimum") val minimum: kotlin.Double? = null,
    /** Optional inclusive numeric upper bound. */
    @SerialName(value = "maximum") val maximum: kotlin.Double? = null
) {
    /** JSON object codec for [JsonSchemaProperty] eliminating synthetic constructor bitmask branches. */
    object Codec : JsonObjectSerializer<JsonSchemaProperty>(
        "io.healthplatform.pulsequery.api.models.JsonSchemaProperty"
    ) {
        /** Serializer for `type`. */
        private val f0_typeSer = String.serializer().nullable
        /** Serializer for `title`. */
        private val f1_titleSer = String.serializer().nullable
        /** Serializer for `description`. */
        private val f2_descriptionSer = String.serializer().nullable
        /** Serializer for `default`. */
        private val f3_defaultSer = JsonPrimitive.serializer().nullable
        /** Serializer for `enum`. */
        private val f4_enumSer = ListSerializer(JsonPrimitive.serializer()).nullable
        /** Serializer for `minimum`. */
        private val f5_minimumSer = Double.serializer().nullable
        /** Serializer for `maximum`. */
        private val f6_maximumSer = Double.serializer().nullable

        /**
         * Decodes a [JsonSchemaProperty] instance from [obj] using [json].
         *
         * @param json Active [Json] configuration.
         * @param obj Parsed JSON object payload.
         * @return Decoded [JsonSchemaProperty] instance.
         */
        override fun fromJsonObject(json: Json, obj: JsonObject): JsonSchemaProperty =
            JsonSchemaProperty(
                type = obj.optField(json, "type", f0_typeSer, "string"),
                title = obj.optField(json, "title", f1_titleSer, null),
                description = obj.optField(json, "description", f2_descriptionSer, null),
                default = obj.optField(json, "default", f3_defaultSer, null),
                `enum` = obj.optField(json, "enum", f4_enumSer, null),
                minimum = obj.optField(json, "minimum", f5_minimumSer, null),
                maximum = obj.optField(json, "maximum", f6_maximumSer, null)
            )

        /**
         * Writes serialized properties of [value] into [writer].
         *
         * @param writer Target [JsonObjectWriter] accumulator.
         * @param value Source [JsonSchemaProperty] instance.
         */
        override fun writeFields(writer: JsonObjectWriter, value: JsonSchemaProperty) {
            writer.put("type", f0_typeSer, value.type, "string")
            writer.put("title", f1_titleSer, value.title, null)
            writer.put("description", f2_descriptionSer, value.description, null)
            writer.put("default", f3_defaultSer, value.default, null)
            writer.put("enum", f4_enumSer, value.`enum`, null)
            writer.put("minimum", f5_minimumSer, value.minimum, null)
            writer.put("maximum", f6_maximumSer, value.maximum, null)
        }
    }
}
