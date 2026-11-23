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
 * Payload for registering a new user account.
 * @property email Unique email address for login and notifications.
 * @property password Account password (1-128 characters).
 * @property languagePreference Preferred UI and API locale ('en', 'es', or 'fr').
 */
@Serializable(with = UserCreate.Codec::class)
data class UserCreate(
    /** Unique email address for login and notifications. */
    @SerialName(value = "email") @Required val email: kotlin.String,
    /** Account password (1-128 characters). */
    @SerialName(value = "password") @Required val password: kotlin.String,
    /** Preferred UI and API locale ('en', 'es', or 'fr'). */
    @SerialName(value = "language_preference") val languagePreference: kotlin.String? = "en"
) {
    /** JSON object codec for [UserCreate] eliminating synthetic constructor bitmask branches. */
    object Codec : JsonObjectSerializer<UserCreate>(
        "io.healthplatform.pulsequery.api.models.UserCreate"
    ) {
        /** Serializer for `email`. */
        private val f0_emailSer = String.serializer()
        /** Serializer for `password`. */
        private val f1_passwordSer = String.serializer()
        /** Serializer for `language_preference`. */
        private val f2_languagePreferenceSer = String.serializer().nullable

        /**
         * Decodes a [UserCreate] instance from [obj] using [json].
         *
         * @param json Active [Json] configuration.
         * @param obj Parsed JSON object payload.
         * @return Decoded [UserCreate] instance.
         */
        override fun fromJsonObject(json: Json, obj: JsonObject): UserCreate =
            UserCreate(
                email = obj.reqField(json, "email", f0_emailSer),
                password = obj.reqField(json, "password", f1_passwordSer),
                languagePreference = obj.optField(json, "language_preference", f2_languagePreferenceSer, "en")
            )

        /**
         * Writes serialized properties of [value] into [writer].
         *
         * @param writer Target [JsonObjectWriter] accumulator.
         * @param value Source [UserCreate] instance.
         */
        override fun writeFields(writer: JsonObjectWriter, value: UserCreate) {
            writer.putReq("email", f0_emailSer, value.email)
            writer.putReq("password", f1_passwordSer, value.password)
            writer.put("language_preference", f2_languagePreferenceSer, value.languagePreference, "en")
        }
    }
}
