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
 * Payload for sharing a dashboard with another user by email.
 * @property userEmail Email address of the collaborator receiving access.
 * @property permissionLevel Requested access level ('VIEW' or 'EDIT').
 */
@Serializable(with = DashboardShareCreate.Codec::class)
data class DashboardShareCreate(
    /** Email address of the collaborator receiving access. */
    @SerialName(value = "user_email") @Required val userEmail: kotlin.String,
    /** Requested access level ('VIEW' or 'EDIT'). */
    @SerialName(value = "permission_level") val permissionLevel: kotlin.String? = "VIEW"
) {
    /** JSON object codec for [DashboardShareCreate] eliminating synthetic constructor bitmask branches. */
    object Codec : JsonObjectSerializer<DashboardShareCreate>(
        "io.healthplatform.pulsequery.api.models.DashboardShareCreate"
    ) {
        /** Serializer for `user_email`. */
        private val f0_userEmailSer = String.serializer()
        /** Serializer for `permission_level`. */
        private val f1_permissionLevelSer = String.serializer().nullable

        /**
         * Decodes a [DashboardShareCreate] instance from [obj] using [json].
         *
         * @param json Active [Json] configuration.
         * @param obj Parsed JSON object payload.
         * @return Decoded [DashboardShareCreate] instance.
         */
        override fun fromJsonObject(json: Json, obj: JsonObject): DashboardShareCreate =
            DashboardShareCreate(
                userEmail = obj.reqField(json, "user_email", f0_userEmailSer),
                permissionLevel = obj.optField(json, "permission_level", f1_permissionLevelSer, "VIEW")
            )

        /**
         * Writes serialized properties of [value] into [writer].
         *
         * @param writer Target [JsonObjectWriter] accumulator.
         * @param value Source [DashboardShareCreate] instance.
         */
        override fun writeFields(writer: JsonObjectWriter, value: DashboardShareCreate) {
            writer.putReq("user_email", f0_userEmailSer, value.userEmail)
            writer.put("permission_level", f1_permissionLevelSer, value.permissionLevel, "VIEW")
        }
    }
}
