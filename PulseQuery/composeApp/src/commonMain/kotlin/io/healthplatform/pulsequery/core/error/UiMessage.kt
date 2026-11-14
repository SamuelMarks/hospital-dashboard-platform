/**
 * Strongly typed UI message representation (`UiMessage`) decoupling ViewModel error/status
 * states from hardcoded English strings so `@Composable` views resolve localized `Res.string.*`
 * resources in English (`en`), Spanish (`es`), and French (`fr`).
 */
package io.healthplatform.pulsequery.core.error

/**
 * Sealed hierarchy representing a localizable UI message emitted by ViewModels or runtime managers.
 */
sealed interface UiMessage {
    /** Canonical [UiErrorKey] identifying the localized Compose string resource. */
    val key: UiErrorKey

    /**
     * Purely localized resource message resolved via `stringResource(...)` in `@Composable` UI.
     *
     * @property key Canonical [UiErrorKey] mapped to `Res.string.*`.
     * @property args Optional positional format arguments substituted into `%1$s`, `%2$s`, etc.
     */
    data class Resource(
        override val key: UiErrorKey,
        val args: List<String> = emptyList()
    ) : UiMessage

    /**
     * Localized category/prefix key paired with a server-returned or diagnostic [detail] string.
     *
     * @property key Canonical [UiErrorKey] providing the localized prefix/context in `Res.string.*`.
     * @property detail Diagnostic or server-provided detail text.
     */
    data class ServerDetail(
        override val key: UiErrorKey,
        val detail: String
    ) : UiMessage
}

/**
 * Converts a [Throwable] or [PulseQueryError] into a strongly typed [UiMessage]
 * without leaking English [UiErrorKey.fallbackMessage] literals into non-English sessions.
 *
 * @param defaultKey Fallback [UiErrorKey] used when no specific [PulseQueryError] subtype matches.
 * @return [UiMessage.Resource] when no distinct server/diagnostic detail is present, or
 *   [UiMessage.ServerDetail] preserving both the localized [UiErrorKey] and diagnostic detail.
 */
fun Throwable.toUiMessage(defaultKey: UiErrorKey): UiMessage {
    val pulseErr = PulseQueryError.fromThrowable(this)
    val resolvedKey = UiErrorKey.fromPulseQueryError(pulseErr, defaultKey)
    val rawDetail = when (this) {
        is PulseQueryError.General ->
            message.takeIf { it.isNotBlank() && it != "Unknown error occurred" }
                ?: cause?.message?.takeIf { it.isNotBlank() }
        else -> message?.takeIf { it.isNotBlank() }
    }
    return if (rawDetail == null || rawDetail == resolvedKey.fallbackMessage) {
        UiMessage.Resource(resolvedKey)
    } else {
        UiMessage.ServerDetail(resolvedKey, rawDetail)
    }
}
