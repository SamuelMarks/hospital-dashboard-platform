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
import io.healthplatform.pulsequery.api.infrastructure.reqField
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
 * Content-based polymorphic serializer for [WidgetExecutionPayload] dispatching on `"kind"` or `"type"`.
 */
object WidgetExecutionPayloadSerializer : JsonContentPolymorphicSerializer<WidgetExecutionPayload>(
    WidgetExecutionPayload::class
) {
    /**
     * Selects the concrete [WidgetExecutionPayload] deserializer based on `"kind"` or `"type"` in [element].
     *
     * @param element Raw [JsonElement] payload returned by dashboard refresh endpoints.
     * @return Concrete [DeserializationStrategy] for `sql`, `http`, `text`, or `error` payloads.
     */
    override fun selectDeserializer(element: JsonElement): DeserializationStrategy<WidgetExecutionPayload> {
        val obj = element.jsonObject
        val tag = ((obj["kind"] ?: obj["type"]) as? JsonPrimitive)?.content
        return when {
            tag == "http" -> WidgetExecutionPayload.HttpExecutionPayload.serializer()
            tag == "text" -> WidgetExecutionPayload.TextExecutionPayload.serializer()
            tag == "sql" -> WidgetExecutionPayload.SqlExecutionPayload.serializer()
            tag == "error" -> WidgetExecutionPayload.ErrorExecutionPayload.serializer()
            else -> inferUntaggedDeserializer(obj)
        }
    }

    /**
     * Infers a concrete [WidgetExecutionPayload] deserializer from structural keys when `"kind"` is absent.
     *
     * @param obj Parsed JSON object payload.
     * @return Matching [DeserializationStrategy] for [obj].
     */
    private fun inferUntaggedDeserializer(
        obj: JsonObject
    ): DeserializationStrategy<WidgetExecutionPayload> {
        val errPrim = obj["error"] as? JsonPrimitive
        val isStandaloneError = errPrim != null && errPrim.isString &&
            errPrim.content.isNotEmpty() && obj["data"] !is kotlinx.serialization.json.JsonArray && "status" !in obj
        return when {
            isStandaloneError -> WidgetExecutionPayload.ErrorExecutionPayload.serializer()
            "status" in obj && "columns" !in obj -> WidgetExecutionPayload.HttpExecutionPayload.serializer()
            else -> WidgetExecutionPayload.SqlExecutionPayload.serializer()
        }
    }
}

/**
 * Discriminated union of all strongly typed widget execution payload models.
 */
