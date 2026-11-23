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
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.builtins.nullable
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject

/**
 * API Response model for a persisted Dashboard including ordered widgets and caller permission level.
 * @property name Human-readable dashboard display name.
 * @property id Unique database UUID of the dashboard.
 * @property ownerId UUID of the user who owns the dashboard.
 * @property permissionLevel Effective permission level for the caller ('OWNER', 'EDIT', or 'VIEW').
 * @property widgets Ordered widgets configured on the dashboard.
 */
@Serializable(with = DashboardResponse.Codec::class)
data class DashboardResponse(
    /** Human-readable dashboard display name. */
    @SerialName(value = "name") @Required val name: kotlin.String,
    /** Unique database UUID of the dashboard. */
    @SerialName(value = "id") @Required val id: kotlin.String,
    /** UUID of the user who owns the dashboard. */
    @SerialName(value = "owner_id") @Required val ownerId: kotlin.String,
    /** Effective permission level for the caller ('OWNER', 'EDIT', or 'VIEW'). */
    @SerialName(value = "permission_level") val permissionLevel: kotlin.String? = "OWNER",
    /** Ordered widgets configured on the dashboard. */
    @SerialName(value = "widgets") val widgets: kotlin.collections.List<WidgetResponse>? = null
) {
    /** JSON object codec for [DashboardResponse] eliminating synthetic constructor bitmask branches. */
    object Codec : JsonObjectSerializer<DashboardResponse>(
        "io.healthplatform.pulsequery.api.models.DashboardResponse"
    ) {
        /** Serializer for `name`. */
        private val f0_nameSer = String.serializer()
        /** Serializer for `id`. */
        private val f1_idSer = String.serializer()
        /** Serializer for `owner_id`. */
        private val f2_ownerIdSer = String.serializer()
        /** Serializer for `permission_level`. */
        private val f3_permissionLevelSer = String.serializer().nullable
        /** Serializer for `widgets`. */
        private val f4_widgetsSer = ListSerializer(WidgetResponse.serializer()).nullable

        /**
         * Decodes a [DashboardResponse] instance from [obj] using [json].
         *
         * @param json Active [Json] configuration.
         * @param obj Parsed JSON object payload.
         * @return Decoded [DashboardResponse] instance.
         */
        override fun fromJsonObject(json: Json, obj: JsonObject): DashboardResponse =
            DashboardResponse(
                name = obj.reqField(json, "name", f0_nameSer),
                id = obj.reqField(json, "id", f1_idSer),
                ownerId = obj.reqField(json, "owner_id", f2_ownerIdSer),
                permissionLevel = obj.optField(json, "permission_level", f3_permissionLevelSer, "OWNER"),
                widgets = obj.optField(json, "widgets", f4_widgetsSer, null)
            )

        /**
         * Writes serialized properties of [value] into [writer].
         *
         * @param writer Target [JsonObjectWriter] accumulator.
         * @param value Source [DashboardResponse] instance.
         */
        override fun writeFields(writer: JsonObjectWriter, value: DashboardResponse) {
            writer.putReq("name", f0_nameSer, value.name)
            writer.putReq("id", f1_idSer, value.id)
            writer.putReq("owner_id", f2_ownerIdSer, value.ownerId)
            writer.put("permission_level", f3_permissionLevelSer, value.permissionLevel, "OWNER")
            writer.put("widgets", f4_widgetsSer, value.widgets, null)
        }
    }
}
