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
 * Schema for dataset re-ingestion operation result.
 * @property success True if re-ingestion completed without fatal errors.
 * @property message Status message describing the result.
 * @property tables Updated table row counts.
 */
@Serializable(with = ReingestResponse.Codec::class)
data class ReingestResponse(
    /** True if re-ingestion completed without fatal errors. */
    @SerialName(value = "success") @Required val success: kotlin.Boolean,
    /** Status message describing the result. */
    @SerialName(value = "message") @Required val message: kotlin.String,
    /** Updated table row counts. */
    @SerialName(value = "tables") val tables: kotlin.collections.Map<kotlin.String, kotlin.Int>? = null
) {
    /** JSON object codec for [ReingestResponse] eliminating synthetic constructor bitmask branches. */
    object Codec : JsonObjectSerializer<ReingestResponse>(
        "io.healthplatform.pulsequery.api.models.ReingestResponse"
    ) {
        /** Serializer for `success`. */
        private val f0_successSer = Boolean.serializer()
        /** Serializer for `message`. */
        private val f1_messageSer = String.serializer()
        /** Serializer for `tables`. */
        private val f2_tablesSer = MapSerializer(String.serializer(), Int.serializer()).nullable

        /**
         * Decodes a [ReingestResponse] instance from [obj] using [json].
         *
         * @param json Active [Json] configuration.
         * @param obj Parsed JSON object payload.
         * @return Decoded [ReingestResponse] instance.
         */
        override fun fromJsonObject(json: Json, obj: JsonObject): ReingestResponse =
            ReingestResponse(
                success = obj.reqField(json, "success", f0_successSer),
                message = obj.reqField(json, "message", f1_messageSer),
                tables = obj.optField(json, "tables", f2_tablesSer, null)
            )

        /**
         * Writes serialized properties of [value] into [writer].
         *
         * @param writer Target [JsonObjectWriter] accumulator.
         * @param value Source [ReingestResponse] instance.
         */
        override fun writeFields(writer: JsonObjectWriter, value: ReingestResponse) {
            writer.putReq("success", f0_successSer, value.success)
            writer.putReq("message", f1_messageSer, value.message)
            writer.put("tables", f2_tablesSer, value.tables, null)
        }
    }
}
