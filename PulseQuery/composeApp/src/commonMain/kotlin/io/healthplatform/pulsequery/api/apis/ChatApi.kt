/**
 * Auto-generated Kotlin Multiplatform OpenAPI client returning idiomatic `Result<T>` for all endpoints.
 */
@file:Suppress(
    "REDUNDANT_CALL_OF_CONVERSION_METHOD",
    "UNNECESSARY_SAFE_CALL",
    "ArrayInDataClass",
    "EnumEntryName",
    "RemoveRedundantQualifierName",
    "UnusedImport",
    "LargeClass",
    "FunctionNaming",
    "ktlint:standard:function-naming"
)

package io.healthplatform.pulsequery.api.apis

import io.healthplatform.pulsequery.api.infrastructure.ApiClient
import io.healthplatform.pulsequery.api.infrastructure.RequestConfig
import io.healthplatform.pulsequery.api.infrastructure.RequestMethod
import io.healthplatform.pulsequery.api.models.ConversationCreate
import io.healthplatform.pulsequery.api.models.ConversationDetail
import io.healthplatform.pulsequery.api.models.ConversationResponse
import io.healthplatform.pulsequery.api.models.ConversationUpdate
import io.healthplatform.pulsequery.api.models.MessageCreate
import io.healthplatform.pulsequery.api.models.MessageResponse
import io.healthplatform.pulsequery.api.models.MessageVoteRequest
import io.ktor.client.HttpClient
import io.ktor.client.HttpClientConfig
import io.ktor.client.engine.HttpClientEngine
import kotlinx.serialization.json.Json

/**
 * REST client for `ChatApi` endpoints returning `Result<T>` without throwing domain or network exceptions.
 */
open class ChatApi : ApiClient {

    /**
     * Constructs a [ChatApi] instance with an optional [HttpClientEngine] and [Json] serializer.
     *
     * @param baseUrl Base URL of the PulseQuery backend server.
     * @param httpClientEngine Optional Ktor engine for HTTP requests.
     * @param httpClientConfig Optional configuration block for the Ktor client.
     * @param jsonSerializer Custom kotlinx.serialization [Json] instance.
     */
    constructor(
        baseUrl: String = ApiClient.BASE_URL,
        httpClientEngine: HttpClientEngine? = null,
        httpClientConfig: ((HttpClientConfig<*>) -> Unit)? = null,
        jsonSerializer: Json = ApiClient.JSON_DEFAULT
    ) : super(baseUrl = baseUrl, httpClientEngine = httpClientEngine, httpClientConfig = httpClientConfig, jsonBlock = jsonSerializer)

    /**
     * Constructs a [ChatApi] instance backed by a pre-configured [HttpClient].
     *
     * @param baseUrl Base URL of the PulseQuery backend server.
     * @param httpClient Pre-configured Ktor [HttpClient] instance.
     */
    constructor(
        baseUrl: String,
        httpClient: HttpClient
    ) : super(baseUrl = baseUrl, httpClient = httpClient)

    /**
     * Create Conversation
     * Creates a new conversation and optionally seeds the first message.  Args:     payload (ConversationCreate): Conversation creation payload.     current_user (User): Authenticated user.     db (AsyncSession): Active database session.  Returns:     Conversation: Created conversation with messages and candidates.
     * @param conversationCreate Request parameter `conversationCreate` (`ConversationCreate`) passed to [createConversationApiV1ChatPost].
     * @param token JWT token query parameter for stream/export upgrades (optional)
     * @return Result<ConversationDetail>
     */
    open suspend fun createConversationApiV1ChatPost(
        conversationCreate: ConversationCreate,
        token: kotlin.String? = null
    ): Result<ConversationDetail> {
        val localVariableAuthNames = listOf<String>("OAuth2PasswordBearer")

        val localVariableBody = conversationCreate

        val localVariableQuery = mutableMapOf<String, List<String>>()
        token?.apply { localVariableQuery["token"] = listOf("$token") }
        val localVariableHeaders = mutableMapOf<String, String>()

        val localVariableConfig = RequestConfig<Unit>(
            RequestMethod.POST,
            "/api/v1/chat/",
            query = localVariableQuery,
            headers = localVariableHeaders,
            requiresAuthentication = true,
        )

        return jsonRequestResult(
            localVariableConfig,
            localVariableBody,
            localVariableAuthNames
        )
    }

