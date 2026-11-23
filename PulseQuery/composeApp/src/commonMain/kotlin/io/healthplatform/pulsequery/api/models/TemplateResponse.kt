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
 * API Response model for a persisted Widget Template.
 * @property title Display name of the clinical analytics template.
 * @property sqlTemplate Raw DuckDB SQL query with {{handlebars}} placeholders.
 * @property category Thematic grouping tag for marketplace filtering.
 * @property id Unique database UUID of the persisted widget template.
 * @property description Wire `description` attribute defined by the [TemplateResponse] OpenAPI schema.
 * @property parametersSchema JSON Schema Draft-7 object definition driving dynamic parameter forms.
 */
@Serializable(with = TemplateResponse.Codec::class)
data class TemplateResponse(
    /** Display name of the clinical analytics template. */
    @SerialName(value = "title") @Required val title: kotlin.String,
    /** Raw DuckDB SQL query with {{handlebars}} placeholders. */
    @SerialName(value = "sql_template") @Required val sqlTemplate: kotlin.String,
    /** Thematic grouping tag for marketplace filtering. */
    @SerialName(value = "category") @Required val category: kotlin.String,
    /** Unique database UUID of the persisted widget template. */
    @SerialName(value = "id") @Required val id: kotlin.String,
    /** Wire `description` attribute defined by the [TemplateResponse] OpenAPI schema. */
    @SerialName(value = "description") val description: kotlin.String? = null,
    /** JSON Schema Draft-7 object definition driving dynamic parameter forms. */
    @SerialName(value = "parameters_schema") val parametersSchema: JsonSchemaDefinitionOutput? = null
) {
    /** JSON object codec for [TemplateResponse] eliminating synthetic constructor bitmask branches. */
    object Codec : JsonObjectSerializer<TemplateResponse>(
        "io.healthplatform.pulsequery.api.models.TemplateResponse"
    ) {
        /** Serializer for `title`. */
        private val f0_titleSer = String.serializer()
        /** Serializer for `sql_template`. */
        private val f1_sqlTemplateSer = String.serializer()
        /** Serializer for `category`. */
        private val f2_categorySer = String.serializer()
        /** Serializer for `id`. */
        private val f3_idSer = String.serializer()
        /** Serializer for `description`. */
        private val f4_descriptionSer = String.serializer().nullable
        /** Serializer for `parameters_schema`. */
        private val f5_parametersSchemaSer = JsonSchemaDefinitionOutput.serializer().nullable

        /**
         * Decodes a [TemplateResponse] instance from [obj] using [json].
         *
         * @param json Active [Json] configuration.
         * @param obj Parsed JSON object payload.
         * @return Decoded [TemplateResponse] instance.
         */
        override fun fromJsonObject(json: Json, obj: JsonObject): TemplateResponse =
            TemplateResponse(
                title = obj.reqField(json, "title", f0_titleSer),
                sqlTemplate = obj.reqField(json, "sql_template", f1_sqlTemplateSer),
                category = obj.reqField(json, "category", f2_categorySer),
                id = obj.reqField(json, "id", f3_idSer),
                description = obj.optField(json, "description", f4_descriptionSer, null),
                parametersSchema = obj.optField(json, "parameters_schema", f5_parametersSchemaSer, null)
            )

        /**
         * Writes serialized properties of [value] into [writer].
         *
         * @param writer Target [JsonObjectWriter] accumulator.
         * @param value Source [TemplateResponse] instance.
         */
        override fun writeFields(writer: JsonObjectWriter, value: TemplateResponse) {
            writer.putReq("title", f0_titleSer, value.title)
            writer.putReq("sql_template", f1_sqlTemplateSer, value.sqlTemplate)
            writer.putReq("category", f2_categorySer, value.category)
            writer.putReq("id", f3_idSer, value.id)
            writer.put("description", f4_descriptionSer, value.description, null)
            writer.put("parameters_schema", f5_parametersSchemaSer, value.parametersSchema, null)
        }
    }
}
