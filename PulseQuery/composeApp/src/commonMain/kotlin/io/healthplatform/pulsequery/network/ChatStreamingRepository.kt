/**
 * Repository for consuming real-time Server-Sent Events (SSE) token streams during Chat Arena interactions.
 */
package io.healthplatform.pulsequery.network

import io.healthplatform.pulsequery.core.error.UiErrorKey
import io.healthplatform.pulsequery.core.model.WireSafeEnumSerializer
import io.healthplatform.pulsequery.core.result.messageOrDefault
import io.healthplatform.pulsequery.core.result.runCatchingPulse
import io.healthplatform.pulsequery.core.result.runCatchingPulseAsync
import io.ktor.client.HttpClient
import io.ktor.client.request.headers
import io.ktor.client.request.prepareGet
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsText
import io.ktor.http.HttpHeaders
import io.ktor.http.isSuccess
import kotlinx.coroutines.channels.ProducerScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.channelFlow
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/**
 * Strongly typed events emitted during an SSE conversation token stream.
 */
sealed interface ChatStreamEvent {
    /**
     * Stream session initiated on the server.
     *
     *
     * @property conversationId Conversation id value.
     */
    data class StreamStarted(val conversationId: String) : ChatStreamEvent

    /**
     * An incremental token chunk emitted by the generating model.
     *
     *
     * @property token Token value.
     */
    data class TokenChunk(val token: String) : ChatStreamEvent

    /**
     * The assistant response generation completed and persisted to storage.
     *
     *
     * @property messageId Message id value.
     * @property content Content value.
     * @property sqlSnippet Sql snippet value.
     */
    data class StreamDone(val messageId: String, val content: String, val sqlSnippet: String?) : ChatStreamEvent

    /**
     * A fatal failure occurred during streaming.
     *
     *
     * @property message Message value.
     */
    data class StreamError(val message: String) : ChatStreamEvent
}

/**
 * Safe non-throwing [WireSafeEnumSerializer] for [SseEventType].
 */
object SseEventTypeSerializer : WireSafeEnumSerializer<SseEventType>(
    serialName = "io.healthplatform.pulsequery.network.SseEventType",
    toWire = { it.wireValue },
    fromWire = SseEventType::fromWire
)

/**
 * Enumerated discriminator types for Server-Sent Event packets in Chat Arena streaming.
 *
 * @property wireValue Raw wire discriminator string.
 */
@Serializable(with = SseEventTypeSerializer::class)
enum class SseEventType(val wireValue: String) {
    /** Stream initialization packet. */
    @SerialName("start")
    START("start"),

    /** Incremental token chunk packet. */
    @SerialName("token")
    TOKEN("token"),

    /** Stream completion packet. */
    @SerialName("done")
    DONE("done"),

    /** Stream error packet. */
    @SerialName("error")
    ERROR("error"),

    /** Unrecognized or heartbeat SSE event. */
    @SerialName("unknown")
    UNKNOWN("unknown");

    /**
     * Companion utilities for resolving [SseEventType] from raw wire strings.
     */
    companion object {
        /**
         * Resolves an [SseEventType] from [raw], defaulting to [UNKNOWN].
         *
         * @param raw Raw event discriminator string.
         * @return Matching [SseEventType].
         */
        fun fromWire(raw: String): SseEventType =
            entries.firstOrNull { it.wireValue.equals(raw, ignoreCase = true) } ?: UNKNOWN
    }
}

/**
 * Raw JSON payload deserialized from Server-Sent Event data packets.
 *
 * @property event The event discriminator ("start", "token", "done", "error").
 * @property conversationId The conversation ID if event is "start".
 * @property token The token string if event is "token".
 * @property messageId The persisted message ID if event is "done".
 * @property content The full text content if event is "done".
 * @property sqlSnippet The extracted SQL snippet if event is "done".
 * @property error Error description if event is "error".
 */
@Serializable
data class SsePacket(
    val event: String,
    @SerialName("conversation_id")
    val conversationId: String? = null,
    val token: String? = null,
    @SerialName("message_id")
    val messageId: String? = null,
    val content: String? = null,
    @SerialName("sql_snippet")
    val sqlSnippet: String? = null,
    val error: String? = null
) {
    /** Strongly typed [SseEventType] resolved from [event]. */
    val eventType: SseEventType
        get() = SseEventType.fromWire(event)
}

/**
 * Repository orchestrating Server-Sent Events token streaming for chat.
 *
 * @property httpClient Injected Ktor [HttpClient] executing streaming HTTP requests.
 * @property baseUrlProvider Function resolving the active backend base URL.
 * @property defaultTokenProvider Function resolving the active JWT bearer token when omitted by callers.
 */
