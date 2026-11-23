/**
 * NIST SP 800-38D / RFC 5116 `AES-256-GCM` authenticated envelope cipher (`enc:v1:<iv>.<ciphertext>.<tag>`)
 * backed by [Aes256BlockCipher] and OS CSPRNG [secureRandomBytesResult] for protecting persisted
 * JWT tokens and offline clinical widget payloads across all Kotlin Multiplatform targets.
 */
package io.healthplatform.pulsequery.database

import io.healthplatform.pulsequery.core.error.PulseQueryError
import io.healthplatform.pulsequery.core.result.flatMap
import okio.ByteString.Companion.decodeBase64
import okio.ByteString.Companion.toByteString

/** Authenticated envelope version prefix (`enc:v1:<iv96>.<ciphertext>.<tag128>`). */
private const val ENVELOPE_PREFIX = "enc:v1:"

/** Number of dot-delimited Base64URL segments following [ENVELOPE_PREFIX]. */
private const val ENVELOPE_PARTS_COUNT = 3

/** Standard NIST SP 800-38D 96-bit (12-byte) GCM initialization vector length. */
internal const val GCM_IV_BYTES = 12

/** Standard 128-bit (16-byte) GCM authentication tag length. */
private const val GCM_TAG_BYTES = 16

/** Number of bits per byte (`8`). */
private const val BITS_PER_BYTE = 8

/** Number of bits in a 64-bit `ULong` register (`64`). */
private const val ULONG_BITS = 64

/** Highest bit shift index in a 64-bit `ULong` (`63`). */
private const val MAX_ULONG_SHIFT = 63

/** Byte index where the 32-bit big-endian counter begins inside a 16-byte GCM `J0` block. */
private const val CTR_OFFSET = 12

/** Last byte index (`15`) in a 16-byte AES/GCM block. */
private const val LAST_BLOCK_IDX = 15

/** Half-block offset (`8`) splitting a 16-byte block into high and low 64-bit `ULong` words. */
private const val HALF_BLOCK_BYTES = 8

/** Bit shift `8` for 32-bit counter packing. */
private const val SHIFT_8 = 8

/** Bit shift `16` for 32-bit counter packing. */
private const val SHIFT_16 = 16

/** Bit shift `24` for 32-bit counter packing. */
private const val SHIFT_24 = 24

/** Unsigned byte mask (`0xFF`). */
private const val BYTE_MASK = 0xFF

/** Unsigned byte mask as `ULong` (`0xFFUL`). */
private const val UBYTE_MASK = 0xFFUL

/** NIST SP 800-38D `GF(2^128)` reduction constant `R = 11100001 || 0^120` in MSB-first representation. */
private const val GHASH_R_HI = 0xE100000000000000UL

/**
 * Pair of 64-bit unsigned words representing a 128-bit big-endian `GF(2^128)` GHASH register.
 *
 * @property hi Upper 64 bits (bytes `0..7` of the 16-byte GCM block).
 * @property lo Lower 64 bits (bytes `8..15` of the 16-byte GCM block).
 */
private data class GhashBlock128(
    val hi: ULong,
    val lo: ULong
)

/**
 * Decoded raw binary components of an `enc:v1:<iv>.<ciphertext>.<tag>` `AES-256-GCM` envelope.
 *
 * @property iv 96-bit (12-byte) GCM initialization vector.
 * @property cipherBytes Raw encrypted payload bytes.
 * @property providedTag 128-bit (16-byte) authentication tag supplied in the envelope.
 */
private class DecodedGcmEnvelope(
    val iv: ByteArray,
    val cipherBytes: ByteArray,
    val providedTag: ByteArray
)

/**
 * Provides standard `AES-256-GCM` authenticated encryption (`enc:v1:<iv>.<ciphertext>.<tag>`)
 * with 96-bit OS CSPRNG nonces, context-bound Additional Authenticated Data (`AAD`), and
 * constant-time 128-bit GHASH authentication tag verification without throwing exceptions.
 */
object SecureEnvelopeCipher {
    /**
     * Encrypts [plaintext] under a 32-byte [masterKey] and [contextKey] `AAD` using `AES-256-GCM`
     * with a freshly generated 12-byte OS CSPRNG initialization vector from [secureRandomBytesResult].
     *
     * @param masterKey 256-bit (32-byte) AES secret key.
     * @param contextKey Logical key/domain context authenticated via GCM `AAD`.
     * @param plaintext UTF-8 string value to encrypt and authenticate.
     * @return [Result] containing the `enc:v1:` authenticated `AES-256-GCM` ciphertext string.
     */
    fun encrypt(
        masterKey: ByteArray,
        contextKey: String,
        plaintext: String
    ): Result<String> =
        secureRandomBytesResult(GCM_IV_BYTES).flatMap { iv ->
            encryptWithIv(masterKey, contextKey, plaintext, iv)
        }

