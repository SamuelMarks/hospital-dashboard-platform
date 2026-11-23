/**
 * Unit tests for [ChatViewModel] conversational AI arena, SSE token streaming, and query cart staging.
 */
package io.healthplatform.pulsequery.ui.screens.chat

import io.healthplatform.pulsequery.api.apis.ChatApi
import io.healthplatform.pulsequery.api.models.ConversationResponse
import io.healthplatform.pulsequery.api.models.MessageResponse
import io.healthplatform.pulsequery.api.models.ProcessorType
import io.healthplatform.pulsequery.awaitIdle
import io.healthplatform.pulsequery.core.error.UiErrorKey
import io.healthplatform.pulsequery.core.error.UiMessage
import io.healthplatform.pulsequery.createUnconfinedMockEngine
import io.healthplatform.pulsequery.di.AppContainer
import io.healthplatform.pulsequery.network.ChatStreamingRepository
import io.healthplatform.pulsequery.network.QueryCartRepository
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Instant

/**
 * Comprehensive unit tests for [ChatViewModel] and [ChatUiState].
 */
@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
class ChatViewModelTest {

    /** Initializes isolated test state and mock dependencies before each `ChatViewModelTest` case. */
    @BeforeTest
    fun setUp() {
        AppContainer.resetForTest()
        AppContainer.currentBaseUrl = "http://localhost"
    }

    /** Resets singleton containers and coroutine dispatchers after each `ChatViewModelTest` case. */
    @AfterTest
    fun tearDown() {
        AppContainer.resetForTest()
    }

    /**
     * Executes create client.
     *
     * @param engine Ktor [HttpClientEngine] transport backing the mock HTTP client.
     * @return Configured mock [HttpClient].
     */
    private fun createClient(engine: MockEngine): HttpClient = HttpClient(engine) {
        expectSuccess = true
        install(ContentNegotiation) {
            json(Json { ignoreUnknownKeys = true; isLenient = true })
        }
    }

    /** Canned JSON payload fixture representing conv1 json. */
    private val conv1Json = """
        {
            "id": "c-1",
            "user_id": "u-1",
            "title": "ICU Census",
            "created_at": "2026-01-01T00:00:00Z",
            "updated_at": "2026-01-01T00:00:00Z"
        }
    """.trimIndent()

    /** Canned JSON payload fixture representing msg1 json. */
    private val msg1Json = """
        {
            "id": "m-1",
            "conversation_id": "c-1",
            "role": "assistant",
            "content": "Here is the query",
            "sql_snippet": "SELECT 1",
            "created_at": "2026-01-01T00:00:00Z",
            "candidates": []
        }
    """.trimIndent()

    /** Verifies chat ui state properties. */
    @Test
    fun testChatUiStateProperties() {
        val uiErr = UiMessage.Resource(UiErrorKey.UNKNOWN_ERROR)
        val state = ChatUiState(
            activeConversation = null,
            conversations = emptyList(),
            messages = emptyList(),
            isLoading = false,
            streamingCandidateText = "chunk",
            inputText = "hi",
            errorMessage = uiErr
        )
        assertNull(state.activeConversation)
        assertTrue(state.conversations.isEmpty())
        assertTrue(state.messages.isEmpty())
        assertFalse(state.isLoading)
        assertEquals("chunk", state.streamingCandidateText)
        assertEquals("hi", state.inputText)
        assertEquals(uiErr, state.errorMessage)
    }

