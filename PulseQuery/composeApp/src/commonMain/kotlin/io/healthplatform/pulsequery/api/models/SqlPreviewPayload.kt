/**
 * Inline read-only DuckDB execution preview attached to a chat message or arena candidate.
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

/**
 * Inline read-only DuckDB execution preview attached to a chat message or arena candidate.
 *
 * @property columns Ordered list of result column names.
 * @property data List of result rows represented as JSON objects.
 * @property rowCount Total number of rows returned.
 * @property executionMs Query execution wall-clock latency in milliseconds.
 * @property error Optional error message if DuckDB execution failed.
 */
@Serializable(with = SqlPreviewPayload.Codec::class)
data class SqlPreviewPayload(
    @SerialName(value = "columns") val columns: kotlin.collections.List<kotlin.String> = emptyList(),
    @SerialName(value = "data") val data: kotlin.collections.List<JsonObject> = emptyList(),
    @SerialName(value = "row_count") val rowCount: kotlin.Int = 0,
    @SerialName(value = "execution_ms") val executionMs: kotlin.Int = 0,
    @SerialName(value = "error") val error: kotlin.String? = null
) {
    /** JSON object codec for [SqlPreviewPayload]. */
    object Codec : JsonObjectSerializer<SqlPreviewPayload>(
        "io.healthplatform.pulsequery.api.models.SqlPreviewPayload"
    ) {
        private val colsSer = ListSerializer(String.serializer())
        private val dataSer = ListSerializer(JsonObject.serializer())
        private val intSer = Int.serializer()
        private val strNullSer = String.serializer().nullable

        override fun fromJsonObject(json: Json, obj: JsonObject): SqlPreviewPayload =
            SqlPreviewPayload(
                columns = obj.optField(json, "columns", colsSer, emptyList()),
                data = obj.optField(json, "data", dataSer, emptyList()),
                rowCount = obj.optField(json, "row_count", intSer, 0),
                executionMs = obj.optField(json, "execution_ms", intSer, 0),
                error = obj.optField(json, "error", strNullSer, null)
            )

        override fun writeFields(writer: JsonObjectWriter, value: SqlPreviewPayload) {
            writer.put("columns", colsSer, value.columns, emptyList())
            writer.put("data", dataSer, value.data, emptyList())
            writer.put("row_count", intSer, value.rowCount, 0)
            writer.put("execution_ms", intSer, value.executionMs, 0)
            writer.put("error", strNullSer, value.error, null)
        }
    }
}
