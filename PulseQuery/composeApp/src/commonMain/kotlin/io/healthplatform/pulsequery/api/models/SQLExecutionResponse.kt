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
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.builtins.MapSerializer
import kotlinx.serialization.builtins.nullable
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject

/**
 * Response model containing read-only SQL execution preview results.
 * @property `data` Tabular preview rows returned by DuckDB.
 * @property columns Ordered result column names.
 * @property error Validation or execution error message if execution failed.
 */
@Serializable(with = SQLExecutionResponse.Codec::class)
data class SQLExecutionResponse(
    /** Tabular preview rows returned by DuckDB. */
    @SerialName(value = "data") @Required val `data`: kotlin.collections.List<kotlin.collections.Map<kotlin.String, SqlRowValue>>,
    /** Ordered result column names. */
    @SerialName(value = "columns") @Required val columns: kotlin.collections.List<kotlin.String>,
    /** Validation or execution error message if execution failed. */
    @SerialName(value = "error") val error: kotlin.String? = null
) {
    /** JSON object codec for [SQLExecutionResponse] eliminating synthetic constructor bitmask branches. */
    object Codec : JsonObjectSerializer<SQLExecutionResponse>(
        "io.healthplatform.pulsequery.api.models.SQLExecutionResponse"
    ) {
        /** Serializer for `data`. */
        private val f0_dataSer = ListSerializer(MapSerializer(String.serializer(), JsonElement.serializer()))
        /** Serializer for `columns`. */
        private val f1_columnsSer = ListSerializer(String.serializer())
        /** Serializer for `error`. */
        private val f2_errorSer = String.serializer().nullable

        /**
         * Decodes a [SQLExecutionResponse] instance from [obj] using [json].
         *
         * @param json Active [Json] configuration.
         * @param obj Parsed JSON object payload.
         * @return Decoded [SQLExecutionResponse] instance.
         */
        override fun fromJsonObject(json: Json, obj: JsonObject): SQLExecutionResponse =
            SQLExecutionResponse(
                `data` = obj.reqField(json, "data", f0_dataSer),
                columns = obj.reqField(json, "columns", f1_columnsSer),
                error = obj.optField(json, "error", f2_errorSer, null)
            )

        /**
         * Writes serialized properties of [value] into [writer].
         *
         * @param writer Target [JsonObjectWriter] accumulator.
         * @param value Source [SQLExecutionResponse] instance.
         */
        override fun writeFields(writer: JsonObjectWriter, value: SQLExecutionResponse) {
            writer.putReq("data", f0_dataSer, value.`data`)
            writer.putReq("columns", f1_columnsSer, value.columns)
            writer.put("error", f2_errorSer, value.error, null)
        }
    }
}
