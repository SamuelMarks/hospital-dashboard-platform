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
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject

/**
 * Inline read-only DuckDB execution preview attached to a chat message or arena candidate.
 * @property columns Ordered column names returned by DuckDB.
 * @property `data` Bounded tabular preview rows.
 * @property rowCount Number of rows included in data.
 * @property executionTimeMs DuckDB query execution time in milliseconds.
 * @property truncated True if the result set reached the preview row limit.
 * @property error Validation or DuckDB execution error message if execution failed.
 */
@Serializable(with = SqlPreviewPayload.Codec::class)
data class SqlPreviewPayload(
    /** Ordered column names returned by DuckDB. */
    @SerialName(value = "columns") val columns: kotlin.collections.List<kotlin.String>? = null,
    /** Bounded tabular preview rows. */
    @SerialName(value = "data") val `data`: kotlin.collections.List<kotlin.collections.Map<kotlin.String, SqlRowValue>>? = null,
    /** Number of rows included in data. */
    @SerialName(value = "row_count") val rowCount: kotlin.Int? = 0,
    /** DuckDB query execution time in milliseconds. */
    @SerialName(value = "execution_time_ms") val executionTimeMs: kotlin.Double? = (0.0).toDouble(),
    /** True if the result set reached the preview row limit. */
    @SerialName(value = "truncated") val truncated: kotlin.Boolean? = false,
    /** Validation or DuckDB execution error message if execution failed. */
    @SerialName(value = "error") val error: kotlin.String? = null
) {
    /** JSON object codec for [SqlPreviewPayload] eliminating synthetic constructor bitmask branches. */
    object Codec : JsonObjectSerializer<SqlPreviewPayload>(
        "io.healthplatform.pulsequery.api.models.SqlPreviewPayload"
    ) {
        /** Serializer for `columns`. */
        private val f0_columnsSer = ListSerializer(String.serializer()).nullable
        /** Serializer for `data`. */
        private val f1_dataSer = ListSerializer(MapSerializer(String.serializer(), JsonElement.serializer())).nullable
        /** Serializer for `row_count`. */
        private val f2_rowCountSer = Int.serializer().nullable
        /** Serializer for `execution_time_ms`. */
        private val f3_executionTimeMsSer = Double.serializer().nullable
        /** Serializer for `truncated`. */
        private val f4_truncatedSer = Boolean.serializer().nullable
        /** Serializer for `error`. */
        private val f5_errorSer = String.serializer().nullable

        /**
         * Decodes a [SqlPreviewPayload] instance from [obj] using [json].
         *
         * @param json Active [Json] configuration.
         * @param obj Parsed JSON object payload.
         * @return Decoded [SqlPreviewPayload] instance.
         */
        override fun fromJsonObject(json: Json, obj: JsonObject): SqlPreviewPayload =
            SqlPreviewPayload(
                columns = obj.optField(json, "columns", f0_columnsSer, null),
                `data` = obj.optField(json, "data", f1_dataSer, null),
                rowCount = obj.optField(json, "row_count", f2_rowCountSer, 0),
                executionTimeMs = obj.optField(json, "execution_time_ms", f3_executionTimeMsSer, 0.0),
                truncated = obj.optField(json, "truncated", f4_truncatedSer, false),
                error = obj.optField(json, "error", f5_errorSer, null)
            )

        /**
         * Writes serialized properties of [value] into [writer].
         *
         * @param writer Target [JsonObjectWriter] accumulator.
         * @param value Source [SqlPreviewPayload] instance.
         */
        override fun writeFields(writer: JsonObjectWriter, value: SqlPreviewPayload) {
            writer.put("columns", f0_columnsSer, value.columns, null)
            writer.put("data", f1_dataSer, value.`data`, null)
            writer.put("row_count", f2_rowCountSer, value.rowCount, 0)
            writer.put("execution_time_ms", f3_executionTimeMsSer, value.executionTimeMs, 0.0)
            writer.put("truncated", f4_truncatedSer, value.truncated, false)
            writer.put("error", f5_errorSer, value.error, null)
        }
    }
}
