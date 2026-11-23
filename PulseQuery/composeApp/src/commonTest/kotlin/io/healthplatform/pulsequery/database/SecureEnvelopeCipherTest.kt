/**
 * Unit tests for [SecureEnvelopeCipher], [getPlatformVault], and encrypted at-rest storage in
 * [KeyValueStorage] and [WidgetCacheStorage].
 */
package io.healthplatform.pulsequery.database

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * Verifies authenticated envelope encryption, tamper rejection, empty-key/malformed-envelope handling,
 * and cross-platform [getPlatformVault] + [KeyValueStorage] + [WidgetCacheStorage] round-trips.
 */
class SecureEnvelopeCipherTest {

    /**
     * Verifies [SecureEnvelopeCipher] multi-block encryption, decryption, and all error/tamper branches.
     */
    @Test
    fun testSecureEnvelopeCipherEncryptDecryptAndTamperBranches() {
        val key = ByteArray(32) { (it + 1).toByte() }
        val longPlaintext = "jwt-clinical-payload-".repeat(8)

        val encRes = SecureEnvelopeCipher.encrypt(key, "auth_token", longPlaintext)
        assertTrue(encRes.isSuccess)
        val envelope = encRes.getOrNull().orEmpty()
        assertTrue(envelope.startsWith("enc:v1:"))
        assertNotEquals(longPlaintext, envelope)

        val decRes = SecureEnvelopeCipher.decrypt(key, "auth_token", envelope)
        assertTrue(decRes.isSuccess)
        assertEquals(longPlaintext, decRes.getOrNull())

        // Empty plaintext round-trip (0 keystream blocks)
        val emptyEnc = SecureEnvelopeCipher.encrypt(key, "empty", "").getOrNull().orEmpty()
        assertEquals("", SecureEnvelopeCipher.decrypt(key, "empty", emptyEnc).getOrNull())

        // Empty master key or invalid IV length rejected on encrypt/decrypt
        assertTrue(SecureEnvelopeCipher.encrypt(ByteArray(0), "k", "v").isFailure)
        assertTrue(SecureEnvelopeCipher.encryptWithIv(key, "k", "v", ByteArray(8)).isFailure)
        assertTrue(SecureEnvelopeCipher.encryptWithIv(ByteArray(16), "k", "v", ByteArray(12)).isFailure)
        assertTrue(SecureEnvelopeCipher.decrypt(ByteArray(0), "k", envelope).isFailure)

        // Missing enc:v1: prefix
        assertTrue(SecureEnvelopeCipher.decrypt(key, "auth_token", "plaintext").isFailure)

        // Malformed segment count
        assertTrue(SecureEnvelopeCipher.decrypt(key, "auth_token", "enc:v1:onlytwo.parts").isFailure)

        // Invalid base64 and invalid IV/tag byte lengths in each segment
        assertTrue(SecureEnvelopeCipher.decrypt(key, "auth_token", "enc:v1:!!!.YWJj.YWJj").isFailure)
        assertTrue(SecureEnvelopeCipher.decrypt(key, "auth_token", "enc:v1:YWJj.!!!.YWJj").isFailure)
        assertTrue(SecureEnvelopeCipher.decrypt(key, "auth_token", "enc:v1:YWJj.YWJj.!!!").isFailure)
        // Short 3-byte IV ("YWJj") vs valid 12-byte IV ("AAAAAAAAAAAAAAAA" -> 12 bytes) with invalid ciphertext or short tag
        assertTrue(SecureEnvelopeCipher.decrypt(key, "auth_token", "enc:v1:YWJj.YWJj.YWJj").isFailure)
        assertTrue(SecureEnvelopeCipher.decrypt(key, "auth_token", "enc:v1:AAAAAAAAAAAAAAAA.!!!.YWJj").isFailure)
        assertTrue(SecureEnvelopeCipher.decrypt(key, "auth_token", "enc:v1:AAAAAAAAAAAAAAAA.YWJj.YWJj").isFailure)

        // Official FIPS-197 Appendix C.3 AES-256 known-answer test vector
        val fipsKey = ByteArray(32) { it.toByte() }
        val fipsPlain = byteArrayOf(
            0x00, 0x11, 0x22, 0x33, 0x44, 0x55, 0x66, 0x77,
            0x88.toByte(), 0x99.toByte(), 0xAA.toByte(), 0xBB.toByte(),
            0xCC.toByte(), 0xDD.toByte(), 0xEE.toByte(), 0xFF.toByte()
        )
        val fipsExpected = byteArrayOf(
            0x8E.toByte(), 0xA2.toByte(), 0xB7.toByte(), 0xCA.toByte(),
            0x51, 0x67, 0x45, 0xBF.toByte(),
            0xEA.toByte(), 0xFC.toByte(), 0x49, 0x90.toByte(),
            0x4B, 0x49, 0x60, 0x89.toByte()
        )
        val fipsActual = Aes256BlockCipher.encryptBlock(Aes256BlockCipher.expandKey256(fipsKey), fipsPlain)
        assertTrue(fipsExpected.contentEquals(fipsActual))

        // OS CSPRNG validation branches (size < 0, size == 0, size == 32)
        assertTrue(secureRandomBytesResult(-1).isFailure)
        assertEquals(0, secureRandomBytesResult(0).getOrNull()?.size)
        val rndA = secureRandomBytesResult(32).getOrNull() ?: ByteArray(0)
        val rndB = secureRandomBytesResult(32).getOrNull() ?: ByteArray(0)
        assertEquals(32, rndA.size)
        assertFalse(rndA.contentEquals(rndB))

        // Context mismatch / tampered tag rejected in constant time
        assertTrue(SecureEnvelopeCipher.decrypt(key, "wrong_context", envelope).isFailure)
        assertFalse(SecureEnvelopeCipher.constantTimeEquals(byteArrayOf(1, 2), byteArrayOf(1)))
        assertFalse(SecureEnvelopeCipher.constantTimeEquals(byteArrayOf(1, 2), byteArrayOf(1, 3)))
        assertTrue(SecureEnvelopeCipher.constantTimeEquals(byteArrayOf(1, 2), byteArrayOf(1, 2)))
    }

