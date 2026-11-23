/**
 * Component for rendering the ChatScreen.
 * Provides the main user interface for conversational SQL generation, model selection (`any-llm`,
 * Ollama, `gemma-4-sql`, Gemini, Direct SQL), inline read-only DuckDB execution, and model arena evaluation,
 * delegating all state and SSE streaming to [ChatViewModel].
 */
package io.healthplatform.pulsequery.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import io.healthplatform.pulsequery.api.models.ConversationResponse
import io.healthplatform.pulsequery.di.AppDependencies
import io.healthplatform.pulsequery.di.LocalAppDependencies
import io.healthplatform.pulsequery.ui.components.asComposeString
import io.healthplatform.pulsequery.ui.components.formatResolvedUiMessage
import io.healthplatform.pulsequery.ui.components.toStringResource
import io.healthplatform.pulsequery.ui.screens.chat.ChatUiState
import io.healthplatform.pulsequery.ui.screens.chat.ChatViewModel
import kotlinx.coroutines.CoroutineScope
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource
import pulsequery.composeapp.generated.resources.Res
import pulsequery.composeapp.generated.resources.history
import pulsequery.composeapp.generated.resources.new_chat
import pulsequery.composeapp.generated.resources.new_conversation

/**
 * Resolves the active [ChatViewModel], returning [viewModel] when provided or creating a scoped instance.
 *
 * @param viewModel Optional caller-supplied [ChatViewModel].
 * @param conversationId Optional initial conversation ID.
 * @param scope CoroutineScope used when constructing a default [ChatViewModel].
 * @param dependencies Active [AppDependencies] container provided via composition.
 * @return Active [ChatViewModel] instance.
 */
internal fun resolveChatViewModel(
    viewModel: ChatViewModel?,
    conversationId: String?,
    scope: CoroutineScope,
    dependencies: AppDependencies
): ChatViewModel {
    return viewModel ?: ChatViewModel(
        initialConversationId = conversationId,
        scope = scope,
        dependencies = dependencies
    )
}

/**
 * Resolves the top bar title for [ChatScreen], falling back to [defaultTitle] when no conversation or title is set.
 *
 * @param activeConversation Active [ConversationResponse] or null.
 * @param defaultTitle Localized fallback title.
 * @return Non-null top bar title string.
 */
internal fun resolveChatTopBarTitle(
    activeConversation: ConversationResponse?,
    defaultTitle: String
): String {
    return activeConversation?.title ?: defaultTitle
}

/**
 * Resolves the display title for a conversation history row, falling back to [untitledFallback] when null.
 *
 * @param conversation Target [ConversationResponse].
 * @param untitledFallback Localized untitled fallback string.
 * @return Non-null conversation title string.
 */
internal fun resolveConversationRowTitle(
    conversation: ConversationResponse,
    untitledFallback: String
): String {
    return conversation.title ?: untitledFallback
}