    /**
     * Encrypts [plaintext] under a 32-byte [masterKey], [contextKey] `AAD`, and explicit 12-byte [iv]
     * using NIST SP 800-38D `AES-256-GCM`.
     *
     * @param masterKey 256-bit (32-byte) AES secret key.
     * @param contextKey Logical key/domain context authenticated via GCM `AAD`.
     * @param plaintext UTF-8 string value to encrypt and authenticate.
     * @param iv 96-bit (12-byte) initialization vector.
     * @return [Result] containing the `enc:v1:` authenticated `AES-256-GCM` ciphertext string.
     */
    fun encryptWithIv(
        masterKey: ByteArray,
        contextKey: String,
        plaintext: String,
        iv: ByteArray
    ): Result<String> {
        if (masterKey.size != AES_256_KEY_BYTES || iv.size != GCM_IV_BYTES) {
            return Result.failure(
                PulseQueryError.Storage.WriteFailure(
                    contextKey,
                    "AES-256-GCM requires a 32-byte key and 12-byte IV"
                )
            )
        }
        val roundKeys = Aes256BlockCipher.expandKey256(masterKey)
        val aadBytes = contextKey.encodeToByteArray()
        val plainBytes = plaintext.encodeToByteArray()

        val j0 = buildInitialCounterBlock(iv)
        val cipherBytes = applyGctr(roundKeys, incrementCounter32(j0), plainBytes)
        val tagBytes = computeGcmTag(roundKeys, j0, aadBytes, cipherBytes)

        val ivB64 = iv.toByteString().base64Url()
        val cipherB64 = cipherBytes.toByteString().base64Url()
        val tagB64 = tagBytes.toByteString().base64Url()
        return Result.success("$ENVELOPE_PREFIX$ivB64.$cipherB64.$tagB64")
    }

    /**
     * Verifies the 128-bit GCM authentication tag in constant time and decrypts an `enc:v1:` [envelope]
     * under [masterKey] and [contextKey] `AAD`.
     *
     * @param masterKey 256-bit (32-byte) AES secret key.
     * @param contextKey Logical key/domain context authenticated via GCM `AAD`.
     * @param envelope Authenticated `enc:v1:` ciphertext string.
     * @return [Result] containing decrypted UTF-8 plaintext or [PulseQueryError.Storage.SerializationFailure].
     */
    fun decrypt(
        masterKey: ByteArray,
        contextKey: String,
        envelope: String
    ): Result<String> {
        if (masterKey.size != AES_256_KEY_BYTES) {
            return Result.failure(PulseQueryError.Storage.SerializationFailure(contextKey))
        }
        return parseGcmEnvelopeResult(contextKey, envelope).flatMap { decoded ->
            val roundKeys = Aes256BlockCipher.expandKey256(masterKey)
            val j0 = buildInitialCounterBlock(decoded.iv)
            val expectedTag = computeGcmTag(roundKeys, j0, contextKey.encodeToByteArray(), decoded.cipherBytes)

            if (!constantTimeEquals(expectedTag, decoded.providedTag)) {
                Result.failure(PulseQueryError.Storage.SerializationFailure(contextKey))
            } else {
                val plainBytes = applyGctr(roundKeys, incrementCounter32(j0), decoded.cipherBytes)
                Result.success(plainBytes.decodeToString())
            }
        }
    }

    /**
     * Parses and validates the Base64URL segments and byte lengths of an `enc:v1:` [envelope].
     *
     * @param contextKey Logical domain key attached to serialization error diagnostics.
     * @param envelope Candidate `enc:v1:` ciphertext string.
     * @return [Result] wrapping the [DecodedGcmEnvelope] or [PulseQueryError.Storage.SerializationFailure].
     */
    private fun parseGcmEnvelopeResult(
        contextKey: String,
        envelope: String
    ): Result<DecodedGcmEnvelope> {
        val parts = if (envelope.startsWith(ENVELOPE_PREFIX)) {
            envelope.removePrefix(ENVELOPE_PREFIX).split('.')
        } else {
            emptyList()
        }
        if (parts.size != ENVELOPE_PARTS_COUNT) {
            return Result.failure(PulseQueryError.Storage.SerializationFailure(contextKey))
        }
        val ivBs = parts[0].decodeBase64()?.takeIf { it.size == GCM_IV_BYTES }
        val cipherBs = parts[1].decodeBase64()
        val tagBs = parts[2].decodeBase64()?.takeIf { it.size == GCM_TAG_BYTES }
        return if (ivBs != null && cipherBs != null && tagBs != null) {
            Result.success(DecodedGcmEnvelope(ivBs.toByteArray(), cipherBs.toByteArray(), tagBs.toByteArray()))
        } else {
            Result.failure(PulseQueryError.Storage.SerializationFailure(contextKey))
        }
    }

