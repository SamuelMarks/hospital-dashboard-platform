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
 * Strict creation configuration schema for Static Text/Markdown widgets.
 * @property content Markdown text content rendered inside the widget.
 * @property x Horizontal grid X position (0-12).
 * @property y Vertical grid Y position.
 * @property w Widget width in 12-column grid units.
 * @property h Widget height in grid row units.
 * @property subtitle Wire `subtitle` attribute defined by the [TextConfig] OpenAPI schema.
 * @property description Wire `description` attribute defined by the [TextConfig] OpenAPI schema.
 */
@Serializable(with = TextConfig.Codec::class)
data class TextConfig(
    /** Markdown text content rendered inside the widget. */
    @SerialName(value = "content") @Required val content: kotlin.String,
    /** Horizontal grid X position (0-12). */
    @SerialName(value = "x") val x: kotlin.Int? = 0,
    /** Vertical grid Y position. */
    @SerialName(value = "y") val y: kotlin.Int? = 0,
    /** Widget width in 12-column grid units. */
    @SerialName(value = "w") val w: kotlin.Int? = Codec.DEFAULT_W,
    /** Widget height in grid row units. */
    @SerialName(value = "h") val h: kotlin.Int? = Codec.DEFAULT_H,
    /** Wire `subtitle` attribute defined by the [TextConfig] OpenAPI schema. */
    @SerialName(value = "subtitle") val subtitle: kotlin.String? = null,
    /** Wire `description` attribute defined by the [TextConfig] OpenAPI schema. */
    @SerialName(value = "description") val description: kotlin.String? = null
) {
    /** JSON object codec for [TextConfig] eliminating synthetic constructor bitmask branches. */
    object Codec : JsonObjectSerializer<TextConfig>(
        "io.healthplatform.pulsequery.api.models.TextConfig"
    ) {
        /** Default value for `w`. */
        const val DEFAULT_W = 6
        /** Default value for `h`. */
        const val DEFAULT_H = 4
        /** Serializer for `content`. */
        private val f0_contentSer = String.serializer()
        /** Serializer for `x`. */
        private val f1_xSer = Int.serializer().nullable
        /** Serializer for `y`. */
        private val f2_ySer = Int.serializer().nullable
        /** Serializer for `w`. */
        private val f3_wSer = Int.serializer().nullable
        /** Serializer for `h`. */
        private val f4_hSer = Int.serializer().nullable
        /** Serializer for `subtitle`. */
        private val f5_subtitleSer = String.serializer().nullable
        /** Serializer for `description`. */
        private val f6_descriptionSer = String.serializer().nullable

        /**
         * Decodes a [TextConfig] instance from [obj] using [json].
         *
         * @param json Active [Json] configuration.
         * @param obj Parsed JSON object payload.
         * @return Decoded [TextConfig] instance.
         */
        override fun fromJsonObject(json: Json, obj: JsonObject): TextConfig =
            TextConfig(
                content = obj.reqField(json, "content", f0_contentSer),
                x = obj.optField(json, "x", f1_xSer, 0),
                y = obj.optField(json, "y", f2_ySer, 0),
                w = obj.optField(json, "w", f3_wSer, DEFAULT_W),
                h = obj.optField(json, "h", f4_hSer, DEFAULT_H),
                subtitle = obj.optField(json, "subtitle", f5_subtitleSer, null),
                description = obj.optField(json, "description", f6_descriptionSer, null)
            )

        /**
         * Writes serialized properties of [value] into [writer].
         *
         * @param writer Target [JsonObjectWriter] accumulator.
         * @param value Source [TextConfig] instance.
         */
        override fun writeFields(writer: JsonObjectWriter, value: TextConfig) {
            writer.putReq("content", f0_contentSer, value.content)
            writer.put("x", f1_xSer, value.x, 0)
            writer.put("y", f2_ySer, value.y, 0)
            writer.put("w", f3_wSer, value.w, DEFAULT_W)
            writer.put("h", f4_hSer, value.h, DEFAULT_H)
            writer.put("subtitle", f5_subtitleSer, value.subtitle, null)
            writer.put("description", f6_descriptionSer, value.description, null)
        }
    }
}
