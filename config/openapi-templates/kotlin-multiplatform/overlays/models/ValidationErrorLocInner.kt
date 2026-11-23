/**
 * Location segment model for FastAPI HTTP 422 validation errors.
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
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject

/**
 * Represents a path segment within a [ValidationError.loc] location array.
 */
@Serializable(with = ValidationErrorLocInner.Codec::class)
class ValidationErrorLocInner {
    /** JSON object codec for [ValidationErrorLocInner]. */
    object Codec : JsonObjectSerializer<ValidationErrorLocInner>(
        "io.healthplatform.pulsequery.api.models.ValidationErrorLocInner"
    ) {
        /**
         * Decodes a [ValidationErrorLocInner] marker from [obj] using [json].
         *
         * @param json Active [Json] configuration.
         * @param obj Parsed JSON object payload.
         * @return Decoded [ValidationErrorLocInner] instance.
         */
        override fun fromJsonObject(json: Json, obj: JsonObject): ValidationErrorLocInner =
            ValidationErrorLocInner()

        /**
         * Writes fields for [value] into [writer] (no-op for empty union marker).
         *
         * @param writer Target [JsonObjectWriter] accumulator.
         * @param value Source [ValidationErrorLocInner] instance.
         */
        override fun writeFields(writer: JsonObjectWriter, value: ValidationErrorLocInner) = Unit
    }
}