    /**
     * Compares two byte arrays [a] and [b] in constant time to prevent MAC timing side-channel leaks.
     *
     * @param a Expected authentication tag bytes.
     * @param b Candidate authentication tag bytes supplied by caller.
     * @return `true` if and only if [a] and [b] have identical length and byte contents.
     */
    internal fun constantTimeEquals(a: ByteArray, b: ByteArray): Boolean {
        if (a.size != b.size) return false
        var diff = 0
        for (i in a.indices) {
            diff = diff or (a[i].toInt() xor b[i].toInt())
        }
        return diff == 0
    }

    /**
     * Builds the 16-byte initial GCM counter block `J0 = IV || 0x00000001` for a 96-bit [iv].
     *
     * @param iv 12-byte initialization vector.
     * @return 16-byte initial counter block `J0`.
     */
    private fun buildInitialCounterBlock(iv: ByteArray): ByteArray {
        val j0 = ByteArray(AES_BLOCK_BYTES)
        iv.copyInto(j0, 0, 0, GCM_IV_BYTES)
        j0[LAST_BLOCK_IDX] = 1
        return j0
    }

    /**
     * Returns a copy of 16-byte [counterBlock] with its rightmost 32-bit big-endian integer incremented mod `2^32`.
     *
     * @param counterBlock Current 16-byte GCM counter block.
     * @return Next 16-byte GCM counter block (`inc_32(counterBlock)`).
     */
    private fun incrementCounter32(counterBlock: ByteArray): ByteArray {
        val next = counterBlock.copyOf()
        val ctr = ((next[CTR_OFFSET].toInt() and BYTE_MASK) shl SHIFT_24) or
            ((next[CTR_OFFSET + 1].toInt() and BYTE_MASK) shl SHIFT_16) or
            ((next[CTR_OFFSET + 2].toInt() and BYTE_MASK) shl SHIFT_8) or
            (next[CTR_OFFSET + 3].toInt() and BYTE_MASK)
        val incremented = ctr + 1
        next[CTR_OFFSET] = ((incremented ushr SHIFT_24) and BYTE_MASK).toByte()
        next[CTR_OFFSET + 1] = ((incremented ushr SHIFT_16) and BYTE_MASK).toByte()
        next[CTR_OFFSET + 2] = ((incremented ushr SHIFT_8) and BYTE_MASK).toByte()
        next[CTR_OFFSET + 3] = (incremented and BYTE_MASK).toByte()
        return next
    }

    /**
     * Applies NIST SP 800-38D `GCTR_K` counter-mode encryption/decryption to [input] starting at [initialCounter].
     *
     * @param roundKeys Expanded AES-256 key schedule.
     * @param initialCounter Initial 16-byte counter block (`inc_32(J0)`).
     * @param input Plaintext or ciphertext byte slice.
     * @return XORed output byte array of identical length.
     */
    private fun applyGctr(roundKeys: IntArray, initialCounter: ByteArray, input: ByteArray): ByteArray {
        val out = ByteArray(input.size)
        var counter = initialCounter
        var offset = 0
        while (offset < input.size) {
            val keystream = Aes256BlockCipher.encryptBlock(roundKeys, counter)
            val chunkLen = minOf(AES_BLOCK_BYTES, input.size - offset)
            for (i in 0 until chunkLen) {
                out[offset + i] = (input[offset + i].toInt() xor keystream[i].toInt()).toByte()
            }
            offset += chunkLen
            counter = incrementCounter32(counter)
        }
        return out
    }

    /**
     * Computes the 16-byte NIST SP 800-38D `AES-256-GCM` authentication tag `E_K(J0) xor GHASH_H(A, C)`.
     *
     * @param roundKeys Expanded AES-256 key schedule.
     * @param j0 16-byte initial counter block `J0`.
     * @param aadBytes Additional Authenticated Data (`AAD`) bytes.
     * @param cipherBytes Encrypted ciphertext bytes.
     * @return 16-byte (128-bit) GCM authentication tag.
     */
    private fun computeGcmTag(
        roundKeys: IntArray,
        j0: ByteArray,
        aadBytes: ByteArray,
        cipherBytes: ByteArray
    ): ByteArray {
        val hashSubkey = bytesToGhashBlock(Aes256BlockCipher.encryptBlock(roundKeys, ByteArray(AES_BLOCK_BYTES)))
        var acc = GhashBlock128(0UL, 0UL)
        acc = absorbGhashBytes(acc, hashSubkey, aadBytes)
        acc = absorbGhashBytes(acc, hashSubkey, cipherBytes)

        val aadBitLen = aadBytes.size.toULong() * BITS_PER_BYTE.toULong()
        val cipherBitLen = cipherBytes.size.toULong() * BITS_PER_BYTE.toULong()
        acc = ghashMultiply(
            GhashBlock128(acc.hi xor aadBitLen, acc.lo xor cipherBitLen),
            hashSubkey
        )

        val ghashBytes = ghashBlockToBytes(acc)
        val encryptedJ0 = Aes256BlockCipher.encryptBlock(roundKeys, j0)
        return ByteArray(GCM_TAG_BYTES) { i ->
            (encryptedJ0[i].toInt() xor ghashBytes[i].toInt()).toByte()
        }
    }

