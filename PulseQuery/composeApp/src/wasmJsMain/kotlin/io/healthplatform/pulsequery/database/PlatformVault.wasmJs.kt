/**
 * WebAssembly (`wasmJs`) browser implementation of [PlatformVaultProvider] backed by [SecureEnvelopeCipher].
 */
package io.healthplatform.pulsequery.database

import io.healthplatform.pulsequery.core.result.flatMap
import io.healthplatform.pulsequery.core.result.runCatchingPulse
import kotlin.random.Random

/** Master key bytes property. */
private const val MASTER_KEY_BYTES = 32

/**
 * WebAssembly cryptographic vault maintaining a per-session 256-bit master key in memory.
 */
class WasmPlatformVault : PlatformVaultProvider {
    /** Session master key property. */
    private val sessionMasterKey: ByteArray by lazy {
        Random.Default.nextBytes(MASTER_KEY_BYTES)
    }

    /**
     * Returns a copy of the 256-bit in-memory session master key.
     *
     * @return [Result] containing the 32-byte master key.
     */
    override fun getOrCreateMasterKeyResult(): Result<ByteArray> =
        runCatchingPulse { sessionMasterKey.copyOf() }

    /**
     * Encrypts [plaintext] bound to [contextKey] using [SecureEnvelopeCipher].
     *
     * @param contextKey Logical key/domain context identifier.
     * @param plaintext Sensitive string payload.
     * @return [Result] containing authenticated ciphertext string.
     */
    override fun encryptValueResult(contextKey: String, plaintext: String): Result<String> =
        getOrCreateMasterKeyResult().flatMap { key ->
            SecureEnvelopeCipher.encrypt(key, contextKey, plaintext)
        }

    /**
     * Verifies and decrypts [ciphertext] bound to [contextKey] using [SecureEnvelopeCipher].
     *
     * @param contextKey Logical key/domain context identifier.
     * @param ciphertext Authenticated ciphertext string.
     * @return [Result] containing decrypted plaintext string.
     */
    override fun decryptValueResult(contextKey: String, ciphertext: String): Result<String> =
        getOrCreateMasterKeyResult().flatMap { key ->
            SecureEnvelopeCipher.decrypt(key, contextKey, ciphertext)
        }
}

/** Default wasm vault property. */
private val defaultWasmVault = WasmPlatformVault()

/**
 * Returns the default [WasmPlatformVault] instance for WebAssembly browsers.
 *
 * @return Active [PlatformVaultProvider].
 */
actual fun getPlatformVault(): PlatformVaultProvider = defaultWasmVault