    /**
     * Create Conversation
     * Creates a new conversation and optionally seeds the first message.  Args:     payload (ConversationCreate): Conversation creation payload.     current_user (User): Authenticated user.     db (AsyncSession): Active database session.  Returns:     Conversation: Created conversation with messages and candidates.
     * @param conversationCreate Request parameter `conversationCreate` (`ConversationCreate`) passed to [createConversationApiV1ConversationsPost].
     * @param token JWT token query parameter for stream/export upgrades (optional)
     * @return Result<ConversationDetail>
     */
    open suspend fun createConversationApiV1ConversationsPost(
        conversationCreate: ConversationCreate,
        token: kotlin.String? = null
    ): Result<ConversationDetail> {
        val localVariableAuthNames = listOf<String>("OAuth2PasswordBearer")

        val localVariableBody = conversationCreate

        val localVariableQuery = mutableMapOf<String, List<String>>()
        token?.apply { localVariableQuery["token"] = listOf("$token") }
        val localVariableHeaders = mutableMapOf<String, String>()

        val localVariableConfig = RequestConfig<Unit>(
            RequestMethod.POST,
            "/api/v1/conversations/",
            query = localVariableQuery,
            headers = localVariableHeaders,
            requiresAuthentication = true,
        )

        return jsonRequestResult(
            localVariableConfig,
            localVariableBody,
            localVariableAuthNames
        )
    }

    /**
     * Delete Conversation
     * Deletes a conversation and its messages.  Args:     conversation_id (UUID): Target conversation UUID.     current_user (User): Authenticated user.     db (AsyncSession): Active database session.
     * @param conversationId Request parameter `conversationId` (`kotlin.String`) passed to [deleteConversationApiV1ChatConversationIdDelete].
     * @param token JWT token query parameter for stream/export upgrades (optional)
     * @return Result<Unit>
     */
    open suspend fun deleteConversationApiV1ChatConversationIdDelete(
        conversationId: kotlin.String,
        token: kotlin.String? = null
    ): Result<Unit> {
        val localVariableAuthNames = listOf<String>("OAuth2PasswordBearer")

        val localVariableBody = io.ktor.client.utils.EmptyContent

        val localVariableQuery = mutableMapOf<String, List<String>>()
        token?.apply { localVariableQuery["token"] = listOf("$token") }
        val localVariableHeaders = mutableMapOf<String, String>()

        val localVariableConfig = RequestConfig<Unit>(
            RequestMethod.DELETE,
            "/api/v1/chat/{conversation_id}".replace("{" + "conversation_id" + "}", "$conversationId"),
            query = localVariableQuery,
            headers = localVariableHeaders,
            requiresAuthentication = true,
        )

        return requestResult(
            localVariableConfig,
            localVariableBody,
            localVariableAuthNames
        )
    }

    /**
     * Delete Conversation
     * Deletes a conversation and its messages.  Args:     conversation_id (UUID): Target conversation UUID.     current_user (User): Authenticated user.     db (AsyncSession): Active database session.
     * @param conversationId Request parameter `conversationId` (`kotlin.String`) passed to [deleteConversationApiV1ConversationsConversationIdDelete].
     * @param token JWT token query parameter for stream/export upgrades (optional)
     * @return Result<Unit>
     */
    open suspend fun deleteConversationApiV1ConversationsConversationIdDelete(
        conversationId: kotlin.String,
        token: kotlin.String? = null
    ): Result<Unit> {
        val localVariableAuthNames = listOf<String>("OAuth2PasswordBearer")

        val localVariableBody = io.ktor.client.utils.EmptyContent

        val localVariableQuery = mutableMapOf<String, List<String>>()
        token?.apply { localVariableQuery["token"] = listOf("$token") }
        val localVariableHeaders = mutableMapOf<String, String>()

        val localVariableConfig = RequestConfig<Unit>(
            RequestMethod.DELETE,
            "/api/v1/conversations/{conversation_id}".replace("{" + "conversation_id" + "}", "$conversationId"),
            query = localVariableQuery,
            headers = localVariableHeaders,
            requiresAuthentication = true,
        )

        return requestResult(
            localVariableConfig,
            localVariableBody,
            localVariableAuthNames
        )
    }

