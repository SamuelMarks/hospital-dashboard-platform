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
 * OAuth2 access and refresh token response payload.
 * @property accessToken Signed JWT bearer access token.
 * @property tokenType OAuth2 token scheme ('bearer').
 * @property refreshToken Optional rotating refresh token.
 * @property expiresIn Access token lifetime in seconds.
 */
@Serializable(with = Token.Codec::class)
data class Token(
    /** Signed JWT bearer access token. */
    @SerialName(value = "access_token") @Required val accessToken: kotlin.String,
    /** OAuth2 token scheme ('bearer'). */
    @SerialName(value = "token_type") val tokenType: kotlin.String? = "bearer",
    /** Optional rotating refresh token. */
    @SerialName(value = "refresh_token") val refreshToken: kotlin.String? = null,
    /** Access token lifetime in seconds. */
    @SerialName(value = "expires_in") val expiresIn: kotlin.Int? = Codec.DEFAULT_EXPIRES_IN
) {
    /** JSON object codec for [Token] eliminating synthetic constructor bitmask branches. */
    object Codec : JsonObjectSerializer<Token>(
        "io.healthplatform.pulsequery.api.models.Token"
    ) {
        /** Default value for `expires_in`. */
        const val DEFAULT_EXPIRES_IN = 3600
        /** Serializer for `access_token`. */
        private val f0_accessTokenSer = String.serializer()
        /** Serializer for `token_type`. */
        private val f1_tokenTypeSer = String.serializer().nullable
        /** Serializer for `refresh_token`. */
        private val f2_refreshTokenSer = String.serializer().nullable
        /** Serializer for `expires_in`. */
        private val f3_expiresInSer = Int.serializer().nullable

        /**
         * Decodes a [Token] instance from [obj] using [json].
         *
         * @param json Active [Json] configuration.
         * @param obj Parsed JSON object payload.
         * @return Decoded [Token] instance.
         */
        override fun fromJsonObject(json: Json, obj: JsonObject): Token =
            Token(
                accessToken = obj.reqField(json, "access_token", f0_accessTokenSer),
                tokenType = obj.optField(json, "token_type", f1_tokenTypeSer, "bearer"),
                refreshToken = obj.optField(json, "refresh_token", f2_refreshTokenSer, null),
                expiresIn = obj.optField(json, "expires_in", f3_expiresInSer, DEFAULT_EXPIRES_IN)
            )

        /**
         * Writes serialized properties of [value] into [writer].
         *
         * @param writer Target [JsonObjectWriter] accumulator.
         * @param value Source [Token] instance.
         */
        override fun writeFields(writer: JsonObjectWriter, value: Token) {
            writer.putReq("access_token", f0_accessTokenSer, value.accessToken)
            writer.put("token_type", f1_tokenTypeSer, value.tokenType, "bearer")
            writer.put("refresh_token", f2_refreshTokenSer, value.refreshToken, null)
            writer.put("expires_in", f3_expiresInSer, value.expiresIn, DEFAULT_EXPIRES_IN)
        }
    }
}
