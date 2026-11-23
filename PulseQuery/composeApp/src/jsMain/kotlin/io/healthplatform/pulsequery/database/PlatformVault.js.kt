/**
 * Kotlin/JS browser implementation of [PlatformVaultProvider] backed by WebCrypto CSPRNG,
 * browser `sessionStorage` tab-reload persistence, and `AES-256-GCM` [SecureEnvelopeCipher].
 */
package io.healthplatform.pulsequery.database

import io.healthplatform.pulsequery.core.result.runCatchingPulse
import kotlinx.browser.window
import okio.ByteString.Companion.decodeBase64
import okio.ByteString.Companion.toByteString

/**
 * Browser `sessionStorage` adapter implementing [MasterKeyBackingStore] on Kotlin/JS so
 * `AES-256-GCM` encrypted tokens remain decryptable across page reloads within the same browser tab
 * while automatically clearing when the workstation tab closes.
 */
class JsSessionMasterKeyStore : MasterKeyBackingStore {
    /** Fallback in-memory slot used only if `window.sessionStorage` throws a sandbox `SecurityError`. */
    private var memoryFallback: String? = null

    /**
     * Reads the Base64URL-encoded 256-bit master key from `window.sessionStorage` (or [memoryFallback]).
     *
     * @return [Result] wrapping the decoded master key bytes or `null` when unset.
     */
    override fun readMasterKeyResult(): Result<ByteArray?> = Result.success(
        runCatchingPulse { window.sessionStorage.getItem(WEB_SESSION_MASTER_KEY_SLOT) }
            .getOrElse { memoryFallback }
            ?.decodeBase64()
            ?.toByteArray()
    )

    /**
     * Persists [keyBytes] as Base64URL into `window.sessionStorage` (falling back to [memoryFallback] if restricted).
     *
     * @param keyBytes Newly generated 32-byte WebCrypto CSPRNG master key.
     * @return [Result] containing [Unit].
     */
    override fun writeMasterKeyResult(keyBytes: ByteArray): Result<Unit> {
        val encoded = keyBytes.toByteString().base64Url()
        memoryFallback = encoded
        runCatchingPulse { window.sessionStorage.setItem(WEB_SESSION_MASTER_KEY_SLOT, encoded) }
        return Result.success(Unit)
    }
}

/**
 * Kotlin/JS cryptographic vault preserving its 256-bit WebCrypto CSPRNG master key across tab reloads
 * via [JsSessionMasterKeyStore] and encrypting values with `AES-256-GCM` [SecureEnvelopeCipher].
 *
 * @property backingStore Underlying session key store (defaults to [JsSessionMasterKeyStore]).
 */
class JsPlatformVault(
    backingStore: MasterKeyBackingStore = JsSessionMasterKeyStore()
) : PlatformVaultProvider by PersistedMasterKeyVault(backingStore)

/** Singleton [JsPlatformVault] instance used across the Kotlin/JS browser runtime. */
private val defaultJsVault = JsPlatformVault()

/**
 * Returns the default [JsPlatformVault] instance for JavaScript browsers.
 *
 * @return Active [PlatformVaultProvider].
 */
actual fun getPlatformVault(): PlatformVaultProvider = defaultJsVault
