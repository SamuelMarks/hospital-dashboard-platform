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
 * Represents a single widget's updated order and optional group during drag-and-drop reordering.
 * @property id UUID of the widget being reordered.
 * @property order Updated zero-based grid display index.
 * @property group Optional logical section or group label.
 */
@Serializable(with = WidgetReorderItem.Codec::class)
data class WidgetReorderItem(
    /** UUID of the widget being reordered. */
    @SerialName(value = "id") @Required val id: kotlin.String,
    /** Updated zero-based grid display index. */
    @SerialName(value = "order") @Required val order: kotlin.Int,
    /** Optional logical section or group label. */
    @SerialName(value = "group") val group: kotlin.String? = null
) {
    /** JSON object codec for [WidgetReorderItem] eliminating synthetic constructor bitmask branches. */
    object Codec : JsonObjectSerializer<WidgetReorderItem>(
        "io.healthplatform.pulsequery.api.models.WidgetReorderItem"
    ) {
        /** Serializer for `id`. */
        private val f0_idSer = String.serializer()
        /** Serializer for `order`. */
        private val f1_orderSer = Int.serializer()
        /** Serializer for `group`. */
        private val f2_groupSer = String.serializer().nullable

        /**
         * Decodes a [WidgetReorderItem] instance from [obj] using [json].
         *
         * @param json Active [Json] configuration.
         * @param obj Parsed JSON object payload.
         * @return Decoded [WidgetReorderItem] instance.
         */
        override fun fromJsonObject(json: Json, obj: JsonObject): WidgetReorderItem =
            WidgetReorderItem(
                id = obj.reqField(json, "id", f0_idSer),
                order = obj.reqField(json, "order", f1_orderSer),
                group = obj.optField(json, "group", f2_groupSer, null)
            )

        /**
         * Writes serialized properties of [value] into [writer].
         *
         * @param writer Target [JsonObjectWriter] accumulator.
         * @param value Source [WidgetReorderItem] instance.
         */
        override fun writeFields(writer: JsonObjectWriter, value: WidgetReorderItem) {
            writer.putReq("id", f0_idSer, value.id)
            writer.putReq("order", f1_orderSer, value.order)
            writer.put("group", f2_groupSer, value.group, null)
        }
    }
}
