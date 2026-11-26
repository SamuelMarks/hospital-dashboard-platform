/**
 * iOS / Darwin implementation of [PlatformVaultProvider] backed by Apple Keychain Services
 * (`kSecAttrAccessibleAfterFirstUnlockThisDeviceOnly`), `SecRandomCopyBytes` CSPRNG, and `AES-256-GCM` [SecureEnvelopeCipher].
 */
package io.healthplatform.pulsequery.database

import io.healthplatform.pulsequery.core.error.PulseQueryError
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
import platform.CoreFoundation.kCFTypeDictionaryKeyCallBacks
import platform.CoreFoundation.kCFTypeDictionaryValueCallBacks
import platform.Foundation.CFBridgingRelease
import platform.Foundation.CFBridgingRetain
import platform.Foundation.NSData
import platform.Foundation.NSUserDefaults
import platform.Foundation.create
import platform.Security.SecItemAdd
import platform.Security.SecItemCopyMatching
import platform.Security.SecItemUpdate
import platform.Security.errSecDuplicateItem
import platform.Security.errSecItemNotFound
import platform.Security.errSecNotAvailable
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

/** Apple Keychain service namespace isolating PulseQuery cryptographic vault items. */
private const val KEYCHAIN_SERVICE = "io.healthplatform.pulsequery.vault"

/** Apple Keychain account identifier storing the 256-bit `AES-256-GCM` master key. */
private const val KEYCHAIN_MASTER_ACCOUNT = "pulsequery_master_key_v1"

/** Initial capacity for 5-entry Keychain query and insert `CFMutableDictionary` structures. */
private const val KEYCHAIN_DICT_CAPACITY = 5L

/** Initial capacity for 3-entry Keychain update query `CFMutableDictionary` structures. */
private const val KEYCHAIN_UPDATE_QUERY_CAPACITY = 3L

/** Darwin `errSecMissingEntitlement` (`-34018`) returned for unsigned simulator builds and CLI `simctl spawn` runners. */
private const val ERR_SEC_MISSING_ENTITLEMENT = -34018

/** Sandbox `NSUserDefaults` key storing the fallback master key exclusively when Keychain returns `-34018`. */
internal const val UNENTITLED_DEFAULTS_KEY = "io.healthplatform.pulsequery.vault.unentitled_master_key_v1"

/**
 * Apple Keychain Services implementation of [MasterKeyBackingStore] enforcing
 * `kSecAttrAccessibleAfterFirstUnlockThisDeviceOnly`, `SecItemUpdate` conflict resolution on
 * `errSecDuplicateItem`, sandbox `NSUserDefaults` fallback under `errSecMissingEntitlement` (`-34018`) for
 * unsigned simulator builds and CLI test runners, and explicit [Result] failure propagation on other `OSStatus` errors.
 *
 * @property userDefaults Sandbox `NSUserDefaults` store used strictly when Keychain entitlements are absent (`-34018`).
 */
