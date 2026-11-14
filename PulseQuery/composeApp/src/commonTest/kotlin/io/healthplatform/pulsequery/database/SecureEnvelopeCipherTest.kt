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

        // Empty master key rejected on both encrypt and decrypt
        assertTrue(SecureEnvelopeCipher.encrypt(ByteArray(0), "k", "v").isFailure)
        assertTrue(SecureEnvelopeCipher.decrypt(ByteArray(0), "k", envelope).isFailure)

        // Missing enc:v1: prefix
        assertTrue(SecureEnvelopeCipher.decrypt(key, "auth_token", "plaintext").isFailure)

        // Malformed segment count
        assertTrue(SecureEnvelopeCipher.decrypt(key, "auth_token", "enc:v1:onlytwo.parts").isFailure)

        // Invalid base64 in each segment
        assertTrue(SecureEnvelopeCipher.decrypt(key, "auth_token", "enc:v1:!!!.YWJj.YWJj").isFailure)
        assertTrue(SecureEnvelopeCipher.decrypt(key, "auth_token", "enc:v1:YWJj.!!!.YWJj").isFailure)
        assertTrue(SecureEnvelopeCipher.decrypt(key, "auth_token", "enc:v1:YWJj.YWJj.!!!").isFailure)

        // Context mismatch / tampered tag rejected in constant time
        assertTrue(SecureEnvelopeCipher.decrypt(key, "wrong_context", envelope).isFailure)
        assertFalse(SecureEnvelopeCipher.constantTimeEquals(byteArrayOf(1, 2), byteArrayOf(1)))
        assertFalse(SecureEnvelopeCipher.constantTimeEquals(byteArrayOf(1, 2), byteArrayOf(1, 3)))
        assertTrue(SecureEnvelopeCipher.constantTimeEquals(byteArrayOf(1, 2), byteArrayOf(1, 2)))
    }

    /**
     * Verifies [getPlatformVault], [KeyValueStorage], and [WidgetCacheStorage] encrypt values and
     * handle failing vaults or legacy unencrypted rows gracefully.
     */
    @Test
    fun testPlatformVaultAndStorageEncryptionBranches() {
        val vault = getPlatformVault()
        val masterKey = vault.getOrCreateMasterKeyResult()
        assertTrue(masterKey.isSuccess)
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
