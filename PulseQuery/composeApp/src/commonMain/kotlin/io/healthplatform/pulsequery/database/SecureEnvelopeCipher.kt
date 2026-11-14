/**
 * Authenticated Encrypt-then-MAC (`HMAC-SHA256` + counter-mode keystream) envelope cipher
 * for protecting persisted JWT tokens and offline cached clinical widget payloads across KMP targets.
 */
package io.healthplatform.pulsequery.database

import io.healthplatform.pulsequery.core.error.PulseQueryError
import okio.ByteString
import okio.ByteString.Companion.decodeBase64
import okio.ByteString.Companion.encodeUtf8
import okio.ByteString.Companion.toByteString
import kotlin.random.Random

/** Envelope prefix property. */
private const val ENVELOPE_PREFIX = "enc:v1:"
/** Envelope parts count property. */
private const val ENVELOPE_PARTS_COUNT = 3
/** Nonce bytes property. */
private const val NONCE_BYTES = 16
/** Sha256 block bytes property. */
private const val SHA256_BLOCK_BYTES = 32
/** Int bytes property. */
private const val INT_BYTES = 4
/** Shift 24 property. */
private const val SHIFT_24 = 24
/** Shift 16 property. */
private const val SHIFT_16 = 16
/** Shift 8 property. */
private const val SHIFT_8 = 8
/** Byte mask property. */
private const val BYTE_MASK = 0xFF

/**
 * Provides authenticated symmetric encryption (`enc:v1:<nonce>.<ciphertext>.<mac>`) using
 * domain-separated `HMAC-SHA256` subkeys and constant-time tag verification without throwing exceptions.
 */
object SecureEnvelopeCipher {
    /**
     * Encrypts [plaintext] under [masterKey] and [contextKey] into an authenticated `enc:v1:` envelope.
     *
     * @param masterKey 256-bit (32-byte) master secret key.
     * @param contextKey Logical key/domain context bound into subkey derivation and MAC authentication.
     * @param plaintext UTF-8 string value to protect.
     * @param nonce Optional 16-byte random IV/nonce.
     * @return [Result] containing the `enc:v1:` authenticated ciphertext string.
     */
    fun encrypt(
        masterKey: ByteArray,
        contextKey: String,
        plaintext: String,
        nonce: ByteArray = Random.Default.nextBytes(NONCE_BYTES)
    ): Result<String> {
        if (masterKey.isEmpty()) {
            return Result.failure(PulseQueryError.Storage.WriteFailure(contextKey, "Empty master key"))
        }
        val masterByteString = masterKey.toByteString()
        val encKey = "pq-enc:$contextKey".encodeUtf8().hmacSha256(masterByteString)
        val macKey = "pq-mac:$contextKey".encodeUtf8().hmacSha256(masterByteString)

        val plainBytes = plaintext.encodeToByteArray()
        val cipherBytes = xorKeystream(encKey, nonce, plainBytes)

        val nonceB64 = nonce.toByteString().base64Url()
        val cipherB64 = cipherBytes.toByteString().base64Url()
        val macInput = "$ENVELOPE_PREFIX$contextKey:$nonceB64.$cipherB64".encodeUtf8()
        val tagB64 = macInput.hmacSha256(macKey).base64Url()
        return Result.success("$ENVELOPE_PREFIX$nonceB64.$cipherB64.$tagB64")
    }

    /**
     * Verifies and decrypts an `enc:v1:` [envelope] under [masterKey] and [contextKey] in constant time.
     *
     * @param masterKey 256-bit (32-byte) master secret key.
     * @param contextKey Logical key/domain context bound into subkey derivation and MAC authentication.
     * @param envelope Authenticated `enc:v1:` ciphertext string.
     * @return [Result] containing decrypted UTF-8 plaintext or [PulseQueryError.Storage.ReadFailure].
     */
    fun decrypt(
        masterKey: ByteArray,
        contextKey: String,
        envelope: String
    ): Result<String> {
        if (masterKey.isEmpty() || !envelope.startsWith(ENVELOPE_PREFIX)) {
            return Result.failure(
                PulseQueryError.Storage.SerializationFailure(contextKey)
            )
        }
        val parts = envelope.removePrefix(ENVELOPE_PREFIX).split('.')
        if (parts.size != ENVELOPE_PARTS_COUNT) {
            return Result.failure(PulseQueryError.Storage.SerializationFailure(contextKey))
        }
        val nonceBs = parts[0].decodeBase64()
        val cipherBs = parts[1].decodeBase64()
        val providedTagBs = parts[2].decodeBase64()
        if (nonceBs == null || cipherBs == null || providedTagBs == null) {
            return Result.failure(PulseQueryError.Storage.SerializationFailure(contextKey))
        }

        val masterByteString = masterKey.toByteString()
        val encKey = "pq-enc:$contextKey".encodeUtf8().hmacSha256(masterByteString)
        val macKey = "pq-mac:$contextKey".encodeUtf8().hmacSha256(masterByteString)

        val macInput = "$ENVELOPE_PREFIX$contextKey:${parts[0]}.${parts[1]}".encodeUtf8()
        val expectedTag = macInput.hmacSha256(macKey).toByteArray()
        if (!constantTimeEquals(expectedTag, providedTagBs.toByteArray())) {
            return Result.failure(PulseQueryError.Storage.SerializationFailure(contextKey))
        }

        val plainBytes = xorKeystream(encKey, nonceBs.toByteArray(), cipherBs.toByteArray())
        return Result.success(plainBytes.decodeToString())
    }

    /**
     * Executes xor keystream.
     *
     * @param encKey Enc key input.
     * @param nonce Nonce input.
     * @param input Input input.
     * @return Resulting xor keystream value.
     */
    private fun xorKeystream(encKey: ByteString, nonce: ByteArray, input: ByteArray): ByteArray {
        val out = ByteArray(input.size)
        var offset = 0
        var blockCounter = 0
        while (offset < input.size) {
            val blockInput = ByteArray(nonce.size + INT_BYTES)
            nonce.copyInto(blockInput, 0)
            blockInput[nonce.size] = ((blockCounter ushr SHIFT_24) and BYTE_MASK).toByte()
            blockInput[nonce.size + 1] = ((blockCounter ushr SHIFT_16) and BYTE_MASK).toByte()
            blockInput[nonce.size + 2] = ((blockCounter ushr SHIFT_8) and BYTE_MASK).toByte()
            blockInput[nonce.size + 3] = (blockCounter and BYTE_MASK).toByte()

            val streamBlock = blockInput.toByteString().hmacSha256(encKey).toByteArray()
            val chunkLen = minOf(SHA256_BLOCK_BYTES, input.size - offset)
            for (i in 0 until chunkLen) {
                out[offset + i] = (input[offset + i].toInt() xor streamBlock[i].toInt()).toByte()
            }
            offset += chunkLen
            blockCounter++
        }
        return out
    }

    /**
     * Executes constant time equals.
     *
     * @param a A input.
     * @param b B input.
     * @return Resulting constant time equals value.
     */
    internal fun constantTimeEquals(a: ByteArray, b: ByteArray): Boolean {
        if (a.size != b.size) return false
        var diff = 0
        for (i in a.indices) {
            diff = diff or (a[i].toInt() xor b[i].toInt())
        }
        return diff == 0
    }
}
