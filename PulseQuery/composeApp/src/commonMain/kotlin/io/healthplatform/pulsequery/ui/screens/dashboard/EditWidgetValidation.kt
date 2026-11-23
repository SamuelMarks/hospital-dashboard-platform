/**
 * Validation rules, UI state model, configuration extractors, and update payload builders for [EditWidgetDialog].
 */
package io.healthplatform.pulsequery.ui.screens.dashboard

import io.healthplatform.pulsequery.api.apis.DashboardsApi
import io.healthplatform.pulsequery.api.models.HttpWidgetConfig
import io.healthplatform.pulsequery.api.models.ModelInfo
import io.healthplatform.pulsequery.api.models.SqlWidgetConfig
import io.healthplatform.pulsequery.api.models.TextWidgetConfig
import io.healthplatform.pulsequery.api.models.WidgetConfig
import io.healthplatform.pulsequery.api.models.WidgetResponse
import io.healthplatform.pulsequery.api.models.WidgetUpdate
import io.healthplatform.pulsequery.core.model.ProcessorId
import io.healthplatform.pulsequery.core.model.ProcessorSelectionOption
import io.healthplatform.pulsequery.core.model.TypedWidgetConfig
import io.healthplatform.pulsequery.core.model.parseTypedWidgetConfig
import io.healthplatform.pulsequery.core.result.runResultPulseAsync
import io.healthplatform.pulsequery.ui.screens.wizard.mapModelInfoToProcessorSelection

/**
 * Standard visualization options available for dashboard widgets.
 */
val AVAILABLE_VISUALIZATIONS: List<String> = listOf(
    "table",
    "barchart",
    "linechart",
    "pie",
    "metric",
    "heatmap",
    "markdown"
)

/**
 * Immutable UI state for [EditWidgetDialog] managed by [EditWidgetViewModel].
 *
 * @property title Current editable widget title.
 * @property subtitle Current editable widget subtitle/caption.
 * @property selectedViz Currently selected visualization type string.
 * @property showVizDropdown Whether the visualization selector dropdown is expanded.
 * @property allowNaturalText Whether user natural-text querying is enabled on the widget.
 * @property selectedProcessor Selected [ProcessorId] for SQL/LLM execution.
 * @property naturalTextPrompt Default natural-text prompt string.
 * @property showProcessorDropdown Whether the processor selector dropdown is expanded.
 * @property availableProcessors List of selectable [ProcessorSelectionOption] choices.
 * @property queryOrContent Primary SQL query, Markdown text, or HTTP URL string.
 * @property isLoading Whether a save operation is currently in flight.
 * @property errorMessage Optional validation or API error message.
 */