    /**
     * Get Message
     * Polls a single message by ID within a conversation until its &#x60;status&#x60; transitions  from &#x60;&#39;pending&#39;&#x60; to &#x60;&#39;complete&#39;&#x60; (or &#x60;&#39;failed&#39;&#x60;), returning the full &#x60;MessageResponse&#x60; record.  Args:     conversation_id (UUID): Target conversation UUID.     message_id (UUID): Target message UUID.     current_user (User): Authenticated user.     db (AsyncSession): Active database session.  Returns:     MessageResponse: Current state of the message including &#x60;status&#x60;, &#x60;candidates&#x60;, and &#x60;sql_preview&#x60;.
     * @param conversationId Request parameter `conversationId` (`kotlin.String`) passed to [getMessageApiV1ChatConversationIdMessagesMessageIdGet].
     * @param messageId Request parameter `messageId` (`kotlin.String`) passed to [getMessageApiV1ChatConversationIdMessagesMessageIdGet].
     * @param token JWT token query parameter for stream/export upgrades (optional)
     * @return Result<MessageResponse>
     */
    open suspend fun getMessageApiV1ChatConversationIdMessagesMessageIdGet(
        conversationId: kotlin.String,
        messageId: kotlin.String,
        token: kotlin.String? = null
    ): Result<MessageResponse> {
        val localVariableAuthNames = listOf<String>("OAuth2PasswordBearer")

        val localVariableBody = io.ktor.client.utils.EmptyContent

        val localVariableQuery = mutableMapOf<String, List<String>>()
        token?.apply { localVariableQuery["token"] = listOf("$token") }
        val localVariableHeaders = mutableMapOf<String, String>()

        val localVariableConfig = RequestConfig<Unit>(
            RequestMethod.GET,
            "/api/v1/chat/{conversation_id}/messages/{message_id}".replace("{" + "conversation_id" + "}", "$conversationId").replace("{" + "message_id" + "}", "$messageId"),
            query = localVariableQuery,
            headers = localVariableHeaders,
            requiresAuthentication = true,
        )

        return requestResult(
            localVariableConfig,
            localVariableBody,
            localVariableAuthNames
        )
    }

    /**
     * Get Message
     * Polls a single message by ID within a conversation until its &#x60;status&#x60; transitions  from &#x60;&#39;pending&#39;&#x60; to &#x60;&#39;complete&#39;&#x60; (or &#x60;&#39;failed&#39;&#x60;), returning the full &#x60;MessageResponse&#x60; record.  Args:     conversation_id (UUID): Target conversation UUID.     message_id (UUID): Target message UUID.     current_user (User): Authenticated user.     db (AsyncSession): Active database session.  Returns:     MessageResponse: Current state of the message including &#x60;status&#x60;, &#x60;candidates&#x60;, and &#x60;sql_preview&#x60;.
     * @param conversationId Request parameter `conversationId` (`kotlin.String`) passed to [getMessageApiV1ConversationsConversationIdMessagesMessageIdGet].
     * @param messageId Request parameter `messageId` (`kotlin.String`) passed to [getMessageApiV1ConversationsConversationIdMessagesMessageIdGet].
     * @param token JWT token query parameter for stream/export upgrades (optional)
     * @return Result<MessageResponse>
     */
    open suspend fun getMessageApiV1ConversationsConversationIdMessagesMessageIdGet(
        conversationId: kotlin.String,
        messageId: kotlin.String,
        token: kotlin.String? = null
    ): Result<MessageResponse> {
        val localVariableAuthNames = listOf<String>("OAuth2PasswordBearer")

        val localVariableBody = io.ktor.client.utils.EmptyContent

        val localVariableQuery = mutableMapOf<String, List<String>>()
        token?.apply { localVariableQuery["token"] = listOf("$token") }
        val localVariableHeaders = mutableMapOf<String, String>()

        val localVariableConfig = RequestConfig<Unit>(
            RequestMethod.GET,
            "/api/v1/conversations/{conversation_id}/messages/{message_id}".replace("{" + "conversation_id" + "}", "$conversationId").replace("{" + "message_id" + "}", "$messageId"),
            query = localVariableQuery,
            headers = localVariableHeaders,
            requiresAuthentication = true,
        )

        return requestResult(
            localVariableConfig,
            localVariableBody,
            localVariableAuthNames
        )
    }

