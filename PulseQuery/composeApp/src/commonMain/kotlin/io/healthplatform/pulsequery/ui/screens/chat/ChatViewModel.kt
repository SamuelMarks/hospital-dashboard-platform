/**
 * Chat ViewModel module orchestrating conversation history, message sending,
 * model selection (`any-llm`, Ollama, `gemma-4-sql`, Gemini, Direct SQL),
 * inline read-only DuckDB SQL execution, real-time SSE token streaming via [ChatStreamingRepository],
 * candidate voting, and query cart staging.
 */
package io.healthplatform.pulsequery.ui.screens.chat

import io.healthplatform.pulsequery.api.apis.AiApi
import io.healthplatform.pulsequery.api.apis.ChatApi
import io.healthplatform.pulsequery.api.models.ConversationCreate
import io.healthplatform.pulsequery.api.models.ConversationDetail
import io.healthplatform.pulsequery.api.models.ConversationResponse
import io.healthplatform.pulsequery.api.models.LlmConnectionStatus
import io.healthplatform.pulsequery.api.models.MessageCreate
import io.healthplatform.pulsequery.api.models.MessageResponse
import io.healthplatform.pulsequery.api.models.MessageVoteRequest
import io.healthplatform.pulsequery.api.models.ModelInfo
import io.healthplatform.pulsequery.api.models.ProcessorType
import io.healthplatform.pulsequery.api.models.SQLExecutionRequest
import io.healthplatform.pulsequery.api.models.SQLExecutionResponse
import io.healthplatform.pulsequery.core.error.UiErrorKey
import io.healthplatform.pulsequery.core.error.UiMessage
import io.healthplatform.pulsequery.core.error.toUiMessage
import io.healthplatform.pulsequery.core.model.CandidateId
import io.healthplatform.pulsequery.core.model.ConversationId
import io.healthplatform.pulsequery.core.model.MessageAuthorRole
import io.healthplatform.pulsequery.core.model.MessageId
import io.healthplatform.pulsequery.core.result.messageOrDefault
import io.healthplatform.pulsequery.core.result.runCatchingPulseAsync
import io.healthplatform.pulsequery.core.result.runResultPulseAsync
import io.healthplatform.pulsequery.di.AppDependencies
import io.healthplatform.pulsequery.network.ChatStreamEvent
import io.healthplatform.pulsequery.network.ChatStreamingRepository
import io.healthplatform.pulsequery.network.QueryCartRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Default processor entry representing direct read-only pooled DuckDB SQL execution (`SQL [no model]`).
 */
val DEFAULT_SQL_MODEL_INFO = ModelInfo(
    id = "SQL",
    name = "SQL [no model]",
    provider = "sql",
    isLocal = true,
    processorType = ProcessorType.SQL,
    status = LlmConnectionStatus.connected,
    supportsSqlGeneration = false,
    supportsStreaming = false,
    backendEngine = "duckdb"
)

/**
 * Immutable UI state for [io.healthplatform.pulsequery.ui.screens.ChatScreen].
 *
 * @property activeConversation Currently selected conversation, or null for a new chat.
 * @property conversations List of all conversations in user history.
 * @property messages Ordered list of messages in the active conversation.
 * @property isLoading Whether a conversation or message operation is in flight.
 * @property streamingCandidateText Live SSE token stream buffer while an assistant response is streaming.
 * @property inputText Current user input text in the chat composer.
 * @property errorMessage User-visible localized [UiMessage] error if an operation fails.
 * @property availableModels Discovered and configured LLM models and SQL processors (always includes `SQL [no model]`).
 * @property selectedModelIds Currently selected target model IDs for Arena queries.
 * @property sqlExecutionResults Map of message or candidate IDs to read-only DuckDB [SQLExecutionResponse] previews.
 */
data class ChatUiState(
    val activeConversation: ConversationResponse? = null,
    val conversations: List<ConversationResponse> = emptyList(),
    val messages: List<MessageResponse> = emptyList(),
    val isLoading: Boolean = false,
    val streamingCandidateText: String? = null,
    val inputText: String = "",
    val errorMessage: UiMessage? = null,
    val availableModels: List<ModelInfo> = listOf(DEFAULT_SQL_MODEL_INFO),
    val selectedModelIds: Set<String> = emptySet(),
    val sqlExecutionResults: Map<String, SQLExecutionResponse> = emptyMap()
)

