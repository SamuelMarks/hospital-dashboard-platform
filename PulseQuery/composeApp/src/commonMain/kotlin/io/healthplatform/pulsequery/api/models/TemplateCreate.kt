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
 * Payload for creating a new template.  Inherits all attributes and Handlebars validation from `TemplateBase`.
 * @property title Display name of the clinical analytics template.
 * @property sqlTemplate Raw DuckDB SQL query with {{handlebars}} placeholders.
 * @property category Thematic grouping tag for marketplace filtering.
 * @property description Wire `description` attribute defined by the [TemplateCreate] OpenAPI schema.
 * @property parametersSchema JSON Schema Draft-7 object definition driving dynamic parameter forms.
 */
@Serializable(with = TemplateCreate.Codec::class)
data class TemplateCreate(
    /** Display name of the clinical analytics template. */
    @SerialName(value = "title") @Required val title: kotlin.String,
    /** Raw DuckDB SQL query with {{handlebars}} placeholders. */
    @SerialName(value = "sql_template") @Required val sqlTemplate: kotlin.String,
    /** Thematic grouping tag for marketplace filtering. */
    @SerialName(value = "category") @Required val category: kotlin.String,
    /** Wire `description` attribute defined by the [TemplateCreate] OpenAPI schema. */
    @SerialName(value = "description") val description: kotlin.String? = null,
    /** JSON Schema Draft-7 object definition driving dynamic parameter forms. */
    @SerialName(value = "parameters_schema") val parametersSchema: JsonSchemaDefinitionInput? = null
) {
    /** JSON object codec for [TemplateCreate] eliminating synthetic constructor bitmask branches. */
    object Codec : JsonObjectSerializer<TemplateCreate>(
        "io.healthplatform.pulsequery.api.models.TemplateCreate"
    ) {
        /** Serializer for `title`. */
        private val f0_titleSer = String.serializer()
        /** Serializer for `sql_template`. */
        private val f1_sqlTemplateSer = String.serializer()
        /** Serializer for `category`. */
        private val f2_categorySer = String.serializer()
        /** Serializer for `description`. */
        private val f3_descriptionSer = String.serializer().nullable
        /** Serializer for `parameters_schema`. */
        private val f4_parametersSchemaSer = JsonSchemaDefinitionInput.serializer().nullable

        /**
         * Decodes a [TemplateCreate] instance from [obj] using [json].
         *
         * @param json Active [Json] configuration.
         * @param obj Parsed JSON object payload.
         * @return Decoded [TemplateCreate] instance.
         */
        override fun fromJsonObject(json: Json, obj: JsonObject): TemplateCreate =
            TemplateCreate(
                title = obj.reqField(json, "title", f0_titleSer),
                sqlTemplate = obj.reqField(json, "sql_template", f1_sqlTemplateSer),
                category = obj.reqField(json, "category", f2_categorySer),
                description = obj.optField(json, "description", f3_descriptionSer, null),
                parametersSchema = obj.optField(json, "parameters_schema", f4_parametersSchemaSer, null)
            )

        /**
         * Writes serialized properties of [value] into [writer].
         *
         * @param writer Target [JsonObjectWriter] accumulator.
         * @param value Source [TemplateCreate] instance.
         */
        override fun writeFields(writer: JsonObjectWriter, value: TemplateCreate) {
            writer.putReq("title", f0_titleSer, value.title)
            writer.putReq("sql_template", f1_sqlTemplateSer, value.sqlTemplate)
            writer.putReq("category", f2_categorySer, value.category)
            writer.put("description", f3_descriptionSer, value.description, null)
            writer.put("parameters_schema", f4_parametersSchemaSer, value.parametersSchema, null)
        }
    }
}
