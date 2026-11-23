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
 * Payload reporting a user's candidate vote and optional execution telemetry.
 * @property isSelected True when marking this candidate as selected.
 * @property executionSuccess Optional client-observed execution success telemetry.
 * @property errorMessage Optional client-observed execution error message.
 */
@Serializable(with = FeedbackUpdate.Codec::class)
data class FeedbackUpdate(
    /** True when marking this candidate as selected. */
    @SerialName(value = "is_selected") val isSelected: kotlin.Boolean? = true,
    /** Optional client-observed execution success telemetry. */
    @SerialName(value = "execution_success") val executionSuccess: kotlin.Boolean? = null,
    /** Optional client-observed execution error message. */
    @SerialName(value = "error_message") val errorMessage: kotlin.String? = null
) {
    /** JSON object codec for [FeedbackUpdate] eliminating synthetic constructor bitmask branches. */
    object Codec : JsonObjectSerializer<FeedbackUpdate>(
        "io.healthplatform.pulsequery.api.models.FeedbackUpdate"
    ) {
        /** Serializer for `is_selected`. */
        private val f0_isSelectedSer = Boolean.serializer().nullable
        /** Serializer for `execution_success`. */
        private val f1_executionSuccessSer = Boolean.serializer().nullable
        /** Serializer for `error_message`. */
        private val f2_errorMessageSer = String.serializer().nullable

        /**
         * Decodes a [FeedbackUpdate] instance from [obj] using [json].
         *
         * @param json Active [Json] configuration.
         * @param obj Parsed JSON object payload.
         * @return Decoded [FeedbackUpdate] instance.
         */
        override fun fromJsonObject(json: Json, obj: JsonObject): FeedbackUpdate =
            FeedbackUpdate(
                isSelected = obj.optField(json, "is_selected", f0_isSelectedSer, true),
                executionSuccess = obj.optField(json, "execution_success", f1_executionSuccessSer, null),
                errorMessage = obj.optField(json, "error_message", f2_errorMessageSer, null)
            )

        /**
         * Writes serialized properties of [value] into [writer].
         *
         * @param writer Target [JsonObjectWriter] accumulator.
         * @param value Source [FeedbackUpdate] instance.
         */
        override fun writeFields(writer: JsonObjectWriter, value: FeedbackUpdate) {
            writer.put("is_selected", f0_isSelectedSer, value.isSelected, true)
            writer.put("execution_success", f1_executionSuccessSer, value.executionSuccess, null)
            writer.put("error_message", f2_errorMessageSer, value.errorMessage, null)
        }
    }
}
