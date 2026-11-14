/**
 * Expandable multi-model candidate variations section and candidate card components for [ChatBubble].
 */
package io.healthplatform.pulsequery.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import io.healthplatform.pulsequery.api.models.MessageCandidateResponse
import io.healthplatform.pulsequery.api.models.SQLExecutionResponse
import io.healthplatform.pulsequery.ui.components.buildSqlAnnotatedString
import org.jetbrains.compose.resources.stringResource
import pulsequery.composeapp.generated.resources.Res
import pulsequery.composeapp.generated.resources.chat_candidate_selected_state
import pulsequery.composeapp.generated.resources.chat_candidate_sql_title
import pulsequery.composeapp.generated.resources.chat_candidate_unselected_state
import pulsequery.composeapp.generated.resources.chat_model_variations_count
import pulsequery.composeapp.generated.resources.chat_run_on_duckdb
import pulsequery.composeapp.generated.resources.hide_variations
import pulsequery.composeapp.generated.resources.stage
import pulsequery.composeapp.generated.resources.vote_as_best
import pulsequery.composeapp.generated.resources.winner_badge

/**
 * Renders the expandable model variations toggle and candidate cards inside [ChatBubble].
 *
 * @param candidateList Non-empty list of [MessageCandidateResponse] entries.
 * @param sqlExecutionResults Map of candidate IDs to read-only DuckDB [SQLExecutionResponse] previews.
 * @param onVoteCandidate Optional callback invoked when voting for a candidate.
 * @param onStageToCart Optional callback invoked when staging a candidate's SQL to the query cart.
 * @param onExecuteSql Optional callback invoked when executing a candidate's SQL on read-only DuckDB.
 */
@Composable
internal fun ChatCandidateVariationsSection(
    candidateList: List<MessageCandidateResponse>,
    sqlExecutionResults: Map<String, SQLExecutionResponse>,
    onVoteCandidate: ((candidateId: String) -> Unit)?,
    onStageToCart: ((title: String, sql: String) -> Unit)?,
    onExecuteSql: ((key: String, sql: String) -> Unit)?
) {
    var showCandidates by remember { mutableStateOf(false) }

    Spacer(modifier = Modifier.height(8.dp))
    TextButton(
        onClick = { showCandidates = !showCandidates },
        modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
    ) {
        Text(
            text = if (showCandidates) {
                stringResource(Res.string.hide_variations)
            } else {
                stringResource(Res.string.chat_model_variations_count, candidateList.size)
            },
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.tertiary
        )
    }

    if (showCandidates) {
        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth().padding(top = 4.dp)
        ) {
            candidateList.forEach { candidate ->
                ChatCandidateCard(
                    candidate = candidate,
                    sqlPreview = resolveSqlExecutionPreview(
                        key = candidate.id,
                        sqlExecutionResults = sqlExecutionResults,
                        fallback = candidate.sqlPreview
                    ),
                    onVoteCandidate = onVoteCandidate,
                    onStageToCart = onStageToCart,
                    onExecuteSql = onExecuteSql
                )
            }
        }
    }
}

/**
 * Renders a single competing model candidate card inside [ChatCandidateVariationsSection].
 *
 * @param candidate The [MessageCandidateResponse] item to display.
 * @param sqlPreview Optional [SQLExecutionResponse] preview for this candidate.
 * @param onVoteCandidate Optional callback invoked with `candidate.id` when voting as best.
 * @param onStageToCart Optional callback invoked with `(title, sql)` when staging candidate SQL.
 * @param onExecuteSql Optional callback invoked with `(candidate.id, sql)` when executing on read-only DuckDB.
 */
@Composable
private fun ChatCandidateCard(
    candidate: MessageCandidateResponse,
    sqlPreview: SQLExecutionResponse?,
    onVoteCandidate: ((candidateId: String) -> Unit)?,
    onStageToCart: ((title: String, sql: String) -> Unit)?,
    onExecuteSql: ((key: String, sql: String) -> Unit)?
) {
    val candStateDesc = if (candidate.isSelected) {
        stringResource(Res.string.chat_candidate_selected_state)
    } else {
        stringResource(Res.string.chat_candidate_unselected_state)
    }
    val candSql = if (isDirectSqlModelName(candidate.modelName)) null else candidate.sqlSnippet

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier
            .fillMaxWidth()
            .semantics { stateDescription = candStateDesc }
    ) {
        Column(modifier = Modifier.padding(8.dp)) {
            ChatCandidateHeaderRow(modelName = candidate.modelName, isSelected = candidate.isSelected)
            ChatCandidateSqlSnippet(candSql = candSql)
            ChatSqlPreviewBox(sqlPreview)
            Spacer(modifier = Modifier.height(6.dp))
            ChatCandidateActionRow(
                candidate = candidate,
                candSql = candSql,
                onVoteCandidate = onVoteCandidate,
                onStageToCart = onStageToCart,
                onExecuteSql = onExecuteSql
            )
        }
    }
}

/**
 * Renders the model name and winner badge header row inside [ChatCandidateCard].
 *
 * @param modelName Candidate model display name.
 * @param isSelected Whether this candidate was voted as the winner.
 */
@Composable
private fun ChatCandidateHeaderRow(modelName: String, isSelected: Boolean) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = modelName,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = if (isSelected) stringResource(Res.string.winner_badge) else "",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.tertiary
        )
    }
}

/**
 * Renders the syntax-highlighted SQL snippet inside [ChatCandidateCard] when non-blank.
 *
 * @param candSql Optional SQL snippet string.
 */
@Composable
private fun ChatCandidateSqlSnippet(candSql: String?) {
    if (candSql.isNullOrBlank()) return
    val candHighlighted = remember(candSql) { buildSqlAnnotatedString(candSql) }
    Spacer(modifier = Modifier.height(4.dp))
    Text(
        text = candHighlighted,
        fontFamily = FontFamily.Monospace,
        style = MaterialTheme.typography.bodySmall,
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
    )
}

/**
 * Renders the DuckDB execute, query-cart stage, and arena vote action buttons inside [ChatCandidateCard].
 *
 * @param candidate Target [MessageCandidateResponse].
 * @param candSql Optional candidate SQL string.
 * @param onVoteCandidate Optional vote callback.
 * @param onStageToCart Optional stage-to-cart callback.
 * @param onExecuteSql Optional DuckDB execute callback.
 */
@Composable
private fun ChatCandidateActionRow(
    candidate: MessageCandidateResponse,
    candSql: String?,
    onVoteCandidate: ((candidateId: String) -> Unit)?,
    onStageToCart: ((title: String, sql: String) -> Unit)?,
    onExecuteSql: ((key: String, sql: String) -> Unit)?
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.End
    ) {
        if (!candSql.isNullOrBlank() && onExecuteSql != null) {
            TextButton(
                onClick = { onExecuteSql(candidate.id, candSql) },
                modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            ) {
                Text(stringResource(Res.string.chat_run_on_duckdb))
            }
        }
        if (!candSql.isNullOrBlank() && onStageToCart != null) {
            val candTitle = stringResource(Res.string.chat_candidate_sql_title, candidate.modelName)
            TextButton(
                onClick = { onStageToCart(candTitle, candSql) },
                modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            ) {
                Text(stringResource(Res.string.stage))
            }
        }
        if (onVoteCandidate != null) {
            Button(
                onClick = { onVoteCandidate(candidate.id) },
                modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            ) {
                Text(stringResource(Res.string.vote_as_best))
            }
        }
    }
}
