/**
 * Generated OpenAPI sealed hierarchy for discriminated persisted and partial-update widget configurations
 * (`SqlWidgetConfig`, `HttpWidgetConfig`, `TextWidgetConfig`).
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
import kotlinx.serialization.DeserializationStrategy
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.MapSerializer
import kotlinx.serialization.builtins.nullable
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonContentPolymorphicSerializer
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

/**
 * Content-based polymorphic serializer for [WidgetConfig] dispatching on `"widget_type"`
 * with structural key fallback (`"url"` -> [HttpWidgetConfig], `"content"` -> [TextWidgetConfig], else [SqlWidgetConfig]).
 */
object WidgetConfigSerializer : JsonContentPolymorphicSerializer<WidgetConfig>(WidgetConfig::class) {
    /**
     * Selects the concrete [WidgetConfig] deserializer for [element].
     *
     * @param element Raw JSON configuration object returned by `/api/v1/dashboards` endpoints.
     * @return Concrete [DeserializationStrategy] for [SqlWidgetConfig], [HttpWidgetConfig], or [TextWidgetConfig].
     */
    override fun selectDeserializer(element: JsonElement): DeserializationStrategy<WidgetConfig> {
        val obj = element.jsonObject
        val tag = ((obj["widget_type"] ?: obj["type"]) as? JsonPrimitive)?.content
        return when {
            tag.equals("HTTP", ignoreCase = true) -> HttpWidgetConfig.serializer()
            tag.equals("TEXT", ignoreCase = true) -> TextWidgetConfig.serializer()
            tag.equals("SQL", ignoreCase = true) -> SqlWidgetConfig.serializer()
            else -> inferUntaggedConfigDeserializer(obj)
        }
    }

    /**
     * Infers the concrete [WidgetConfig] serializer from structural keys when `"widget_type"` is absent.
     *
     * @param obj Parsed JSON object configuration.
     * @return Matching [DeserializationStrategy] for [obj].
     */
    private fun inferUntaggedConfigDeserializer(obj: JsonObject): DeserializationStrategy<WidgetConfig> =
        when {
            "url" in obj -> HttpWidgetConfig.serializer()
            ("content" in obj || "text" in obj) && "query" !in obj -> TextWidgetConfig.serializer()
            else -> SqlWidgetConfig.serializer()
        }
}

/**
 * Polymorphic base type for persisted and response dashboard widget configurations.
 */
@Serializable(with = WidgetConfigSerializer::class)
sealed class WidgetConfig {
    /** Custom extension attributes attached to this widget configuration. */
    open val extensions: Map<String, String> = emptyMap()

    /** Horizontal grid X position (0-12). */
    abstract val x: Int

    /** Vertical grid Y position. */
    abstract val y: Int

    /** Widget width in 12-column grid units (1-12). */
    abstract val w: Int

    /** Widget height in grid row units (>= 1). */
    abstract val h: Int

    /** Optional subtitle or caption explaining what the widget measures. */
    abstract val subtitle: String?

    /** Optional description or clinical guidance for the widget. */
    abstract val description: String?

    /** Optional zero-based display order index within the dashboard grid. */
    abstract val order: Int?

    /** Optional logical widget section or group label. */
    abstract val group: String?

    /**
     * Converts this discriminated [WidgetConfig] into a [JsonObject] including all populated properties.
     *
     * @param json [Json] instance used for serialization (defaults to [Json.Default]).
     * @return Serialized [JsonObject] representation.
     */
    fun toJsonObject(json: Json = Json.Default): JsonObject =
        json.encodeToJsonElement(serializer(), this).jsonObject
}

/**
 * Discriminated OpenAPI model for persisted or partially updated SQL widget configurations.
 *
 * @property widgetType Discriminator tag identifying a SQL widget configuration (`"SQL"`).
 * @property x Horizontal grid X position (0-12).
 * @property y Vertical grid Y position.
 * @property w Widget width in 12-column grid units (1-12).
 * @property h Widget height in grid row units (>= 1).
 * @property subtitle Optional subtitle or caption explaining what the widget measures.
 * @property description Optional description or clinical guidance for the widget.
 * @property order Optional zero-based display order index within the dashboard grid.
 * @property group Optional logical widget section or group label.
 * @property query Raw DuckDB SQL query string executed by the widget.
 * @property xKey Column name mapped to X-axis labels.
 * @property yKey Column name mapped to numeric Y-axis values.
 * @property allowNaturalText Whether interactive natural-language query entry is enabled on the card.
 * @property processor Processor identifier (`"SQL"`, `"ollama:<model>"`, or `"<provider>:<model>"`).
 * @property naturalTextPrompt Default or saved natural-language prompt for this widget.
 * @property placeholderText Optional custom placeholder text shown in the natural-text input bar.
 * @property placeholder Optional shorthand placeholder text for the natural-text input bar.
 */
