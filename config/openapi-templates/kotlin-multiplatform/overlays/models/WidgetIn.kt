/**
 * Polymorphic discriminated union for widget creation payloads (`SQL`, `TEXT`, `HTTP`).
 */
package io.healthplatform.pulsequery.api.models

import io.healthplatform.pulsequery.api.infrastructure.JsonObjectSerializer
import io.healthplatform.pulsequery.api.infrastructure.JsonObjectWriter
import io.healthplatform.pulsequery.api.infrastructure.optField
import io.healthplatform.pulsequery.api.infrastructure.reqField
import kotlinx.serialization.DeserializationStrategy
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.nullable
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonContentPolymorphicSerializer
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.jsonObject

/**
 * Content-based polymorphic serializer dispatching [WidgetIn] variants by `"type"`.
 */
object WidgetInSerializer : JsonContentPolymorphicSerializer<WidgetIn>(WidgetIn::class) {
    /**
     * Selects the concrete [WidgetIn] variant serializer for [element].
     *
     * @param element Raw JSON widget creation payload.
     * @return Concrete [DeserializationStrategy] for [WidgetIn.Sql], [WidgetIn.Http], or [WidgetIn.Text].
     */
    override fun selectDeserializer(element: JsonElement): DeserializationStrategy<WidgetIn> {
        val tag = (element.jsonObject["type"] as? JsonPrimitive)?.content
        return when {
            tag.equals("HTTP", ignoreCase = true) -> WidgetIn.Http.serializer()
            tag.equals("TEXT", ignoreCase = true) -> WidgetIn.Text.serializer()
            else -> WidgetIn.Sql.serializer()
        }
    }
}

/**
 * Polymorphic discriminated union representing a widget creation request body.
 *
 * Dispatches serialization and deserialization across [Sql], [Text], and [Http]
 * variants using the JSON `"type"` discriminator property.
 */
@Serializable(with = WidgetInSerializer::class)
sealed class WidgetIn {
    /** Display title of the widget. */
    abstract val title: String

    /** Optional subtitle or caption explaining what the widget measures or displays. */
    abstract val subtitle: String?

    /** Discriminator string ("SQL", "TEXT", or "HTTP"). */
    abstract val type: String

    /** Visualization identifier ("table", "bar_chart", "line_chart", "pie_chart", "heatmap", "metric", "markdown"). */
    abstract val visualization: String

    /**
     * SQL widget creation payload.
     *
     * @property title Display title of the SQL widget.
     * @property subtitle Optional subtitle or caption explaining what the widget measures or displays.
     * @property type Widget source discriminator ("SQL").
     * @property visualization Selected chart or table visualization identifier.
     * @property config SQL query configuration payload.
     */
    @Serializable(with = Sql.Codec::class)
    @SerialName("SQL")
    data class Sql(
        override val title: String,
        override val subtitle: String? = null,
        override val type: String = "SQL",
        override val visualization: String = "table",
        val config: SqlConfig
    ) : WidgetIn() {
        /** JSON object codec for [Sql] eliminating synthetic bitmask branches. */
        object Codec : JsonObjectSerializer<Sql>("io.healthplatform.pulsequery.api.models.WidgetIn.Sql") {
            /** Serializer for `title` and `visualization`. */
            private val strSer = String.serializer()

            /** Serializer for optional `subtitle`. */
            private val strNullSer = String.serializer().nullable

            /** Serializer for `config`. */
            private val cfgSer = SqlConfig.serializer()

            /**
             * Decodes a [Sql] widget creation payload from [obj].
             *
             * @param json Active [Json] instance.
             * @param obj Parsed JSON object.
             * @return Decoded [Sql] instance.
             */
            override fun fromJsonObject(json: Json, obj: JsonObject): Sql =
                Sql(
                    title = obj.reqField(json, "title", strSer),
                    subtitle = obj.optField(json, "subtitle", strNullSer, null),
                    type = obj.optField(json, "type", strSer, "SQL"),
                    visualization = obj.optField(json, "visualization", strSer, "table"),
                    config = obj.reqField(json, "config", cfgSer)
                )

            /**
             * Writes [Sql] fields from [value] into [writer].
             *
             * @param writer Target [JsonObjectWriter] accumulator.
             * @param value Source [Sql] instance.
             */
            override fun writeFields(writer: JsonObjectWriter, value: Sql) {
                writer.putReq("title", strSer, value.title)
                writer.put("subtitle", strNullSer, value.subtitle, null)
                writer.putRaw("type", JsonPrimitive(value.type))
                writer.putRaw("visualization", JsonPrimitive(value.visualization))
                writer.putReq("config", cfgSer, value.config)
            }
        }
    }

