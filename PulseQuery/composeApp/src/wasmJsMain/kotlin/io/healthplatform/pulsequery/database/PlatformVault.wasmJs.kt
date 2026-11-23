/**
 * WebAssembly (`wasmJs`) browser implementation of [PlatformVaultProvider] backed by WebCrypto CSPRNG,
 * browser `sessionStorage` tab-reload persistence, and `AES-256-GCM` [SecureEnvelopeCipher].
 */
@file:OptIn(kotlin.js.ExperimentalWasmJsInterop::class)

package io.healthplatform.pulsequery.database

import io.healthplatform.pulsequery.core.result.runCatchingPulse
import okio.ByteString.Companion.decodeBase64
import okio.ByteString.Companion.toByteString

/**
 * Reads string item [key] from `globalThis.sessionStorage`, returning `null` if absent or unavailable.
 *
 * @param key `sessionStorage` slot identifier.
 * @return Stored string value or `null`.
 */
@JsFun(
    """(key) => {
        try {
            return (globalThis.sessionStorage) ? globalThis.sessionStorage.getItem(key) : null;
        } catch (_e) {
            return null;
        }
    }"""
)
private external fun wasmReadSessionStorage(key: String): String?

/**
 * Writes [value] into `globalThis.sessionStorage` under [key] when `sessionStorage` is accessible.
 *
 * @param key `sessionStorage` slot identifier.
 * @param value Base64URL-encoded key string.
 */
@JsFun(
    """(key, value) => {
        if (globalThis.sessionStorage) {
            globalThis.sessionStorage.setItem(key, value);
        }
    }"""
)
private external fun wasmWriteSessionStorage(key: String, value: String)

/**
 * Browser `sessionStorage` adapter implementing [MasterKeyBackingStore] on Kotlin/Wasm so
 * `AES-256-GCM` encrypted tokens remain decryptable across page reloads within the same browser tab.
 */
class WasmSessionMasterKeyStore : MasterKeyBackingStore {
    /** Fallback in-memory slot used in headless Node/D8 Wasm environments without `sessionStorage`. */
    private var memoryFallback: String? = null

    /**
     * Reads the Base64URL-encoded 256-bit master key from `sessionStorage` (or [memoryFallback]).
     *
     * @return [Result] wrapping the decoded master key bytes or `null` when unset.
     */
    override fun readMasterKeyResult(): Result<ByteArray?> = Result.success(
        (wasmReadSessionStorage(WEB_SESSION_MASTER_KEY_SLOT) ?: memoryFallback)
            ?.decodeBase64()
            ?.toByteArray()
    )

    /**
     * Persists [keyBytes] as Base64URL into `sessionStorage` (and [memoryFallback] for Node/D8 environments).
     *
     * @param keyBytes Newly generated 32-byte WebCrypto CSPRNG master key.
     * @return [Result] containing [Unit].
     */
    override fun writeMasterKeyResult(keyBytes: ByteArray): Result<Unit> {
        val encoded = keyBytes.toByteString().base64Url()
        memoryFallback = encoded
        runCatchingPulse { wasmWriteSessionStorage(WEB_SESSION_MASTER_KEY_SLOT, encoded) }
        return Result.success(Unit)
    }
}

/**
 * WebAssembly cryptographic vault preserving its 256-bit WebCrypto CSPRNG master key across tab reloads
 * via [WasmSessionMasterKeyStore] and encrypting values with `AES-256-GCM` [SecureEnvelopeCipher].
 *
 * @property backingStore Underlying session key store (defaults to [WasmSessionMasterKeyStore]).
 */
class WasmPlatformVault(
    backingStore: MasterKeyBackingStore = WasmSessionMasterKeyStore()
) : PlatformVaultProvider by PersistedMasterKeyVault(backingStore)

/** Singleton [WasmPlatformVault] instance used across the Kotlin/Wasm browser runtime. */
private val defaultWasmVault = WasmPlatformVault()

/**
 * Returns the default [WasmPlatformVault] instance for WebAssembly browsers.
 *
 * @return Active [PlatformVaultProvider].
 */
actual fun getPlatformVault(): PlatformVaultProvider = defaultWasmVault
