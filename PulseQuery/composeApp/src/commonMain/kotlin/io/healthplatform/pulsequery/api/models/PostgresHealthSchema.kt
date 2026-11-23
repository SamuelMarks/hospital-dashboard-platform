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
 * Schema for PostgreSQL connectivity status.
 * @property status Connection status (e.g. connected, error, unknown).
 * @property latencyMs Round-trip response latency in milliseconds.
 * @property details Diagnostic details or host information.
 * @property error Error message if connection failed.
 */
@Serializable(with = PostgresHealthSchema.Codec::class)
data class PostgresHealthSchema(
    /** Connection status (e.g. connected, error, unknown). */
    @SerialName(value = "status") @Required val status: kotlin.String,
    /** Round-trip response latency in milliseconds. */
    @SerialName(value = "latency_ms") val latencyMs: kotlin.Double? = null,
    /** Diagnostic details or host information. */
    @SerialName(value = "details") val details: kotlin.String? = null,
    /** Error message if connection failed. */
    @SerialName(value = "error") val error: kotlin.String? = null
) {
    /** JSON object codec for [PostgresHealthSchema] eliminating synthetic constructor bitmask branches. */
    object Codec : JsonObjectSerializer<PostgresHealthSchema>(
        "io.healthplatform.pulsequery.api.models.PostgresHealthSchema"
    ) {
        /** Serializer for `status`. */
        private val f0_statusSer = String.serializer()
        /** Serializer for `latency_ms`. */
        private val f1_latencyMsSer = Double.serializer().nullable
        /** Serializer for `details`. */
        private val f2_detailsSer = String.serializer().nullable
        /** Serializer for `error`. */
        private val f3_errorSer = String.serializer().nullable

        /**
         * Decodes a [PostgresHealthSchema] instance from [obj] using [json].
         *
         * @param json Active [Json] configuration.
         * @param obj Parsed JSON object payload.
         * @return Decoded [PostgresHealthSchema] instance.
         */
        override fun fromJsonObject(json: Json, obj: JsonObject): PostgresHealthSchema =
            PostgresHealthSchema(
                status = obj.reqField(json, "status", f0_statusSer),
                latencyMs = obj.optField(json, "latency_ms", f1_latencyMsSer, null),
                details = obj.optField(json, "details", f2_detailsSer, null),
                error = obj.optField(json, "error", f3_errorSer, null)
            )

        /**
         * Writes serialized properties of [value] into [writer].
         *
         * @param writer Target [JsonObjectWriter] accumulator.
         * @param value Source [PostgresHealthSchema] instance.
         */
        override fun writeFields(writer: JsonObjectWriter, value: PostgresHealthSchema) {
            writer.putReq("status", f0_statusSer, value.status)
            writer.put("latency_ms", f1_latencyMsSer, value.latencyMs, null)
            writer.put("details", f2_detailsSer, value.details, null)
            writer.put("error", f3_errorSer, value.error, null)
        }
    }
}
