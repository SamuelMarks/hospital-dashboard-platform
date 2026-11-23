/**
 * Elevated dashboard widget card container, title block, and action buttons.
 */
package io.healthplatform.pulsequery.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.NonRestartableComposable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import io.healthplatform.pulsequery.api.models.WidgetResponse
import io.healthplatform.pulsequery.core.model.extractWidgetSqlConfig
import io.healthplatform.pulsequery.ui.screens.dashboard.WidgetRenderState
import io.healthplatform.pulsequery.ui.screens.dashboard.extractWidgetSubtitle
import org.jetbrains.compose.resources.stringResource
import pulsequery.composeapp.generated.resources.Res
import pulsequery.composeapp.generated.resources.delete_widget
import pulsequery.composeapp.generated.resources.edit_widget
import pulsequery.composeapp.generated.resources.move_down
import pulsequery.composeapp.generated.resources.move_up
import pulsequery.composeapp.generated.resources.processor_sql_no_model

/** Layout dimension constant specifying widget card height expanded. */
private val WIDGET_CARD_HEIGHT_EXPANDED = 390.dp
/** Layout dimension constant specifying widget card height standard. */
private val WIDGET_CARD_HEIGHT_STANDARD = 330.dp
/** Compile-time constant defining widget divider alpha (`0.2f`). */
private const val WIDGET_DIVIDER_ALPHA = 0.2f

/**
 * Resolves the initial natural-text prompt for a widget card, preferring [renderPrompt] when non-blank.
 *
 * @param renderPrompt Active render state prompt.
 * @param configPrompt Fallback prompt stored in widget configuration.
 * @return Initial prompt string.
 */
internal fun resolveWidgetNaturalTextInitialPrompt(
    renderPrompt: String,
    configPrompt: String
): String {
    return renderPrompt.ifBlank { configPrompt }
}

/**
 * Looks up the [WidgetRenderState] for [widgetId] in [widgetDataMap], falling back to a default instance.
 *
 * @param widgetDataMap Map of widget IDs to [WidgetRenderState].
 * @param widgetId Target widget ID.
 * @return Resolved [WidgetRenderState].
 */
internal fun resolveWidgetRenderState(
    widgetDataMap: Map<String, WidgetRenderState>,
    widgetId: String
): WidgetRenderState {
    return widgetDataMap[widgetId] ?: WidgetRenderState()
}

/**
 * Formats key-value float pairs into a semicolon-delimited markdown summary string.
 *
 * @param data List of `(label, value)` pairs.
 * @return Formatted string.
 */
internal fun formatMarkdownPairsContent(data: List<Pair<String, Float>>): String {
    return data.joinToString("; ") { "${it.first}: ${it.second}" }
}

/**
 * Stateless card container rendering an analytical widget with header controls for editing, reordering, and deletion,
 * plus an interactive natural-text / SQL execution bar when `allow_natural_text` is enabled.
 *
 * @param widget The [WidgetResponse] data model to render.
 * @param renderState Parsed [WidgetRenderState] produced by [DashboardViewModel].
 * @param canMoveUp Whether this widget can be shifted earlier in the display order.
 * @param canMoveDown Whether this widget can be shifted later in the display order.
 * @param onMoveUp Callback to move the widget upward.
 * @param onMoveDown Callback to move the widget downward.
 * @param onEdit Callback to initiate in-place editing of widget configurations.
 * @param onDelete Callback to delete the widget.
 * @param onExecuteNaturalText Callback invoked when the user submits natural text or SQL inside the widget.
 */
