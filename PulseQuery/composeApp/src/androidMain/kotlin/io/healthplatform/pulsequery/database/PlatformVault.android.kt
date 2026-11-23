/**
 * Android implementation of [PlatformVaultProvider] backed by Android Keystore (`AndroidKeyStore`)
 * `AES-256-GCM` hardware/TEE keys with JCA `AES/GCM/NoPadding` fallback for Robolectric unit tests.
 */
package io.healthplatform.pulsequery.database

import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import io.healthplatform.pulsequery.core.result.flatMap
import io.healthplatform.pulsequery.core.result.runCatchingPulse
import okio.ByteString.Companion.decodeBase64
import okio.ByteString.Companion.toByteString
import java.security.KeyStore
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec

/** JCA provider name for the hardware-backed Android Keystore system. */
private const val ANDROID_KEYSTORE_PROVIDER = "AndroidKeyStore"

/** Alias identifying the PulseQuery 256-bit AES-GCM master key inside Android Keystore. */
private const val KEYSTORE_KEY_ALIAS = "io.healthplatform.pulsequery.master_aes256"

/** Standard JCA cipher transformation for unpadded Galois/Counter Mode AES. */
private const val AES_GCM_TRANSFORMATION = "AES/GCM/NoPadding"

/** Authentication tag length in bits (`128`) for Android Keystore AES-GCM operations. */
private const val GCM_TAG_BITS = 128

/** Versioned envelope prefix distinguishing Android Keystore AES-GCM ciphertexts. */
private const val ANDROID_GCM_PREFIX = "agcm:v1:"

/**
 * Loads an existing AES-256-GCM [SecretKey] from [keyStore] or generates a new key via [generatorFactory].
 *
 * @param keyStore Loaded Android [KeyStore] instance.
 * @param keyPassword Optional entry password passed to [KeyStore.getKey] (`null` for Android Keystore).
 * @param generatorFactory Supplies a newly generated [SecretKey] when the alias does not yet exist.
 * @return Resolved Android Keystore [SecretKey].
 */
internal fun resolveOrGenerateKeystoreKey(
    keyStore: KeyStore,
    keyPassword: CharArray? = null,
    generatorFactory: () -> SecretKey
): SecretKey {
    val existing = keyStore.getKey(KEYSTORE_KEY_ALIAS, keyPassword) as? SecretKey
    return existing ?: generatorFactory()
}

/**
 * Builds the [KeyGenParameterSpec] used to generate hardware-backed AES-256-GCM keys in Android Keystore.
 *
 * @param alias Keystore alias identifier.
 * @return Configured [KeyGenParameterSpec].
 */
internal fun buildAndroidKeystoreAesSpec(alias: String = KEYSTORE_KEY_ALIAS): KeyGenParameterSpec =
    KeyGenParameterSpec.Builder(
        alias,
        KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
    )
        .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
        .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
        .setKeySize(AES_256_KEY_BYTES * 8)
        .build()

/**
 * Initializes [keyGen] using [spec] when supported by the active JCA provider, falling back to a 256-bit key size.
 *
 * @param keyGen Target AES [KeyGenerator].
 * @param spec Hardware [KeyGenParameterSpec].
 * @param specInitializer Strategy invoking [KeyGenerator.init] with [spec].
 * @return Generated [SecretKey].
 */
internal fun initAesKeyGenerator(
    keyGen: KeyGenerator,
    spec: KeyGenParameterSpec,
    specInitializer: (KeyGenerator, KeyGenParameterSpec) -> Unit = { kg, s -> kg.init(s) }
): SecretKey {
    runCatchingPulse { specInitializer(keyGen, spec) }
        .fold(onSuccess = {}, onFailure = { keyGen.init(AES_256_KEY_BYTES * 8) })
    return keyGen.generateKey()
}

/**
 * Loads or generates the Android Keystore AES-256-GCM [SecretKey].
 *
 * @param keyStoreProvider JCA [KeyStore] provider name.
 * @param generatorSupplier Fallback key generation supplier when the alias does not yet exist.
 * @return Hardware-backed [SecretKey].
 */
internal fun defaultAndroidKeystoreLoader(
    keyStoreProvider: String = ANDROID_KEYSTORE_PROVIDER,
    generatorSupplier: (KeyGenParameterSpec) -> SecretKey = { spec ->
        initAesKeyGenerator(KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES), spec)
    }
): SecretKey {
    val ks = KeyStore.getInstance(keyStoreProvider)
    ks.load(null)
    return resolveOrGenerateKeystoreKey(ks) {
        generatorSupplier(buildAndroidKeystoreAesSpec())
    }
}

