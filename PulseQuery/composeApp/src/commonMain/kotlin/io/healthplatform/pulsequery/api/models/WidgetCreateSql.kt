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
 * Payload for creating a SQL Widget (`type=\"SQL\"`).
 * @property title Display title of the widget.
 * @property type Discriminator literal identifying a SQL widget.
 * @property visualization Visualization ID (e.g. 'table', 'bar_chart').
 * @property config SQL-specific widget configuration.
 * @property subtitle Optional subtitle or caption explaining what the widget measures.
 */
@Serializable(with = WidgetCreateSql.Codec::class)
data class WidgetCreateSql(
    /** Display title of the widget. */
    @SerialName(value = "title") @Required val title: kotlin.String,
    /** Discriminator literal identifying a SQL widget. */
    @SerialName(value = "type") @Required val type: WidgetCreateSql.Type,
    /** Visualization ID (e.g. 'table', 'bar_chart'). */
    @SerialName(value = "visualization") @Required val visualization: kotlin.String,
    /** SQL-specific widget configuration. */
    @SerialName(value = "config") @Required val config: SqlConfig,
    /** Optional subtitle or caption explaining what the widget measures. */
    @SerialName(value = "subtitle") val subtitle: kotlin.String? = null
) {
    /** JSON object codec for [WidgetCreateSql] eliminating synthetic constructor bitmask branches. */
    object Codec : JsonObjectSerializer<WidgetCreateSql>(
        "io.healthplatform.pulsequery.api.models.WidgetCreateSql"
    ) {
        /** Serializer for `title`. */
        private val f0_titleSer = String.serializer()
        /** Serializer for `type`. */
        private val f1_typeSer = WidgetCreateSql.Type.serializer()
        /** Serializer for `visualization`. */
        private val f2_visualizationSer = String.serializer()
        /** Serializer for `config`. */
        private val f3_configSer = SqlConfig.serializer()
        /** Serializer for `subtitle`. */
        private val f4_subtitleSer = String.serializer().nullable

        /**
         * Decodes a [WidgetCreateSql] instance from [obj] using [json].
         *
         * @param json Active [Json] configuration.
         * @param obj Parsed JSON object payload.
         * @return Decoded [WidgetCreateSql] instance.
         */
        override fun fromJsonObject(json: Json, obj: JsonObject): WidgetCreateSql =
            WidgetCreateSql(
                title = obj.reqField(json, "title", f0_titleSer),
                type = obj.reqField(json, "type", f1_typeSer),
                visualization = obj.reqField(json, "visualization", f2_visualizationSer),
                config = obj.reqField(json, "config", f3_configSer),
                subtitle = obj.optField(json, "subtitle", f4_subtitleSer, null)
            )

        /**
         * Writes serialized properties of [value] into [writer].
         *
         * @param writer Target [JsonObjectWriter] accumulator.
         * @param value Source [WidgetCreateSql] instance.
         */
        override fun writeFields(writer: JsonObjectWriter, value: WidgetCreateSql) {
            writer.putReq("title", f0_titleSer, value.title)
            writer.putReq("type", f1_typeSer, value.type)
            writer.putReq("visualization", f2_visualizationSer, value.visualization)
            writer.putReq("config", f3_configSer, value.config)
            writer.put("subtitle", f4_subtitleSer, value.subtitle, null)
        }
    }

    /**
     * Discriminator literal identifying a SQL widget.
     *
     * @property value Wire string representation of [Type].
     */
    @Serializable
    enum class Type(/** Wire string representation of [Type]. */ val value: kotlin.String) {
        /** Serialized [Type] constant for `"SQL"`. */
        @SerialName(value = "SQL") SQL("SQL")
    }
}