/**
 * Merges inline [MessageResponse.sqlPreview] and candidate `sqlPreview` payloads into [existing]
 * so read-only DuckDB previews attached by the backend are immediately available in `ChatUiState`.
 *
 * @param existing Existing map of message/candidate IDs to [SQLExecutionResponse].
 * @param messages Messages returned by the backend API.
 * @return Updated map containing hydrated [SQLExecutionResponse] entries.
 */
internal fun mergeMessageSqlPreviews(
    existing: Map<String, SQLExecutionResponse>,
    messages: List<MessageResponse>
): Map<String, SQLExecutionResponse> {
    val merged = existing.toMutableMap()
    messages.forEach { msg ->
        msg.sqlPreview?.let { p ->
            merged[msg.id] = SQLExecutionResponse(
                data = p.data.orEmpty(),
                columns = p.columns.orEmpty(),
                error = p.error
            )
        }
        msg.candidates?.forEach { cand ->
            cand.sqlPreview?.let { p ->
                merged[cand.id] = SQLExecutionResponse(
                    data = p.data.orEmpty(),
                    columns = p.columns.orEmpty(),
                    error = p.error
                )
            }
        }
    }
    return merged
}

/**
 * Polls [loadMessagesFn] every [pollIntervalMs] while [hasPendingAssistantFn] returns true.
 *
 * @param pollIntervalMs Delay between polling iterations in milliseconds.
 * @param maxPolls Maximum polling iterations before stopping.
 * @param hasPendingAssistantFn Predicate returning true while the conversation has a pending assistant message.
 * @param loadMessagesFn Suspending function refreshing the conversation's messages.
 */
internal suspend fun pollPendingConversationLoop(
    pollIntervalMs: Long,
    maxPolls: Int,
    hasPendingAssistantFn: () -> Boolean,
    loadMessagesFn: suspend () -> Unit
) {
    var polls = 0
    while (polls < maxPolls && hasPendingAssistantFn()) {
        if (pollIntervalMs > 0L) delay(pollIntervalMs)
        loadMessagesFn()
        polls += 1
    }
}

/**
 * ViewModel managing state and operations for the Chat Arena screen.
 *
 * @property initialConversationId Optional initial conversation UUID to select upon loading.
 * @property scope Coroutine scope used for asynchronous API and SSE streaming calls.
 * @property dependencies Constructor-injected [AppDependencies] container providing chat/AI APIs and streaming repository.
 * @property chatApi [ChatApi] client for conversation and message endpoints.
 * @property aiApi [AiApi] client for model discovery and read-only DuckDB SQL execution.
 * @property streamingRepository [ChatStreamingRepository] for live SSE token streaming.
 * @property queryCartRepository Repository for staging SQL snippets to the query cart.
 * @property tokenProvider Provider returning the active JWT token for SSE streaming.
 * @property pollIntervalMs Delay in milliseconds between status polls when `status == "pending"`.
 */