@Serializable(with = SqlWidgetConfig.Codec::class)
@SerialName("SQL")
data class SqlWidgetConfig(
    /** Discriminator tag identifying a SQL widget configuration (`"SQL"`). */
    @SerialName("widget_type") val widgetType: String = "SQL",
    /** Horizontal grid X position (0-12). */
    @SerialName("x") override val x: Int = 0,
    /** Vertical grid Y position. */
    @SerialName("y") override val y: Int = 0,
    /** Widget width in 12-column grid units (1-12). */
    @SerialName("w") override val w: Int = 6,
    /** Widget height in grid row units (>= 1). */
    @SerialName("h") override val h: Int = 4,
    /** Optional subtitle or caption explaining what the widget measures. */
    @SerialName("subtitle") override val subtitle: String? = null,
    /** Optional description or clinical guidance for the widget. */
    @SerialName("description") override val description: String? = null,
    /** Optional zero-based display order index within the dashboard grid. */
    @SerialName("order") override val order: Int? = null,
    /** Optional logical widget section or group label. */
    @SerialName("group") override val group: String? = null,
    /** Raw DuckDB SQL query string executed by the widget. */
    @SerialName("query") val query: String? = null,
    /** Column name mapped to X-axis labels. */
    @SerialName("xKey") val xKey: String? = null,
    /** Column name mapped to numeric Y-axis values. */
    @SerialName("yKey") val yKey: String? = null,
    /** Whether interactive natural-language query entry is enabled on the card. */
    @SerialName("allow_natural_text") val allowNaturalText: Boolean = false,
    /** Processor identifier (`"SQL"`, `"ollama:<model>"`, or `"<provider>:<model>"`). */
    @SerialName("processor") val processor: String = "SQL",
    /** Default or saved natural-language prompt for this widget. */
    @SerialName("natural_text_prompt") val naturalTextPrompt: String? = null,
    /** Optional custom placeholder text shown in the natural-text input bar. */
    @SerialName("placeholder_text") val placeholderText: String? = null,
    /** Optional shorthand placeholder text for the natural-text input bar. */
    @SerialName("placeholder") val placeholder: String? = null,
) : WidgetConfig() {
    /** JSON object codec for [SqlWidgetConfig]. */
    object Codec : JsonObjectSerializer<SqlWidgetConfig>(
        "io.healthplatform.pulsequery.api.models.SqlWidgetConfig"
    ) {
        /** String serializer for non-nullable string fields. */
        private val strSer = String.serializer()
        /** Nullable string serializer for optional string fields. */
        private val strNullSer = String.serializer().nullable
        /** Integer serializer for layout coordinates. */
        private val intSer = Int.serializer()
        /** Nullable integer serializer for optional `order`. */
        private val intNullSer = Int.serializer().nullable
        /** Boolean serializer for `allow_natural_text`. */
        private val boolSer = Boolean.serializer()

        /**
         * Decodes an [SqlWidgetConfig] from [obj] using [json].
         *
         * @param json Active [Json] configuration.
         * @param obj Parsed JSON object payload.
         * @return Decoded [SqlWidgetConfig] instance.
         */
        override fun fromJsonObject(json: Json, obj: JsonObject): SqlWidgetConfig =
            SqlWidgetConfig(
                widgetType = obj.optField(json, "widget_type", strSer, "SQL"),
                x = obj.optField(json, "x", intSer, 0),
                y = obj.optField(json, "y", intSer, 0),
                w = obj.optField(json, "w", intSer, 6),
                h = obj.optField(json, "h", intSer, 4),
                subtitle = obj.optField(json, "subtitle", strNullSer, null),
                description = obj.optField(json, "description", strNullSer, null),
                order = obj.optField(json, "order", intNullSer, null),
                group = obj.optField(json, "group", strNullSer, null),
                query = obj.optField(json, "query", strNullSer, null),
                xKey = obj.optField(json, "xKey", strNullSer, null),
                yKey = obj.optField(json, "yKey", strNullSer, null),
                allowNaturalText = obj.optField(json, "allow_natural_text", boolSer, false),
                processor = obj.optField(json, "processor", strSer, "SQL"),
                naturalTextPrompt = obj.optField(json, "natural_text_prompt", strNullSer, null),
                placeholderText = obj.optField(json, "placeholder_text", strNullSer, null),
                placeholder = obj.optField(json, "placeholder", strNullSer, null),
            )

        /**
         * Encodes [SqlWidgetConfig] fields from [value] into [writer].
         *
         * @param writer Target [JsonObjectWriter] accumulator.
         * @param value Source [SqlWidgetConfig] instance.
         */
        override fun writeFields(writer: JsonObjectWriter, value: SqlWidgetConfig) {
            writer.putRaw("widget_type", JsonPrimitive("SQL"))
            writer.put("x", intSer, value.x, 0)
            writer.put("y", intSer, value.y, 0)
            writer.put("w", intSer, value.w, 6)
            writer.put("h", intSer, value.h, 4)
            writer.put("subtitle", strNullSer, value.subtitle, null)
            writer.put("description", strNullSer, value.description, null)
            writer.put("order", intNullSer, value.order, null)
            writer.put("group", strNullSer, value.group, null)
            writer.put("query", strNullSer, value.query, null)
            writer.put("xKey", strNullSer, value.xKey, null)
            writer.put("yKey", strNullSer, value.yKey, null)
            writer.put("allow_natural_text", boolSer, value.allowNaturalText, false)
            writer.put("processor", strSer, value.processor, "SQL")
            writer.put("natural_text_prompt", strNullSer, value.naturalTextPrompt, null)
            writer.put("placeholder_text", strNullSer, value.placeholderText, null)
            writer.put("placeholder", strNullSer, value.placeholder, null)
        }
    }
}

