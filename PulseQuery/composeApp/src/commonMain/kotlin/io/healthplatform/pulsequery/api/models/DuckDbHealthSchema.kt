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
import kotlinx.serialization.builtins.MapSerializer
import kotlinx.serialization.builtins.nullable
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject

/**
 * Schema for DuckDB analytics engine status.
 * @property status Storage and query engine status (e.g. ready, error).
 * @property path Database file path.
 * @property tables Map of table names to row counts.
 * @property totalTables Total number of registered analytics tables.
 * @property error Error message if storage validation failed.
 * @property jaebDuckdbPath Resolved path to read-only Jaeb T1D DuckDB file.
 * @property jaebAttached True if Jaeb T1D DuckDB is attached in read-only mode.
 */
@Serializable(with = DuckDbHealthSchema.Codec::class)
data class DuckDbHealthSchema(
    /** Storage and query engine status (e.g. ready, error). */
    @SerialName(value = "status") @Required val status: kotlin.String,
    /** Database file path. */
    @SerialName(value = "path") val path: kotlin.String? = null,
    /** Map of table names to row counts. */
    @SerialName(value = "tables") val tables: kotlin.collections.Map<kotlin.String, kotlin.Int>? = null,
    /** Total number of registered analytics tables. */
    @SerialName(value = "total_tables") val totalTables: kotlin.Int? = 0,
    /** Error message if storage validation failed. */
    @SerialName(value = "error") val error: kotlin.String? = null,
    /** Resolved path to read-only Jaeb T1D DuckDB file. */
    @SerialName(value = "jaeb_duckdb_path") val jaebDuckdbPath: kotlin.String? = null,
    /** True if Jaeb T1D DuckDB is attached in read-only mode. */
    @SerialName(value = "jaeb_attached") val jaebAttached: kotlin.Boolean? = false
) {
    /** JSON object codec for [DuckDbHealthSchema] eliminating synthetic constructor bitmask branches. */
    object Codec : JsonObjectSerializer<DuckDbHealthSchema>(
        "io.healthplatform.pulsequery.api.models.DuckDbHealthSchema"
    ) {
        /** Serializer for `status`. */
        private val f0_statusSer = String.serializer()
        /** Serializer for `path`. */
        private val f1_pathSer = String.serializer().nullable
        /** Serializer for `tables`. */
        private val f2_tablesSer = MapSerializer(String.serializer(), Int.serializer()).nullable
        /** Serializer for `total_tables`. */
        private val f3_totalTablesSer = Int.serializer().nullable
        /** Serializer for `error`. */
        private val f4_errorSer = String.serializer().nullable
        /** Serializer for `jaeb_duckdb_path`. */
        private val f5_jaebDuckdbPathSer = String.serializer().nullable
        /** Serializer for `jaeb_attached`. */
        private val f6_jaebAttachedSer = Boolean.serializer().nullable

        /**
         * Decodes a [DuckDbHealthSchema] instance from [obj] using [json].
         *
         * @param json Active [Json] configuration.
         * @param obj Parsed JSON object payload.
         * @return Decoded [DuckDbHealthSchema] instance.
         */
        override fun fromJsonObject(json: Json, obj: JsonObject): DuckDbHealthSchema =
            DuckDbHealthSchema(
                status = obj.reqField(json, "status", f0_statusSer),
                path = obj.optField(json, "path", f1_pathSer, null),
                tables = obj.optField(json, "tables", f2_tablesSer, null),
                totalTables = obj.optField(json, "total_tables", f3_totalTablesSer, 0),
                error = obj.optField(json, "error", f4_errorSer, null),
                jaebDuckdbPath = obj.optField(json, "jaeb_duckdb_path", f5_jaebDuckdbPathSer, null),
                jaebAttached = obj.optField(json, "jaeb_attached", f6_jaebAttachedSer, false)
            )

        /**
         * Writes serialized properties of [value] into [writer].
         *
         * @param writer Target [JsonObjectWriter] accumulator.
         * @param value Source [DuckDbHealthSchema] instance.
         */
        override fun writeFields(writer: JsonObjectWriter, value: DuckDbHealthSchema) {
            writer.putReq("status", f0_statusSer, value.status)
            writer.put("path", f1_pathSer, value.path, null)
            writer.put("tables", f2_tablesSer, value.tables, null)
            writer.put("total_tables", f3_totalTablesSer, value.totalTables, 0)
            writer.put("error", f4_errorSer, value.error, null)
            writer.put("jaeb_duckdb_path", f5_jaebDuckdbPathSer, value.jaebDuckdbPath, null)
            writer.put("jaeb_attached", f6_jaebAttachedSer, value.jaebAttached, false)
        }
    }
}
