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
 * Payload requesting rotation or revocation of an active refresh token.
 * @property refreshToken Optional refresh token string (omitted when sent via HttpOnly cookie).
 */
@Serializable(with = RefreshTokenRequest.Codec::class)
data class RefreshTokenRequest(
    /** Optional refresh token string (omitted when sent via HttpOnly cookie). */
    @SerialName(value = "refresh_token") val refreshToken: kotlin.String? = null
) {
    /** JSON object codec for [RefreshTokenRequest] eliminating synthetic constructor bitmask branches. */
    object Codec : JsonObjectSerializer<RefreshTokenRequest>(
        "io.healthplatform.pulsequery.api.models.RefreshTokenRequest"
    ) {
        /** Serializer for `refresh_token`. */
        private val f0_refreshTokenSer = String.serializer().nullable

        /**
         * Decodes a [RefreshTokenRequest] instance from [obj] using [json].
         *
         * @param json Active [Json] configuration.
         * @param obj Parsed JSON object payload.
         * @return Decoded [RefreshTokenRequest] instance.
         */
        override fun fromJsonObject(json: Json, obj: JsonObject): RefreshTokenRequest =
            RefreshTokenRequest(
                refreshToken = obj.optField(json, "refresh_token", f0_refreshTokenSer, null)
            )

        /**
         * Writes serialized properties of [value] into [writer].
         *
         * @param writer Target [JsonObjectWriter] accumulator.
         * @param value Source [RefreshTokenRequest] instance.
         */
        override fun writeFields(writer: JsonObjectWriter, value: RefreshTokenRequest) {
            writer.put("refresh_token", f0_refreshTokenSer, value.refreshToken, null)
        }
    }
}
