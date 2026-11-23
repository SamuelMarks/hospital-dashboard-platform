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
 * API Response model for a persisted Dashboard Widget.
 * @property title Display header title of the widget card.
 * @property type Widget data-source discriminator ('SQL', 'HTTP', or 'TEXT').
 * @property visualization Visualization renderer identifier ('table', 'bar_chart', 'line_chart', 'pie_chart', 'metric', 'heatmap', 'markdown').
 * @property config Discriminated SQL, HTTP, or TEXT widget configuration and grid layout.
 * @property id Unique database UUID of the widget.
 * @property dashboardId UUID of the parent dashboard owning this widget.
 * @property subtitle Wire `subtitle` attribute defined by the [WidgetResponse] OpenAPI schema.
 */
@Serializable(with = WidgetResponse.Codec::class)
data class WidgetResponse(
    /** Display header title of the widget card. */
    @SerialName(value = "title") @Required val title: kotlin.String,
    /** Widget data-source discriminator ('SQL', 'HTTP', or 'TEXT'). */
    @SerialName(value = "type") @Required val type: kotlin.String,
    /** Visualization renderer identifier ('table', 'bar_chart', 'line_chart', 'pie_chart', 'metric', 'heatmap', 'markdown'). */
    @SerialName(value = "visualization") @Required val visualization: kotlin.String,
    /** Discriminated SQL, HTTP, or TEXT widget configuration and grid layout. */
    @SerialName(value = "config") @Required val config: WidgetConfig,
    /** Unique database UUID of the widget. */
    @SerialName(value = "id") @Required val id: kotlin.String,
    /** UUID of the parent dashboard owning this widget. */
    @SerialName(value = "dashboard_id") @Required val dashboardId: kotlin.String,
    /** Wire `subtitle` attribute defined by the [WidgetResponse] OpenAPI schema. */
    @SerialName(value = "subtitle") val subtitle: kotlin.String? = null
) {
    /** JSON object codec for [WidgetResponse] eliminating synthetic constructor bitmask branches. */
    object Codec : JsonObjectSerializer<WidgetResponse>(
        "io.healthplatform.pulsequery.api.models.WidgetResponse"
    ) {
        /** Serializer for `title`. */
        private val f0_titleSer = String.serializer()
        /** Serializer for `type`. */
        private val f1_typeSer = String.serializer()
        /** Serializer for `visualization`. */
        private val f2_visualizationSer = String.serializer()
        /** Serializer for `config`. */
        private val f3_configSer = WidgetConfig.serializer()
        /** Serializer for `id`. */
        private val f4_idSer = String.serializer()
        /** Serializer for `dashboard_id`. */
        private val f5_dashboardIdSer = String.serializer()
        /** Serializer for `subtitle`. */
        private val f6_subtitleSer = String.serializer().nullable

        /**
         * Decodes a [WidgetResponse] instance from [obj] using [json].
         *
         * @param json Active [Json] configuration.
         * @param obj Parsed JSON object payload.
         * @return Decoded [WidgetResponse] instance.
         */
        override fun fromJsonObject(json: Json, obj: JsonObject): WidgetResponse =
            WidgetResponse(
                title = obj.reqField(json, "title", f0_titleSer),
                type = obj.reqField(json, "type", f1_typeSer),
                visualization = obj.reqField(json, "visualization", f2_visualizationSer),
                config = obj.reqField(json, "config", f3_configSer),
                id = obj.reqField(json, "id", f4_idSer),
                dashboardId = obj.reqField(json, "dashboard_id", f5_dashboardIdSer),
                subtitle = obj.optField(json, "subtitle", f6_subtitleSer, null)
            )

        /**
         * Writes serialized properties of [value] into [writer].
         *
         * @param writer Target [JsonObjectWriter] accumulator.
         * @param value Source [WidgetResponse] instance.
         */
        override fun writeFields(writer: JsonObjectWriter, value: WidgetResponse) {
            writer.putReq("title", f0_titleSer, value.title)
            writer.putReq("type", f1_typeSer, value.type)
            writer.putReq("visualization", f2_visualizationSer, value.visualization)
            writer.putReq("config", f3_configSer, value.config)
            writer.putReq("id", f4_idSer, value.id)
            writer.putReq("dashboard_id", f5_dashboardIdSer, value.dashboardId)
            writer.put("subtitle", f6_subtitleSer, value.subtitle, null)
        }
    }
}