data class EditWidgetUiState(
    val title: String = "",
    val subtitle: String = "",
    val selectedViz: String = "table",
    val showVizDropdown: Boolean = false,
    val allowNaturalText: Boolean = false,
    val selectedProcessor: ProcessorId = ProcessorId.SQL_NO_MODEL,
    val naturalTextPrompt: String = "",
    val showProcessorDropdown: Boolean = false,
    val availableProcessors: List<ProcessorSelectionOption> = listOf(ProcessorSelectionOption.SQL_DEFAULT),
    val queryOrContent: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

/**
 * Extracts the editable primary content string (SQL query, Markdown text, or HTTP URL) from a [WidgetResponse].
 *
 * @param widget Source widget response.
 * @return Initial editable content string.
 */
internal fun extractInitialWidgetContent(widget: WidgetResponse): String {
    return when (val parsed = parseTypedWidgetConfig(widget.type, widget.config.toJsonObject())) {
        is TypedWidgetConfig.Text -> parsed.content
        is TypedWidgetConfig.Http -> parsed.url
        is TypedWidgetConfig.Sql -> parsed.query
    }
}

/**
 * Maps discovered [ModelInfo] entries to [ProcessorSelectionOption] choices, ensuring [ProcessorSelectionOption.SQL_DEFAULT] is present.
 *
 * @param models List of backend AI/SQL models.
 * @return Complete list of selectable processor options.
 */
internal fun resolveAvailableProcessors(models: List<ModelInfo>): List<ProcessorSelectionOption> {
    val mapped = models.map { mapModelInfoToProcessorSelection(it) }
    return if (mapped.any { it.id == ProcessorId.SQL_NO_MODEL }) {
        mapped
    } else {
        listOf(ProcessorSelectionOption.SQL_DEFAULT) + mapped
    }
}

/**
 * Resolves the human-readable processor display label for the currently selected [ProcessorId].
 *
 * @param availableProcessors Available processor options.
 * @param selectedProcessor Currently selected processor identifier.
 * @return Display name or raw wire identifier fallback.
 */
internal fun resolveProcessorDisplayName(
    availableProcessors: List<ProcessorSelectionOption>,
    selectedProcessor: ProcessorId
): String {
    val matched = availableProcessors.firstOrNull { it.id == selectedProcessor }
    return if (matched != null) matched.displayName else selectedProcessor.value
}

/**
 * Resolves the form field label for the primary widget content input based on widget type.
 *
 * @param widgetType Widget type string (`TEXT`, `HTTP`, or `SQL`).
 * @param markdownLabel Localized label for Markdown content.
 * @param httpLabel Localized label for HTTP endpoint URL.
 * @param sqlLabel Localized label for SQL query.
 * @return Input label text.
 */
internal fun resolveWidgetContentLabel(
    widgetType: String,
    markdownLabel: String = "Markdown Content",
    httpLabel: String = "HTTP Endpoint URL",
    sqlLabel: String = "SQL Query"
): String {
    return when (widgetType.uppercase()) {
        "TEXT" -> markdownLabel
        "HTTP" -> httpLabel
        else -> sqlLabel
    }
}

/**
 * Validates the editable widget title and returns an error message when blank.
 *
 * @param title Candidate widget title string.
 * @param blankTitleError Localized validation message returned when [title] is blank.
 * @return Error message if validation fails, or `null` when valid.
 */
internal fun validateWidgetTitle(title: String, blankTitleError: String): String? {
    return if (title.isBlank()) blankTitleError else null
}

/**
 * Builds the [WidgetUpdate] request payload from edited form state.
 *
 * @param widget Original widget being updated.
 * @param title Updated widget title.
 * @param subtitle Updated widget subtitle (blank clears subtitle).
 * @param selectedViz Selected visualization identifier.
 * @param sqlConfig Configured [TypedWidgetConfig.Sql] containing query/content, natural text toggle, processor, and prompt.
 * @return Constructed [WidgetUpdate] payload.
 */
internal fun buildWidgetUpdatePayload(
    widget: WidgetResponse,
    title: String,
    subtitle: String,
    selectedViz: String,
    sqlConfig: TypedWidgetConfig.Sql
): WidgetUpdate {
    val srcCfg = widget.config
    val trimmedSub = subtitle.trim().takeIf { it.isNotEmpty() }
    val typedCfg: WidgetConfig = when (widget.type.uppercase()) {
        "TEXT" -> TextWidgetConfig(
            x = srcCfg.x,
            y = srcCfg.y,
            w = srcCfg.w,
            h = srcCfg.h,
            subtitle = trimmedSub,
            description = srcCfg.description,
            order = srcCfg.order,
            group = srcCfg.group,
            content = sqlConfig.query
        )
        "HTTP" -> buildHttpUpdateConfig(srcCfg, trimmedSub, sqlConfig.query)
        else -> buildSqlUpdateConfig(srcCfg, trimmedSub, sqlConfig)
    }
    return WidgetUpdate(
        title = title,
        subtitle = trimmedSub,
        visualization = selectedViz,
        config = typedCfg
    )
}

/**
 * Constructs an updated [HttpWidgetConfig] preserving existing headers, params, and layout metadata.
 *
 * @param srcCfg Current [WidgetConfig] attached to the widget.
 * @param trimmedSub Sanitized subtitle string or null.
 * @param url Updated HTTP endpoint URL.
 * @return Populated [HttpWidgetConfig] instance.
 */
private fun buildHttpUpdateConfig(
    srcCfg: WidgetConfig,
    trimmedSub: String?,
    url: String
): HttpWidgetConfig {
    val base = (srcCfg as? HttpWidgetConfig) ?: HttpWidgetConfig(
        x = srcCfg.x,
        y = srcCfg.y,
        w = srcCfg.w,
        h = srcCfg.h,
        description = srcCfg.description,
        order = srcCfg.order,
        group = srcCfg.group
    )
    return base.copy(subtitle = trimmedSub, url = url)
}

/**
 * Constructs an updated [SqlWidgetConfig] preserving natural-language and axis-mapping metadata.
 *
 * @param srcCfg Current [WidgetConfig] attached to the widget.
 * @param trimmedSub Sanitized subtitle string or null.
 * @param sqlConfig Validated [TypedWidgetConfig.Sql] draft values.
 * @return Populated [SqlWidgetConfig] instance.
 */
private fun buildSqlUpdateConfig(
    srcCfg: WidgetConfig,
    trimmedSub: String?,
    sqlConfig: TypedWidgetConfig.Sql
): SqlWidgetConfig {
    val base = (srcCfg as? SqlWidgetConfig) ?: SqlWidgetConfig(
        x = srcCfg.x,
        y = srcCfg.y,
        w = srcCfg.w,
        h = srcCfg.h,
        description = srcCfg.description,
        order = srcCfg.order,
        group = srcCfg.group
    )
    val includeNatural = sqlConfig.allowNaturalText ||
        sqlConfig.processor != ProcessorId.SQL_NO_MODEL ||
        base.allowNaturalText
    val resolvedPrompt = if (includeNatural && sqlConfig.naturalTextPrompt.isNotBlank()) {
        sqlConfig.naturalTextPrompt.trim()
    } else {
        base.naturalTextPrompt
    }
    return base.copy(
        subtitle = trimmedSub,
        query = sqlConfig.query,
        allowNaturalText = includeNatural && sqlConfig.allowNaturalText,
        processor = if (includeNatural) sqlConfig.processor.value else "SQL",
        naturalTextPrompt = resolvedPrompt
    )
}

/**
 * Constructs a [WidgetUpdate] payload directly from [EditWidgetUiState] for a target [WidgetResponse].
 *
 * @param widget Target widget being updated.
 * @param state Current [EditWidgetUiState] snapshot.
 * @return Constructed [WidgetUpdate] payload.
 */
internal fun buildWidgetUpdateFromState(
    widget: WidgetResponse,
    state: EditWidgetUiState
): WidgetUpdate {
    return buildWidgetUpdatePayload(
        widget = widget,
        title = state.title,
        subtitle = state.subtitle,
        selectedViz = state.selectedViz,
        sqlConfig = TypedWidgetConfig.Sql(
            query = state.queryOrContent,
            allowNaturalText = state.allowNaturalText,
            processor = state.selectedProcessor,
            naturalTextPrompt = state.naturalTextPrompt
        )
    )
}

/**
 * Submits a [WidgetUpdate] request to the backend [DashboardsApi] wrapped in a [Result].
 *
 * @param api Target [DashboardsApi] client.
 * @param widgetId ID of the widget to update.
 * @param updateReq Constructed [WidgetUpdate] payload.
 * @return [Result] containing the updated [WidgetResponse] or error.
 */
internal suspend fun submitWidgetUpdate(
    api: DashboardsApi,
    widgetId: String,
    updateReq: WidgetUpdate
): Result<WidgetResponse> {
    return runResultPulseAsync {
        api.updateWidgetApiV1DashboardsWidgetsWidgetIdPut(
            widgetId = widgetId,
            widgetUpdate = updateReq
        )
    }
}
