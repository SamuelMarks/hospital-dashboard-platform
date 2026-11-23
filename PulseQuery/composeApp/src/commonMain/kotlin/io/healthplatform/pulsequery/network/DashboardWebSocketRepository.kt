/**
 * Real-Time Dashboard Collaboration Repository.
 * Manages live peer collaborator presence and widget update events.
 */
package io.healthplatform.pulsequery.network

import io.healthplatform.pulsequery.api.infrastructure.JsonObjectSerializer
import io.healthplatform.pulsequery.api.infrastructure.JsonObjectWriter
import io.healthplatform.pulsequery.api.infrastructure.optField
import io.healthplatform.pulsequery.core.error.PulseQueryError
import io.healthplatform.pulsequery.core.model.WireSafeEnumSerializer
import io.healthplatform.pulsequery.core.result.runCatchingPulse
import io.healthplatform.pulsequery.core.result.runCatchingPulseAsync
import io.healthplatform.pulsequery.di.AppContainer
import io.ktor.client.HttpClient
import io.ktor.client.plugins.websocket.webSocketSession
import io.ktor.websocket.Frame
import io.ktor.websocket.WebSocketSession
import io.ktor.websocket.readText
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.channels.ReceiveChannel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject

/**
 * Collaborator user profile received via real-time presence broadcast.
 *
 * @property userId User id value.
 * @property email Email value.
 * @property role Role value.
 * @property connectedAt Connected at value.
 */
@Serializable(with = CollaboratorPresence.Codec::class)
data class CollaboratorPresence(
    @SerialName("user_id")
    val userId: String = "",
    val email: String = "",
    val role: String = "",
    @SerialName("connected_at")
    val connectedAt: String = ""
) {
    /** JSON object codec for [CollaboratorPresence]. */
    object Codec : JsonObjectSerializer<CollaboratorPresence>(
        "io.healthplatform.pulsequery.network.CollaboratorPresence"
    ) {
        /** String field serializer. */
        private val strSer = String.serializer()

        /** Reconstructs [CollaboratorPresence] from [obj]. */
        override fun fromJsonObject(json: Json, obj: JsonObject): CollaboratorPresence =
            CollaboratorPresence(
                userId = obj.optField(json, "user_id", strSer, ""),
                email = obj.optField(json, "email", strSer, ""),
                role = obj.optField(json, "role", strSer, ""),
                connectedAt = obj.optField(json, "connected_at", strSer, "")
            )

        /** Writes [value] fields into [writer]. */
        override fun writeFields(writer: JsonObjectWriter, value: CollaboratorPresence) {
            writer.put("user_id", strSer, value.userId, "")
            writer.put("email", strSer, value.email, "")
            writer.put("role", strSer, value.role, "")
            writer.put("connected_at", strSer, value.connectedAt, "")
        }
    }
}

/**
 * Safe non-throwing [WireSafeEnumSerializer] for [CollaborationEventType].
 */
object CollaborationEventTypeSerializer : WireSafeEnumSerializer<CollaborationEventType>(
    serialName = "io.healthplatform.pulsequery.network.CollaborationEventType",
    toWire = { it.wireValue },
    fromWire = CollaborationEventType::fromWire
)

/**
 * Enumerated discriminator types for real-time WebSocket collaboration events.
 *
 *
 * @property wireValue Wire value value.
 */
@Serializable(with = CollaborationEventTypeSerializer::class)
enum class CollaborationEventType(val wireValue: String) {
    /** A peer collaborator joined the dashboard session. */
    @SerialName("USER_JOINED")
    USER_JOINED("USER_JOINED"),

    /** A peer collaborator left the dashboard session. */
    @SerialName("USER_LEFT")
    USER_LEFT("USER_LEFT"),

    /** A widget configuration or query was updated by a peer. */
    @SerialName("WIDGET_UPDATED")
    WIDGET_UPDATED("WIDGET_UPDATED"),

    /** Unrecognized collaboration event type. */
    @SerialName("UNKNOWN")
    UNKNOWN("UNKNOWN");

    /**
     * Companion utilities for resolving [CollaborationEventType] from raw wire strings.
     */
    companion object {
        /**
         * Resolves a [CollaborationEventType] from [raw], defaulting to [UNKNOWN].
         *
         * @param raw Raw wire string.
         * @return Matching [CollaborationEventType].
         */
        fun fromWire(raw: String): CollaborationEventType =
            entries.firstOrNull { it.wireValue.equals(raw, ignoreCase = true) } ?: UNKNOWN
    }
}

