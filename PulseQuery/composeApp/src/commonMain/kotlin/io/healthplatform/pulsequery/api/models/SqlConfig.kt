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
 * Strict creation configuration schema for SQL-type widgets.
 * @property x Horizontal grid X position (0-12).
 * @property y Vertical grid Y position.
 * @property w Widget width in 12-column grid units.
 * @property h Widget height in grid row units.
 * @property subtitle Wire `subtitle` attribute defined by the [SqlConfig] OpenAPI schema.
 * @property description Wire `description` attribute defined by the [SqlConfig] OpenAPI schema.
 * @property query Raw SQL query to execute (optional when `allow_natural_text=True`).
 * @property xKey Column name mapping for X-Axis/Labels.
 * @property yKey Column name mapping for Y-Axis/Values.
 * @property allowNaturalText Whether the widget allows the user to enter natural text on the dashboard.
 * @property processor Processor identifier: 'SQL' [no model], 'ollama:<model>', or '<any-llm-provider>:<model>'.
 * @property naturalTextPrompt Default or saved natural text prompt for this widget.
 * @property placeholderText Optional placeholder shown in the widget's natural text input.
 */
@Serializable(with = SqlConfig.Codec::class)
data class SqlConfig(
    /** Horizontal grid X position (0-12). */
    @SerialName(value = "x") val x: kotlin.Int? = 0,
    /** Vertical grid Y position. */
    @SerialName(value = "y") val y: kotlin.Int? = 0,
    /** Widget width in 12-column grid units. */
    @SerialName(value = "w") val w: kotlin.Int? = Codec.DEFAULT_W,
    /** Widget height in grid row units. */
    @SerialName(value = "h") val h: kotlin.Int? = Codec.DEFAULT_H,
    /** Wire `subtitle` attribute defined by the [SqlConfig] OpenAPI schema. */
    @SerialName(value = "subtitle") val subtitle: kotlin.String? = null,
    /** Wire `description` attribute defined by the [SqlConfig] OpenAPI schema. */
    @SerialName(value = "description") val description: kotlin.String? = null,
    /** Raw SQL query to execute (optional when `allow_natural_text=True`). */
    @SerialName(value = "query") val query: kotlin.String? = null,
    /** Column name mapping for X-Axis/Labels. */
    @SerialName(value = "xKey") val xKey: kotlin.String? = null,
    /** Column name mapping for Y-Axis/Values. */
    @SerialName(value = "yKey") val yKey: kotlin.String? = null,
    /** Whether the widget allows the user to enter natural text on the dashboard. */
    @SerialName(value = "allow_natural_text") val allowNaturalText: kotlin.Boolean? = false,
    /** Processor identifier: 'SQL' [no model], 'ollama:<model>', or '<any-llm-provider>:<model>'. */
    @SerialName(value = "processor") val processor: kotlin.String? = "SQL",
    /** Default or saved natural text prompt for this widget. */
    @SerialName(value = "natural_text_prompt") val naturalTextPrompt: kotlin.String? = null,
    /** Optional placeholder shown in the widget's natural text input. */
    @SerialName(value = "placeholder_text") val placeholderText: kotlin.String? = null
) {
    /** JSON object codec for [SqlConfig] eliminating synthetic constructor bitmask branches. */
    object Codec : JsonObjectSerializer<SqlConfig>(
        "io.healthplatform.pulsequery.api.models.SqlConfig"
    ) {
        /** Default value for `w`. */
        const val DEFAULT_W = 6
        /** Default value for `h`. */
        const val DEFAULT_H = 4
        /** Serializer for `x`. */
        private val f0_xSer = Int.serializer().nullable
        /** Serializer for `y`. */
        private val f1_ySer = Int.serializer().nullable
        /** Serializer for `w`. */
        private val f2_wSer = Int.serializer().nullable
        /** Serializer for `h`. */
        private val f3_hSer = Int.serializer().nullable
        /** Serializer for `subtitle`. */
        private val f4_subtitleSer = String.serializer().nullable
        /** Serializer for `description`. */
        private val f5_descriptionSer = String.serializer().nullable
        /** Serializer for `query`. */
        private val f6_querySer = String.serializer().nullable
        /** Serializer for `xKey`. */
        private val f7_xKeySer = String.serializer().nullable
        /** Serializer for `yKey`. */
        private val f8_yKeySer = String.serializer().nullable
        /** Serializer for `allow_natural_text`. */
        private val f9_allowNaturalTextSer = Boolean.serializer().nullable
        /** Serializer for `processor`. */
        private val f10_processorSer = String.serializer().nullable
        /** Serializer for `natural_text_prompt`. */
        private val f11_naturalTextPromptSer = String.serializer().nullable
        /** Serializer for `placeholder_text`. */
        private val f12_placeholderTextSer = String.serializer().nullable

        /**
         * Decodes a [SqlConfig] instance from [obj] using [json].
         *
         * @param json Active [Json] configuration.
         * @param obj Parsed JSON object payload.
         * @return Decoded [SqlConfig] instance.
         */
        override fun fromJsonObject(json: Json, obj: JsonObject): SqlConfig =
            SqlConfig(
                x = obj.optField(json, "x", f0_xSer, 0),
                y = obj.optField(json, "y", f1_ySer, 0),
                w = obj.optField(json, "w", f2_wSer, DEFAULT_W),
                h = obj.optField(json, "h", f3_hSer, DEFAULT_H),
                subtitle = obj.optField(json, "subtitle", f4_subtitleSer, null),
                description = obj.optField(json, "description", f5_descriptionSer, null),
                query = obj.optField(json, "query", f6_querySer, null),
                xKey = obj.optField(json, "xKey", f7_xKeySer, null),
                yKey = obj.optField(json, "yKey", f8_yKeySer, null),
                allowNaturalText = obj.optField(json, "allow_natural_text", f9_allowNaturalTextSer, false),
                processor = obj.optField(json, "processor", f10_processorSer, "SQL"),
                naturalTextPrompt = obj.optField(json, "natural_text_prompt", f11_naturalTextPromptSer, null),
                placeholderText = obj.optField(json, "placeholder_text", f12_placeholderTextSer, null)
            )

        /**
         * Writes serialized properties of [value] into [writer].
         *
         * @param writer Target [JsonObjectWriter] accumulator.
         * @param value Source [SqlConfig] instance.
         */
        override fun writeFields(writer: JsonObjectWriter, value: SqlConfig) {
            writer.put("x", f0_xSer, value.x, 0)
            writer.put("y", f1_ySer, value.y, 0)
            writer.put("w", f2_wSer, value.w, DEFAULT_W)
            writer.put("h", f3_hSer, value.h, DEFAULT_H)
            writer.put("subtitle", f4_subtitleSer, value.subtitle, null)
            writer.put("description", f5_descriptionSer, value.description, null)
            writer.put("query", f6_querySer, value.query, null)
            writer.put("xKey", f7_xKeySer, value.xKey, null)
            writer.put("yKey", f8_yKeySer, value.yKey, null)
            writer.put("allow_natural_text", f9_allowNaturalTextSer, value.allowNaturalText, false)
            writer.put("processor", f10_processorSer, value.processor, "SQL")
            writer.put("natural_text_prompt", f11_naturalTextPromptSer, value.naturalTextPrompt, null)
            writer.put("placeholder_text", f12_placeholderTextSer, value.placeholderText, null)
        }
    }
}
