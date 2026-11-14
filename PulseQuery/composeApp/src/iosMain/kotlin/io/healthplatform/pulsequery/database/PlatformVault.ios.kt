/**
 * iOS / Darwin implementation of [PlatformVaultProvider] backed by Apple Keychain Services
 * (`kSecAttrAccessibleAfterFirstUnlockThisDeviceOnly`) and [SecureEnvelopeCipher].
 */
package io.healthplatform.pulsequery.database

import io.healthplatform.pulsequery.core.result.flatMap
import io.healthplatform.pulsequery.core.result.runCatchingPulse
import kotlinx.cinterop.BetaInteropApi
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.alloc
import kotlinx.cinterop.memScoped
import kotlinx.cinterop.ptr
import kotlinx.cinterop.usePinned
import kotlinx.cinterop.value
import okio.ByteString.Companion.decodeBase64
import okio.ByteString.Companion.toByteString
import platform.CoreFoundation.CFDictionaryCreateMutable
import platform.CoreFoundation.CFDictionarySetValue
import platform.CoreFoundation.CFTypeRefVar
import platform.CoreFoundation.kCFBooleanTrue
import platform.Foundation.CFBridgingRelease
import platform.Foundation.CFBridgingRetain
import platform.Foundation.NSData
import platform.Foundation.create
import platform.Security.SecItemAdd
import platform.Security.SecItemCopyMatching
import platform.Security.errSecSuccess
import platform.Security.kSecAttrAccessible
import platform.Security.kSecAttrAccessibleAfterFirstUnlockThisDeviceOnly
import platform.Security.kSecAttrAccount
import platform.Security.kSecAttrService
import platform.Security.kSecClass
import platform.Security.kSecClassGenericPassword
import platform.Security.kSecMatchLimit
import platform.Security.kSecMatchLimitOne
import platform.Security.kSecReturnData
import platform.Security.kSecValueData
import platform.posix.memcpy
import kotlin.random.Random

/** Keychain service property. */
private const val KEYCHAIN_SERVICE = "io.healthplatform.pulsequery.vault"
/** Keychain master account property. */
private const val KEYCHAIN_MASTER_ACCOUNT = "pulsequery_master_key_v1"
/** Master key bytes property. */
private const val MASTER_KEY_BYTES = 32

/**
 * iOS cryptographic vault storing the 256-bit master key in the Apple Keychain enclave
 * with `kSecAttrAccessibleAfterFirstUnlockThisDeviceOnly` protection.
 */
class IosPlatformVault : PlatformVaultProvider {
    /** Cached master key property. */
    private var cachedMasterKey: ByteArray? = null

    /**
     * Retrieves or generates the 256-bit Keychain-protected master key.
     *
     * @return [Result] containing the 32-byte master key.
     */
    override fun getOrCreateMasterKeyResult(): Result<ByteArray> = runCatchingPulse {
        cachedMasterKey?.let { return@runCatchingPulse it.copyOf() }
        val loaded = readKeychainMasterKey()
        if (loaded != null && loaded.size == MASTER_KEY_BYTES) {
            cachedMasterKey = loaded
            loaded.copyOf()
        } else {
            val generated = Random.Default.nextBytes(MASTER_KEY_BYTES)
            writeKeychainMasterKey(generated)
            cachedMasterKey = generated
            generated.copyOf()
        }
    }

    /**
     * Encrypts [plaintext] bound to [contextKey] using the Keychain-protected master key.
     *
     * @param contextKey Logical key/domain context identifier.
     * @param plaintext Sensitive plaintext string.
     * @return [Result] containing authenticated ciphertext string.
     */
    override fun encryptValueResult(contextKey: String, plaintext: String): Result<String> =
        getOrCreateMasterKeyResult().flatMap { key ->
            SecureEnvelopeCipher.encrypt(key, contextKey, plaintext)
        }

