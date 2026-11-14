/**
 * Generated OpenAPI sealed hierarchy for discriminated widget execution payloads.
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
import kotlinx.serialization.DeserializationStrategy
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.builtins.MapSerializer
import kotlinx.serialization.builtins.nullable
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonContentPolymorphicSerializer
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

/**
 * Content-based polymorphic serializer for [WidgetExecutionPayload] dispatching on `"type"` when present.
 */
object WidgetExecutionPayloadSerializer : JsonContentPolymorphicSerializer<WidgetExecutionPayload>(
    WidgetExecutionPayload::class
) {
    override fun selectDeserializer(element: JsonElement): DeserializationStrategy<WidgetExecutionPayload> {
        val obj = element.jsonObject
        return when (obj["type"]?.let { it.jsonPrimitive.content }) {
            "http" -> WidgetExecutionPayload.HttpExecutionPayload.serializer()
            "text" -> WidgetExecutionPayload.TextExecutionPayload.serializer()
            "sql" -> WidgetExecutionPayload.SqlExecutionPayload.serializer()
            else -> WidgetExecutionPayload.ErrorExecutionPayload.serializer()
        }
    }
}

/**
 * Discriminated union of all strongly typed widget execution payload models.
 */
@Serializable(with = WidgetExecutionPayloadSerializer::class)
sealed class WidgetExecutionPayload {
    /**
     * Strongly typed model for a SQL widget execution payload.
     *
     * @property data List of row dictionaries returned by DuckDB.
     * @property columns Ordered list of column names.
     * @property error Error message if SQL execution failed, else null.
     * @property generatedSql Optional generated or executed SQL string.
     * @property processorUsed Optional processor identifier used.
     * @property naturalText Optional natural language input processed.
     */
    @Serializable(with = SqlExecutionPayload.Codec::class)
    @SerialName("sql")
    data class SqlExecutionPayload(
        @SerialName(value = "data")
        val data: kotlin.collections.List<kotlin.collections.Map<kotlin.String, JsonElement>> = emptyList(),
        @SerialName(value = "columns")
        val columns: kotlin.collections.List<kotlin.String> = emptyList(),
        @SerialName(value = "error") val error: kotlin.String? = null,
        @SerialName(value = "generated_sql") val generatedSql: kotlin.String? = null,
        @SerialName(value = "processor_used") val processorUsed: kotlin.String? = null,
        @SerialName(value = "natural_text") val naturalText: kotlin.String? = null,
    ) : WidgetExecutionPayload() {
        /** JSON object codec for [SqlExecutionPayload]. */
        object Codec : JsonObjectSerializer<SqlExecutionPayload>("sql") {
            private val rowsSer = ListSerializer(MapSerializer(String.serializer(), JsonElement.serializer()))
            private val colsSer = ListSerializer(String.serializer())
            private val strNullSer = String.serializer().nullable

            override fun fromJsonObject(json: Json, obj: JsonObject): SqlExecutionPayload =
                SqlExecutionPayload(
                    data = obj.optField(json, "data", rowsSer, emptyList()),
                    columns = obj.optField(json, "columns", colsSer, emptyList()),
                    error = obj.optField(json, "error", strNullSer, null),
                    generatedSql = obj.optField(json, "generated_sql", strNullSer, null),
                    processorUsed = obj.optField(json, "processor_used", strNullSer, null),
                    naturalText = obj.optField(json, "natural_text", strNullSer, null)
                )

            override fun writeFields(writer: JsonObjectWriter, value: SqlExecutionPayload) {
                writer.putRaw("type", JsonPrimitive("sql"))
                writer.put("data", rowsSer, value.data, emptyList())
                writer.put("columns", colsSer, value.columns, emptyList())
                writer.put("error", strNullSer, value.error, null)
                writer.put("generated_sql", strNullSer, value.generatedSql, null)
                writer.put("processor_used", strNullSer, value.processorUsed, null)
                writer.put("natural_text", strNullSer, value.naturalText, null)
            }
        }
    }

