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
import kotlinx.serialization.builtins.nullable
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject

/**
 * Payload for updating an existing template with partial fields.
 * @property title Optional updated template display title.
 * @property description Optional updated template description.
 * @property sqlTemplate Optional updated DuckDB SQL query template.
 * @property category Optional updated marketplace category tag.
 * @property parametersSchema Optional updated JSON Schema parameter definition.
 */
@Serializable(with = TemplateUpdate.Codec::class)
data class TemplateUpdate(
    /** Optional updated template display title. */
    @SerialName(value = "title") val title: kotlin.String? = null,
    /** Optional updated template description. */
    @SerialName(value = "description") val description: kotlin.String? = null,
    /** Optional updated DuckDB SQL query template. */
    @SerialName(value = "sql_template") val sqlTemplate: kotlin.String? = null,
    /** Optional updated marketplace category tag. */
    @SerialName(value = "category") val category: kotlin.String? = null,
    /** Optional updated JSON Schema parameter definition. */
    @SerialName(value = "parameters_schema") val parametersSchema: JsonSchemaDefinitionInput? = null
) {
    /** JSON object codec for [TemplateUpdate] eliminating synthetic constructor bitmask branches. */
    object Codec : JsonObjectSerializer<TemplateUpdate>(
        "io.healthplatform.pulsequery.api.models.TemplateUpdate"
    ) {
        /** Serializer for `title`. */
        private val f0_titleSer = String.serializer().nullable
        /** Serializer for `description`. */
        private val f1_descriptionSer = String.serializer().nullable
        /** Serializer for `sql_template`. */
        private val f2_sqlTemplateSer = String.serializer().nullable
        /** Serializer for `category`. */
        private val f3_categorySer = String.serializer().nullable
        /** Serializer for `parameters_schema`. */
        private val f4_parametersSchemaSer = JsonSchemaDefinitionInput.serializer().nullable

        /**
         * Decodes a [TemplateUpdate] instance from [obj] using [json].
         *
         * @param json Active [Json] configuration.
         * @param obj Parsed JSON object payload.
         * @return Decoded [TemplateUpdate] instance.
         */
        override fun fromJsonObject(json: Json, obj: JsonObject): TemplateUpdate =
            TemplateUpdate(
                title = obj.optField(json, "title", f0_titleSer, null),
                description = obj.optField(json, "description", f1_descriptionSer, null),
                sqlTemplate = obj.optField(json, "sql_template", f2_sqlTemplateSer, null),
                category = obj.optField(json, "category", f3_categorySer, null),
                parametersSchema = obj.optField(json, "parameters_schema", f4_parametersSchemaSer, null)
            )

        /**
         * Writes serialized properties of [value] into [writer].
         *
         * @param writer Target [JsonObjectWriter] accumulator.
         * @param value Source [TemplateUpdate] instance.
         */
        override fun writeFields(writer: JsonObjectWriter, value: TemplateUpdate) {
            writer.put("title", f0_titleSer, value.title, null)
            writer.put("description", f1_descriptionSer, value.description, null)
            writer.put("sql_template", f2_sqlTemplateSer, value.sqlTemplate, null)
            writer.put("category", f3_categorySer, value.category, null)
            writer.put("parameters_schema", f4_parametersSchemaSer, value.parametersSchema, null)
        }
    }
}
