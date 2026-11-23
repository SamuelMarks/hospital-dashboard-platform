/**
 * Model selector bar, empty conversation placeholder, SSE streaming preview card,
 * and message composer input row for [ChatScreen].
 */
package io.healthplatform.pulsequery.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.NonRestartableComposable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import io.healthplatform.pulsequery.api.models.ModelInfo
import org.jetbrains.compose.resources.stringResource
import pulsequery.composeapp.generated.resources.Res
import pulsequery.composeapp.generated.resources.ask_a_query
import pulsequery.composeapp.generated.resources.assistant_streaming
import pulsequery.composeapp.generated.resources.chat_model_status_fmt
import pulsequery.composeapp.generated.resources.chat_verify_connections
import pulsequery.composeapp.generated.resources.send
import pulsequery.composeapp.generated.resources.start_a_new_conversation

/**
 * Renders the horizontal model selector chip bar with connection status badges and a Verify Connections action.
 *
 * @param availableModels List of configured/discovered [ModelInfo] processors.
 * @param selectedModelIds Set of currently selected model identifiers.
 * @param onToggleModel Callback invoked when a model chip is clicked.
 * @param onVerifyModels Callback invoked when the Verify Connections button is clicked.
 */
@Composable
internal fun ChatModelSelectorRow(
    availableModels: List<ModelInfo>,
    selectedModelIds: Set<String>,
    onToggleModel: (String) -> Unit,
    onVerifyModels: () -> Unit
) {
    if (availableModels.isNotEmpty()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            availableModels.forEach { model ->
                val isSelected = selectedModelIds.contains(model.id)
                FilterChip(
                    selected = isSelected,
                    onClick = { onToggleModel(model.id) },
                    modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp),
                    label = {
                        Text(
                            stringResource(
                                Res.string.chat_model_status_fmt,
                                model.name,
                                model.status?.value.orEmpty()
                            )
                        )
                    }
                )
            }
            TextButton(
                onClick = onVerifyModels,
                modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            ) {
                Text(stringResource(Res.string.chat_verify_connections))
            }
        }
    }
}

/**
 * Renders the empty conversation prompt when no messages are loaded and no request is in progress.
 *
 * @param showEmptyPlaceholder Whether to display the empty conversation placeholder.
 */
@Composable
internal fun ChatEmptyStateSection(showEmptyPlaceholder: Boolean) {
    if (showEmptyPlaceholder) {
        Box(
            modifier = Modifier.fillMaxWidth().padding(vertical = 32.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                stringResource(Res.string.start_a_new_conversation),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.semantics { heading() }
            )
        }
    }
}

/**
 * Renders the live SSE streaming candidate card while an assistant response is in flight.
 *
 * @param streamingText Current streaming text or null when idle.
 */
@Composable
internal fun ChatStreamingPreviewSection(streamingText: String?) {
    if (streamingText != null) {
        Card(
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant
            ),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp)
                .semantics { liveRegion = LiveRegionMode.Polite }
        ) {
            ChatStreamingCardContent(streamingText = streamingText)
        }
    }
}

/**
 * Renders the interior text of [ChatStreamingPreviewSection].
 *
 * @param streamingText Current streaming text string.
 */
@Composable
private fun ChatStreamingCardContent(streamingText: String) {
    Column(modifier = Modifier.padding(12.dp)) {
        Text(
            text = stringResource(Res.string.assistant_streaming),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = streamingText,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

/**
 * Renders the bottom message composer row for [ChatScreen] with WCAG 48.dp send button target.
 *
 * @param inputText Current text in the input field.
 * @param isLoading Whether a message submission is currently in progress.
 * @param onInputTextChange Callback invoked when the input text changes.
 * @param onSendMessage Callback invoked when the Send button is clicked.
 */
@Composable
@NonRestartableComposable
internal fun ChatComposerRow(
    inputText: String,
    isLoading: Boolean,
    onInputTextChange: (String) -> Unit,
    onSendMessage: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        OutlinedTextField(
            value = inputText,
            onValueChange = onInputTextChange,
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text(stringResource(Res.string.ask_a_query)) },
            shape = RoundedCornerShape(24.dp),
            maxLines = 4,
            trailingIcon = {
                IconButton(
                    onClick = onSendMessage,
                    enabled = inputText.isNotBlank() && !isLoading,
                    modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                ) {
                    Icon(
                        Icons.AutoMirrored.Filled.Send,
                        contentDescription = stringResource(Res.string.send),
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
        )
    }
}