    /**
     * Get Messages
     * Returns the ordered message history for a conversation.  Args:     conversation_id (UUID): Target conversation UUID.     current_user (User): Authenticated user.     db (AsyncSession): Active database session.  Returns:     list[Message]: Ordered messages with candidates.
     * @param conversationId Request parameter `conversationId` (`kotlin.String`) passed to [getMessagesApiV1ChatConversationIdMessagesGet].
     * @param token JWT token query parameter for stream/export upgrades (optional)
     * @return Result<kotlin.collections.List<MessageResponse>>
     */
    open suspend fun getMessagesApiV1ChatConversationIdMessagesGet(
        conversationId: kotlin.String,
        token: kotlin.String? = null
    ): Result<kotlin.collections.List<MessageResponse>> {
        val localVariableAuthNames = listOf<String>("OAuth2PasswordBearer")

        val localVariableBody = io.ktor.client.utils.EmptyContent

        val localVariableQuery = mutableMapOf<String, List<String>>()
        token?.apply { localVariableQuery["token"] = listOf("$token") }
        val localVariableHeaders = mutableMapOf<String, String>()

        val localVariableConfig = RequestConfig<Unit>(
            RequestMethod.GET,
            "/api/v1/chat/{conversation_id}/messages".replace("{" + "conversation_id" + "}", "$conversationId"),
            query = localVariableQuery,
            headers = localVariableHeaders,
            requiresAuthentication = true,
        )

        return requestResult(
            localVariableConfig,
            localVariableBody,
            localVariableAuthNames
        )
    }

    /**
     * Get Messages
     * Returns the ordered message history for a conversation.  Args:     conversation_id (UUID): Target conversation UUID.     current_user (User): Authenticated user.     db (AsyncSession): Active database session.  Returns:     list[Message]: Ordered messages with candidates.
     * @param conversationId Request parameter `conversationId` (`kotlin.String`) passed to [getMessagesApiV1ConversationsConversationIdMessagesGet].
     * @param token JWT token query parameter for stream/export upgrades (optional)
     * @return Result<kotlin.collections.List<MessageResponse>>
     */
    open suspend fun getMessagesApiV1ConversationsConversationIdMessagesGet(
        conversationId: kotlin.String,
        token: kotlin.String? = null
    ): Result<kotlin.collections.List<MessageResponse>> {
        val localVariableAuthNames = listOf<String>("OAuth2PasswordBearer")

        val localVariableBody = io.ktor.client.utils.EmptyContent

        val localVariableQuery = mutableMapOf<String, List<String>>()
        token?.apply { localVariableQuery["token"] = listOf("$token") }
        val localVariableHeaders = mutableMapOf<String, String>()

        val localVariableConfig = RequestConfig<Unit>(
            RequestMethod.GET,
            "/api/v1/conversations/{conversation_id}/messages".replace("{" + "conversation_id" + "}", "$conversationId"),
            query = localVariableQuery,
            headers = localVariableHeaders,
            requiresAuthentication = true,
        )

        return requestResult(
            localVariableConfig,
            localVariableBody,
            localVariableAuthNames
        )
    }

    /**
     * List Conversations
     * Lists recent conversations for the current user.  Args:     current_user (User): Authenticated user.     db (AsyncSession): Active database session.     limit (int): Maximum number of conversations to return.     offset (int): Pagination offset.  Returns:     list[Conversation]: Ordered list of conversations.
     * @param limit Request parameter `limit` (`kotlin.Int`) passed to [listConversationsApiV1ChatGet]. (optional, default to 50)
     * @param offset Request parameter `offset` (`kotlin.Int`) passed to [listConversationsApiV1ChatGet]. (optional, default to 0)
     * @param token JWT token query parameter for stream/export upgrades (optional)
     * @return Result<kotlin.collections.List<ConversationResponse>>
     */
    open suspend fun listConversationsApiV1ChatGet(
        limit: kotlin.Int? = 50,
        offset: kotlin.Int? = 0,
        token: kotlin.String? = null
    ): Result<kotlin.collections.List<ConversationResponse>> {
        val localVariableAuthNames = listOf<String>("OAuth2PasswordBearer")

        val localVariableBody = io.ktor.client.utils.EmptyContent

        val localVariableQuery = mutableMapOf<String, List<String>>()
        limit?.apply { localVariableQuery["limit"] = listOf("$limit") }
        offset?.apply { localVariableQuery["offset"] = listOf("$offset") }
        token?.apply { localVariableQuery["token"] = listOf("$token") }
        val localVariableHeaders = mutableMapOf<String, String>()

        val localVariableConfig = RequestConfig<Unit>(
            RequestMethod.GET,
            "/api/v1/chat/",
            query = localVariableQuery,
            headers = localVariableHeaders,
            requiresAuthentication = true,
        )

        return requestResult(
            localVariableConfig,
            localVariableBody,
            localVariableAuthNames
        )
    }