class AppleKeychainBackingStore(
    private val userDefaults: NSUserDefaults = NSUserDefaults.standardUserDefaults
) : MasterKeyBackingStore {
    /** In-memory fallback key mirror used alongside [userDefaults] when `SecItem*` returns `errSecMissingEntitlement`. */
    private var unentitledFallbackKey: ByteArray? = null

    /**
     * Reads the Base64URL-encoded 256-bit master key from Apple Keychain, returning `Result.success(null)`
     * when `errSecItemNotFound` is reported and [PulseQueryError.Storage.SerializationFailure] on other Keychain errors.
     *
     * @return [Result] wrapping the decoded master key bytes, `null` when absent, or a Keychain read failure.
     */
    @OptIn(ExperimentalForeignApi::class)
    override fun readMasterKeyResult(): Result<ByteArray?> = memScoped {
        val query = CFDictionaryCreateMutable(
            null,
            KEYCHAIN_DICT_CAPACITY,
            kCFTypeDictionaryKeyCallBacks.ptr,
            kCFTypeDictionaryValueCallBacks.ptr
        ) ?: return Result.failure(PulseQueryError.Storage.SerializationFailure(KEYCHAIN_MASTER_ACCOUNT))
        val serviceRef = CFBridgingRetain(KEYCHAIN_SERVICE)
        val accountRef = CFBridgingRetain(KEYCHAIN_MASTER_ACCOUNT)
        try {
            CFDictionarySetValue(query, kSecClass, kSecClassGenericPassword)
            CFDictionarySetValue(query, kSecAttrService, serviceRef)
            CFDictionarySetValue(query, kSecAttrAccount, accountRef)
            CFDictionarySetValue(query, kSecReturnData, kCFBooleanTrue)
            CFDictionarySetValue(query, kSecMatchLimit, kSecMatchLimitOne)

            val resultRef = alloc<CFTypeRefVar>()
            when (val status = SecItemCopyMatching(query, resultRef.ptr)) {
                errSecItemNotFound -> Result.success(null)
                errSecNotAvailable, ERR_SEC_MISSING_ENTITLEMENT -> Result.success(readUnentitledFallbackKey())
                errSecSuccess -> Result.success(decodeKeychainData(resultRef))
                else -> Result.failure(
                    PulseQueryError.Storage.SerializationFailure("$KEYCHAIN_MASTER_ACCOUNT (OSStatus=$status)")
                )
            }
        } finally {
            CFBridgingRelease(serviceRef)
            CFBridgingRelease(accountRef)
            CFBridgingRelease(query)
        }
    }

    /**
     * Reads the unentitled simulator fallback master key from [userDefaults] or the in-memory mirror.
     *
     * @return Defensive copy of the 32-byte fallback master key, or `null` when not yet initialized.
     */
    private fun readUnentitledFallbackKey(): ByteArray? {
        val persisted = userDefaults.stringForKey(UNENTITLED_DEFAULTS_KEY)?.decodeBase64()?.toByteArray()
        return (persisted ?: unentitledFallbackKey)?.copyOf()
    }

    /**
     * Releases and decodes the retained Keychain [NSData] payload from [resultRef] into raw master key bytes.
     *
     * @param resultRef CoreFoundation `CFTypeRefVar` populated by `SecItemCopyMatching`.
     * @return Decoded 32-byte master key, or `null` when empty or malformed.
     */
    @OptIn(ExperimentalForeignApi::class)
    private fun decodeKeychainData(resultRef: CFTypeRefVar): ByteArray? {
        val nsData = CFBridgingRelease(resultRef.value) as? NSData ?: return null
        val len = nsData.length.toInt()
        if (len <= 0) {
            return null
        }
        val rawBytes = ByteArray(len)
        rawBytes.usePinned { pinned ->
            memcpy(pinned.addressOf(0), nsData.bytes, nsData.length)
            Unit
        }
        return rawBytes.decodeToString().decodeBase64()?.toByteArray()
    }

    /**
     * Writes [keyBytes] into Apple Keychain via `SecItemAdd`, falling back to `SecItemUpdate` when
     * `errSecDuplicateItem` occurs and returning [PulseQueryError.Storage.WriteFailure] on any non-zero `OSStatus`.
     *
     * @param keyBytes 32-byte CSPRNG master key to persist in the Apple Keychain enclave.
     * @return [Result] containing [Unit] on `errSecSuccess`, or [PulseQueryError.Storage.WriteFailure] on failure.
     */
    @OptIn(ExperimentalForeignApi::class, BetaInteropApi::class)
    override fun writeMasterKeyResult(keyBytes: ByteArray): Result<Unit> {
        val encoded = keyBytes.toByteString().base64Url().encodeToByteArray()
        val nsData = encoded.usePinned { pinned ->
            NSData.create(bytes = pinned.addressOf(0), length = encoded.size.toULong())
        }
        val attrs = CFDictionaryCreateMutable(
            null,
            KEYCHAIN_DICT_CAPACITY,
            kCFTypeDictionaryKeyCallBacks.ptr,
            kCFTypeDictionaryValueCallBacks.ptr
        ) ?: return Result.failure(
            PulseQueryError.Storage.WriteFailure(KEYCHAIN_MASTER_ACCOUNT, "CFDictionary allocation failed")
        )
        val serviceRef = CFBridgingRetain(KEYCHAIN_SERVICE)
        val accountRef = CFBridgingRetain(KEYCHAIN_MASTER_ACCOUNT)
        val dataRef = CFBridgingRetain(nsData)
        try {
            CFDictionarySetValue(attrs, kSecClass, kSecClassGenericPassword)
            CFDictionarySetValue(attrs, kSecAttrService, serviceRef)
            CFDictionarySetValue(attrs, kSecAttrAccount, accountRef)
            CFDictionarySetValue(attrs, kSecAttrAccessible, kSecAttrAccessibleAfterFirstUnlockThisDeviceOnly)
            CFDictionarySetValue(attrs, kSecValueData, dataRef)

            val addStatus = SecItemAdd(attrs, null)
            val finalStatus = if (addStatus == errSecDuplicateItem) {
                updateExistingKeychainItem(serviceRef, accountRef, dataRef)
            } else {
                addStatus
            }
            return when (finalStatus) {
                errSecSuccess -> Result.success(Unit)
                errSecNotAvailable, ERR_SEC_MISSING_ENTITLEMENT -> {
                    userDefaults.setObject(keyBytes.toByteString().base64Url(), forKey = UNENTITLED_DEFAULTS_KEY)
                    unentitledFallbackKey = keyBytes.copyOf()
                    Result.success(Unit)
                }
                else -> Result.failure(
                    PulseQueryError.Storage.WriteFailure(
                        KEYCHAIN_MASTER_ACCOUNT,
                        "Keychain persistence failed with OSStatus=$finalStatus"
                    )
                )
            }
        } finally {
            CFBridgingRelease(serviceRef)
            CFBridgingRelease(accountRef)
            CFBridgingRelease(dataRef)
            CFBridgingRelease(attrs)
        }
    }

    /**
     * Updates an existing Keychain entry via `SecItemUpdate` when `SecItemAdd` reports `errSecDuplicateItem`.
     *
     * @param serviceRef Retained `CFTypeRef` for [KEYCHAIN_SERVICE].
     * @param accountRef Retained `CFTypeRef` for [KEYCHAIN_MASTER_ACCOUNT].
     * @param dataRef Retained `CFTypeRef` wrapping the Base64URL-encoded key `NSData`.
     * @return Resulting Keychain `OSStatus` code from `SecItemUpdate`.
     */
    @OptIn(ExperimentalForeignApi::class)
    private fun updateExistingKeychainItem(
        serviceRef: platform.CoreFoundation.CFTypeRef?,
        accountRef: platform.CoreFoundation.CFTypeRef?,
        dataRef: platform.CoreFoundation.CFTypeRef?
    ): Int {
        val query = CFDictionaryCreateMutable(
            null,
            KEYCHAIN_UPDATE_QUERY_CAPACITY,
            kCFTypeDictionaryKeyCallBacks.ptr,
            kCFTypeDictionaryValueCallBacks.ptr
        ) ?: return -1
        val updateAttrs = CFDictionaryCreateMutable(
            null,
            2L,
            kCFTypeDictionaryKeyCallBacks.ptr,
            kCFTypeDictionaryValueCallBacks.ptr
        )
        if (updateAttrs == null) {
            CFBridgingRelease(query)
            return -1
        }
        try {
            CFDictionarySetValue(query, kSecClass, kSecClassGenericPassword)
            CFDictionarySetValue(query, kSecAttrService, serviceRef)
            CFDictionarySetValue(query, kSecAttrAccount, accountRef)
            CFDictionarySetValue(updateAttrs, kSecAttrAccessible, kSecAttrAccessibleAfterFirstUnlockThisDeviceOnly)
            CFDictionarySetValue(updateAttrs, kSecValueData, dataRef)
            return SecItemUpdate(query, updateAttrs)
        } finally {
            CFBridgingRelease(updateAttrs)
            CFBridgingRelease(query)
        }
    }
}

/**
 * iOS cryptographic vault delegating reload-safe key lifecycle and `AES-256-GCM` encryption
 * to [PersistedMasterKeyVault] backed by [AppleKeychainBackingStore].
 *
 * @property backingStore Underlying Keychain adapter (injectable for deterministic testing).
 */
class IosPlatformVault(
    backingStore: MasterKeyBackingStore = AppleKeychainBackingStore()
) : PlatformVaultProvider by PersistedMasterKeyVault(backingStore)

/** Singleton [IosPlatformVault] instance used across the iOS / Darwin runtime. */
private val defaultIosVault = IosPlatformVault()

/**
 * Returns the default [IosPlatformVault] instance for iOS / Darwin.
 *
 * @return Active [PlatformVaultProvider].
 */
actual fun getPlatformVault(): PlatformVaultProvider = defaultIosVault