@Serializable(with = WidgetExecutionPayloadSerializer::class)
sealed class WidgetExecutionPayload {
    /**
     * Serializes this [WidgetExecutionPayload] into a [JsonElement] using [json].
     *
     * @param json [Json] configuration used for encoding (defaults to [Json.Default]).
     * @return Encoded [JsonElement] representation.
     */
    fun toJsonElement(json: Json = Json.Default): JsonElement =
        json.encodeToJsonElement(serializer(), this)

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
        /** Tabular row dictionaries returned by DuckDB. */
        @SerialName(value = "data")
        val data: kotlin.collections.List<kotlin.collections.Map<kotlin.String, JsonElement>> = emptyList(),
        /** Ordered list of column names. */
        @SerialName(value = "columns")
        val columns: kotlin.collections.List<kotlin.String> = emptyList(),
        /** Error message if SQL execution failed, else null. */
        @SerialName(value = "error") val error: kotlin.String? = null,
        /** Optional generated or executed SQL string. */
        @SerialName(value = "generated_sql") val generatedSql: kotlin.String? = null,
        /** Optional processor identifier used. */
        @SerialName(value = "processor_used") val processorUsed: kotlin.String? = null,
        /** Optional natural language input processed. */
        @SerialName(value = "natural_text") val naturalText: kotlin.String? = null,
    ) : WidgetExecutionPayload() {
        /** JSON object codec for [SqlExecutionPayload]. */
        object Codec : JsonObjectSerializer<SqlExecutionPayload>("sql") {
            /** Row list serializer mapping column names to [JsonElement] values. */
            private val rowsSer = ListSerializer(MapSerializer(String.serializer(), JsonElement.serializer()))
            /** String list serializer for `columns`. */
            private val colsSer = ListSerializer(String.serializer())
            /** Nullable string serializer for optional diagnostics and SQL metadata. */
            private val strNullSer = String.serializer().nullable

            /**
             * Decodes an [SqlExecutionPayload] from [obj] using [json].
             *
             * @param json Active [Json] configuration.
             * @param obj Parsed JSON object payload.
             * @return Decoded [SqlExecutionPayload] instance.
             */
            override fun fromJsonObject(json: Json, obj: JsonObject): SqlExecutionPayload =
                SqlExecutionPayload(
                    data = obj.optField(json, "data", rowsSer, emptyList()),
                    columns = obj.optField(json, "columns", colsSer, emptyList()),
                    error = obj.optField(json, "error", strNullSer, null),
                    generatedSql = obj.optField(json, "generated_sql", strNullSer, null),
                    processorUsed = obj.optField(json, "processor_used", strNullSer, null),
                    naturalText = obj.optField(json, "natural_text", strNullSer, null)
                )

            /**
             * Encodes [SqlExecutionPayload] fields from [value] into [writer].
             *
             * @param writer Target [JsonObjectWriter] accumulator.
             * @param value Source [SqlExecutionPayload] instance.
             */
            override fun writeFields(writer: JsonObjectWriter, value: SqlExecutionPayload) {
                writer.putRaw("kind", JsonPrimitive("sql"))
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
        /** Parsed JSON or raw text payload returned by the target HTTP endpoint. */
        @SerialName(value = "data") val data: JsonElement? = null,
        /** HTTP response status code. */
        @SerialName(value = "status") val status: kotlin.Int = 200,
        /** Error message if the HTTP request failed, else null. */
        @SerialName(value = "error") val error: kotlin.String? = null,
    ) : WidgetExecutionPayload() {
        /** JSON object codec for [HttpExecutionPayload]. */
        object Codec : JsonObjectSerializer<HttpExecutionPayload>("http") {
            /** Nullable [JsonElement] serializer for upstream HTTP response `data`. */
            private val elemNullSer = JsonElement.serializer().nullable
            /** Integer serializer for HTTP `status` code. */
            private val intSer = Int.serializer()
            /** Nullable string serializer for `error`. */
            private val strNullSer = String.serializer().nullable

            /**
             * Decodes an [HttpExecutionPayload] from [obj] using [json].
             *
             * @param json Active [Json] configuration.
             * @param obj Parsed JSON object payload.
             * @return Decoded [HttpExecutionPayload] instance.
             */
            override fun fromJsonObject(json: Json, obj: JsonObject): HttpExecutionPayload =
                HttpExecutionPayload(
                    data = obj.optField(json, "data", elemNullSer, null),
                    status = obj.optField(json, "status", intSer, 200),
                    error = obj.optField(json, "error", strNullSer, null)
                )

            /**
             * Encodes [HttpExecutionPayload] fields from [value] into [writer].
             *
             * @param writer Target [JsonObjectWriter] accumulator.
             * @param value Source [HttpExecutionPayload] instance.
             */
            override fun writeFields(writer: JsonObjectWriter, value: HttpExecutionPayload) {
                writer.putRaw("kind", JsonPrimitive("http"))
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
        /** Fixed success status string. */
        @SerialName(value = "status") val status: kotlin.String = "success",
        /** Always null for static text widgets. */
        @SerialName(value = "data") val data: JsonElement? = null,
        /** Always null for static text widgets. */
        @SerialName(value = "error") val error: kotlin.String? = null,
    ) : WidgetExecutionPayload() {
        /** JSON object codec for [TextExecutionPayload]. */
        object Codec : JsonObjectSerializer<TextExecutionPayload>("text") {
            /** String serializer for `status`. */
            private val strSer = String.serializer()
            /** Nullable [JsonElement] serializer for `data`. */
            private val elemNullSer = JsonElement.serializer().nullable
            /** Nullable string serializer for `error`. */
            private val strNullSer = String.serializer().nullable

            /**
             * Decodes a [TextExecutionPayload] from [obj] using [json].
             *
             * @param json Active [Json] configuration.
             * @param obj Parsed JSON object payload.
             * @return Decoded [TextExecutionPayload] instance.
             */
            override fun fromJsonObject(json: Json, obj: JsonObject): TextExecutionPayload =
                TextExecutionPayload(
                    status = obj.optField(json, "status", strSer, "success"),
                    data = obj.optField(json, "data", elemNullSer, null),
                    error = obj.optField(json, "error", strNullSer, null)
                )

            /**
             * Encodes [TextExecutionPayload] fields from [value] into [writer].
             *
             * @param writer Target [JsonObjectWriter] accumulator.
             * @param value Source [TextExecutionPayload] instance.
             */
            override fun writeFields(writer: JsonObjectWriter, value: TextExecutionPayload) {
                writer.putRaw("kind", JsonPrimitive("text"))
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
    @Serializable(with = ErrorExecutionPayload.Codec::class)
    @SerialName("error")
    data class ErrorExecutionPayload(
        /** Human-readable execution error message. */
        @SerialName(value = "error") val error: kotlin.String,
        /** Optional empty data array for client compatibility. */
        @SerialName(value = "data") val data: JsonElement? = null,
        /** Optional empty columns array for client compatibility. */
        @SerialName(value = "columns") val columns: kotlin.collections.List<kotlin.String>? = null,
        /** Optional generated SQL snippet if available. */
        @SerialName(value = "generated_sql") val generatedSql: kotlin.String? = null,
        /** Optional processor identifier used. */
        @SerialName(value = "processor_used") val processorUsed: kotlin.String? = null,
        /** Optional natural language input processed. */
        @SerialName(value = "natural_text") val naturalText: kotlin.String? = null,
    ) : WidgetExecutionPayload() {
        /** JSON object codec for [ErrorExecutionPayload] eliminating synthetic bitmask branches. */
        object Codec : JsonObjectSerializer<ErrorExecutionPayload>(
            "io.healthplatform.pulsequery.api.models.WidgetExecutionPayload.ErrorExecutionPayload"
        ) {
            /** Serializer for required `error`. */
            private val errSer = String.serializer()

            /** Serializer for optional `data`. */
            private val elemNullSer = JsonElement.serializer().nullable

            /** Serializer for optional `columns`. */
            private val colsNullSer = ListSerializer(String.serializer()).nullable

            /** Serializer for optional nullable strings. */
            private val strNullSer = String.serializer().nullable

            /**
             * Decodes an [ErrorExecutionPayload] from [obj].
             *
             * @param json Active [Json] codec instance.
             * @param obj Parsed JSON object payload.
             * @return Decoded [ErrorExecutionPayload] instance.
             */
            override fun fromJsonObject(json: Json, obj: JsonObject): ErrorExecutionPayload =
                ErrorExecutionPayload(
                    error = obj.reqField(json, "error", errSer),
                    data = obj.optField(json, "data", elemNullSer, null),
                    columns = obj.optField(json, "columns", colsNullSer, null),
                    generatedSql = obj.optField(json, "generated_sql", strNullSer, null),
                    processorUsed = obj.optField(json, "processor_used", strNullSer, null),
                    naturalText = obj.optField(json, "natural_text", strNullSer, null)
                )

            /**
             * Encodes [ErrorExecutionPayload] fields from [value] into [writer].
             *
             * @param writer Target [JsonObjectWriter] accumulator.
             * @param value Source [ErrorExecutionPayload] instance.
             */
            override fun writeFields(writer: JsonObjectWriter, value: ErrorExecutionPayload) {
                writer.putRaw("kind", JsonPrimitive("error"))
                writer.putReq("error", errSer, value.error)
                writer.put("data", elemNullSer, value.data, null)
                writer.put("columns", colsNullSer, value.columns, null)
                writer.put("generated_sql", strNullSer, value.generatedSql, null)
                writer.put("processor_used", strNullSer, value.processorUsed, null)
                writer.put("natural_text", strNullSer, value.naturalText, null)
            }
        }
    }
}