    /**
     * List Conversations
     * Lists recent conversations for the current user.  Args:     current_user (User): Authenticated user.     db (AsyncSession): Active database session.     limit (int): Maximum number of conversations to return.     offset (int): Pagination offset.  Returns:     list[Conversation]: Ordered list of conversations.
     * @param limit Request parameter `limit` (`kotlin.Int`) passed to [listConversationsApiV1ConversationsGet]. (optional, default to 50)
     * @param offset Request parameter `offset` (`kotlin.Int`) passed to [listConversationsApiV1ConversationsGet]. (optional, default to 0)
     * @param token JWT token query parameter for stream/export upgrades (optional)
     * @return Result<kotlin.collections.List<ConversationResponse>>
     */
    open suspend fun listConversationsApiV1ConversationsGet(
        limit: kotlin.Int? = 50,
        offset: kotlin.Int? = 0,
        token: kotlin.String? = null
    ): Result<kotlin.collections.List<ConversationResponse>> {
        val localVariableAuthNames = listOf<String>("OAuth2PasswordBearer")

        val localVariableBody = io.ktor.client.utils.EmptyContent

        val localVariableQuery = mutableMapOf<String, List<String>>()
        limit?.apply { localVariableQuery["limit"] = listOf("$limit") }
        offset?.apply { localVariableQuery["offset"] = listOf("$offset") }
        token?.apply { localVariableQuery["token"] = listOf("$token") }
        val localVariableHeaders = mutableMapOf<String, String>()

        val localVariableConfig = RequestConfig<Unit>(
            RequestMethod.GET,
            "/api/v1/conversations/",
            query = localVariableQuery,
            headers = localVariableHeaders,
            requiresAuthentication = true,
        )

        return requestResult(
            localVariableConfig,
            localVariableBody,
            localVariableAuthNames
        )
    }

    /**
     * Send Message
     * Appends a user message and generates assistant candidates.  Args:     conversation_id (UUID): Target conversation UUID.     payload (MessageCreate): User message payload.     current_user (User): Authenticated user.     db (AsyncSession): Active database session.  Returns:     Message: Generated assistant message with candidates.
     * @param conversationId Request parameter `conversationId` (`kotlin.String`) passed to [sendMessageApiV1ChatConversationIdMessagesPost].
     * @param messageCreate Request parameter `messageCreate` (`MessageCreate`) passed to [sendMessageApiV1ChatConversationIdMessagesPost].
     * @param token JWT token query parameter for stream/export upgrades (optional)
     * @return Result<MessageResponse>
     */
    open suspend fun sendMessageApiV1ChatConversationIdMessagesPost(
        conversationId: kotlin.String,
        messageCreate: MessageCreate,
        token: kotlin.String? = null
    ): Result<MessageResponse> {
        val localVariableAuthNames = listOf<String>("OAuth2PasswordBearer")

        val localVariableBody = messageCreate

        val localVariableQuery = mutableMapOf<String, List<String>>()
        token?.apply { localVariableQuery["token"] = listOf("$token") }
        val localVariableHeaders = mutableMapOf<String, String>()

        val localVariableConfig = RequestConfig<Unit>(
            RequestMethod.POST,
            "/api/v1/chat/{conversation_id}/messages".replace("{" + "conversation_id" + "}", "$conversationId"),
            query = localVariableQuery,
            headers = localVariableHeaders,
            requiresAuthentication = true,
        )

        return jsonRequestResult(
            localVariableConfig,
            localVariableBody,
            localVariableAuthNames
        )
    }