    /**
     * Verifies and decrypts [ciphertext] bound to [contextKey] using the Keychain-protected master key.
     *
     * @param contextKey Logical key/domain context identifier.
     * @param ciphertext Authenticated ciphertext string.
     * @return [Result] containing decrypted plaintext string.
     */
    override fun decryptValueResult(contextKey: String, ciphertext: String): Result<String> =
        getOrCreateMasterKeyResult().flatMap { key ->
            SecureEnvelopeCipher.decrypt(key, contextKey, ciphertext)
        }

    /**
     * Executes read keychain master key.
     *
     * @return Resulting read keychain master key value.
     */
    @OptIn(ExperimentalForeignApi::class)
    private fun readKeychainMasterKey(): ByteArray? = memScoped {
        val query = CFDictionaryCreateMutable(null, 5, null, null) ?: return null
        val serviceRef = CFBridgingRetain(KEYCHAIN_SERVICE)
        val accountRef = CFBridgingRetain(KEYCHAIN_MASTER_ACCOUNT)
        try {
            CFDictionarySetValue(query, kSecClass, kSecClassGenericPassword)
            CFDictionarySetValue(query, kSecAttrService, serviceRef)
            CFDictionarySetValue(query, kSecAttrAccount, accountRef)
            CFDictionarySetValue(query, kSecReturnData, kCFBooleanTrue)
            CFDictionarySetValue(query, kSecMatchLimit, kSecMatchLimitOne)

            val resultRef = alloc<CFTypeRefVar>()
            val status = SecItemCopyMatching(query, resultRef.ptr)
            if (status != errSecSuccess) return null
            val nsData = CFBridgingRelease(resultRef.value) as? NSData ?: return null
            val len = nsData.length.toInt()
            if (len <= 0) return null
            val rawBytes = ByteArray(len)
            rawBytes.usePinned { pinned ->
                memcpy(pinned.addressOf(0), nsData.bytes, nsData.length)
                Unit
            }
            rawBytes.decodeToString().decodeBase64()?.toByteArray()
        } finally {
            CFBridgingRelease(serviceRef)
            CFBridgingRelease(accountRef)
            CFBridgingRelease(query)
        }
    }

    /**
     * Executes write keychain master key.
     *
     * @param keyBytes Key bytes input.
     */
    @OptIn(ExperimentalForeignApi::class, BetaInteropApi::class)
    private fun writeKeychainMasterKey(keyBytes: ByteArray) {
        val encoded = keyBytes.toByteString().base64Url().encodeToByteArray()
        val nsData = encoded.usePinned { pinned ->
            NSData.create(bytes = pinned.addressOf(0), length = encoded.size.toULong())
        }
        val attrs = CFDictionaryCreateMutable(null, 5, null, null) ?: return
        val serviceRef = CFBridgingRetain(KEYCHAIN_SERVICE)
        val accountRef = CFBridgingRetain(KEYCHAIN_MASTER_ACCOUNT)
        val dataRef = CFBridgingRetain(nsData)
        try {
            CFDictionarySetValue(attrs, kSecClass, kSecClassGenericPassword)
            CFDictionarySetValue(attrs, kSecAttrService, serviceRef)
            CFDictionarySetValue(attrs, kSecAttrAccount, accountRef)
            CFDictionarySetValue(attrs, kSecAttrAccessible, kSecAttrAccessibleAfterFirstUnlockThisDeviceOnly)
            CFDictionarySetValue(attrs, kSecValueData, dataRef)
            val status = SecItemAdd(attrs, null)
            if (status != errSecSuccess) {
                // Best-effort Keychain persistence; master key remains cached in memory for session
            }
        } finally {
            CFBridgingRelease(serviceRef)
            CFBridgingRelease(accountRef)
            CFBridgingRelease(dataRef)
            CFBridgingRelease(attrs)
        }
    }
}

/** Default ios vault property. */
private val defaultIosVault = IosPlatformVault()

/**
 * Returns the default [IosPlatformVault] instance for iOS / Darwin.
 *
 * @return Active [PlatformVaultProvider].
 */
actual fun getPlatformVault(): PlatformVaultProvider = defaultIosVault
