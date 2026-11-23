/**
 * Cross-platform cryptographic vault abstraction (`PlatformVaultProvider`, `MasterKeyBackingStore`,
 * `PersistedMasterKeyVault`, and `getPlatformVault()`) backed by platform-native secure enclaves
 * and NIST SP 800-38D `AES-256-GCM`.
 */
package io.healthplatform.pulsequery.database

import io.healthplatform.pulsequery.core.result.flatMap

/** Shared `sessionStorage` key identifier storing Base64URL-encoded 256-bit tab vault keys on Web targets. */
internal const val WEB_SESSION_MASTER_KEY_SLOT = "io.healthplatform.pulsequery.vault.master_key_v1"

/**
 * Contract for platform-native cryptographic vaults providing `Result`-based encryption,
 * decryption, and SQLCipher / SQLite database passphrase management without throwing exceptions.
 */
interface PlatformVaultProvider {
    /**
     * Retrieves or generates the 256-bit platform-protected master key for database and token encryption.
     *
     * @return [Result] containing the 32-byte master key.
     */
    fun getOrCreateMasterKeyResult(): Result<ByteArray>

    /**
     * Encrypts [plaintext] bound to [contextKey] using platform-native authenticated `AES-256-GCM` encryption.
     *
     * @param contextKey Logical key/domain context identifier bound into `AAD`.
     * @param plaintext Sensitive plaintext string (e.g., JWT token or cached clinical JSON).
     * @return [Result] containing authenticated ciphertext string.
     */
    fun encryptValueResult(contextKey: String, plaintext: String): Result<String>

    /**
     * Verifies and decrypts [ciphertext] bound to [contextKey] `AAD`.
     *
     * @param contextKey Logical key/domain context identifier bound into `AAD`.
     * @param ciphertext Authenticated ciphertext string previously produced by [encryptValueResult].
     * @return [Result] containing decrypted plaintext string.
     */
    fun decryptValueResult(contextKey: String, ciphertext: String): Result<String>
}

/**
 * Pluggable persistence adapter storing and retrieving the 256-bit vault master key across app restarts or reloads.
 */
interface MasterKeyBackingStore {
    /**
     * Reads an existing persisted master key if present, returning `Result.success(null)` when not yet initialized.
     *
     * @return [Result] wrapping the persisted key bytes, `null` when absent, or a storage read failure.
     */
    fun readMasterKeyResult(): Result<ByteArray?>

    /**
     * Persists a newly generated 32-byte [keyBytes] master key into the platform backing store.
     *
     * @param keyBytes Newly generated 256-bit CSPRNG master key.
     * @return [Result] containing [Unit] when durable persistence succeeds, or a storage write failure.
     */
    fun writeMasterKeyResult(keyBytes: ByteArray): Result<Unit>
}

/**
 * Composable [PlatformVaultProvider] coordinating reload-safe master key persistence via [MasterKeyBackingStore],
 * OS CSPRNG key generation via [secureRandomBytesResult], and `AES-256-GCM` envelope encryption via [SecureEnvelopeCipher].
 *
 * Propagates all read, CSPRNG, and write failures as [Result] errors without caching unpersisted ephemeral keys.
 *
 * @property backingStore Underlying platform key persistence store (e.g., Apple Keychain or browser `sessionStorage`).
 * @property randomBytesProvider CSPRNG byte generator defaulting to [secureRandomBytesResult].
 */
class PersistedMasterKeyVault(
    private val backingStore: MasterKeyBackingStore,
    private val randomBytesProvider: (Int) -> Result<ByteArray> = ::secureRandomBytesResult
) : PlatformVaultProvider {
    /** In-memory cache of the verified 32-byte master key once loaded or persisted. */
    private var cachedMasterKey: ByteArray? = null

    /**
     * Loads the existing 256-bit master key from [backingStore] or generates and persists a fresh CSPRNG key.
     *
     * @return [Result] containing a defensive copy of the 32-byte master key.
     */
    override fun getOrCreateMasterKeyResult(): Result<ByteArray> {
        cachedMasterKey?.let { return Result.success(it.copyOf()) }
        return backingStore.readMasterKeyResult().flatMap { existing ->
            if (existing != null && existing.size == AES_256_KEY_BYTES) {
                cachedMasterKey = existing.copyOf()
                Result.success(existing.copyOf())
            } else {
                randomBytesProvider(AES_256_KEY_BYTES).flatMap { generated ->
                    backingStore.writeMasterKeyResult(generated).map {
                        cachedMasterKey = generated.copyOf()
                        generated.copyOf()
                    }
                }
            }
        }
    }

    /**
     * Encrypts [plaintext] bound to [contextKey] `AAD` using `AES-256-GCM` [SecureEnvelopeCipher].
     *
     * @param contextKey Logical key/domain context bound into `AAD`.
     * @param plaintext Sensitive UTF-8 string value.
     * @return [Result] containing authenticated `enc:v1:` ciphertext string.
     */
    override fun encryptValueResult(contextKey: String, plaintext: String): Result<String> =
        getOrCreateMasterKeyResult().flatMap { key ->
            SecureEnvelopeCipher.encrypt(key, contextKey, plaintext)
        }

    /**
     * Verifies and decrypts [ciphertext] bound to [contextKey] `AAD` using `AES-256-GCM` [SecureEnvelopeCipher].
     *
     * @param contextKey Logical key/domain context bound into `AAD`.
     * @param ciphertext Authenticated `enc:v1:` ciphertext string.
     * @return [Result] containing decrypted UTF-8 plaintext string.
     */
    override fun decryptValueResult(contextKey: String, ciphertext: String): Result<String> =
        getOrCreateMasterKeyResult().flatMap { key ->
            SecureEnvelopeCipher.decrypt(key, contextKey, ciphertext)
        }
}

/**
 * Returns the singleton [PlatformVaultProvider] for the active compilation target.
 *
 * @return Active [PlatformVaultProvider].
 */
expect fun getPlatformVault(): PlatformVaultProvider