    /**
     * Send Message
     * Appends a user message and generates assistant candidates.  Args:     conversation_id (UUID): Target conversation UUID.     payload (MessageCreate): User message payload.     current_user (User): Authenticated user.     db (AsyncSession): Active database session.  Returns:     Message: Generated assistant message with candidates.
     * @param conversationId Request parameter `conversationId` (`kotlin.String`) passed to [sendMessageApiV1ConversationsConversationIdMessagesPost].
     * @param messageCreate Request parameter `messageCreate` (`MessageCreate`) passed to [sendMessageApiV1ConversationsConversationIdMessagesPost].
     * @param token JWT token query parameter for stream/export upgrades (optional)
     * @return Result<MessageResponse>
     */
    open suspend fun sendMessageApiV1ConversationsConversationIdMessagesPost(
        conversationId: kotlin.String,
        messageCreate: MessageCreate,
        token: kotlin.String? = null
    ): Result<MessageResponse> {
        val localVariableAuthNames = listOf<String>("OAuth2PasswordBearer")

        val localVariableBody = messageCreate

        val localVariableQuery = mutableMapOf<String, List<String>>()
        token?.apply { localVariableQuery["token"] = listOf("$token") }
        val localVariableHeaders = mutableMapOf<String, String>()

        val localVariableConfig = RequestConfig<Unit>(
            RequestMethod.POST,
            "/api/v1/conversations/{conversation_id}/messages".replace("{" + "conversation_id" + "}", "$conversationId"),
            query = localVariableQuery,
            headers = localVariableHeaders,
            requiresAuthentication = true,
        )

        return jsonRequestResult(
            localVariableConfig,
            localVariableBody,
            localVariableAuthNames
        )
    }

    /**
     * Stream Conversation Tokens
     * Server-Sent Events (SSE) endpoint streaming real-time LLM token generation.  Args:     conversation_id (UUID): The conversation ID context.     db (AsyncSession): Database session.     current_user (User): Authenticated user owning the conversation.     model_id (str | None): Targeted model ID.  Returns:     StreamingResponse: Text/event-stream containing incremental tokens.
     * @param conversationId Request parameter `conversationId` (`kotlin.String`) passed to [streamConversationTokensApiV1ChatStreamConversationIdGet].
     * @param modelId Request parameter `modelId` (`kotlin.String`) passed to [streamConversationTokensApiV1ChatStreamConversationIdGet]. (optional)
     * @param token JWT token query parameter for stream/export upgrades (optional)
     * @return Result<kotlinx.serialization.json.JsonElement>
     */
    open suspend fun streamConversationTokensApiV1ChatStreamConversationIdGet(
        conversationId: kotlin.String,
        modelId: kotlin.String? = null,
        token: kotlin.String? = null
    ): Result<kotlinx.serialization.json.JsonElement> {
        val localVariableAuthNames = listOf<String>("OAuth2PasswordBearer")

        val localVariableBody = io.ktor.client.utils.EmptyContent

        val localVariableQuery = mutableMapOf<String, List<String>>()
        modelId?.apply { localVariableQuery["model_id"] = listOf("$modelId") }
        token?.apply { localVariableQuery["token"] = listOf("$token") }
        val localVariableHeaders = mutableMapOf<String, String>()

        val localVariableConfig = RequestConfig<Unit>(
            RequestMethod.GET,
            "/api/v1/chat/stream/{conversation_id}".replace("{" + "conversation_id" + "}", "$conversationId"),
            query = localVariableQuery,
            headers = localVariableHeaders,
            requiresAuthentication = true,
        )

        return requestResult(
            localVariableConfig,
            localVariableBody,
            localVariableAuthNames
        )
    }

    /**
     * Stream Conversation Tokens
     * Server-Sent Events (SSE) endpoint streaming real-time LLM token generation.  Args:     conversation_id (UUID): The conversation ID context.     db (AsyncSession): Database session.     current_user (User): Authenticated user owning the conversation.     model_id (str | None): Targeted model ID.  Returns:     StreamingResponse: Text/event-stream containing incremental tokens.
     * @param conversationId Request parameter `conversationId` (`kotlin.String`) passed to [streamConversationTokensApiV1ConversationsStreamConversationIdGet].
     * @param modelId Request parameter `modelId` (`kotlin.String`) passed to [streamConversationTokensApiV1ConversationsStreamConversationIdGet]. (optional)
     * @param token JWT token query parameter for stream/export upgrades (optional)
     * @return Result<kotlinx.serialization.json.JsonElement>
     */
    open suspend fun streamConversationTokensApiV1ConversationsStreamConversationIdGet(
        conversationId: kotlin.String,
        modelId: kotlin.String? = null,
        token: kotlin.String? = null
    ): Result<kotlinx.serialization.json.JsonElement> {
        val localVariableAuthNames = listOf<String>("OAuth2PasswordBearer")

        val localVariableBody = io.ktor.client.utils.EmptyContent

        val localVariableQuery = mutableMapOf<String, List<String>>()
        modelId?.apply { localVariableQuery["model_id"] = listOf("$modelId") }
        token?.apply { localVariableQuery["token"] = listOf("$token") }
        val localVariableHeaders = mutableMapOf<String, String>()

        val localVariableConfig = RequestConfig<Unit>(
            RequestMethod.GET,
            "/api/v1/conversations/stream/{conversation_id}".replace("{" + "conversation_id" + "}", "$conversationId"),
            query = localVariableQuery,
            headers = localVariableHeaders,
            requiresAuthentication = true,
        )

        return requestResult(
            localVariableConfig,
            localVariableBody,
            localVariableAuthNames
        )
    }