    /** Verifies load conversations with and without initial conversation id. */
    @Test
    fun testLoadConversationsWithAndWithoutInitialConversationId() = io.healthplatform.pulsequery.runAsyncTest {
        val engine = createUnconfinedMockEngine { req ->
            when {
                req.url.encodedPath.endsWith("/messages") -> respond(
                    content = "[$msg1Json]",
                    status = HttpStatusCode.OK,
                    headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString())
                )
                else -> respond(
                    content = "[$conv1Json]",
                    status = HttpStatusCode.OK,
                    headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString())
                )
            }
        }
        AppContainer.setHttpClientForTest(createClient(engine))

        // With matching initialConversationId -> resolves activeConversation and loads messages
        val vmWithInitial = ChatViewModel(initialConversationId = "c-1", scope = this, dependencies = AppContainer)
        vmWithInitial.loadConversations()
        awaitIdle()
        assertEquals("c-1", vmWithInitial.state.value.activeConversation?.id)
        assertEquals(1, vmWithInitial.state.value.messages.size)

        // Reloading when activeConversation is already set keeps currentActive
        vmWithInitial.loadConversations()
        awaitIdle()
        assertEquals("c-1", vmWithInitial.state.value.activeConversation?.id)

        // With non-matching initialConversationId
        val vmUnmatched = ChatViewModel(initialConversationId = "missing", scope = this, dependencies = AppContainer)
        vmUnmatched.loadConversations()
        awaitIdle()
        assertNull(vmUnmatched.state.value.activeConversation)

        // Without initialConversationId
        val vmNoInitial = ChatViewModel(scope = this, dependencies = AppContainer)
        vmNoInitial.loadConversations()
        awaitIdle()
        assertNull(vmNoInitial.state.value.activeConversation)
    }

    /** Verifies load conversations and load messages failures. */
    @Test
    fun testLoadConversationsAndLoadMessagesFailures() = io.healthplatform.pulsequery.runAsyncTest {
        var throwMsg: String? = "Network down"
        val engineFail = createUnconfinedMockEngine { throw RuntimeException(throwMsg) }
        val apiFail = ChatApi(baseUrl = "http://localhost", httpClient = createClient(engineFail))
        val vm = ChatViewModel(scope = this, dependencies = AppContainer, chatApi = apiFail)

        val notifications = mutableListOf<UiMessage>()
        val job = launch { vm.notifications.collect { notifications.add(it) } }
        kotlinx.coroutines.yield()

        vm.loadConversations()
        awaitIdle(excludeJob = job)
        val expectedConvDetail = UiMessage.ServerDetail(UiErrorKey.CHAT_LOAD_CONVERSATIONS_PREFIX, "Network down")
        assertEquals(expectedConvDetail, vm.state.value.errorMessage)

        throwMsg = null
        vm.loadConversations()
        awaitIdle(excludeJob = job)
        val expectedConvRes = UiMessage.Resource(UiErrorKey.CHAT_LOAD_CONVERSATIONS_PREFIX)
        assertEquals(expectedConvRes, vm.state.value.errorMessage)

        // loadMessages when activeConversation is null
        vm.loadMessages()
        assertTrue(vm.state.value.messages.isEmpty())

        // selectConversation with non-null triggers loadMessages which fails
        val conv = ConversationResponse(
            id = "c-1",
            userId = "u-1",
            createdAt = Instant.parse("2026-01-01T00:00:00Z"),
            updatedAt = Instant.parse("2026-01-01T00:00:00Z"),
            title = "ICU"
        )
        throwMsg = "Messages timeout"
        vm.selectConversation(conv)
        awaitIdle(excludeJob = job)
        val expectedMsgDetail = UiMessage.ServerDetail(UiErrorKey.CHAT_LOAD_MESSAGES_PREFIX, "Messages timeout")
        assertEquals(expectedMsgDetail, vm.state.value.errorMessage)

        throwMsg = null
        vm.loadMessages()
        awaitIdle(excludeJob = job)
        val expectedMsgRes = UiMessage.Resource(UiErrorKey.CHAT_LOAD_MESSAGES_PREFIX)
        assertEquals(expectedMsgRes, vm.state.value.errorMessage)

        assertEquals(
            listOf(expectedConvDetail, expectedConvRes, expectedMsgDetail, expectedMsgRes),
            notifications
        )

        // selectConversation(null) clears activeConversation and messages
        vm.selectConversation(null)
        assertNull(vm.state.value.activeConversation)
        assertTrue(vm.state.value.messages.isEmpty())

        job.cancel()
    }

    /** Verifies delete conversation active inactive and failure. */
    @Test
    fun testDeleteConversationActiveInactiveAndFailure() = io.healthplatform.pulsequery.runAsyncTest {
        val engine = createUnconfinedMockEngine { req ->
            if (req.method == HttpMethod.Delete) {
                respond(content = "", status = HttpStatusCode.NoContent)
            } else {
                respond(
                    content = "[$conv1Json]",
                    status = HttpStatusCode.OK,
                    headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString())
                )
            }
        }
        val api = ChatApi(baseUrl = "http://localhost", httpClient = createClient(engine))
        val vm = ChatViewModel(scope = this, dependencies = AppContainer, chatApi = api)
        // Delete when activeConversation is null
        vm.deleteConversation("c-other")
        awaitIdle()

        val conv = ConversationResponse(
            id = "c-1",
            userId = "u-1",
            createdAt = Instant.parse("2026-01-01T00:00:00Z"),
            updatedAt = Instant.parse("2026-01-01T00:00:00Z"),
            title = "ICU"
        )
        vm.selectConversation(conv)
        awaitIdle()

        // Delete non-active conversation
        vm.deleteConversation("c-other")
        awaitIdle()
        assertEquals("c-1", vm.state.value.activeConversation?.id)

        // Delete active conversation resets activeConversation
        vm.deleteConversation("c-1")
        awaitIdle()
        assertNull(vm.state.value.activeConversation)

        // Delete failure with message and null message
        var errMsg: String? = "Delete forbidden"
        val failApi = ChatApi(
            baseUrl = "http://localhost",
            httpClient = createClient(createUnconfinedMockEngine { throw RuntimeException(errMsg) })
        )
        val vmFail = ChatViewModel(scope = this, dependencies = AppContainer, chatApi = failApi)
        val failNotifications = mutableListOf<UiMessage>()
        val job = launch { vmFail.notifications.collect { failNotifications.add(it) } }
        kotlinx.coroutines.yield()

        vmFail.deleteConversation("c-1")
        awaitIdle(excludeJob = job)
        val expectedDelDetail = UiMessage.ServerDetail(
            UiErrorKey.CHAT_DELETE_CONVERSATION_PREFIX,
            "Delete forbidden"
        )
        assertEquals(expectedDelDetail, vmFail.state.value.errorMessage)

        errMsg = null
        vmFail.deleteConversation("c-1")
        awaitIdle(excludeJob = job)
        val expectedDelRes = UiMessage.Resource(UiErrorKey.CHAT_DELETE_CONVERSATION_PREFIX)
        assertEquals(expectedDelRes, vmFail.state.value.errorMessage)
        assertEquals(listOf(expectedDelDetail, expectedDelRes), failNotifications)
        job.cancel()
    }

    /** Verifies send message new and existing conversation with streaming and errors. */
    @Test
    fun testSendMessageNewAndExistingConversationWithStreamingAndErrors() = io.healthplatform.pulsequery.runAsyncTest {
        var createMessagesNull = false
        val ssePayload = """
            data: {"event":"start","conversation_id":"c-1"}
            data: {"event":"token","token":"SELECT "}
            data: {"event":"token","token":"1;"}
            data: {"event":"error","error":"minor warn"}
            data: {"event":"done","message_id":"m-1","content":"SELECT 1;","sql_snippet":"SELECT 1;"}
        """.trimIndent()

        val engine = createUnconfinedMockEngine { req ->
            when {
                req.url.encodedPath.contains("/chat/stream/") -> respond(
                    content = ssePayload,
                    status = HttpStatusCode.OK,
                    headers = headersOf(HttpHeaders.ContentType, ContentType.Text.EventStream.toString())
                )
                req.method == HttpMethod.Post && req.url.encodedPath.trimEnd('/').endsWith("/conversations") -> {
                    val body = if (createMessagesNull) {
                        """{"id":"c-1","user_id":"u-1","title":"New","created_at":"2026-01-01T00:00:00Z","updated_at":"2026-01-01T00:00:00Z"}"""
                    } else {
                        """{"id":"c-1","user_id":"u-1","title":"New","created_at":"2026-01-01T00:00:00Z","updated_at":"2026-01-01T00:00:00Z","messages":[$msg1Json]}"""
                    }
                    respond(
                        content = body,
                        status = HttpStatusCode.Created,
                        headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString())
                    )
                }
                req.method == HttpMethod.Post && req.url.encodedPath.endsWith("/messages") -> respond(
                    content = msg1Json,
                    status = HttpStatusCode.Created,
                    headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString())
                )
                req.url.encodedPath.endsWith("/messages") -> respond(
                    content = "[$msg1Json]",
                    status = HttpStatusCode.OK,
                    headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString())
                )
                else -> respond(
                    content = "[$conv1Json]",
                    status = HttpStatusCode.OK,
                    headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString())
                )
            }
        }
        val client = createClient(engine)
        AppContainer.setHttpClientForTest(client)
        AppContainer.currentToken = "jwt-token"

        val vm = ChatViewModel(
            scope = this, dependencies = AppContainer,
            chatApi = ChatApi(baseUrl = "http://localhost", httpClient = client)
        )

        // Blank input does nothing
        vm.updateInputText("   ")
        vm.sendMessage()
        awaitIdle()
        assertNull(vm.state.value.activeConversation)

        // First message creates conversation (with non-null messages) and streams tokens
        vm.updateInputText("Show ICU occupancy over the past 30 days")
        vm.sendMessage()
        awaitIdle()
        vm.state.first { !it.isLoading }
        assertNull(vm.state.value.errorMessage, "Unexpected error: ${vm.state.value.errorMessage}")
        assertEquals("c-1", vm.state.value.activeConversation?.id)
        assertEquals(1, vm.state.value.messages.size)
        assertNull(vm.state.value.streamingCandidateText)

        // Second message uses existing activeConversation and blank token skips streaming
        AppContainer.currentToken = ""
        vm.updateInputText("Follow up question")
        vm.sendMessage()
        awaitIdle()
        vm.state.first { !it.isLoading }
        assertEquals("c-1", vm.state.value.activeConversation?.id)

        // Also test when createConversation returns null messages and tokenProvider returns null
        vm.selectConversation(null)
        createMessagesNull = true
        AppContainer.currentToken = null
        vm.updateInputText("Another new chat")
        vm.sendMessage()
        awaitIdle()
        vm.state.first { !it.isLoading }
        assertEquals("c-1", vm.state.value.activeConversation?.id)

        // Also test when streamingRepository.streamTokens throws an exception inside collect
        val throwingStreamRepo = ChatStreamingRepository(
            httpClient = client,
            baseUrlProvider = { throw IllegalStateException("Stream crash") }
        )
        val vmStreamCrash = ChatViewModel(
            scope = this, dependencies = AppContainer,
            chatApi = ChatApi(baseUrl = "http://localhost", httpClient = client),
            streamingRepository = throwingStreamRepo,
            tokenProvider = { "jwt" }
        )
        vmStreamCrash.updateInputText("Test stream crash")
        vmStreamCrash.sendMessage()
        awaitIdle()
        vmStreamCrash.state.first { !it.isLoading }
        assertNull(vmStreamCrash.state.value.streamingCandidateText)

        // Send failure with message and null message
        var errMsg: String? = "LLM down"
        val failApi = ChatApi(
            baseUrl = "http://localhost",
            httpClient = createClient(createUnconfinedMockEngine { throw RuntimeException(errMsg) })
        )
        val vmFail = ChatViewModel(scope = this, dependencies = AppContainer, chatApi = failApi)
        val sendNotifications = mutableListOf<UiMessage>()
        val job = launch { vmFail.notifications.collect { sendNotifications.add(it) } }
        kotlinx.coroutines.yield()

        vmFail.updateInputText("Hello")
        vmFail.sendMessage()
        awaitIdle(excludeJob = job)
        vmFail.state.first { !it.isLoading }
        val expectedLlmDown = UiMessage.ServerDetail(UiErrorKey.CHAT_SEND_MESSAGE_PREFIX, "LLM down")
        assertEquals(expectedLlmDown, vmFail.state.value.errorMessage)

        errMsg = null
        vmFail.updateInputText("Hello")
        vmFail.sendMessage()
        awaitIdle(excludeJob = job)
        vmFail.state.first { !it.isLoading }
        val expectedSendRes = UiMessage.Resource(UiErrorKey.CHAT_SEND_MESSAGE_PREFIX)
        assertEquals(expectedSendRes, vmFail.state.value.errorMessage)

        // Send failure when activeConversation is already non-null
        val activeConv = ConversationResponse(
            id = "c-active",
            userId = "u-1",
            createdAt = Instant.parse("2026-01-01T00:00:00Z"),
            updatedAt = Instant.parse("2026-01-01T00:00:00Z"),
            title = "Active"
        )
        vmFail.selectConversation(activeConv)
        awaitIdle(excludeJob = job)
        errMsg = "Message post failed"
        vmFail.updateInputText("Follow-up")
        vmFail.sendMessage()
        awaitIdle(excludeJob = job)
        vmFail.state.first { !it.isLoading }
        val expectedPostFail = UiMessage.ServerDetail(UiErrorKey.CHAT_SEND_MESSAGE_PREFIX, "Message post failed")
        assertEquals(expectedPostFail, vmFail.state.value.errorMessage)
        assertEquals(
            listOf(
                expectedLlmDown,
                expectedSendRes,
                UiMessage.Resource(UiErrorKey.CHAT_LOAD_MESSAGES_PREFIX),
                expectedPostFail
            ),
            sendNotifications
        )
        job.cancel()
    }

    /** Verifies vote candidate and stage to cart. */
    @Test
    fun testVoteCandidateAndStageToCart() = io.healthplatform.pulsequery.runAsyncTest {
        val engine = createUnconfinedMockEngine {
            respond(
                content = msg1Json,
                status = HttpStatusCode.OK,
                headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString())
            )
        }
        val cart = QueryCartRepository()
        val vm = ChatViewModel(
            scope = this, dependencies = AppContainer,
            chatApi = ChatApi(baseUrl = "http://localhost", httpClient = createClient(engine)),
            queryCartRepository = cart
        )

        // Vote when activeConversation is null -> early return
        vm.voteCandidate("m-1", "cand-1")
        vm.selectConversation(null)
        vm.voteCandidate("m-1", "cand-1")
        awaitIdle()

        // Select conversation and vote successfully
        val conv = ConversationResponse(
            id = "c-1",
            userId = "u-1",
            createdAt = Instant.parse("2026-01-01T00:00:00Z"),
            updatedAt = Instant.parse("2026-01-01T00:00:00Z"),
            title = "ICU"
        )
        val engineListAndVote = createUnconfinedMockEngine { req ->
            when {
                req.method == HttpMethod.Post -> respond(
                    content = msg1Json,
                    status = HttpStatusCode.OK,
                    headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString())
                )
                req.url.encodedPath.endsWith("/conversations") -> respond(
                    content = "[$conv1Json]",
                    status = HttpStatusCode.OK,
                    headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString())
                )
                else -> respond(
                    content = "[$msg1Json]",
                    status = HttpStatusCode.OK,
                    headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString())
                )
            }
        }
        val vmVote = ChatViewModel(
            scope = this, dependencies = AppContainer,
            chatApi = ChatApi(baseUrl = "http://localhost", httpClient = createClient(engineListAndVote)),
            queryCartRepository = cart
        )
        vmVote.selectConversation(conv)
        awaitIdle()
        assertEquals(
            1,
            vmVote.messagesByRole(io.healthplatform.pulsequery.core.model.MessageAuthorRole.ASSISTANT).size
        )
        assertEquals(
            0,
            vmVote.messagesByRole(io.healthplatform.pulsequery.core.model.MessageAuthorRole.USER).size
        )
        vmVote.voteCandidate(
            io.healthplatform.pulsequery.core.model.MessageId("m-1"),
            io.healthplatform.pulsequery.core.model.CandidateId("cand-1")
        )
        awaitIdle()
        assertNull(vmVote.state.value.errorMessage)
        vmVote.deleteConversation(io.healthplatform.pulsequery.core.model.ConversationId("c-1"))
        awaitIdle()

        // Vote failure with message and null message
        var errMsg: String? = "Vote failed"
        val vmVoteFail = ChatViewModel(
            scope = this, dependencies = AppContainer,
            chatApi = ChatApi(baseUrl = "http://localhost", httpClient = createClient(createUnconfinedMockEngine { throw RuntimeException(errMsg) }))
        )
        val voteNotifications = mutableListOf<UiMessage>()
        val job = launch { vmVoteFail.notifications.collect { voteNotifications.add(it) } }
        kotlinx.coroutines.yield()

        vmVoteFail.selectConversation(conv)
        awaitIdle(excludeJob = job)
        vmVoteFail.voteCandidate("m-1", "cand-1")
        awaitIdle(excludeJob = job)
        val expectedVoteDetail = UiMessage.ServerDetail(UiErrorKey.RECORD_VOTE, "Vote failed")
        assertEquals(expectedVoteDetail, vmVoteFail.state.value.errorMessage)

        errMsg = null
        vmVoteFail.voteCandidate("m-1", "cand-1")
        awaitIdle(excludeJob = job)
        val expectedVoteRes = UiMessage.Resource(UiErrorKey.RECORD_VOTE)
        assertEquals(expectedVoteRes, vmVoteFail.state.value.errorMessage)
        assertEquals(
            listOf(
                UiMessage.ServerDetail(UiErrorKey.CHAT_LOAD_MESSAGES_PREFIX, "Vote failed"),
                expectedVoteDetail,
                expectedVoteRes
            ),
            voteNotifications
        )
        job.cancel()

        // Stage to cart
        vm.stageToCart("ICU Query", "SELECT * FROM icu")
        assertEquals(1, cart.stagedQueries.value.size)
    }

    /** Verifies load available models toggle model and execute sql snippet. */
    @Test
    fun testLoadAvailableModelsToggleModelAndExecuteSqlSnippet() = io.healthplatform.pulsequery.runAsyncTest {
        val modelsJson = """
            [
                {"id":"SQL","name":"SQL [no model]","provider":"sql","is_local":true,"processor_type":"SQL","status":"connected"},
                {"id":"gemma4sql:google/gemma-4-sql-9b","name":"Gemma-4-SQL (MLX)","provider":"gemma4sql","is_local":true,"processor_type":"GEMMA_4_SQL","status":"connected"}
            ]
        """.trimIndent()
        val execRespJson = """{"columns":["cnt"],"data":[{"cnt":10}],"error":null}"""

        val engine = createUnconfinedMockEngine { req ->
            when {
                req.url.encodedPath.endsWith("/api/v1/ai/models") -> respond(
                    content = modelsJson,
                    status = HttpStatusCode.OK,
                    headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString())
                )
                req.url.encodedPath.endsWith("/api/v1/ai/execute") -> respond(
                    content = execRespJson,
                    status = HttpStatusCode.OK,
                    headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString())
                )
                req.method == HttpMethod.Post && req.url.encodedPath.trimEnd('/').endsWith("/conversations") -> respond(
                    content = """{"id":"c-1","user_id":"u-1","title":"New","created_at":"2026-01-01T00:00:00Z","updated_at":"2026-01-01T00:00:00Z","messages":[$msg1Json]}""",
                    status = HttpStatusCode.Created,
                    headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString())
                )
                else -> respond(
                    content = "[$conv1Json]",
                    status = HttpStatusCode.OK,
                    headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString())
                )
            }
        }
        val client = createClient(engine)
        AppContainer.setHttpClientForTest(client)

        val vm = ChatViewModel(
            scope = this, dependencies = AppContainer,
            chatApi = ChatApi(baseUrl = "http://localhost", httpClient = client)
        )
        vm.loadAvailableModels()
        awaitIdle()
        assertEquals(2, vm.state.value.availableModels.size)
        assertEquals(ProcessorType.GEMMA_4_SQL, vm.state.value.availableModels[1].processorType)

        // Toggle model selection on and off
        vm.toggleModelSelection("SQL")
        assertTrue(vm.state.value.selectedModelIds.contains("SQL"))
        vm.updateInputText("SELECT 10 AS cnt")
        vm.sendMessage()
        awaitIdle()
        vm.toggleModelSelection("SQL")
        assertFalse(vm.state.value.selectedModelIds.contains("SQL"))

        // Execute SQL snippet: blank vs non-blank success
        vm.executeSqlSnippet("m-1", "   ")
        awaitIdle()
        assertTrue(vm.state.value.sqlExecutionResults.isEmpty())

        vm.executeSqlSnippet("m-1", "SELECT 10 AS cnt")
        awaitIdle()
        assertEquals(1, vm.state.value.sqlExecutionResults["m-1"]?.data?.size)

        // Failure branches for loadAvailableModels and executeSqlSnippet with explicit AiApi
        val failAiApi = io.healthplatform.pulsequery.api.apis.AiApi(
            baseUrl = "http://localhost",
            httpClient = createClient(createUnconfinedMockEngine { throw RuntimeException("DuckDB error") })
        )
        val vmFail = ChatViewModel(scope = this, dependencies = AppContainer, aiApi = failAiApi)
        val aiFailNotifications = mutableListOf<UiMessage>()
        val job = launch { vmFail.notifications.collect { aiFailNotifications.add(it) } }
        kotlinx.coroutines.yield()

        vmFail.loadAvailableModels()
        awaitIdle(excludeJob = job)
        assertEquals("SQL", vmFail.state.value.availableModels.first().id)
        vmFail.executeSqlSnippet("m-err", "SELECT 1")
        awaitIdle(excludeJob = job)
        assertEquals("DuckDB error", vmFail.state.value.sqlExecutionResults["m-err"]?.error)
        assertEquals(
            listOf(
                UiMessage.Resource(UiErrorKey.CHAT_REFRESH_MODELS_FAILED),
                UiMessage.ServerDetail(UiErrorKey.EXECUTE_NATURAL_TEXT, "DuckDB error")
            ),
            aiFailNotifications
        )
        job.cancel()

        // When backend returns models without SQL, DEFAULT_SQL_MODEL_INFO is prepended
        val noSqlAiApi = io.healthplatform.pulsequery.api.apis.AiApi(
            baseUrl = "http://localhost",
            httpClient = createClient(createUnconfinedMockEngine {
                respond(
                    content = """[{"id":"ollama:hf.co/google/gemma-4-E4B","name":"Gemma 4 E4B","provider":"ollama","is_local":true,"processor_type":"OLLAMA"}]""",
                    status = HttpStatusCode.OK,
                    headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString())
                )
            })
        )
        val vmNoSql = ChatViewModel(scope = this, dependencies = AppContainer, aiApi = noSqlAiApi)
        vmNoSql.loadAvailableModels()
        awaitIdle()
        assertEquals(2, vmNoSql.state.value.availableModels.size)
        assertEquals("SQL", vmNoSql.state.value.availableModels[0].id)

        // Hydrate sqlPreview payloads from MessageResponse and MessageCandidateResponse
        val previewPayload = io.healthplatform.pulsequery.api.models.SqlPreviewPayload(
            columns = listOf("model"),
            data = listOf(kotlinx.serialization.json.buildJsonObject { put("model", kotlinx.serialization.json.JsonPrimitive("gemma:2b")) }),
            rowCount = 1,
            executionTimeMs = 2.0,
            truncated = false,
            error = null
        )
        assertEquals(1, previewPayload.rowCount)
        assertEquals(2.0, previewPayload.executionTimeMs)
        val msgWithPreview = io.healthplatform.pulsequery.api.models.MessageResponse(
            id = "msg-preview-1",
            conversationId = "c-1",
            role = "assistant",
            content = "Active model: gemma:2b",
            createdAt = Instant.parse("2026-01-01T00:00:00Z"),
            sqlSnippet = "SELECT 'gemma:2b' AS model;",
            sqlPreview = previewPayload,
            candidates = listOf(
                io.healthplatform.pulsequery.api.models.MessageCandidateResponse(
                    id = "cand-preview-1",
                    modelName = "gemma:2b",
                    content = "SELECT 'gemma:2b' AS model;",
                    isSelected = true,
                    sqlSnippet = "SELECT 'gemma:2b' AS model;",
                    sqlPreview = previewPayload
                ),
                io.healthplatform.pulsequery.api.models.MessageCandidateResponse(
                    id = "cand-preview-nulls",
                    modelName = "gemma:2b",
                    content = "SELECT 0;",
                    isSelected = false,
                    sqlSnippet = "SELECT 0;",
                    sqlPreview = io.healthplatform.pulsequery.api.models.SqlPreviewPayload()
                )
            )
        )
        val msgNullPreviewCols = msgWithPreview.copy(
            id = "msg-preview-nulls",
            sqlPreview = io.healthplatform.pulsequery.api.models.SqlPreviewPayload(),
            candidates = null
        )
        assertTrue(
            io.healthplatform.pulsequery.ui.screens.chat.mergeMessageSqlPreviews(
                emptyMap(),
                listOf(msgNullPreviewCols)
            )["msg-preview-nulls"]?.columns?.isEmpty() == true
        )
        val msgWithoutCandidates = msgWithPreview.copy(
            id = "msg-preview-2",
            sqlPreview = null,
            candidates = null
        )
        val merged = mergeMessageSqlPreviews(emptyMap(), listOf(msgWithPreview, msgWithoutCandidates))
        assertEquals(listOf("model"), merged["msg-preview-1"]?.columns)
        assertEquals(listOf("model"), merged["cand-preview-1"]?.columns)
    }

    /** Verifies async polling from pending to complete. */
    @Test
    fun testAsyncPollingFromPendingToComplete() = io.healthplatform.pulsequery.runAsyncTest {
        val pendingMsgJson = """
            {
                "id": "m-pending",
                "conversation_id": "c-1",
                "role": "assistant",
                "status": "pending",
                "content": "",
                "created_at": "2026-01-01T00:00:00Z",
                "candidates": []
            }
        """.trimIndent()
        val completeMsgJson = """
            {
                "id": "m-pending",
                "conversation_id": "c-1",
                "role": "assistant",
                "status": "complete",
                "content": "Completed SQL",
                "sql_snippet": "SELECT treatment_group, COUNT(DISTINCT patient_id) AS patient_count FROM patients GROUP BY treatment_group;",
                "created_at": "2026-01-01T00:00:00Z",
                "candidates": []
            }
        """.trimIndent()

        var pollCalls = 0
        val engine = createUnconfinedMockEngine { req ->
            when {
                req.method == HttpMethod.Post && req.url.encodedPath.trimEnd('/').endsWith("/conversations") -> respond(
                    content = """{"id":"c-1","user_id":"u-1","title":"New","created_at":"2026-01-01T00:00:00Z","updated_at":"2026-01-01T00:00:00Z","messages":[$pendingMsgJson]}""",
                    status = HttpStatusCode.Created,
                    headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString())
                )
                req.method == HttpMethod.Post && req.url.encodedPath.endsWith("/messages") -> {
                    pollCalls = 0
                    respond(
                        content = pendingMsgJson,
                        status = HttpStatusCode.Created,
                        headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString())
                    )
                }
                req.url.encodedPath.endsWith("/messages") -> {
                    pollCalls += 1
                    val msgItem = if (pollCalls >= 2) completeMsgJson else pendingMsgJson
                    respond(
                        content = "[$msgItem]",
                        status = HttpStatusCode.OK,
                        headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString())
                    )
                }
                else -> respond(
                    content = "[$conv1Json]",
                    status = HttpStatusCode.OK,
                    headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString())
                )
            }
        }
        val client = createClient(engine)
        val vm = ChatViewModel(
            scope = this, dependencies = AppContainer,
            chatApi = ChatApi(baseUrl = "http://localhost", httpClient = client),
            tokenProvider = { null },
            pollIntervalMs = 0L
        )

        // 1. New conversation with pending message polls until complete
        vm.updateInputText("Show patient count, average age, and total severe hypoglycemia events grouped by treatment group.")
        vm.sendMessage()
        awaitIdle()
        vm.state.first { !it.isLoading }
        assertEquals(MessageResponse.Status.complete, vm.state.value.messages.last().status)
        assertEquals("Completed SQL", vm.state.value.messages.last().content)

        // 2. Existing conversation with pending message polls until complete (with positive pollIntervalMs)
        val vmWithDelay = ChatViewModel(
            scope = this, dependencies = AppContainer,
            chatApi = ChatApi(baseUrl = "http://localhost", httpClient = client),
            tokenProvider = { null },
            pollIntervalMs = 1L
        )
        vmWithDelay.selectConversation(
            ConversationResponse(
                id = "c-1",
                userId = "u-1",
                createdAt = Instant.parse("2026-01-01T00:00:00Z"),
                updatedAt = Instant.parse("2026-01-01T00:00:00Z"),
                title = "ICU"
            )
        )
        awaitIdle()
        vmWithDelay.updateInputText("Follow up pending")
        vmWithDelay.sendMessage()
        awaitIdle()
        vmWithDelay.state.first { !it.isLoading }
        assertEquals(MessageResponse.Status.complete, vmWithDelay.state.value.messages.last().status)

        // 3. Direct pollPendingMessagesForConversation edge cases: maxPolls=0, conversation mismatch, and null activeConversation
        vm.pollPendingMessagesForConversation("c-1", maxPolls = 0)
        vm.pollPendingMessagesForConversation("other-conv", maxPolls = 2)
        vm.selectConversation(null)
        vm.pollPendingMessagesForConversation("c-1", maxPolls = 2)
    }
}
