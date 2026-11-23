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
 * Payload for partially updating an existing widget's metadata, visualization, or configuration.
 * @property title Optional updated widget display title.
 * @property subtitle Optional updated subtitle or caption.
 * @property visualization Optional updated visualization renderer identifier.
 * @property config Discriminated SQL, HTTP, or TEXT widget configuration update.
 */
@Serializable(with = WidgetUpdate.Codec::class)
data class WidgetUpdate(
    /** Optional updated widget display title. */
    @SerialName(value = "title") val title: kotlin.String? = null,
    /** Optional updated subtitle or caption. */
    @SerialName(value = "subtitle") val subtitle: kotlin.String? = null,
    /** Optional updated visualization renderer identifier. */
    @SerialName(value = "visualization") val visualization: kotlin.String? = null,
    /** Discriminated SQL, HTTP, or TEXT widget configuration update. */
    @SerialName(value = "config") val config: WidgetConfig? = null
) {
    /** JSON object codec for [WidgetUpdate] eliminating synthetic constructor bitmask branches. */
    object Codec : JsonObjectSerializer<WidgetUpdate>(
        "io.healthplatform.pulsequery.api.models.WidgetUpdate"
    ) {
        /** Serializer for `title`. */
        private val f0_titleSer = String.serializer().nullable
        /** Serializer for `subtitle`. */
        private val f1_subtitleSer = String.serializer().nullable
        /** Serializer for `visualization`. */
        private val f2_visualizationSer = String.serializer().nullable
        /** Serializer for `config`. */
        private val f3_configSer = WidgetConfig.serializer().nullable

        /**
         * Decodes a [WidgetUpdate] instance from [obj] using [json].
         *
         * @param json Active [Json] configuration.
         * @param obj Parsed JSON object payload.
         * @return Decoded [WidgetUpdate] instance.
         */
        override fun fromJsonObject(json: Json, obj: JsonObject): WidgetUpdate =
            WidgetUpdate(
                title = obj.optField(json, "title", f0_titleSer, null),
                subtitle = obj.optField(json, "subtitle", f1_subtitleSer, null),
                visualization = obj.optField(json, "visualization", f2_visualizationSer, null),
                config = obj.optField(json, "config", f3_configSer, null)
            )

        /**
         * Writes serialized properties of [value] into [writer].
         *
         * @param writer Target [JsonObjectWriter] accumulator.
         * @param value Source [WidgetUpdate] instance.
         */
        override fun writeFields(writer: JsonObjectWriter, value: WidgetUpdate) {
            writer.put("title", f0_titleSer, value.title, null)
            writer.put("subtitle", f1_subtitleSer, value.subtitle, null)
            writer.put("visualization", f2_visualizationSer, value.visualization, null)
            writer.put("config", f3_configSer, value.config, null)
        }
    }
}