    /**
     * Verifies [PersistedMasterKeyVault] cross-reload key recovery, invalid key-size regeneration,
     * and strict [Result] failure propagation without caching unpersisted keys.
     */
    @Test
    fun testPersistedMasterKeyVaultReloadAndFailurePropagation() {
        var persistedBytes: ByteArray? = null
        var failRead = false
        var failWrite = false
        val store = object : MasterKeyBackingStore {
            /** Reads stored test key bytes or returns a simulated failure. */
            override fun readMasterKeyResult(): Result<ByteArray?> =
                if (failRead) Result.failure(RuntimeException("keychain locked")) else Result.success(persistedBytes)

            /** Writes test key bytes or returns a simulated failure. */
            override fun writeMasterKeyResult(keyBytes: ByteArray): Result<Unit> =
                if (failWrite) {
                    Result.failure(RuntimeException("keychain write denied"))
                } else {
                    persistedBytes = keyBytes.copyOf()
                    Result.success(Unit)
                }
        }

        // 1. Write failure must propagate and MUST NOT cache ephemeral key in memory
        failWrite = true
        val vaultWriteFail = PersistedMasterKeyVault(store)
        assertTrue(vaultWriteFail.encryptValueResult("jwt", "secret").isFailure)

        // 2. Subsequent call after unlocking backing store generates, persists, and caches key
        failWrite = false
        val cipher = vaultWriteFail.encryptValueResult("jwt", "secret-reload").getOrNull().orEmpty()
        assertTrue(cipher.startsWith("enc:v1:"))
        assertEquals("secret-reload", vaultWriteFail.decryptValueResult("jwt", cipher).getOrNull())

        // 3. Reloading a brand-new PersistedMasterKeyVault instance over the same store recovers the key
        val reloadedVault = PersistedMasterKeyVault(store)
        assertEquals("secret-reload", reloadedVault.decryptValueResult("jwt", cipher).getOrNull())
        assertEquals(32, reloadedVault.getOrCreateMasterKeyResult().getOrNull()?.size)

        // 4. Short/corrupt stored key triggers fresh 32-byte key generation
        persistedBytes = ByteArray(8)
        val regeneratedVault = PersistedMasterKeyVault(store)
        assertEquals(32, regeneratedVault.getOrCreateMasterKeyResult().getOrNull()?.size)

        // 5. Read failure & CSPRNG failure propagate cleanly
        failRead = true
        assertTrue(PersistedMasterKeyVault(store).getOrCreateMasterKeyResult().isFailure)
        failRead = false
        persistedBytes = null
        val csprngFailVault = PersistedMasterKeyVault(store) { Result.failure(RuntimeException("entropy exhausted")) }
        assertTrue(csprngFailVault.getOrCreateMasterKeyResult().isFailure)
    }

