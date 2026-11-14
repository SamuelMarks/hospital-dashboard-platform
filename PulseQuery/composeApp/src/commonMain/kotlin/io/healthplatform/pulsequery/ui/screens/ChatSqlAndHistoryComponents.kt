/**
 * SQL snippet execution preview box, primary SQL snippet action bar,
 * and saved conversation history modal dialog for [ChatScreen].
 */
package io.healthplatform.pulsequery.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import io.healthplatform.pulsequery.api.models.ConversationResponse
import io.healthplatform.pulsequery.api.models.SQLExecutionResponse
import io.healthplatform.pulsequery.ui.components.buildSqlAnnotatedString
import org.jetbrains.compose.resources.stringResource
import pulsequery.composeapp.generated.resources.Res
import pulsequery.composeapp.generated.resources.chat_query_default_title
import pulsequery.composeapp.generated.resources.chat_run_on_duckdb
import pulsequery.composeapp.generated.resources.chat_sql_preview_error_fmt
import pulsequery.composeapp.generated.resources.chat_sql_preview_rows_fmt
import pulsequery.composeapp.generated.resources.close
import pulsequery.composeapp.generated.resources.conversations_history
import pulsequery.composeapp.generated.resources.delete
import pulsequery.composeapp.generated.resources.stage_to_cart
import pulsequery.composeapp.generated.resources.untitled

/**
 * Renders an inline read-only DuckDB execution preview or error message inside a chat bubble.
 *
 * @param preview [SQLExecutionResponse] returned by `/api/v1/ai/execute`, or null if not yet run.
 */
@Composable
internal fun ChatSqlPreviewBox(preview: SQLExecutionResponse?) {
    if (preview == null) return
    Spacer(modifier = Modifier.height(4.dp))
    val err = preview.error
    if (!err.isNullOrBlank()) {
        Text(
            text = stringResource(Res.string.chat_sql_preview_error_fmt, err),
            color = MaterialTheme.colorScheme.error,
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier
                .horizontalScroll(rememberScrollState())
                .semantics { liveRegion = LiveRegionMode.Polite }
        )
    } else {
        Text(
            text = stringResource(Res.string.chat_sql_preview_rows_fmt, preview.data.size),
            color = MaterialTheme.colorScheme.primary,
            style = MaterialTheme.typography.labelSmall,
            modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
        )
        val sampleRows = formatSqlPreviewSampleRows(preview)
        if (sampleRows.isNotEmpty()) {
            Text(
                text = sampleRows,
                fontFamily = FontFamily.Monospace,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(top = 2.dp)
            )
        }
    }
}

/**
 * Renders the primary SQL snippet, optional Run on DuckDB button, and optional stage-to-cart button inside [ChatBubble].
 *
 * @param messageId Parent message UUID used as the preview key.
 * @param snippet Non-blank SQL snippet string.
 * @param sqlPreview Optional [SQLExecutionResponse] preview for this message.
 * @param onStageToCart Optional callback invoked with `(title, sql)` when staging to the query cart.
 * @param onExecuteSql Optional callback invoked with `(key, sql)` when executing on read-only DuckDB.
 */
@Composable
internal fun ColumnScope.ChatPrimarySqlSnippetSection(
    messageId: String,
    snippet: String,
    sqlPreview: SQLExecutionResponse?,
    onStageToCart: ((title: String, sql: String) -> Unit)?,
    onExecuteSql: ((key: String, sql: String) -> Unit)?
) {
    val highlightedSnippet = remember(snippet) { buildSqlAnnotatedString(snippet) }
    Spacer(modifier = Modifier.height(8.dp))
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(color = MaterialTheme.colorScheme.surface, shape = RoundedCornerShape(8.dp))
            .horizontalScroll(rememberScrollState())
            .padding(8.dp)
    ) {
        Text(
            text = highlightedSnippet,
            fontFamily = FontFamily.Monospace,
            style = MaterialTheme.typography.bodySmall
        )
    }
    ChatSqlPreviewBox(sqlPreview)
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.End
    ) {
        if (onExecuteSql != null) {
            TextButton(
                onClick = { onExecuteSql(messageId, snippet) },
                modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            ) {
                Text(stringResource(Res.string.chat_run_on_duckdb))
            }
        }
        if (onStageToCart != null) {
            val defaultChatQueryTitle = stringResource(Res.string.chat_query_default_title)
            TextButton(
                onClick = { onStageToCart(defaultChatQueryTitle, snippet) },
                modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            ) {
                Text(stringResource(Res.string.stage_to_cart))
            }
        }
    }
}

/**
 * Renders the dialog listing saved conversations with selection and deletion actions.
 *
 * @param conversations List of saved [ConversationResponse] items.
 * @param onDismiss Callback invoked when the dialog is dismissed.
 * @param onSelectConversation Callback invoked when a conversation is selected.
 * @param onDeleteConversation Callback invoked when a conversation's delete button is clicked.
 */
@Composable
internal fun ChatConversationsHistoryDialog(
    conversations: List<ConversationResponse>,
    onDismiss: () -> Unit,
    onSelectConversation: (ConversationResponse) -> Unit,
    onDeleteConversation: (String) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = stringResource(Res.string.conversations_history),
                modifier = Modifier.semantics { heading() }
            )
        },
        text = {
            LazyColumn(modifier = Modifier.fillMaxWidth().heightIn(max = 400.dp)) {
                items(conversations) { conv ->
                    ChatConversationHistoryRow(
                        conversation = conv,
                        onSelect = { onSelectConversation(conv) },
                        onDelete = { onDeleteConversation(conv.id) }
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            ) {
                Text(stringResource(Res.string.close))
            }
        }
    )
}

/**
 * Renders a single row in [ChatConversationsHistoryDialog].
 *
 * @param conversation Target [ConversationResponse].
 * @param onSelect Callback invoked when the conversation title button is clicked.
 * @param onDelete Callback invoked when the delete icon button is clicked.
 */
@Composable
private fun ChatConversationHistoryRow(
    conversation: ConversationResponse,
    onSelect: () -> Unit,
    onDelete: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        TextButton(
            onClick = onSelect,
            modifier = Modifier.weight(1f).defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
        ) {
            Text(
                resolveConversationRowTitle(conversation, stringResource(Res.string.untitled)),
                maxLines = 1
            )
        }
        IconButton(
            onClick = onDelete,
            modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
        ) {
            Icon(
                Icons.Filled.Delete,
                contentDescription = stringResource(Res.string.delete),
                tint = MaterialTheme.colorScheme.error
            )
        }
    }
}