@Composable
fun WidgetElevatedCard(
    widget: WidgetResponse,
    renderState: WidgetRenderState = WidgetRenderState(),
    canMoveUp: Boolean = false,
    canMoveDown: Boolean = false,
    onMoveUp: () -> Unit = {},
    onMoveDown: () -> Unit = {},
    onEdit: () -> Unit = {},
    onDelete: () -> Unit = {},
    onExecuteNaturalText: (String) -> Unit = {}
) {
    val sqlCfg = extractWidgetSqlConfig(widget.config)
    val allowNaturalText = renderState.allowNaturalText || sqlCfg.allowNaturalText
    val cfgProcessor = if (sqlCfg.processor.value != "SQL") sqlCfg.processor.value else renderState.processor.value
    val cardHeight = if (allowNaturalText) WIDGET_CARD_HEIGHT_EXPANDED else WIDGET_CARD_HEIGHT_STANDARD

    ElevatedCard(
        modifier = Modifier.fillMaxWidth().height(cardHeight),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp).fillMaxSize()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                WidgetCardTitleBlock(
                    widget = widget,
                    allowNaturalText = allowNaturalText,
                    cfgProcessor = cfgProcessor,
                    modifier = Modifier.weight(1f)
                )
                WidgetCardActionButtons(
                    canMoveUp = canMoveUp,
                    canMoveDown = canMoveDown,
                    onMove = { up -> if (up) onMoveUp() else onMoveDown() },
                    onEdit = onEdit,
                    onDelete = onDelete
                )
            }
            if (allowNaturalText) {
                WidgetNaturalQueryInputBar(
                    widgetId = widget.id,
                    cfgProcessor = cfgProcessor,
                    cfgPrompt = sqlCfg.naturalTextPrompt,
                    renderState = renderState,
                    onExecuteNaturalText = onExecuteNaturalText
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = WIDGET_DIVIDER_ALPHA))
            Spacer(modifier = Modifier.height(8.dp))
            WidgetContent(widget = widget, renderState = renderState)
        }
    }
}

/**
 * Renders the widget title, optional subtitle, and processor badge inside [WidgetElevatedCard].
 *
 * @param widget Target [WidgetResponse].
 * @param allowNaturalText Whether natural-text query input is active.
 * @param cfgProcessor Resolved processor name.
 * @param modifier Layout modifier.
 */
@Composable
private fun WidgetCardTitleBlock(
    widget: WidgetResponse,
    allowNaturalText: Boolean,
    cfgProcessor: String,
    modifier: Modifier
) {
    val subtitle = extractWidgetSubtitle(widget)
    Column(modifier = modifier) {
        Text(
            text = widget.title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            modifier = Modifier.semantics { heading() }
        )
        if (!subtitle.isNullOrBlank()) {
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                modifier = Modifier.testTag("widget_subtitle_${widget.id}")
            )
        }
        if (allowNaturalText) {
            val procLabel = if (cfgProcessor.equals("SQL", ignoreCase = true)) {
                stringResource(Res.string.processor_sql_no_model)
            } else {
                cfgProcessor
            }
            Text(
                text = procLabel,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

/**
 * Renders reorder, edit, and delete icon buttons with 48.dp touch targets inside [WidgetElevatedCard].
 *
 * @param canMoveUp Whether Move Up is enabled.
 * @param canMoveDown Whether Move Down is enabled.
 * @param onMove Callback invoked with `true` for Move Up or `false` for Move Down.
 * @param onEdit Callback invoked when Edit is clicked.
 * @param onDelete Callback invoked when Delete is clicked.
 */
@Composable
@NonRestartableComposable
private fun WidgetCardActionButtons(
    canMoveUp: Boolean,
    canMoveDown: Boolean,
    onMove: (Boolean) -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        IconButton(
            onClick = { onMove(true) },
            enabled = canMoveUp,
            modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
        ) {
            Icon(Icons.Default.ArrowUpward, contentDescription = stringResource(Res.string.move_up))
        }
        IconButton(
            onClick = { onMove(false) },
            enabled = canMoveDown,
            modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
        ) {
            Icon(Icons.Default.ArrowDownward, contentDescription = stringResource(Res.string.move_down))
        }
        IconButton(
            onClick = onEdit,
            modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
        ) {
            Icon(Icons.Default.Edit, contentDescription = stringResource(Res.string.edit_widget))
        }
        IconButton(
            onClick = onDelete,
            modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
        ) {
            Icon(Icons.Default.Delete, contentDescription = stringResource(Res.string.delete_widget))
        }
    }
}
