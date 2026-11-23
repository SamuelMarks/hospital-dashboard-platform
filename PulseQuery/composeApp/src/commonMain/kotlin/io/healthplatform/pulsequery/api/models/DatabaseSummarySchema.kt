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
 * Schema for boolean connectivity summary across PostgreSQL and DuckDB.
 * @property postgres True if PostgreSQL is connected and reachable.
 * @property duckdb True if DuckDB analytics storage is ready.
 */
@Serializable(with = DatabaseSummarySchema.Codec::class)
data class DatabaseSummarySchema(
    /** True if PostgreSQL is connected and reachable. */
    @SerialName(value = "postgres") val postgres: kotlin.Boolean? = true,
    /** True if DuckDB analytics storage is ready. */
    @SerialName(value = "duckdb") val duckdb: kotlin.Boolean? = true
) {
    /** JSON object codec for [DatabaseSummarySchema] eliminating synthetic constructor bitmask branches. */
    object Codec : JsonObjectSerializer<DatabaseSummarySchema>(
        "io.healthplatform.pulsequery.api.models.DatabaseSummarySchema"
    ) {
        /** Serializer for `postgres`. */
        private val f0_postgresSer = Boolean.serializer().nullable
        /** Serializer for `duckdb`. */
        private val f1_duckdbSer = Boolean.serializer().nullable

        /**
         * Decodes a [DatabaseSummarySchema] instance from [obj] using [json].
         *
         * @param json Active [Json] configuration.
         * @param obj Parsed JSON object payload.
         * @return Decoded [DatabaseSummarySchema] instance.
         */
        override fun fromJsonObject(json: Json, obj: JsonObject): DatabaseSummarySchema =
            DatabaseSummarySchema(
                postgres = obj.optField(json, "postgres", f0_postgresSer, true),
                duckdb = obj.optField(json, "duckdb", f1_duckdbSer, true)
            )

        /**
         * Writes serialized properties of [value] into [writer].
         *
         * @param writer Target [JsonObjectWriter] accumulator.
         * @param value Source [DatabaseSummarySchema] instance.
         */
        override fun writeFields(writer: JsonObjectWriter, value: DatabaseSummarySchema) {
            writer.put("postgres", f0_postgresSer, value.postgres, true)
            writer.put("duckdb", f1_duckdbSer, value.duckdb, true)
        }
    }
}
