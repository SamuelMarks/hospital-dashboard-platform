/**
 * Conversational message bubble component and pure SQL preview metadata helpers.
 */
package io.healthplatform.pulsequery.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.NonRestartableComposable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import io.healthplatform.pulsequery.api.models.MessageResponse
import io.healthplatform.pulsequery.api.models.SQLExecutionResponse
import io.healthplatform.pulsequery.api.models.SqlPreviewPayload

/** Layout dimension constant specifying chat bubble max width. */
private val CHAT_BUBBLE_MAX_WIDTH = 360.dp

/**
 * Checks whether a model name represents direct read-only DuckDB SQL execution (`SQL [no model]`).
 *
 * @param modelName Candidate model name string.
 * @return `true` when the candidate was executed directly on DuckDB without an LLM model.
 */
internal fun isDirectSqlModelName(modelName: String): Boolean {
    val norm = modelName.trim().uppercase()
    return norm == "SQL" || norm.startsWith("SQL [NO MODEL]")
}

/**
 * Checks whether a [MessageResponse] was produced exclusively by a direct `SQL [no model]` execution.
 *
 * @param message The [MessageResponse] to inspect.
 * @return `true` when the message has a single candidate that is a direct SQL execution.
 */
internal fun isDirectSqlMessageResponse(message: MessageResponse): Boolean {
    val cands = message.candidates ?: return false
    return cands.size == 1 && isDirectSqlModelName(cands.first().modelName)
}

/**
 * Resolves the effective [SQLExecutionResponse] for a message or candidate by checking
 * [sqlExecutionResults] first and falling back to an attached [SqlPreviewPayload].
 *
 * @param key Message or candidate UUID.
 * @param sqlExecutionResults Active execution result map from [ChatUiState].
 * @param fallback Inline [SqlPreviewPayload] attached by the backend, if any.
 * @return Resolved [SQLExecutionResponse] or `null`.
 */
internal fun resolveSqlExecutionPreview(
    key: String,
    sqlExecutionResults: Map<String, SQLExecutionResponse>,
    fallback: SqlPreviewPayload?
): SQLExecutionResponse? {
    sqlExecutionResults[key]?.let { return it }
    val p = fallback ?: return null
    return SQLExecutionResponse(
        data = p.data.orEmpty(),
        columns = p.columns.orEmpty(),
        error = p.error
    )
}

/**
 * Formats the first few rows of a [SQLExecutionResponse] as a compact pipe-delimited summary
 * string so inline query outputs are readable inside the bubble.
 *
 * @param preview Non-error [SQLExecutionResponse].
 * @return Compact single/multi-line preview string, or empty string when no rows exist.
 */
internal fun formatSqlPreviewSampleRows(preview: SQLExecutionResponse): String {
    if (preview.data.isEmpty()) return ""
    val lf = 10.toChar().toString()
    return preview.data.take(3).joinToString(separator = lf) { row ->
        row.entries.joinToString(separator = " | ") { (col, v) ->
            "$col: ${v.toString().trim('"')}"
        }
    }
}

/**
 * A single message bubble displaying the content, inline read-only DuckDB SQL execution preview,
 * and any competing model candidate variations.
 *
 * @param message The chat message entity.
 * @param sqlExecutionResults Map of message/candidate IDs to read-only DuckDB [SQLExecutionResponse] previews.
 * @param onVoteCandidate Optional callback when voting for a model candidate.
 * @param onStageToCart Optional callback when staging generated SQL to the query cart.
 * @param onExecuteSql Optional callback when running a SQL snippet on read-only DuckDB.
 */