    /**
     * Update Conversation
     * Updates the title for an existing conversation.  Args:     conversation_id (UUID): Target conversation UUID.     payload (ConversationUpdate): Title update payload.     current_user (User): Authenticated user.     db (AsyncSession): Active database session.  Returns:     Conversation: Updated conversation model.
     * @param conversationId Request parameter `conversationId` (`kotlin.String`) passed to [updateConversationApiV1ChatConversationIdPut].
     * @param conversationUpdate Request parameter `conversationUpdate` (`ConversationUpdate`) passed to [updateConversationApiV1ChatConversationIdPut].
     * @param token JWT token query parameter for stream/export upgrades (optional)
     * @return Result<ConversationResponse>
     */
    open suspend fun updateConversationApiV1ChatConversationIdPut(
        conversationId: kotlin.String,
        conversationUpdate: ConversationUpdate,
        token: kotlin.String? = null
    ): Result<ConversationResponse> {
        val localVariableAuthNames = listOf<String>("OAuth2PasswordBearer")

        val localVariableBody = conversationUpdate

        val localVariableQuery = mutableMapOf<String, List<String>>()
        token?.apply { localVariableQuery["token"] = listOf("$token") }
        val localVariableHeaders = mutableMapOf<String, String>()

        val localVariableConfig = RequestConfig<Unit>(
            RequestMethod.PUT,
            "/api/v1/chat/{conversation_id}".replace("{" + "conversation_id" + "}", "$conversationId"),
            query = localVariableQuery,
            headers = localVariableHeaders,
            requiresAuthentication = true,
        )

        return jsonRequestResult(
            localVariableConfig,
            localVariableBody,
            localVariableAuthNames
        )
    }

    /**
     * Update Conversation
     * Updates the title for an existing conversation.  Args:     conversation_id (UUID): Target conversation UUID.     payload (ConversationUpdate): Title update payload.     current_user (User): Authenticated user.     db (AsyncSession): Active database session.  Returns:     Conversation: Updated conversation model.
     * @param conversationId Request parameter `conversationId` (`kotlin.String`) passed to [updateConversationApiV1ConversationsConversationIdPut].
     * @param conversationUpdate Request parameter `conversationUpdate` (`ConversationUpdate`) passed to [updateConversationApiV1ConversationsConversationIdPut].
     * @param token JWT token query parameter for stream/export upgrades (optional)
     * @return Result<ConversationResponse>
     */
    open suspend fun updateConversationApiV1ConversationsConversationIdPut(
        conversationId: kotlin.String,
        conversationUpdate: ConversationUpdate,
        token: kotlin.String? = null
    ): Result<ConversationResponse> {
        val localVariableAuthNames = listOf<String>("OAuth2PasswordBearer")

        val localVariableBody = conversationUpdate

        val localVariableQuery = mutableMapOf<String, List<String>>()
        token?.apply { localVariableQuery["token"] = listOf("$token") }
        val localVariableHeaders = mutableMapOf<String, String>()

        val localVariableConfig = RequestConfig<Unit>(
            RequestMethod.PUT,
            "/api/v1/conversations/{conversation_id}".replace("{" + "conversation_id" + "}", "$conversationId"),
            query = localVariableQuery,
            headers = localVariableHeaders,
            requiresAuthentication = true,
        )

        return jsonRequestResult(
            localVariableConfig,
            localVariableBody,
            localVariableAuthNames
        )
    }