/**
 * Discriminated OpenAPI model for persisted or partially updated HTTP widget configurations.
 *
 * @property widgetType Discriminator tag identifying an HTTP widget configuration (`"HTTP"`).
 * @property x Horizontal grid X position (0-12).
 * @property y Vertical grid Y position.
 * @property w Widget width in 12-column grid units (1-12).
 * @property h Widget height in grid row units (>= 1).
 * @property subtitle Optional subtitle or caption explaining what the widget measures.
 * @property description Optional description or clinical guidance for the widget.
 * @property order Optional zero-based display order index within the dashboard grid.
 * @property group Optional logical widget section or group label.
 * @property url Target HTTP/HTTPS endpoint URL queried by the widget.
 * @property method HTTP request verb (`"GET"`, `"POST"`, `"PUT"`, `"DELETE"`).
 * @property headers HTTP request headers dictionary.
 * @property params URL query string parameters dictionary.
 * @property body Optional JSON or text request body payload.
 * @property metaForwardAuth Whether to forward the caller's Authorization Bearer header.
 * @property xKey JSON field key mapped to X-axis labels.
 * @property yKey JSON field key mapped to Y-axis values.
 */
@Serializable(with = HttpWidgetConfig.Codec::class)
@SerialName("HTTP")
data class HttpWidgetConfig(
    /** Discriminator tag identifying an HTTP widget configuration (`"HTTP"`). */
    @SerialName("widget_type") val widgetType: String = "HTTP",
    /** Horizontal grid X position (0-12). */
    @SerialName("x") override val x: Int = 0,
    /** Vertical grid Y position. */
    @SerialName("y") override val y: Int = 0,
    /** Widget width in 12-column grid units (1-12). */
    @SerialName("w") override val w: Int = 6,
    /** Widget height in grid row units (>= 1). */
    @SerialName("h") override val h: Int = 4,
    /** Optional subtitle or caption explaining what the widget measures. */
    @SerialName("subtitle") override val subtitle: String? = null,
    /** Optional description or clinical guidance for the widget. */
    @SerialName("description") override val description: String? = null,
    /** Optional zero-based display order index within the dashboard grid. */
    @SerialName("order") override val order: Int? = null,
    /** Optional logical widget section or group label. */
    @SerialName("group") override val group: String? = null,
    /** Target HTTP/HTTPS endpoint URL queried by the widget. */
    @SerialName("url") val url: String? = null,
    /** HTTP request verb (`"GET"`, `"POST"`, `"PUT"`, `"DELETE"`). */
    @SerialName("method") val method: String = "GET",
    /** HTTP request headers dictionary. */
    @SerialName("headers") val headers: Map<String, String> = emptyMap(),
    /** URL query string parameters dictionary. */
    @SerialName("params") val params: Map<String, String> = emptyMap(),
    /** Optional JSON or text request body payload. */
    @SerialName("body") val body: JsonElement? = null,
    /** Whether to forward the caller's Authorization Bearer header. */
    @SerialName("meta_forward_auth") val metaForwardAuth: Boolean = false,
    /** JSON field key mapped to X-axis labels. */
    @SerialName("xKey") val xKey: String? = null,
    /** JSON field key mapped to Y-axis values. */
    @SerialName("yKey") val yKey: String? = null,
) : WidgetConfig() {
    /** JSON object codec for [HttpWidgetConfig]. */
    object Codec : JsonObjectSerializer<HttpWidgetConfig>(
        "io.healthplatform.pulsequery.api.models.HttpWidgetConfig"
    ) {
        /** String serializer for non-nullable string fields. */
        private val strSer = String.serializer()
        /** Nullable string serializer for optional string fields. */
        private val strNullSer = String.serializer().nullable
        /** Integer serializer for layout coordinates. */
        private val intSer = Int.serializer()
        /** Nullable integer serializer for optional `order`. */
        private val intNullSer = Int.serializer().nullable
        /** Boolean serializer for `meta_forward_auth`. */
        private val boolSer = Boolean.serializer()
        /** String map serializer for `headers` and `params`. */
        private val strMapSer = MapSerializer(String.serializer(), String.serializer())
        /** Nullable [JsonElement] serializer for `body`. */
        private val elemNullSer = JsonElement.serializer().nullable

        /**
         * Decodes an [HttpWidgetConfig] from [obj] using [json].
         *
         * @param json Active [Json] configuration.
         * @param obj Parsed JSON object payload.
         * @return Decoded [HttpWidgetConfig] instance.
         */
        override fun fromJsonObject(json: Json, obj: JsonObject): HttpWidgetConfig =
            HttpWidgetConfig(
                widgetType = obj.optField(json, "widget_type", strSer, "HTTP"),
                x = obj.optField(json, "x", intSer, 0),
                y = obj.optField(json, "y", intSer, 0),
                w = obj.optField(json, "w", intSer, 6),
                h = obj.optField(json, "h", intSer, 4),
                subtitle = obj.optField(json, "subtitle", strNullSer, null),
                description = obj.optField(json, "description", strNullSer, null),
                order = obj.optField(json, "order", intNullSer, null),
                group = obj.optField(json, "group", strNullSer, null),
                url = obj.optField(json, "url", strNullSer, null),
                method = obj.optField(json, "method", strSer, "GET"),
                headers = obj.optField(json, "headers", strMapSer, emptyMap()),
                params = obj.optField(json, "params", strMapSer, emptyMap()),
                body = obj.optField(json, "body", elemNullSer, null),
                metaForwardAuth = obj.optField(json, "meta_forward_auth", boolSer, false),
                xKey = obj.optField(json, "xKey", strNullSer, null),
                yKey = obj.optField(json, "yKey", strNullSer, null),
            )

        /**
         * Encodes [HttpWidgetConfig] fields from [value] into [writer].
         *
         * @param writer Target [JsonObjectWriter] accumulator.
         * @param value Source [HttpWidgetConfig] instance.
         */
        override fun writeFields(writer: JsonObjectWriter, value: HttpWidgetConfig) {
            writer.putRaw("widget_type", JsonPrimitive("HTTP"))
            writer.put("x", intSer, value.x, 0)
            writer.put("y", intSer, value.y, 0)
            writer.put("w", intSer, value.w, 6)
            writer.put("h", intSer, value.h, 4)
            writer.put("subtitle", strNullSer, value.subtitle, null)
            writer.put("description", strNullSer, value.description, null)
            writer.put("order", intNullSer, value.order, null)
            writer.put("group", strNullSer, value.group, null)
            writer.put("url", strNullSer, value.url, null)
            writer.put("method", strSer, value.method, "GET")
            writer.put("headers", strMapSer, value.headers, emptyMap())
            writer.put("params", strMapSer, value.params, emptyMap())
            writer.put("body", elemNullSer, value.body, null)
            writer.put("meta_forward_auth", boolSer, value.metaForwardAuth, false)
            writer.put("xKey", strNullSer, value.xKey, null)
            writer.put("yKey", strNullSer, value.yKey, null)
        }
    }
}