/**
 * Inbound real-time collaboration event structure.
 *
 *
 * @property type Type value.
 * @property user User value.
 * @property activeUsers Active users value.
 * @property widgetId Widget id value.
 */
@Serializable
data class CollaborationEvent(
    val type: String,
    val user: CollaboratorPresence? = null,
    @SerialName("active_users")
    val activeUsers: List<CollaboratorPresence> = emptyList(),
    @SerialName("widget_id")
    val widgetId: String? = null
) {
    /** Strongly typed [CollaborationEventType] resolved from [type]. */
    val eventType: CollaborationEventType
        get() = CollaborationEventType.fromWire(type)
}

/**
 * Minimal WebSocket session abstraction used by [DashboardWebSocketRepository]
 * to receive incoming frames and send outgoing text messages.
 */
interface CollaborationSocketSession {
    /** Channel of incoming WebSocket frames from the server. */
    val incoming: ReceiveChannel<Frame>

    /**
     * Sends a raw text payload over the active WebSocket connection.
     *
     * @param text Serialized JSON message to transmit.
     */
    suspend fun sendText(text: String)
}

/**
 * Wraps a Ktor [WebSocketSession] as a [CollaborationSocketSession].
 *
 * @return Computed `CollaborationSocketSession` produced by as collaboration socket session.
 */
fun WebSocketSession.asCollaborationSocketSession(): CollaborationSocketSession {
    val delegate = this
    return object : CollaborationSocketSession {
        /** Channel of incoming WebSocket frames delegated from the underlying Ktor session. */
        override val incoming: ReceiveChannel<Frame>
            get() = delegate.incoming

        /**
         * Sends a UTF-8 text frame over the delegated Ktor [WebSocketSession].
         *
         * @param text Serialized JSON payload string to transmit.
         */
        override suspend fun sendText(text: String) {
            delegate.send(Frame.Text(text))
        }
    }
}

/**
 * Repository orchestrating live peer presence and widget synchronization.
 *
 * @param httpClient Optional [HttpClient] instance for mocking.
 * @param baseUrlProvider Lambda providing the active base URL.
 * @param coroutineScope Scope managing socket lifecycle and asynchronous event dispatching.
 * @param sessionFactory Factory opening a [CollaborationSocketSession] for a resolved URL.
 */
