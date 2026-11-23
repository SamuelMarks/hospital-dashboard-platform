/**
 * Strongly typed representation and JSON extraction utilities for dashboard widget configurations.
 */
package io.healthplatform.pulsequery.core.model

import io.healthplatform.pulsequery.api.models.WidgetConfig
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive

/**
 * Strongly typed representation of a dashboard widget's configuration dictionary.
 */
sealed interface TypedWidgetConfig {
    /**
     * Strongly typed configuration for a `SQL` widget.
     *
     * @property query SQL query string.
     * @property allowNaturalText True when interactive natural-text or SQL entry is enabled.
     * @property processor Active [ProcessorId] for query generation or execution.
     * @property naturalTextPrompt Default or latest natural-language prompt string.
     * @property xKey Optional explicit X-axis column name.
     * @property yKey Optional explicit Y-axis column name.
     */
    data class Sql(
        val query: String,
        val allowNaturalText: Boolean = false,
        val processor: ProcessorId = ProcessorId.SQL_NO_MODEL,
        val naturalTextPrompt: String = "",
        val xKey: String? = null,
        val yKey: String? = null
    ) : TypedWidgetConfig

    /**
     * Strongly typed configuration for an `HTTP` widget.
     *
     * @property url Target HTTP endpoint URL.
     * @property method HTTP request method string.
     */
    data class Http(
        val url: String,
        val method: String = "GET"
    ) : TypedWidgetConfig

    /**
     * Strongly typed configuration for a `TEXT` (Markdown) widget.
     *
     * @property content Markdown body text.
     */
    data class Text(
        val content: String
    ) : TypedWidgetConfig
}

/**
 * Extracts a string primitive property from [config], returning null if absent or non-primitive.
 *
 * @param config JSON object to read from.
 * @param key Property name.
 * @return Extracted string value or null.
 */
fun readJsonConfigString(config: JsonObject, key: String): String? =
    (config[key] as? JsonPrimitive)?.content

/**
 * Parses a [JsonObject] widget configuration into a [TypedWidgetConfig.Sql] metadata structure.
 *
 * @param config Raw widget configuration JSON object.
 * @return Strongly typed [TypedWidgetConfig.Sql] instance.
 */
fun extractWidgetSqlConfig(config: JsonObject): TypedWidgetConfig.Sql {
    val allowNl = readJsonConfigString(config, "allow_natural_text") == "true"
    val rawProc = readJsonConfigString(config, "processor")?.takeIf { it.isNotBlank() } ?: "SQL"
    val prompt = readJsonConfigString(config, "natural_text_prompt").orEmpty()
    val query = readJsonConfigString(config, "query").orEmpty()
    val xKey = readJsonConfigString(config, "xKey")
    val yKey = readJsonConfigString(config, "yKey")
    return TypedWidgetConfig.Sql(
        query = query,
        allowNaturalText = allowNl,
        processor = ProcessorId(rawProc),
        naturalTextPrompt = prompt,
        xKey = xKey,
        yKey = yKey
    )
}

/**
 * Parses a raw [config] [JsonObject] into a sealed [TypedWidgetConfig] based on [type].
 *
 * @param type Wire widget type string (`"SQL"`, `"HTTP"`, or `"TEXT"`).
 * @param config Raw widget configuration JSON object.
 * @return Parsed [TypedWidgetConfig] variant.
 */
fun parseTypedWidgetConfig(type: String, config: JsonObject): TypedWidgetConfig =
    when (WidgetSourceType.fromWire(type)) {
        WidgetSourceType.TEXT -> {
            val body = readJsonConfigString(config, "content")
                ?: readJsonConfigString(config, "text").orEmpty()
            TypedWidgetConfig.Text(content = body)
        }
        WidgetSourceType.HTTP -> {
            val url = readJsonConfigString(config, "url").orEmpty()
            val method = readJsonConfigString(config, "method") ?: "GET"
            TypedWidgetConfig.Http(url = url, method = method)
        }
        WidgetSourceType.SQL -> extractWidgetSqlConfig(config)
    }

/**
 * Extracts a [TypedWidgetConfig.Sql] metadata structure from a discriminated [WidgetConfig].
 *
 * @param config Strongly typed [WidgetConfig] sealed variant.
 * @return Strongly typed [TypedWidgetConfig.Sql] instance.
 */
fun extractWidgetSqlConfig(config: WidgetConfig): TypedWidgetConfig.Sql =
    extractWidgetSqlConfig(config.toJsonObject())
