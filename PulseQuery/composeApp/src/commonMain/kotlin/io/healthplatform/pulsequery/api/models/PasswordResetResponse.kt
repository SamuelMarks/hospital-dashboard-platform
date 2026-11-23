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
 * Status confirmation after password reset or recovery email dispatch.
 * @property message Localized status confirmation message.
 * @property resetToken Optional development/test reset token when SMTP is unconfigured.
 */
@Serializable(with = PasswordResetResponse.Codec::class)
data class PasswordResetResponse(
    /** Localized status confirmation message. */
    @SerialName(value = "message") @Required val message: kotlin.String,
    /** Optional development/test reset token when SMTP is unconfigured. */
    @SerialName(value = "reset_token") val resetToken: kotlin.String? = null
) {
    /** JSON object codec for [PasswordResetResponse] eliminating synthetic constructor bitmask branches. */
    object Codec : JsonObjectSerializer<PasswordResetResponse>(
        "io.healthplatform.pulsequery.api.models.PasswordResetResponse"
    ) {
        /** Serializer for `message`. */
        private val f0_messageSer = String.serializer()
        /** Serializer for `reset_token`. */
        private val f1_resetTokenSer = String.serializer().nullable

        /**
         * Decodes a [PasswordResetResponse] instance from [obj] using [json].
         *
         * @param json Active [Json] configuration.
         * @param obj Parsed JSON object payload.
         * @return Decoded [PasswordResetResponse] instance.
         */
        override fun fromJsonObject(json: Json, obj: JsonObject): PasswordResetResponse =
            PasswordResetResponse(
                message = obj.reqField(json, "message", f0_messageSer),
                resetToken = obj.optField(json, "reset_token", f1_resetTokenSer, null)
            )

        /**
         * Writes serialized properties of [value] into [writer].
         *
         * @param writer Target [JsonObjectWriter] accumulator.
         * @param value Source [PasswordResetResponse] instance.
         */
        override fun writeFields(writer: JsonObjectWriter, value: PasswordResetResponse) {
            writer.putReq("message", f0_messageSer, value.message)
            writer.put("reset_token", f1_resetTokenSer, value.resetToken, null)
        }
    }
}