    /**
     * Text / Markdown widget creation payload.
     *
     * @property title Display title of the text widget.
     * @property subtitle Optional subtitle or caption explaining what the widget measures or displays.
     * @property type Widget source discriminator ("TEXT").
     * @property visualization Selected visualization identifier ("markdown").
     * @property config Text content configuration payload.
     */
    @Serializable(with = Text.Codec::class)
    @SerialName("TEXT")
    data class Text(
        override val title: String,
        override val subtitle: String? = null,
        override val type: String = "TEXT",
        override val visualization: String = "markdown",
        val config: TextConfig
    ) : WidgetIn() {
        /** JSON object codec for [Text] eliminating synthetic bitmask branches. */
        object Codec : JsonObjectSerializer<Text>("io.healthplatform.pulsequery.api.models.WidgetIn.Text") {
            /** Serializer for `title` and `visualization`. */
            private val strSer = String.serializer()

            /** Serializer for optional `subtitle`. */
            private val strNullSer = String.serializer().nullable

            /** Serializer for `config`. */
            private val cfgSer = TextConfig.serializer()

            /**
             * Decodes a [Text] widget creation payload from [obj].
             *
             * @param json Active [Json] instance.
             * @param obj Parsed JSON object.
             * @return Decoded [Text] instance.
             */
            override fun fromJsonObject(json: Json, obj: JsonObject): Text =
                Text(
                    title = obj.reqField(json, "title", strSer),
                    subtitle = obj.optField(json, "subtitle", strNullSer, null),
                    type = obj.optField(json, "type", strSer, "TEXT"),
                    visualization = obj.optField(json, "visualization", strSer, "markdown"),
                    config = obj.reqField(json, "config", cfgSer)
                )

            /**
             * Writes [Text] fields from [value] into [writer].
             *
             * @param writer Target [JsonObjectWriter] accumulator.
             * @param value Source [Text] instance.
             */
            override fun writeFields(writer: JsonObjectWriter, value: Text) {
                writer.putReq("title", strSer, value.title)
                writer.put("subtitle", strNullSer, value.subtitle, null)
                writer.putRaw("type", JsonPrimitive(value.type))
                writer.putRaw("visualization", JsonPrimitive(value.visualization))
                writer.putReq("config", cfgSer, value.config)
            }
        }
    }

    /**
     * External HTTP endpoint widget creation payload.
     *
     * @property title Display title of the HTTP widget.
     * @property subtitle Optional subtitle or caption explaining what the widget measures or displays.
     * @property type Widget source discriminator ("HTTP").
     * @property visualization Selected visualization identifier ("table").
     * @property config HTTP request configuration payload.
     */
    @Serializable(with = Http.Codec::class)
    @SerialName("HTTP")
    data class Http(
        override val title: String,
        override val subtitle: String? = null,
        override val type: String = "HTTP",
        override val visualization: String = "table",
        val config: HttpConfig
    ) : WidgetIn() {
        /** JSON object codec for [Http] eliminating synthetic bitmask branches. */
        object Codec : JsonObjectSerializer<Http>("io.healthplatform.pulsequery.api.models.WidgetIn.Http") {
            /** Serializer for `title` and `visualization`. */
            private val strSer = String.serializer()

            /** Serializer for optional `subtitle`. */
            private val strNullSer = String.serializer().nullable

            /** Serializer for `config`. */
            private val cfgSer = HttpConfig.serializer()

            /**
             * Decodes an [Http] widget creation payload from [obj].
             *
             * @param json Active [Json] instance.
             * @param obj Parsed JSON object.
             * @return Decoded [Http] instance.
             */
            override fun fromJsonObject(json: Json, obj: JsonObject): Http =
                Http(
                    title = obj.reqField(json, "title", strSer),
                    subtitle = obj.optField(json, "subtitle", strNullSer, null),
                    type = obj.optField(json, "type", strSer, "HTTP"),
                    visualization = obj.optField(json, "visualization", strSer, "table"),
                    config = obj.reqField(json, "config", cfgSer)
                )

            /**
             * Writes [Http] fields from [value] into [writer].
             *
             * @param writer Target [JsonObjectWriter] accumulator.
             * @param value Source [Http] instance.
             */
            override fun writeFields(writer: JsonObjectWriter, value: Http) {
                writer.putReq("title", strSer, value.title)
                writer.put("subtitle", strNullSer, value.subtitle, null)
                writer.putRaw("type", JsonPrimitive(value.type))
                writer.putRaw("visualization", JsonPrimitive(value.visualization))
                writer.putReq("config", cfgSer, value.config)
            }
        }
    }
}