@Composable
fun ChatBubble(
    message: MessageResponse,
    sqlExecutionResults: Map<String, SQLExecutionResponse> = emptyMap(),
    onVoteCandidate: ((candidateId: String) -> Unit)? = null,
    onStageToCart: ((title: String, sql: String) -> Unit)? = null,
    onExecuteSql: ((key: String, sql: String) -> Unit)? = null
) {
    val isUser = message.role == "user"
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
    ) {
        ChatBubbleContainer(isUser = isUser) {
            ChatBubbleTextBody(content = message.content, isUser = isUser)
            ChatBubbleAssistantAttachments(
                message = message,
                sqlExecutionResults = sqlExecutionResults,
                onVoteCandidate = onVoteCandidate,
                onStageToCart = onStageToCart,
                onExecuteSql = onExecuteSql
            )
        }
    }
}

/**
 * Styled container surface for a user or assistant [ChatBubble].
 *
 * @param isUser Whether the message was authored by the user.
 * @param content Bubble column content.
 */
@Composable
@NonRestartableComposable
private fun ChatBubbleContainer(
    isUser: Boolean,
    content: @Composable ColumnScope.() -> Unit
) {
    val bubbleShape = RoundedCornerShape(
        topStart = 16.dp,
        topEnd = 16.dp,
        bottomStart = if (isUser) 16.dp else 4.dp,
        bottomEnd = if (isUser) 4.dp else 16.dp
    )
    val bgColor = if (isUser) {
        MaterialTheme.colorScheme.primaryContainer
    } else {
        MaterialTheme.colorScheme.surfaceVariant
    }
    Box(
        modifier = Modifier
            .widthIn(max = CHAT_BUBBLE_MAX_WIDTH)
            .clip(bubbleShape)
            .background(bgColor)
            .padding(12.dp)
    ) {
        Column(content = content)
    }
}

/**
 * Renders the primary text content of a [ChatBubble], using monospace horizontal scrolling for pipe tables.
 *
 * @param content Message text string.
 * @param isUser Whether the message was authored by the user.
 */
@Composable
private fun ChatBubbleTextBody(content: String, isUser: Boolean) {
    val isTableContent = content.contains("${10.toChar()}| ")
    val scrollModifier = if (isTableContent) Modifier.horizontalScroll(rememberScrollState()) else Modifier
    Text(
        text = content,
        color = if (isUser) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
        fontFamily = if (isTableContent) FontFamily.Monospace else FontFamily.Default,
        style = if (isTableContent) MaterialTheme.typography.bodySmall else MaterialTheme.typography.bodyLarge,
        modifier = scrollModifier
    )
}

/**
 * Renders SQL snippets and arena model variations attached to an assistant [MessageResponse].
 *
 * @param message Assistant [MessageResponse].
 * @param sqlExecutionResults Map of preview execution responses.
 * @param onVoteCandidate Optional vote callback.
 * @param onStageToCart Optional stage-to-cart callback.
 * @param onExecuteSql Optional DuckDB execute callback.
 */
@Composable
private fun ColumnScope.ChatBubbleAssistantAttachments(
    message: MessageResponse,
    sqlExecutionResults: Map<String, SQLExecutionResponse>,
    onVoteCandidate: ((candidateId: String) -> Unit)?,
    onStageToCart: ((title: String, sql: String) -> Unit)?,
    onExecuteSql: ((key: String, sql: String) -> Unit)?
) {
    if (isDirectSqlMessageResponse(message)) return

    val snippet = message.sqlSnippet
    if (!snippet.isNullOrBlank()) {
        ChatPrimarySqlSnippetSection(
            messageId = message.id,
            snippet = snippet,
            sqlPreview = resolveSqlExecutionPreview(
                key = message.id,
                sqlExecutionResults = sqlExecutionResults,
                fallback = message.sqlPreview
            ),
            onStageToCart = onStageToCart,
            onExecuteSql = onExecuteSql
        )
    }

    val candidateList = message.candidates
    if (!candidateList.isNullOrEmpty()) {
        ChatCandidateVariationsSection(
            candidateList = candidateList,
            sqlExecutionResults = sqlExecutionResults,
            onVoteCandidate = onVoteCandidate,
            onStageToCart = onStageToCart,
            onExecuteSql = onExecuteSql
        )
    }
}
