/**
 * JVM / Desktop implementation of [PlatformVaultProvider] using JCA `AES/GCM/NoPadding`
 * (256-bit key, 96-bit `SecureRandom` IV, 128-bit authentication tag) backed by OS user preferences.
 */
package io.healthplatform.pulsequery.database

import io.healthplatform.pulsequery.core.result.flatMap
import io.healthplatform.pulsequery.core.result.runCatchingPulse
import okio.ByteString.Companion.decodeBase64
import okio.ByteString.Companion.toByteString
import java.security.SecureRandom
import java.util.prefs.Preferences
import javax.crypto.Cipher
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec

/** Java `Preferences` node path isolating PulseQuery desktop vault configuration. */
private const val PREF_NODE_PATH = "io/healthplatform/pulsequery/vault"

/** Preference key storing the Base64URL-encoded 256-bit AES-GCM master key. */
private const val PREF_MASTER_KEY_NAME = "master_key_aes256_v1"

/** Standard JCA cipher transformation for unpadded Galois/Counter Mode AES. */
private const val AES_GCM_TRANSFORMATION = "AES/GCM/NoPadding"

/** Authentication tag length in bits (`128`) for Desktop JVM AES-GCM operations. */
private const val GCM_TAG_BITS = 128

/** Versioned envelope prefix distinguishing Desktop JVM JCA AES-GCM ciphertexts. */
private const val JVM_GCM_PREFIX = "jgcm:v1:"

/**
 * Desktop JVM cryptographic vault using OS user preferences and JCA `AES-256-GCM` authenticated encryption.
 *
 * @property prefsProvider Supplies the OS user [Preferences] node storing the 256-bit key.
 */
class JvmPlatformVault(
    private val prefsProvider: () -> Preferences = { Preferences.userRoot().node(PREF_NODE_PATH) }
) : PlatformVaultProvider {
    /** Thread-safe OS CSPRNG instance used for key and 96-bit GCM IV generation. */
    private val secureRandom = SecureRandom()

    /** Volatile in-memory cache holding the resolved 32-byte master key. */
    @Volatile
    private var cachedMasterKey: ByteArray? = null

    /**
     * Retrieves or generates the 256-bit CSPRNG master key from the OS user preference store.
     *
     * @return [Result] containing a defensive copy of the 32-byte master key.
     */
    override fun getOrCreateMasterKeyResult(): Result<ByteArray> = runCatchingPulse {
        cachedMasterKey?.let { return@runCatchingPulse it.copyOf() }
        val loaded = runCatchingPulse {
            val prefs = prefsProvider()
            val existing = prefs.get(PREF_MASTER_KEY_NAME, null)?.decodeBase64()?.toByteArray()
            if (existing != null && existing.size == AES_256_KEY_BYTES) {
                existing
            } else {
                val fresh = ByteArray(AES_256_KEY_BYTES).also { secureRandom.nextBytes(it) }
                prefs.put(PREF_MASTER_KEY_NAME, fresh.toByteString().base64Url())
                prefs.flush()
                fresh
            }
        }.getOrElse {
            ByteArray(AES_256_KEY_BYTES).also { secureRandom.nextBytes(it) }
        }
        cachedMasterKey = loaded
        loaded.copyOf()
    }

    /**
     * Encrypts [plaintext] bound to [contextKey] `AAD` using JCA `AES-256-GCM`.
     *
     * @param contextKey Logical key/domain context bound into GCM `AAD`.
     * @param plaintext Sensitive UTF-8 string payload.
     * @return [Result] containing authenticated ciphertext string.
     */
    override fun encryptValueResult(contextKey: String, plaintext: String): Result<String> =
        getOrCreateMasterKeyResult().flatMap { keyBytes ->
            runCatchingPulse {
                val iv = ByteArray(GCM_IV_BYTES).also { secureRandom.nextBytes(it) }
                val cipher = Cipher.getInstance(AES_GCM_TRANSFORMATION)
                cipher.init(Cipher.ENCRYPT_MODE, SecretKeySpec(keyBytes, "AES"), GCMParameterSpec(GCM_TAG_BITS, iv))
                cipher.updateAAD(contextKey.encodeToByteArray())
                val enc = cipher.doFinal(plaintext.encodeToByteArray())
                "$JVM_GCM_PREFIX${iv.toByteString().base64Url()}.${enc.toByteString().base64Url()}"
            }
        }

    /**
     * Verifies and decrypts [ciphertext] bound to [contextKey] `AAD` using JCA `AES-256-GCM`.
     *
     * @param contextKey Logical key/domain context bound into GCM `AAD`.
     * @param ciphertext Authenticated ciphertext string.
     * @return [Result] containing decrypted UTF-8 string.
     */
    override fun decryptValueResult(contextKey: String, ciphertext: String): Result<String> =
        getOrCreateMasterKeyResult().flatMap { keyBytes ->
            val parts = if (ciphertext.startsWith(JVM_GCM_PREFIX)) {
                ciphertext.removePrefix(JVM_GCM_PREFIX).split('.')
            } else {
                emptyList()
            }
            val ivBs = if (parts.size == 2) parts[0].decodeBase64() else null
            val encBs = if (parts.size == 2) parts[1].decodeBase64() else null
            if (ivBs == null || encBs == null) {
                Result.failure(
                    io.healthplatform.pulsequery.core.error.PulseQueryError.Storage.SerializationFailure(contextKey)
                )
            } else {
                runCatchingPulse {
                    val cipher = Cipher.getInstance(AES_GCM_TRANSFORMATION)
                    cipher.init(
                        Cipher.DECRYPT_MODE,
                        SecretKeySpec(keyBytes, "AES"),
                        GCMParameterSpec(GCM_TAG_BITS, ivBs.toByteArray())
                    )
                    cipher.updateAAD(contextKey.encodeToByteArray())
                    cipher.doFinal(encBs.toByteArray()).decodeToString()
                }
            }
        }
}

/** Singleton [JvmPlatformVault] instance used across the Desktop JVM runtime. */
private val defaultJvmVault = JvmPlatformVault()

/**
 * Returns the default [JvmPlatformVault] instance for the Desktop JVM runtime.
 *
 * @return Active [PlatformVaultProvider].
 */
actual fun getPlatformVault(): PlatformVaultProvider = defaultJvmVault