/**
 * Main chat interface for querying the system using natural language or direct SQL.
 *
 * @param conversationId Optional existing conversation ID to load. If null, starts a new conversation.
 * @param viewModel Optional [ChatViewModel] instance for state orchestration.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(
    conversationId: String? = null,
    viewModel: ChatViewModel? = null
) {
    val coroutineScope = rememberCoroutineScope()
    val dependencies = LocalAppDependencies.current
    val vm = remember(viewModel, conversationId, coroutineScope, dependencies) {
        resolveChatViewModel(viewModel, conversationId, coroutineScope, dependencies)
    }

    val uiState by vm.state.collectAsState()
    var showConversationsDialog by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(vm) {
        vm.notifications.collect { msg ->
            if (vm.state.value.errorMessage != msg) {
                val text = formatResolvedUiMessage(getString(msg.key.toStringResource()), msg)
                snackbarHostState.showSnackbar(text)
            }
        }
    }

    LaunchedEffect(vm) {
        vm.performLoadConversations()
        vm.performLoadAvailableModels()
    }

    Scaffold(
        snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
            )
        },
        topBar = {
            ChatTopBar(
                activeConversation = uiState.activeConversation,
                onNewConversation = { vm.selectConversation(null) },
                onShowHistory = { showConversationsDialog = true }
            )
        }
    ) { paddingValues ->
        ChatScreenBody(
            uiState = uiState,
            paddingValues = paddingValues,
            viewModel = vm
        )

        if (showConversationsDialog) {
            ChatConversationsHistoryDialog(
                conversations = uiState.conversations,
                onDismiss = { showConversationsDialog = false },
                onSelectConversation = { conv ->
                    vm.selectConversation(conv)
                    showConversationsDialog = false
                },
                onDeleteConversation = { convId -> vm.deleteConversation(convId) }
            )
        }
    }
}

/**
 * Renders the top app bar for [ChatScreen] with WCAG 48.dp touch targets and heading semantics.
 *
 * @param activeConversation Active [ConversationResponse] or null.
 * @param onNewConversation Callback invoked when the New Conversation button is clicked.
 * @param onShowHistory Callback invoked when the History button is clicked.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ChatTopBar(
    activeConversation: ConversationResponse?,
    onNewConversation: () -> Unit,
    onShowHistory: () -> Unit
) {
    TopAppBar(
        title = {
            Text(
                text = resolveChatTopBarTitle(activeConversation, stringResource(Res.string.new_chat)),
                modifier = Modifier.semantics { heading() }
            )
        },
        actions = {
            IconButton(
                onClick = onNewConversation,
                modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            ) {
                Icon(Icons.Filled.Add, contentDescription = stringResource(Res.string.new_conversation))
            }
            IconButton(
                onClick = onShowHistory,
                modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            ) {
                Icon(Icons.AutoMirrored.Filled.List, contentDescription = stringResource(Res.string.history))
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.surface,
            titleContentColor = MaterialTheme.colorScheme.onSurface
        )
    )
}

/**
 * Renders the main message stream, streaming candidate preview, model selector bar, and composer input for [ChatScreen].
 *
 * @param uiState Current [ChatUiState].
 * @param paddingValues Scaffold inner padding.
 * @param viewModel Active [ChatViewModel] handling user actions.
 */
@Composable
private fun ChatScreenBody(
    uiState: ChatUiState,
    paddingValues: PaddingValues,
    viewModel: ChatViewModel
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues)
    ) {
        uiState.errorMessage?.let { err ->
            Text(
                text = err.asComposeString(),
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier
                    .padding(horizontal = 16.dp, vertical = 4.dp)
                    .semantics { liveRegion = LiveRegionMode.Assertive }
            )
        }

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                ChatEmptyStateSection(
                    showEmptyPlaceholder = uiState.messages.isEmpty() && !uiState.isLoading
                )
            }
            items(uiState.messages) { message ->
                ChatBubble(
                    message = message,
                    sqlExecutionResults = uiState.sqlExecutionResults,
                    onVoteCandidate = { candidateId -> viewModel.voteCandidate(message.id, candidateId) },
                    onStageToCart = { title, sql -> viewModel.stageToCart(title, sql) },
                    onExecuteSql = { key, sql -> viewModel.executeSqlSnippet(key, sql) }
                )
            }
            item {
                ChatStreamingPreviewSection(streamingText = uiState.streamingCandidateText)
            }
        }

        if (uiState.isLoading) {
            LinearProgressIndicator(
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics { liveRegion = LiveRegionMode.Polite }
            )
        }

        ChatModelSelectorRow(
            availableModels = uiState.availableModels,
            selectedModelIds = uiState.selectedModelIds,
            onToggleModel = { modelId -> viewModel.toggleModelSelection(modelId) },
            onVerifyModels = { viewModel.loadAvailableModels() }
        )

        ChatComposerRow(
            inputText = uiState.inputText,
            isLoading = uiState.isLoading,
            onInputTextChange = { viewModel.updateInputText(it) },
            onSendMessage = { viewModel.sendMessage() }
        )
    }
}
