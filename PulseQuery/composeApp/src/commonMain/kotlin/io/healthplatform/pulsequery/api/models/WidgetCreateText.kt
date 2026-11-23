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
 * Payload for creating a static Markdown Text Widget (`type=\"TEXT\"`).
 * @property title Display title of the widget.
 * @property type Discriminator literal identifying a static Markdown text widget.
 * @property config Text-specific widget configuration.
 * @property subtitle Optional subtitle or caption explaining what the widget displays.
 * @property visualization Fixed visualization ID for text widgets.
 */
@Serializable(with = WidgetCreateText.Codec::class)
data class WidgetCreateText(
    /** Display title of the widget. */
    @SerialName(value = "title") @Required val title: kotlin.String,
    /** Discriminator literal identifying a static Markdown text widget. */
    @SerialName(value = "type") @Required val type: WidgetCreateText.Type,
    /** Text-specific widget configuration. */
    @SerialName(value = "config") @Required val config: TextConfig,
    /** Optional subtitle or caption explaining what the widget displays. */
    @SerialName(value = "subtitle") val subtitle: kotlin.String? = null,
    /** Fixed visualization ID for text widgets. */
    @SerialName(value = "visualization") val visualization: WidgetCreateText.Visualization? = Visualization.markdown
) {
    /** JSON object codec for [WidgetCreateText] eliminating synthetic constructor bitmask branches. */
    object Codec : JsonObjectSerializer<WidgetCreateText>(
        "io.healthplatform.pulsequery.api.models.WidgetCreateText"
    ) {
        /** Serializer for `title`. */
        private val f0_titleSer = String.serializer()
        /** Serializer for `type`. */
        private val f1_typeSer = WidgetCreateText.Type.serializer()
        /** Serializer for `config`. */
        private val f2_configSer = TextConfig.serializer()
        /** Serializer for `subtitle`. */
        private val f3_subtitleSer = String.serializer().nullable
        /** Serializer for `visualization`. */
        private val f4_visualizationSer = WidgetCreateText.Visualization.serializer().nullable

        /**
         * Decodes a [WidgetCreateText] instance from [obj] using [json].
         *
         * @param json Active [Json] configuration.
         * @param obj Parsed JSON object payload.
         * @return Decoded [WidgetCreateText] instance.
         */
        override fun fromJsonObject(json: Json, obj: JsonObject): WidgetCreateText =
            WidgetCreateText(
                title = obj.reqField(json, "title", f0_titleSer),
                type = obj.reqField(json, "type", f1_typeSer),
                config = obj.reqField(json, "config", f2_configSer),
                subtitle = obj.optField(json, "subtitle", f3_subtitleSer, null),
                visualization = obj.optField(json, "visualization", f4_visualizationSer, Visualization.markdown)
            )

        /**
         * Writes serialized properties of [value] into [writer].
         *
         * @param writer Target [JsonObjectWriter] accumulator.
         * @param value Source [WidgetCreateText] instance.
         */
        override fun writeFields(writer: JsonObjectWriter, value: WidgetCreateText) {
            writer.putReq("title", f0_titleSer, value.title)
            writer.putReq("type", f1_typeSer, value.type)
            writer.putReq("config", f2_configSer, value.config)
            writer.put("subtitle", f3_subtitleSer, value.subtitle, null)
            writer.put("visualization", f4_visualizationSer, value.visualization, Visualization.markdown)
        }
    }

    /**
     * Discriminator literal identifying a static Markdown text widget.
     *
     * @property value Wire string representation of [Type].
     */
    @Serializable
    enum class Type(/** Wire string representation of [Type]. */ val value: kotlin.String) {
        /** Serialized [Type] constant for `"TEXT"`. */
        @SerialName(value = "TEXT") TEXT("TEXT")
    }
    /**
     * Fixed visualization ID for text widgets.
     *
     * @property value Wire string representation of [Visualization].
     */
    @Serializable
    enum class Visualization(/** Wire string representation of [Visualization]. */ val value: kotlin.String) {
        /** Serialized [Visualization] constant for `"markdown"`. */
        @SerialName(value = "markdown") markdown("markdown")
    }
}
