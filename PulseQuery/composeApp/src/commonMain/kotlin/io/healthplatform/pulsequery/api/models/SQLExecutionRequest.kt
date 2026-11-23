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
 * Request model for executing read-only SQL and returning a tabular preview result.
 * @property sql Read-only DuckDB SQL query string to execute.
 * @property maxRows Maximum number of preview rows to return (`1`-`1000`).
 * @property globalParams Strongly typed global dashboard filter parameters injected into {{global_*}} placeholders.
 */
@Serializable(with = SQLExecutionRequest.Codec::class)
data class SQLExecutionRequest(
    /** Read-only DuckDB SQL query string to execute. */
    @SerialName(value = "sql") @Required val sql: kotlin.String,
    /** Maximum number of preview rows to return (`1`-`1000`). */
    @SerialName(value = "max_rows") val maxRows: kotlin.Int? = null,
    /** Strongly typed global dashboard filter parameters injected into {{global_*}} placeholders. */
    @SerialName(value = "global_params") val globalParams: GlobalFilterParams? = null
) {
    /** JSON object codec for [SQLExecutionRequest] eliminating synthetic constructor bitmask branches. */
    object Codec : JsonObjectSerializer<SQLExecutionRequest>(
        "io.healthplatform.pulsequery.api.models.SQLExecutionRequest"
    ) {
        /** Serializer for `sql`. */
        private val f0_sqlSer = String.serializer()
        /** Serializer for `max_rows`. */
        private val f1_maxRowsSer = Int.serializer().nullable
        /** Serializer for `global_params`. */
        private val f2_globalParamsSer = GlobalFilterParams.serializer().nullable

        /**
         * Decodes a [SQLExecutionRequest] instance from [obj] using [json].
         *
         * @param json Active [Json] configuration.
         * @param obj Parsed JSON object payload.
         * @return Decoded [SQLExecutionRequest] instance.
         */
        override fun fromJsonObject(json: Json, obj: JsonObject): SQLExecutionRequest =
            SQLExecutionRequest(
                sql = obj.reqField(json, "sql", f0_sqlSer),
                maxRows = obj.optField(json, "max_rows", f1_maxRowsSer, null),
                globalParams = obj.optField(json, "global_params", f2_globalParamsSer, null)
            )

        /**
         * Writes serialized properties of [value] into [writer].
         *
         * @param writer Target [JsonObjectWriter] accumulator.
         * @param value Source [SQLExecutionRequest] instance.
         */
        override fun writeFields(writer: JsonObjectWriter, value: SQLExecutionRequest) {
            writer.putReq("sql", f0_sqlSer, value.sql)
            writer.put("max_rows", f1_maxRowsSer, value.maxRows, null)
            writer.put("global_params", f2_globalParamsSer, value.globalParams, null)
        }
    }
}