    /**
     * Verifies [getPlatformVault], [KeyValueStorage], and [WidgetCacheStorage] encrypt values and
     * handle failing vaults or legacy unencrypted rows gracefully.
     */
    @Test
    fun testPlatformVaultAndStorageEncryptionBranches() {
        val vault = getPlatformVault()
        val masterKey = vault.getOrCreateMasterKeyResult()
        assertTrue(masterKey.isSuccess, "Vault masterKey failed: ${masterKey.exceptionOrNull()}")
        assertEquals(32, masterKey.getOrNull()?.size)
        assertEquals(32, vault.getOrCreateMasterKeyResult().getOrNull()?.size)

        val encrypted = vault.encryptValueResult("refresh_token", "rt-secret-999")
        assertTrue(encrypted.isSuccess)
        val cipherStr = encrypted.getOrNull().orEmpty()
        assertNotEquals("rt-secret-999", cipherStr)
        assertEquals("rt-secret-999", vault.decryptValueResult("refresh_token", cipherStr).getOrNull())
        assertTrue(vault.decryptValueResult("wrong_key", cipherStr).isFailure)
        assertTrue(vault.decryptValueResult("refresh_token", "corrupted").isFailure)
        assertTrue(vault.decryptValueResult("refresh_token", "enc:v1:!!!.!!!").isFailure)
        assertTrue(vault.decryptValueResult("refresh_token", "enc:v1:a.YWJj").isFailure)
        assertTrue(vault.decryptValueResult("refresh_token", "enc:v1:YWJj.a").isFailure)
        assertTrue(vault.decryptValueResult("refresh_token", "agcm:v1:!!!.!!!").isFailure)
        assertTrue(vault.decryptValueResult("refresh_token", "agcm:v1:a.YWJj").isFailure)
        assertTrue(vault.decryptValueResult("refresh_token", "agcm:v1:YWJj.a").isFailure)

        // In-memory KeyValueStorage & WidgetCacheStorage Result methods
        val kv = KeyValueStorage(null)
        assertTrue(kv.saveResult("jwt", "tok-1").isSuccess)
        assertEquals("tok-1", kv.getResult("jwt").getOrNull())
        assertTrue(kv.removeResult("jwt").isSuccess)
        assertNull(kv.getResult("jwt").getOrNull())

        val wc = WidgetCacheStorage(null)
        assertTrue(wc.cacheWidgetResult("w1", "d1", """{"beds":12}""", 42L).isSuccess)
        assertTrue(wc.cacheWidgetResult("w2", "d1", """{"beds":15}""").isSuccess)
        val cached = wc.getCachedWidgetsResult("d1").getOrNull().orEmpty()
        assertEquals(2, cached.size)
        assertEquals("""{"beds":12}""", cached.first { it.widget_id == "w1" }.data_json)
        assertTrue(wc.clearWidgetResult("w1").isSuccess)
        assertTrue(wc.clearDashboardWidgetsResult("d1").isSuccess)
        assertTrue(wc.getCachedWidgetsResult("d1").getOrNull().orEmpty().isEmpty())

        // Failing vault branches on cacheWidget and getCachedWidgets fallback
        val failingVault = object : PlatformVaultProvider {
            /** Test stub override implementation. */
            override fun getOrCreateMasterKeyResult(): Result<ByteArray> =
                Result.failure(RuntimeException("vault unavailable"))

            override fun encryptValueResult(contextKey: String, plaintext: String): Result<String> =
                Result.failure(RuntimeException("encrypt failed"))

            override fun decryptValueResult(contextKey: String, ciphertext: String): Result<String> =
                Result.failure(RuntimeException("decrypt failed"))
        }
        val wcFailing = WidgetCacheStorage(null, failingVault)
        wcFailing.cacheWidget("w-fail", "d1", "{}")
        assertTrue(wcFailing.getCachedWidgets("d1").isEmpty())

        // Encrypt succeeds while decrypt fails -> getCachedWidgets falls back to stored payload
        val decryptFailingVault = object : PlatformVaultProvider {
            override fun getOrCreateMasterKeyResult(): Result<ByteArray> = Result.success(ByteArray(32))

            override fun encryptValueResult(contextKey: String, plaintext: String): Result<String> =
                Result.success(plaintext)

            override fun decryptValueResult(contextKey: String, ciphertext: String): Result<String> =
                Result.failure(RuntimeException("legacy plaintext row"))
        }
        val wcLegacy = WidgetCacheStorage(null, decryptFailingVault)
        wcLegacy.cacheWidget("w-leg", "d1", """{"legacy":1}""", 10L)
        assertEquals("""{"legacy":1}""", wcLegacy.getCachedWidgets("d1").first().data_json)
    }
}