    /**
     * Strongly typed model for an HTTP widget execution payload.
     *
     * @property data Parsed JSON or raw text payload returned by the target HTTP endpoint.
     * @property status HTTP status code or status string.
     * @property error Error message if the HTTP request failed, else null.
     */
    @Serializable(with = HttpExecutionPayload.Codec::class)
    @SerialName("http")
    data class HttpExecutionPayload(
        @SerialName(value = "data") val data: JsonElement? = null,
        @SerialName(value = "status") val status: kotlin.Int = 200,
        @SerialName(value = "error") val error: kotlin.String? = null,
    ) : WidgetExecutionPayload() {
        /** JSON object codec for [HttpExecutionPayload]. */
        object Codec : JsonObjectSerializer<HttpExecutionPayload>("http") {
            private val elemNullSer = JsonElement.serializer().nullable
            private val intSer = Int.serializer()
            private val strNullSer = String.serializer().nullable

            override fun fromJsonObject(json: Json, obj: JsonObject): HttpExecutionPayload =
                HttpExecutionPayload(
                    data = obj.optField(json, "data", elemNullSer, null),
                    status = obj.optField(json, "status", intSer, 200),
                    error = obj.optField(json, "error", strNullSer, null)
                )

            override fun writeFields(writer: JsonObjectWriter, value: HttpExecutionPayload) {
                writer.putRaw("type", JsonPrimitive("http"))
                writer.put("data", elemNullSer, value.data, null)
                writer.put("status", intSer, value.status, 200)
                writer.put("error", strNullSer, value.error, null)
            }
        }
    }

    /**
     * Strongly typed model for a static TEXT/Markdown widget execution payload.
     *
     * @property status Fixed success status string.
     * @property data Always null for static text widgets.
     * @property error Always null for static text widgets.
     */
    @Serializable(with = TextExecutionPayload.Codec::class)
    @SerialName("text")
    data class TextExecutionPayload(
        @SerialName(value = "status") val status: kotlin.String = "success",
        @SerialName(value = "data") val data: JsonElement? = null,
        @SerialName(value = "error") val error: kotlin.String? = null,
    ) : WidgetExecutionPayload() {
        /** JSON object codec for [TextExecutionPayload]. */
        object Codec : JsonObjectSerializer<TextExecutionPayload>("text") {
            private val strSer = String.serializer()
            private val elemNullSer = JsonElement.serializer().nullable
            private val strNullSer = String.serializer().nullable

            override fun fromJsonObject(json: Json, obj: JsonObject): TextExecutionPayload =
                TextExecutionPayload(
                    status = obj.optField(json, "status", strSer, "success"),
                    data = obj.optField(json, "data", elemNullSer, null),
                    error = obj.optField(json, "error", strNullSer, null)
                )

            override fun writeFields(writer: JsonObjectWriter, value: TextExecutionPayload) {
                writer.putRaw("type", JsonPrimitive("text"))
                writer.put("status", strSer, value.status, "success")
                writer.put("data", elemNullSer, value.data, null)
                writer.put("error", strNullSer, value.error, null)
            }
        }
    }

    /**
     * Strongly typed model for a widget execution error payload.
     *
     * @property error Human-readable execution error message.
     * @property data Optional empty data array for client compatibility.
     * @property columns Optional empty columns array for client compatibility.
     * @property generatedSql Optional generated SQL snippet if available.
     * @property processorUsed Optional processor identifier used.
     * @property naturalText Optional natural language input processed.
     */
    @Serializable
    @SerialName("error")
    data class ErrorExecutionPayload(
        @SerialName(value = "error") val error: kotlin.String,
        @SerialName(value = "data") val data: JsonElement? = null,
        @SerialName(value = "columns") val columns: kotlin.collections.List<kotlin.String>? = null,
        @SerialName(value = "generated_sql") val generatedSql: kotlin.String? = null,
        @SerialName(value = "processor_used") val processorUsed: kotlin.String? = null,
        @SerialName(value = "natural_text") val naturalText: kotlin.String? = null,
    ) : WidgetExecutionPayload()
}
