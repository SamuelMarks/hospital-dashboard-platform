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
import kotlinx.serialization.builtins.nullable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject

/**
 * Generated OpenAPI data transfer model [HTTPValidationError].
 * @property detail Wire `detail` attribute defined by the [HTTPValidationError] OpenAPI schema.
 */
@Serializable(with = HTTPValidationError.Codec::class)
data class HTTPValidationError(
    /** Wire `detail` attribute defined by the [HTTPValidationError] OpenAPI schema. */
    @SerialName(value = "detail") val detail: kotlin.collections.List<ValidationError>? = null
) {
    /** JSON object codec for [HTTPValidationError] eliminating synthetic constructor bitmask branches. */
    object Codec : JsonObjectSerializer<HTTPValidationError>(
        "io.healthplatform.pulsequery.api.models.HTTPValidationError"
    ) {
        /** Serializer for `detail`. */
        private val f0_detailSer = ListSerializer(ValidationError.serializer()).nullable

        /**
         * Decodes a [HTTPValidationError] instance from [obj] using [json].
         *
         * @param json Active [Json] configuration.
         * @param obj Parsed JSON object payload.
         * @return Decoded [HTTPValidationError] instance.
         */
        override fun fromJsonObject(json: Json, obj: JsonObject): HTTPValidationError =
            HTTPValidationError(
                detail = obj.optField(json, "detail", f0_detailSer, null)
            )

        /**
         * Writes serialized properties of [value] into [writer].
         *
         * @param writer Target [JsonObjectWriter] accumulator.
         * @param value Source [HTTPValidationError] instance.
         */
        override fun writeFields(writer: JsonObjectWriter, value: HTTPValidationError) {
            writer.put("detail", f0_detailSer, value.detail, null)
        }
    }
}