class DashboardWebSocketRepository(
    private val httpClient: HttpClient? = null,
    private val baseUrlProvider: () -> String = { AppContainer.currentBaseUrl },
    private val coroutineScope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.Default),
    private val sessionFactory: suspend (HttpClient, String) -> CollaborationSocketSession =
        { client, url -> client.webSocketSession(urlString = url).asCollaborationSocketSession() }
) {
    /** Holds json configured for `DashboardWebSocketRepository`. */
    private val json = Json { ignoreUnknownKeys = true; isLenient = true }

    /** Backing mutable state flow broadcasting updates for active collaborators. */
    private val _activeCollaborators = MutableStateFlow<List<CollaboratorPresence>>(emptyList())
    /** StateFlow emitting currently connected collaborator profiles. */
    val activeCollaborators: StateFlow<List<CollaboratorPresence>> = _activeCollaborators.asStateFlow()

    /** Backing mutable state flow broadcasting updates for is connected. */
    private val _isConnected = MutableStateFlow(false)
    /** StateFlow indicating if real-time collaboration channel is active. */
    val isConnected: StateFlow<Boolean> = _isConnected.asStateFlow()

    /** Backing shared event stream emitting remote widget updates. */
    private val _remoteWidgetUpdates = MutableSharedFlow<String>(replay = 1, extraBufferCapacity = 16)
    /** SharedFlow emitting widget IDs triggered for refresh by remote peers. */
    val remoteWidgetUpdates: SharedFlow<String> = _remoteWidgetUpdates.asSharedFlow()

    /** Backing shared event stream emitting connection errors. */
    private val _connectionErrors = MutableSharedFlow<PulseQueryError>(replay = 1, extraBufferCapacity = 16)
    /** SharedFlow emitting typed [PulseQueryError] events when WebSocket connection or frame parsing fails. */
    val connectionErrors: SharedFlow<PulseQueryError> = _connectionErrors.asSharedFlow()

    /** Tracks active dashboard id (`String?`) for `DashboardWebSocketRepository`. */
    private var activeDashboardId: String? = null
    /** Tracks session job (`Job?`) for `DashboardWebSocketRepository`. */
    private var sessionJob: Job? = null
    /** Tracks active session (`CollaborationSocketSession?`) for `DashboardWebSocketRepository`. */
    private var activeSession: CollaborationSocketSession? = null

    /**
     * Connects to collaboration session for target dashboard.
     *
     * @param dashboardId UUID of the dashboard to observe.
     * @param token Active user authentication JWT.
     */
    fun connect(dashboardId: String, token: String?) {
        if (token.isNullOrBlank()) return
        disconnect()
        activeDashboardId = dashboardId

        sessionJob = coroutineScope.launch {
            val client = httpClient ?: AppContainer.httpClient
            val wsUrl = buildWebSocketUrl(dashboardId, token)
            runCatchingPulseAsync {
                val session = sessionFactory(client, wsUrl)
                listenToWebSocketSession(session)
            }.onFailure { err ->
                _connectionErrors.emit(PulseQueryError.fromThrowable(err))
            }
            _isConnected.value = false
            activeSession = null
        }
    }

    /**
     * Constructs the target WebSocket URL from the base HTTP/HTTPS URL.
     *
     * @param dashboardId Target dashboard UUID.
     * @param token Authentication bearer token.
     * @return Formatted `ws://` or `wss://` URL string.
     */
    fun buildWebSocketUrl(dashboardId: String, token: String): String {
        val base = baseUrlProvider().trimEnd('/')
        val wsScheme = if (base.startsWith("https")) "wss" else "ws"
        val cleanBase = base.removePrefix("https://").removePrefix("http://")
        return "$wsScheme://$cleanBase/api/v1/ws/dashboards/$dashboardId?token=$token"
    }

    /**
     * Consumes incoming frames from an active [CollaborationSocketSession] until closed.
     *
     * @param session Active WebSocket session.
     */
    private suspend fun listenToWebSocketSession(session: CollaborationSocketSession) {
        activeSession = session
        _isConnected.value = true
        for (frame in session.incoming) {
            if (frame is Frame.Text) {
                handleIncomingTextFrame(frame.readText())
            }
        }
    }

    /**
     * Decodes a raw WebSocket text frame into a [CollaborationEvent] via [Result] and updates state flows.
     *
     * @param text Raw JSON text frame received from the WebSocket channel.
     */
    private suspend fun handleIncomingTextFrame(text: String) {
        runCatchingPulse { json.decodeFromString<CollaborationEvent>(text) }.fold(
            onSuccess = { event ->
                when (event.eventType) {
                    CollaborationEventType.USER_JOINED, CollaborationEventType.USER_LEFT -> {
                        if (event.activeUsers.isNotEmpty()) {
                            _activeCollaborators.value = event.activeUsers
                        }
                    }
                    CollaborationEventType.WIDGET_UPDATED -> {
                        val wid = event.widgetId
                        if (wid != null) {
                            _remoteWidgetUpdates.emit(wid)
                        }
                    }
                    CollaborationEventType.UNKNOWN -> Unit
                }
            },
            onFailure = { err ->
                _connectionErrors.emit(PulseQueryError.fromThrowable(err))
            }
        )
    }

    /**
     * Dispatches a remote widget refresh signal to remote peers across the WebSocket session.
     *
     * @param widgetId Unique ID of the updated widget.
     */
    suspend fun sendWidgetUpdate(widgetId: String) {
        val session = activeSession
        if (session != null) {
            runCatchingPulseAsync {
                val jsonMsg = json.encodeToString(
                    CollaborationEvent(
                        type = CollaborationEventType.WIDGET_UPDATED.wireValue,
                        widgetId = widgetId
                    )
                )
                session.sendText(jsonMsg)
            }.onFailure { err ->
                _connectionErrors.emit(PulseQueryError.fromThrowable(err))
            }
        } else {
            _remoteWidgetUpdates.emit(widgetId)
        }
    }

    /**
     * Disconnects active collaboration session and clears presence state.
     */
    fun disconnect() {
        activeDashboardId = null
        sessionJob?.cancel()
        sessionJob = null
        activeSession = null
        _isConnected.value = false
        _activeCollaborators.value = emptyList()
    }

    /**
     * Updates active collaborators in response to socket presence event.
     *
     * @param collaborators Latest active collaborator list.
     */
    fun updateCollaborators(collaborators: List<CollaboratorPresence>) {
        _activeCollaborators.value = collaborators
    }

    /**
     * Dispatches a remote widget refresh signal to observing screens.
     *
     * @param widgetId Unique ID of updated widget.
     */
    fun onRemoteWidgetUpdate(widgetId: String) {
        _remoteWidgetUpdates.tryEmit(widgetId)
    }
}