class ChatStreamingRepository(
    private val httpClient: HttpClient,
    private val baseUrlProvider: () -> String = { "http://localhost" },
    private val defaultTokenProvider: () -> String? = { null }
) {
    /** Relaxed JSON parser used for incremental SSE payload deserialization. */
    private val json = Json { ignoreUnknownKeys = true; isLenient = true }

    /**
     * Streams incoming tokens for the designated conversation.
     *
     * @param conversationId UUID string of the conversation being streamed.
     * @param token Optional authorization bearer token.
     * @param modelId Optional target model ID for the generation.
     * @return Flow emitting [ChatStreamEvent] states in real time.
     */
    fun streamTokens(
        conversationId: String,
        token: String? = defaultTokenProvider(),
        modelId: String? = null
    ): Flow<ChatStreamEvent> = channelFlow {
        val url = buildStreamUrl(conversationId, modelId)

        runCatchingPulseAsync {
            httpClient.prepareGet(url) {
                headers {
                    append(HttpHeaders.Accept, "text/event-stream")
                    if (!token.isNullOrBlank()) {
                        append(HttpHeaders.Authorization, "Bearer $token")
                    }
                }
            }.execute { response ->
                processStreamResponse(response, conversationId)
            }
        }.onFailure { e ->
            send(ChatStreamEvent.StreamError(e.messageOrDefault(UiErrorKey.CHAT_STREAM_NETWORK_ERROR)))
        }
    }

    /**
     * Constructs the target SSE endpoint URL for a conversation and optional model ID.
     *
     * @param conversationId Target conversation UUID.
     * @param modelId Optional model identifier query parameter.
     * @return Full HTTP URL string for the SSE stream endpoint.
     */
    private fun buildStreamUrl(conversationId: String, modelId: String?): String {
        val base = baseUrlProvider().trimEnd('/')
        return if (modelId != null) {
            "$base/api/v1/chat/stream/$conversationId?model_id=$modelId"
        } else {
            "$base/api/v1/chat/stream/$conversationId"
        }
    }

    /**
     * Reads lines from the SSE [HttpResponse] and dispatches parsed [ChatStreamEvent] items.
     *
     * @param response Active Ktor [HttpResponse] stream.
     * @param conversationId Fallback conversation ID if omitted from the start packet.
     */
    private suspend fun ProducerScope<ChatStreamEvent>.processStreamResponse(
        response: HttpResponse,
        conversationId: String
    ) {
        if (!response.status.isSuccess()) {
            send(
                ChatStreamEvent.StreamError(
                    "${UiErrorKey.CHAT_STREAM_HTTP_ERROR.fallbackMessage} ${response.status}"
                )
            )
            return
        }
        val rawText = response.bodyAsText()
        for (line in rawText.lineSequence()) {
            val jsonText = extractSseDataPayload(line)
            if (jsonText != null) {
                emitPacketEvent(jsonText, conversationId)
            }
        }
    }

    /**
     * Extracts the JSON payload following the `data:` prefix in an SSE line.
     *
     * @param line Raw line from the SSE body.
     * @return Non-empty JSON payload string, or null if the line is not a data frame.
     */
    private fun extractSseDataPayload(line: String): String? {
        val trimmed = line.trim()
        if (!trimmed.startsWith("data:")) return null
        return trimmed.removePrefix("data:").trim().takeIf { it.isNotEmpty() }
    }

    /**
     * Decodes a raw JSON string into an [SsePacket] using [Result] and emits the mapped [ChatStreamEvent].
     *
     * @param jsonText Raw JSON string from an SSE `data:` frame.
     * @param conversationId Fallback conversation identifier.
     */
    private suspend fun ProducerScope<ChatStreamEvent>.emitPacketEvent(
        jsonText: String,
        conversationId: String
    ) {
        runCatchingPulse { json.decodeFromString<SsePacket>(jsonText) }.fold(
            onSuccess = { packet ->
                val event = mapPacketToEvent(packet, conversationId)
                if (event != null) {
                    send(event)
                }
            },
            onFailure = { err ->
                send(ChatStreamEvent.StreamError(err.messageOrDefault(UiErrorKey.CHAT_STREAM_FAILED)))
            }
        )
    }

    /**
     * Maps a deserialized [SsePacket] to its corresponding domain [ChatStreamEvent].
     *
     * @param packet Deserialized SSE packet payload.
     * @param fallbackConversationId Conversation ID used if [SsePacket.conversationId] is null.
     * @return Corresponding [ChatStreamEvent] or null for unrecognized heartbeats.
     */
    private fun mapPacketToEvent(packet: SsePacket, fallbackConversationId: String): ChatStreamEvent? {
        return when (packet.eventType) {
            SseEventType.START -> ChatStreamEvent.StreamStarted(packet.conversationId ?: fallbackConversationId)
            SseEventType.TOKEN -> packet.token?.let { ChatStreamEvent.TokenChunk(it) }
            SseEventType.DONE -> ChatStreamEvent.StreamDone(
                messageId = packet.messageId ?: "",
                content = packet.content ?: "",
                sqlSnippet = packet.sqlSnippet
            )
            SseEventType.ERROR -> ChatStreamEvent.StreamError(
                packet.error ?: UiErrorKey.CHAT_STREAM_FAILED.fallbackMessage
            )
            SseEventType.UNKNOWN -> null
        }
    }
}