/**
 * Discriminated OpenAPI model for persisted or partially updated static Markdown text widget configurations.
 *
 * @property widgetType Discriminator tag identifying a static Markdown text widget configuration (`"TEXT"`).
 * @property x Horizontal grid X position (0-12).
 * @property y Vertical grid Y position.
 * @property w Widget width in 12-column grid units (1-12).
 * @property h Widget height in grid row units (>= 1).
 * @property subtitle Optional subtitle or caption explaining what the widget displays.
 * @property description Optional description or clinical guidance for the widget.
 * @property order Optional zero-based display order index within the dashboard grid.
 * @property group Optional logical widget section or group label.
 * @property content Markdown text content rendered inside the widget.
 */
@Serializable(with = TextWidgetConfig.Codec::class)
@SerialName("TEXT")
data class TextWidgetConfig(
    /** Discriminator tag identifying a static Markdown text widget configuration (`"TEXT"`). */
    @SerialName("widget_type") val widgetType: String = "TEXT",
    /** Horizontal grid X position (0-12). */
    @SerialName("x") override val x: Int = 0,
    /** Vertical grid Y position. */
    @SerialName("y") override val y: Int = 0,
    /** Widget width in 12-column grid units (1-12). */
    @SerialName("w") override val w: Int = 6,
    /** Widget height in grid row units (>= 1). */
    @SerialName("h") override val h: Int = 4,
    /** Optional subtitle or caption explaining what the widget displays. */
    @SerialName("subtitle") override val subtitle: String? = null,
    /** Optional description or clinical guidance for the widget. */
    @SerialName("description") override val description: String? = null,
    /** Optional zero-based display order index within the dashboard grid. */
    @SerialName("order") override val order: Int? = null,
    /** Optional logical widget section or group label. */
    @SerialName("group") override val group: String? = null,
    /** Markdown text content rendered inside the widget. */
    @SerialName("content") val content: String? = null,
) : WidgetConfig() {
    /** JSON object codec for [TextWidgetConfig]. */
    object Codec : JsonObjectSerializer<TextWidgetConfig>(
        "io.healthplatform.pulsequery.api.models.TextWidgetConfig"
    ) {
        /** String serializer for non-nullable string fields. */
        private val strSer = String.serializer()
        /** Nullable string serializer for optional string fields. */
        private val strNullSer = String.serializer().nullable
        /** Integer serializer for layout coordinates. */
        private val intSer = Int.serializer()
        /** Nullable integer serializer for optional `order`. */
        private val intNullSer = Int.serializer().nullable

        /**
         * Decodes a [TextWidgetConfig] from [obj] using [json].
         *
         * @param json Active [Json] configuration.
         * @param obj Parsed JSON object payload.
         * @return Decoded [TextWidgetConfig] instance.
         */
        override fun fromJsonObject(json: Json, obj: JsonObject): TextWidgetConfig =
            TextWidgetConfig(
                widgetType = obj.optField(json, "widget_type", strSer, "TEXT"),
                x = obj.optField(json, "x", intSer, 0),
                y = obj.optField(json, "y", intSer, 0),
                w = obj.optField(json, "w", intSer, 6),
                h = obj.optField(json, "h", intSer, 4),
                subtitle = obj.optField(json, "subtitle", strNullSer, null),
                description = obj.optField(json, "description", strNullSer, null),
                order = obj.optField(json, "order", intNullSer, null),
                group = obj.optField(json, "group", strNullSer, null),
                content = obj.optField(json, "content", strNullSer, null)
                    ?: obj.optField(json, "text", strNullSer, null),
            )

        /**
         * Encodes [TextWidgetConfig] fields from [value] into [writer].
         *
         * @param writer Target [JsonObjectWriter] accumulator.
         * @param value Source [TextWidgetConfig] instance.
         */
        override fun writeFields(writer: JsonObjectWriter, value: TextWidgetConfig) {
            writer.putRaw("widget_type", JsonPrimitive("TEXT"))
            writer.put("x", intSer, value.x, 0)
            writer.put("y", intSer, value.y, 0)
            writer.put("w", intSer, value.w, 6)
            writer.put("h", intSer, value.h, 4)
            writer.put("subtitle", strNullSer, value.subtitle, null)
            writer.put("description", strNullSer, value.description, null)
            writer.put("order", intNullSer, value.order, null)
            writer.put("group", strNullSer, value.group, null)
            writer.put("content", strNullSer, value.content, null)
        }
    }
}

/**
 * Converts a legacy or raw [JsonObject] into a discriminated [WidgetConfig] instance.
 *
 * @param json [Json] instance used for decoding (defaults to [Json.Default]).
 * @return Decoded [WidgetConfig] subtype.
 */
fun JsonObject.toWidgetConfig(json: Json = Json.Default): WidgetConfig =
    json.decodeFromJsonElement(WidgetConfig.serializer(), this)