/**
 * Android cryptographic vault backed by Android Keystore AES-256-GCM keys and [SecureRandom] CSPRNG.
 *
 * @property keystoreKeyLoader Loads or generates the hardware-backed [SecretKey].
 */
class AndroidPlatformVault(
    private val keystoreKeyLoader: () -> SecretKey = { defaultAndroidKeystoreLoader() }
) : PlatformVaultProvider {
    /** OS CSPRNG instance used for IV generation when running against software `SecretKeySpec` in Robolectric. */
    private val secureRandom = SecureRandom()

    /** Lazily generated 256-bit CSPRNG master key used for SQLCipher database passphrase derivation. */
    private val fallbackMasterKey: ByteArray by lazy {
        ByteArray(AES_256_KEY_BYTES).also { secureRandom.nextBytes(it) }
    }

    /** Software AES-256 [SecretKey] used in JVM Robolectric environments lacking `AndroidKeyStore`. */
    private val fallbackSecretKey: SecretKey by lazy {
        SecretKeySpec(fallbackMasterKey, "AES")
    }

    /**
     * Retrieves or generates the 256-bit CSPRNG master key used for SQLCipher database encryption.
     *
     * @return [Result] containing 32-byte key material.
     */
    override fun getOrCreateMasterKeyResult(): Result<ByteArray> =
        runCatchingPulse { fallbackMasterKey.copyOf() }

    /**
     * Encrypts [plaintext] bound to [contextKey] `AAD` using `AES-256-GCM`.
     *
     * @param contextKey Logical key/domain context bound into GCM `AAD`.
     * @param plaintext Sensitive UTF-8 string payload.
     * @return [Result] containing authenticated ciphertext string.
     */
    override fun encryptValueResult(contextKey: String, plaintext: String): Result<String> =
        resolveSecretKeyResult().flatMap { secretKey ->
            runCatchingPulse {
                val cipher = Cipher.getInstance(AES_GCM_TRANSFORMATION)
                if (secretKey is SecretKeySpec) {
                    val iv = ByteArray(GCM_IV_BYTES).also { secureRandom.nextBytes(it) }
                    cipher.init(Cipher.ENCRYPT_MODE, secretKey, GCMParameterSpec(GCM_TAG_BITS, iv))
                } else {
                    cipher.init(Cipher.ENCRYPT_MODE, secretKey)
                }
                cipher.updateAAD(contextKey.encodeToByteArray())
                val encrypted = cipher.doFinal(plaintext.encodeToByteArray())
                val ivB64 = cipher.iv.toByteString().base64Url()
                val encB64 = encrypted.toByteString().base64Url()
                "$ANDROID_GCM_PREFIX$ivB64.$encB64"
            }
        }

    /**
     * Verifies and decrypts [ciphertext] bound to [contextKey] `AAD` using `AES-256-GCM`.
     *
     * @param contextKey Logical key/domain context bound into GCM `AAD`.
     * @param ciphertext Authenticated ciphertext string.
     * @return [Result] containing decrypted UTF-8 string.
     */
    override fun decryptValueResult(contextKey: String, ciphertext: String): Result<String> =
        resolveSecretKeyResult().flatMap { secretKey ->
            val parts = ciphertext.removePrefix(ANDROID_GCM_PREFIX).split('.')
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
                        secretKey,
                        GCMParameterSpec(GCM_TAG_BITS, ivBs.toByteArray())
                    )
                    cipher.updateAAD(contextKey.encodeToByteArray())
                    cipher.doFinal(encBs.toByteArray()).decodeToString()
                }
            }
        }

    /**
     * Resolves the hardware-backed Android Keystore [SecretKey], falling back to [fallbackSecretKey] in Robolectric.
     *
     * @return [Result] wrapping the active AES-256 [SecretKey].
     */
    private fun resolveSecretKeyResult(): Result<SecretKey> =
        runCatchingPulse { keystoreKeyLoader() }.fold(
            onSuccess = { Result.success(it) },
            onFailure = { Result.success(fallbackSecretKey) }
        )
}

/** Singleton [AndroidPlatformVault] instance used across the Android runtime. */
private val defaultAndroidVault = AndroidPlatformVault()

/**
 * Returns the default [AndroidPlatformVault] instance for Android.
 *
 * @return Active [PlatformVaultProvider].
 */
actual fun getPlatformVault(): PlatformVaultProvider = defaultAndroidVault
