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
 * Public representation of a registered user returned by the API.
 * @property id Unique database UUID of the user.
 * @property email Registered email address of the user.
 * @property isActive True when the user account is active.
 * @property isAdmin True when the user holds administrative privileges.
 * @property role Assigned clinical or administrative RBAC role.
 * @property languagePreference Preferred UI and API locale ('en', 'es', or 'fr').
 */
@Serializable(with = UserResponse.Codec::class)
data class UserResponse(
    /** Unique database UUID of the user. */
    @SerialName(value = "id") @Required val id: kotlin.String,
    /** Registered email address of the user. */
    @SerialName(value = "email") @Required val email: kotlin.String,
    /** True when the user account is active. */
    @SerialName(value = "is_active") @Required val isActive: kotlin.Boolean,
    /** True when the user holds administrative privileges. */
    @SerialName(value = "is_admin") @Required val isAdmin: kotlin.Boolean,
    /** Assigned clinical or administrative RBAC role. */
    @SerialName(value = "role") val role: kotlin.String? = "DATA_ANALYST",
    /** Preferred UI and API locale ('en', 'es', or 'fr'). */
    @SerialName(value = "language_preference") val languagePreference: kotlin.String? = "en"
) {
    /** JSON object codec for [UserResponse] eliminating synthetic constructor bitmask branches. */
    object Codec : JsonObjectSerializer<UserResponse>(
        "io.healthplatform.pulsequery.api.models.UserResponse"
    ) {
        /** Serializer for `id`. */
        private val f0_idSer = String.serializer()
        /** Serializer for `email`. */
        private val f1_emailSer = String.serializer()
        /** Serializer for `is_active`. */
        private val f2_isActiveSer = Boolean.serializer()
        /** Serializer for `is_admin`. */
        private val f3_isAdminSer = Boolean.serializer()
        /** Serializer for `role`. */
        private val f4_roleSer = String.serializer().nullable
        /** Serializer for `language_preference`. */
        private val f5_languagePreferenceSer = String.serializer().nullable

        /**
         * Decodes a [UserResponse] instance from [obj] using [json].
         *
         * @param json Active [Json] configuration.
         * @param obj Parsed JSON object payload.
         * @return Decoded [UserResponse] instance.
         */
        override fun fromJsonObject(json: Json, obj: JsonObject): UserResponse =
            UserResponse(
                id = obj.reqField(json, "id", f0_idSer),
                email = obj.reqField(json, "email", f1_emailSer),
                isActive = obj.reqField(json, "is_active", f2_isActiveSer),
                isAdmin = obj.reqField(json, "is_admin", f3_isAdminSer),
                role = obj.optField(json, "role", f4_roleSer, "DATA_ANALYST"),
                languagePreference = obj.optField(json, "language_preference", f5_languagePreferenceSer, "en")
            )

        /**
         * Writes serialized properties of [value] into [writer].
         *
         * @param writer Target [JsonObjectWriter] accumulator.
         * @param value Source [UserResponse] instance.
         */
        override fun writeFields(writer: JsonObjectWriter, value: UserResponse) {
            writer.putReq("id", f0_idSer, value.id)
            writer.putReq("email", f1_emailSer, value.email)
            writer.putReq("is_active", f2_isActiveSer, value.isActive)
            writer.putReq("is_admin", f3_isAdminSer, value.isAdmin)
            writer.put("role", f4_roleSer, value.role, "DATA_ANALYST")
            writer.put("language_preference", f5_languagePreferenceSer, value.languagePreference, "en")
        }
    }
}