class ChatViewModel(
    private val initialConversationId: String? = null,
    private val scope: CoroutineScope,
    private val dependencies: AppDependencies,
    private val chatApi: ChatApi = dependencies.chatApi,
    private val aiApi: AiApi = dependencies.aiApi,
    private val streamingRepository: ChatStreamingRepository = dependencies.chatStreamingRepository,
    private val queryCartRepository: QueryCartRepository = dependencies.queryCartRepository,
    private val tokenProvider: () -> String? = { dependencies.currentToken },
    private val pollIntervalMs: Long = 800L
) {
    /** Backing mutable state flow holding the active [ChatUiState]. */
    private val _state = MutableStateFlow(ChatUiState())

    /** Reactive [StateFlow] of the current [ChatUiState]. */
    val state: StateFlow<ChatUiState> = _state.asStateFlow()

    /** Backing shared flow emitting localized snackbar notifications. */
    private val _notifications = MutableSharedFlow<UiMessage>(extraBufferCapacity = 8)

    /** Stream of user-facing localized snackbar notification messages. */
    val notifications: SharedFlow<UiMessage> = _notifications.asSharedFlow()

    /** Loads the user's conversation history from the backend on [scope]. */
    fun loadConversations() {
        scope.launch { performLoadConversations() }
    }

    /** Loads available LLM models (`any-llm`, Ollama, `gemma-4-sql`, Gemini, and `SQL [no model]`) on [scope]. */
    fun loadAvailableModels() {
        scope.launch { performLoadAvailableModels() }
    }

    /** Executes the suspending retrieval of available LLM models and processors from `/api/v1/ai/models`. */
    suspend fun performLoadAvailableModels() {
        runResultPulseAsync {
            aiApi.listAvailableModelsApiV1AiModelsGet(showAll = false, includeSql = true, discoverOllama = true)
        }.fold(
            onSuccess = { models ->
                val hasSql = models.any { it.id.equals("SQL", ignoreCase = true) }
                val resolved = if (hasSql) models else listOf(DEFAULT_SQL_MODEL_INFO) + models
                _state.update { it.copy(availableModels = resolved) }
            },
            onFailure = {
                _notifications.tryEmit(UiMessage.Resource(UiErrorKey.CHAT_REFRESH_MODELS_FAILED))
                Unit
            }
        )
    }

    /**
     * Toggles selection of a target [modelId] for multi-model Arena queries.
     *
     * @param modelId Model identifier to toggle (`'SQL'`, `'ollama:llama3'`, `'gemma4sql:google/gemma-4-sql-9b'`, etc.).
     */
    fun toggleModelSelection(modelId: String) {
        _state.update { current ->
            val updated = if (current.selectedModelIds.contains(modelId)) {
                current.selectedModelIds - modelId
            } else {
                current.selectedModelIds + modelId
            }
            current.copy(selectedModelIds = updated)
        }
    }

    /**
     * Executes a read-only DuckDB SQL preview for [key] (`message.id` or `candidate.id`) and stores the result.
     *
     * @param key Unique tracking key (`message.id` or `candidate.id`).
     * @param sql Raw SQL query string to execute against read-only DuckDB.
     */
    fun executeSqlSnippet(key: String, sql: String) {
        if (sql.isBlank()) return
        scope.launch {
            runResultPulseAsync {
                aiApi.executeSqlPreviewApiV1AiExecutePost(SQLExecutionRequest(sql = sql.trim(), maxRows = 100))
            }.fold(
                onSuccess = { res ->
                    _state.update { it.copy(sqlExecutionResults = it.sqlExecutionResults + (key to res)) }
                },
                onFailure = { e ->
                    val errResp = SQLExecutionResponse(emptyList(), emptyList(), e.messageOrDefault(UiErrorKey.UNKNOWN_ERROR))
                    _state.update { it.copy(sqlExecutionResults = it.sqlExecutionResults + (key to errResp)) }
                    _notifications.tryEmit(e.toUiMessage(UiErrorKey.EXECUTE_NATURAL_TEXT))
                    Unit
                }
            )
        }
    }

    /** Executes the suspending retrieval of the user's conversation history from the backend. */
    suspend fun performLoadConversations() {
        runResultPulseAsync { chatApi.listConversationsApiV1ConversationsGet() }.fold(
            onSuccess = { list ->
                val currentActive = _state.value.activeConversation
                val resolvedActive = if (currentActive == null && initialConversationId != null) {
                    list.find { it.id == initialConversationId }
                } else {
                    currentActive
                }
                _state.update { it.copy(conversations = list, activeConversation = resolvedActive, errorMessage = null) }
                if (resolvedActive != null && currentActive == null) {
                    performLoadMessagesForConversation(resolvedActive.id)
                }
            },
            onFailure = { e ->
                val msg = e.toUiMessage(UiErrorKey.CHAT_LOAD_CONVERSATIONS_PREFIX)
                _state.update { it.copy(errorMessage = msg) }
                _notifications.tryEmit(msg)
                Unit
            }
        )
    }

    /**
     * Selects an existing conversation and loads its message history.
     *
     * @param conversation The [ConversationResponse] to activate, or null to start a new chat.
     */
    fun selectConversation(conversation: ConversationResponse?) {
        _state.update {
            it.copy(
                activeConversation = conversation,
                messages = if (conversation == null) emptyList() else it.messages,
                errorMessage = null
            )
        }
        if (conversation != null) loadMessages()
    }

    /** Loads all messages for the currently active conversation on [scope]. */
    fun loadMessages() {
        val active = _state.value.activeConversation ?: run {
            _state.update { it.copy(messages = emptyList()) }
            return
        }
        scope.launch { performLoadMessagesForConversation(active.id) }
    }

    /**
     * Executes the suspending retrieval of all messages for the given [conversationId].
     *
     * @param conversationId UUID of the conversation whose messages should be fetched.
     */
    suspend fun performLoadMessagesForConversation(conversationId: String) {
        _state.update { it.copy(isLoading = true, errorMessage = null) }
        runResultPulseAsync {
            chatApi.getMessagesApiV1ConversationsConversationIdMessagesGet(conversationId = conversationId)
        }.fold(
            onSuccess = { msgs ->
                _state.update {
                    it.copy(
                        messages = msgs,
                        sqlExecutionResults = mergeMessageSqlPreviews(it.sqlExecutionResults, msgs),
                        errorMessage = null
                    )
                }
            },
            onFailure = { e ->
                val msg = e.toUiMessage(UiErrorKey.CHAT_LOAD_MESSAGES_PREFIX)
                _state.update { it.copy(errorMessage = msg) }
                _notifications.tryEmit(msg)
                Unit
            }
        )
        _state.update { it.copy(isLoading = false) }
    }

    /**
     * Updates the composer input text.
     *
     * @param text New input text.
     */
    fun updateInputText(text: String) {
        _state.update { it.copy(inputText = text) }
    }

    /**
     * Deletes a conversation by [id] and refreshes the conversation list.
     *
     * @param id UUID of the conversation to delete.
     */
    fun deleteConversation(id: String) {
        scope.launch {
            runResultPulseAsync {
                chatApi.deleteConversationApiV1ConversationsConversationIdDelete(id)
            }.fold(
                onSuccess = {
                    if (_state.value.activeConversation?.id == id) {
                        _state.update { it.copy(activeConversation = null, messages = emptyList()) }
                    }
                    loadConversations()
                },
                onFailure = { e ->
                    val msg = e.toUiMessage(UiErrorKey.CHAT_DELETE_CONVERSATION_PREFIX)
                    _state.update { it.copy(errorMessage = msg) }
                    _notifications.tryEmit(msg)
                    Unit
                }
            )
        }
    }

    /**
     * Polls [performLoadMessagesForConversation] every [pollIntervalMs] while any message
     * in [conversationId] has `status == "pending"`.
     *
     * @param conversationId Target conversation UUID.
     * @param maxPolls Maximum polling iterations before stopping.
     */
    internal suspend fun pollPendingMessagesForConversation(conversationId: String, maxPolls: Int = 60) {
        pollPendingConversationLoop(
            pollIntervalMs = pollIntervalMs,
            maxPolls = maxPolls,
            hasPendingAssistantFn = {
                _state.value.activeConversation?.id == conversationId &&
                    _state.value.messages.any { it.status == MessageResponse.Status.pending }
            },
            loadMessagesFn = { performLoadMessagesForConversation(conversationId) }
        )
    }

    /**
     * Sends the current [ChatUiState.inputText] message, streaming live assistant tokens via
     * [ChatStreamingRepository] and polling `performLoadMessagesForConversation` when background
     * generation returns `status == "pending"`.
     */
    fun sendMessage() {
        val rawInput = _state.value.inputText
        if (rawInput.isBlank()) return
        val textToSend = rawInput.trim()
        val targets = _state.value.selectedModelIds.toList().ifEmpty { null }
        _state.update { it.copy(inputText = "", isLoading = true, errorMessage = null) }

        scope.launch {
            val active = _state.value.activeConversation
            val convResult: Result<ConversationResponse> = runResultPulseAsync {
                if (active == null) {
                    chatApi.createConversationApiV1ConversationsPost(
                        ConversationCreate(textToSend.take(20), textToSend, targets, asyncPoll = true)
                    ).map { detail: ConversationDetail ->
                        val created = ConversationResponse(detail.id, detail.userId, detail.createdAt, detail.updatedAt, detail.title)
                        val initialMessages = detail.messages.orEmpty()
                        _state.update {
                            it.copy(
                                activeConversation = created,
                                messages = initialMessages,
                                sqlExecutionResults = mergeMessageSqlPreviews(it.sqlExecutionResults, initialMessages)
                            )
                        }
                        loadConversations()
                        created
                    }
                } else {
                    chatApi.sendMessageApiV1ConversationsConversationIdMessagesPost(
                        conversationId = active.id,
                        messageCreate = MessageCreate(content = textToSend, targetModels = targets, asyncPoll = true)
                    ).map { sentMsg ->
                        if (sentMsg.status == MessageResponse.Status.pending) {
                            _state.update { it.copy(messages = it.messages + sentMsg) }
                        }
                        active
                    }
                }
            }
            convResult.fold(
                onSuccess = { targetConv ->
                    streamTokensForConversation(targetConv.id)
                    performLoadMessagesForConversation(targetConv.id)
                    pollPendingMessagesForConversation(targetConv.id)
                },
                onFailure = { e ->
                    val msg = e.toUiMessage(UiErrorKey.CHAT_SEND_MESSAGE_PREFIX)
                    _state.update { it.copy(errorMessage = msg, streamingCandidateText = null) }
                    _notifications.tryEmit(msg)
                    Unit
                }
            )
            _state.update { it.copy(isLoading = false, streamingCandidateText = null) }
        }
    }

    /**
     * Subscribes to live Server-Sent Events token chunks for [conversationId] and updates `streamingCandidateText`.
     *
     * @param conversationId Target conversation UUID string.
     */
    private suspend fun streamTokensForConversation(conversationId: String) {
        val token = tokenProvider()
        if (token.isNullOrBlank()) return
        val buffer = StringBuilder()
        runCatchingPulseAsync {
            streamingRepository.streamTokens(conversationId = conversationId, token = token).collect { event ->
                when (event) {
                    is ChatStreamEvent.StreamStarted -> Unit
                    is ChatStreamEvent.TokenChunk -> {
                        buffer.append(event.token)
                        _state.update { it.copy(streamingCandidateText = buffer.toString()) }
                    }
                    is ChatStreamEvent.StreamDone, is ChatStreamEvent.StreamError -> {
                        _state.update { it.copy(streamingCandidateText = null) }
                    }
                }
            }
        }.onFailure { _state.update { it.copy(streamingCandidateText = null) } }
    }

    /**
     * Records a user vote for a specific model candidate on a message.
     *
     * @param messageId UUID of the parent assistant message.
     * @param candidateId UUID of the selected candidate variation.
     */
    fun voteCandidate(messageId: String, candidateId: String) {
        val active = _state.value.activeConversation ?: return
        scope.launch {
            runResultPulseAsync {
                chatApi.voteCandidateApiV1ConversationsConversationIdMessagesMessageIdVotePost(
                    conversationId = active.id,
                    messageId = messageId,
                    messageVoteRequest = MessageVoteRequest(candidateId = candidateId)
                )
            }.fold(
                onSuccess = {
                    loadMessages()
                },
                onFailure = { e ->
                    val msg = e.toUiMessage(UiErrorKey.RECORD_VOTE)
                    _state.update { it.copy(errorMessage = msg) }
                    _notifications.tryEmit(msg)
                    Unit
                }
            )
        }
    }

    /**
     * Stages a generated SQL candidate to the global [QueryCartRepository].
     *
     * @param title Descriptive title for the staged query.
     * @param sql Raw SQL query string.
     */
    fun stageToCart(title: String, sql: String) {
        queryCartRepository.addQuery(title, sql)
    }

    /**
     * Deletes a conversation by strongly typed [ConversationId] and refreshes the conversation list.
     *
     * @param conversationId Target [ConversationId].
     */
    fun deleteConversation(conversationId: ConversationId) {
        deleteConversation(conversationId.value)
    }

    /**
     * Submits a vote for a specific LLM candidate using strongly typed [MessageId] and [CandidateId].
     *
     * @param messageId Parent [MessageId].
     * @param candidateId Selected [CandidateId].
     */
    fun voteCandidate(messageId: MessageId, candidateId: CandidateId) {
        voteCandidate(messageId.value, candidateId.value)
    }

    /**
     * Filters the current conversation's messages by strongly typed [MessageAuthorRole].
     *
     * @param role Target [MessageAuthorRole] (`USER`, `ASSISTANT`, or `SYSTEM`).
     * @return List of messages authored by [role].
     */
    fun messagesByRole(role: MessageAuthorRole): List<MessageResponse> =
        _state.value.messages.filter { MessageAuthorRole.fromWire(it.role) == role }
}