    /**
     * Vote Candidate
     * Records a user&#39;s vote for a specific generated candidate.  Args:     conversation_id (UUID): Target conversation UUID.     message_id (UUID): Target assistant message UUID.     payload (MessageVoteRequest): Winning candidate UUID payload.     current_user (User): Authenticated user.     db (AsyncSession): Active database session.  Returns:     Message: Updated parent assistant message with selected candidate promoted.
     * @param conversationId Request parameter `conversationId` (`kotlin.String`) passed to [voteCandidateApiV1ChatConversationIdMessagesMessageIdVotePost].
     * @param messageId Request parameter `messageId` (`kotlin.String`) passed to [voteCandidateApiV1ChatConversationIdMessagesMessageIdVotePost].
     * @param messageVoteRequest Request parameter `messageVoteRequest` (`MessageVoteRequest`) passed to [voteCandidateApiV1ChatConversationIdMessagesMessageIdVotePost].
     * @param token JWT token query parameter for stream/export upgrades (optional)
     * @return Result<MessageResponse>
     */
    open suspend fun voteCandidateApiV1ChatConversationIdMessagesMessageIdVotePost(
        conversationId: kotlin.String,
        messageId: kotlin.String,
        messageVoteRequest: MessageVoteRequest,
        token: kotlin.String? = null
    ): Result<MessageResponse> {
        val localVariableAuthNames = listOf<String>("OAuth2PasswordBearer")

        val localVariableBody = messageVoteRequest

        val localVariableQuery = mutableMapOf<String, List<String>>()
        token?.apply { localVariableQuery["token"] = listOf("$token") }
        val localVariableHeaders = mutableMapOf<String, String>()

        val localVariableConfig = RequestConfig<Unit>(
            RequestMethod.POST,
            "/api/v1/chat/{conversation_id}/messages/{message_id}/vote".replace("{" + "conversation_id" + "}", "$conversationId").replace("{" + "message_id" + "}", "$messageId"),
            query = localVariableQuery,
            headers = localVariableHeaders,
            requiresAuthentication = true,
        )

        return jsonRequestResult(
            localVariableConfig,
            localVariableBody,
            localVariableAuthNames
        )
    }

    /**
     * Vote Candidate
     * Records a user&#39;s vote for a specific generated candidate.  Args:     conversation_id (UUID): Target conversation UUID.     message_id (UUID): Target assistant message UUID.     payload (MessageVoteRequest): Winning candidate UUID payload.     current_user (User): Authenticated user.     db (AsyncSession): Active database session.  Returns:     Message: Updated parent assistant message with selected candidate promoted.
     * @param conversationId Request parameter `conversationId` (`kotlin.String`) passed to [voteCandidateApiV1ConversationsConversationIdMessagesMessageIdVotePost].
     * @param messageId Request parameter `messageId` (`kotlin.String`) passed to [voteCandidateApiV1ConversationsConversationIdMessagesMessageIdVotePost].
     * @param messageVoteRequest Request parameter `messageVoteRequest` (`MessageVoteRequest`) passed to [voteCandidateApiV1ConversationsConversationIdMessagesMessageIdVotePost].
     * @param token JWT token query parameter for stream/export upgrades (optional)
     * @return Result<MessageResponse>
     */
    open suspend fun voteCandidateApiV1ConversationsConversationIdMessagesMessageIdVotePost(
        conversationId: kotlin.String,
        messageId: kotlin.String,
        messageVoteRequest: MessageVoteRequest,
        token: kotlin.String? = null
    ): Result<MessageResponse> {
        val localVariableAuthNames = listOf<String>("OAuth2PasswordBearer")

        val localVariableBody = messageVoteRequest

        val localVariableQuery = mutableMapOf<String, List<String>>()
        token?.apply { localVariableQuery["token"] = listOf("$token") }
        val localVariableHeaders = mutableMapOf<String, String>()

        val localVariableConfig = RequestConfig<Unit>(
            RequestMethod.POST,
            "/api/v1/conversations/{conversation_id}/messages/{message_id}/vote".replace("{" + "conversation_id" + "}", "$conversationId").replace("{" + "message_id" + "}", "$messageId"),
            query = localVariableQuery,
            headers = localVariableHeaders,
            requiresAuthentication = true,
        )

        return jsonRequestResult(
            localVariableConfig,
            localVariableBody,
            localVariableAuthNames
        )
    }
}