    /**
     * Absorbs arbitrary-length [data] (zero-padded to 16-byte multiples) into GHASH accumulator [acc].
     *
     * @param acc Current 128-bit GHASH state.
     * @param hashSubkey 128-bit AES-derived GHASH subkey `H`.
     * @param data Byte slice (`AAD` or ciphertext) to absorb.
     * @return Updated 128-bit GHASH state.
     */
    private fun absorbGhashBytes(
        acc: GhashBlock128,
        hashSubkey: GhashBlock128,
        data: ByteArray
    ): GhashBlock128 {
        var current = acc
        var offset = 0
        while (offset < data.size) {
            val padded = ByteArray(AES_BLOCK_BYTES)
            val chunkLen = minOf(AES_BLOCK_BYTES, data.size - offset)
            data.copyInto(padded, 0, offset, offset + chunkLen)
            val block = bytesToGhashBlock(padded)
            current = ghashMultiply(
                GhashBlock128(current.hi xor block.hi, current.lo xor block.lo),
                hashSubkey
            )
            offset += chunkLen
        }
        return current
    }

    /**
     * Multiplies 128-bit elements [x] and [h] in `GF(2^128)` per NIST SP 800-38D Algorithm 1
     * using branchless bit-masking for constant-time execution.
     *
     * @param x Left 128-bit `GF(2^128)` operand.
     * @param h Right 128-bit `GF(2^128)` operand (`H`).
     * @return 128-bit `GF(2^128)` product `x * h`.
     */
    private fun ghashMultiply(x: GhashBlock128, h: GhashBlock128): GhashBlock128 {
        var zHi = 0UL
        var zLo = 0UL
        var vHi = h.hi
        var vLo = h.lo

        for (bitIdx in 0 until ULONG_BITS) {
            val bit = (x.hi shr (MAX_ULONG_SHIFT - bitIdx)) and 1UL
            val mask = 0UL - bit
            zHi = zHi xor (vHi and mask)
            zLo = zLo xor (vLo and mask)
            val lsbMask = 0UL - (vLo and 1UL)
            vLo = (vLo shr 1) or (vHi shl MAX_ULONG_SHIFT)
            vHi = (vHi shr 1) xor (GHASH_R_HI and lsbMask)
        }
        for (bitIdx in 0 until ULONG_BITS) {
            val bit = (x.lo shr (MAX_ULONG_SHIFT - bitIdx)) and 1UL
            val mask = 0UL - bit
            zHi = zHi xor (vHi and mask)
            zLo = zLo xor (vLo and mask)
            val lsbMask = 0UL - (vLo and 1UL)
            vLo = (vLo shr 1) or (vHi shl MAX_ULONG_SHIFT)
            vHi = (vHi shr 1) xor (GHASH_R_HI and lsbMask)
        }
        return GhashBlock128(zHi, zLo)
    }

    /**
     * Unpacks a 16-byte big-endian [block] into a [GhashBlock128].
     *
     * @param block 16-byte array.
     * @return Packed [GhashBlock128].
     */
    private fun bytesToGhashBlock(block: ByteArray): GhashBlock128 {
        var hi = 0UL
        var lo = 0UL
        for (i in 0 until HALF_BLOCK_BYTES) {
            hi = (hi shl BITS_PER_BYTE) or (block[i].toULong() and UBYTE_MASK)
            lo = (lo shl BITS_PER_BYTE) or (block[HALF_BLOCK_BYTES + i].toULong() and UBYTE_MASK)
        }
        return GhashBlock128(hi, lo)
    }

    /**
     * Serializes a 128-bit [GhashBlock128] back into a 16-byte big-endian array.
     *
     * @param block 128-bit GHASH register.
     * @return 16-byte big-endian array.
     */
    private fun ghashBlockToBytes(block: GhashBlock128): ByteArray {
        val out = ByteArray(AES_BLOCK_BYTES)
        for (i in 0 until HALF_BLOCK_BYTES) {
            val shift = (HALF_BLOCK_BYTES - 1 - i) * BITS_PER_BYTE
            out[i] = ((block.hi shr shift) and UBYTE_MASK).toByte()
            out[HALF_BLOCK_BYTES + i] = ((block.lo shr shift) and UBYTE_MASK).toByte()
        }
        return out
    }
}
