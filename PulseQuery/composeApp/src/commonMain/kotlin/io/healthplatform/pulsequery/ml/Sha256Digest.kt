/**
 * Pure Kotlin Multiplatform FIPS 180-4 SHA-256 Cryptographic Digest Utility (`Sha256Digest.kt`).
 *
 * Computes deterministic 64-character lowercase hexadecimal SHA-256 digests over binary
 * On-Device ML (`.litertlm` / `.tflite`) model artifacts across Android, iOS, Desktop JVM,
 * JavaScript, and WebAssembly targets without platform JNI/C-interop exceptions.
 */
package io.healthplatform.pulsequery.ml

/** Block bytes property. */
private const val BLOCK_BYTES = 64
/** Schedule words property. */
private const val SCHEDULE_WORDS = 64
/** Initial words property. */
private const val INITIAL_WORDS = 16
/** Length pad threshold property. */
private const val LENGTH_PAD_THRESHOLD = 56
/** Length bytes property. */
private const val LENGTH_BYTES = 8
/** Max len byte idx property. */
private const val MAX_LEN_BYTE_IDX = 7
/** Bits per byte int property. */
private const val BITS_PER_BYTE_INT = 8
/** Bits per byte property. */
private const val BITS_PER_BYTE = 8L
/** Bytes per word property. */
private const val BYTES_PER_WORD = 4
/** Byte offset 1 property. */
private const val BYTE_OFFSET_1 = 1
/** Byte offset 2 property. */
private const val BYTE_OFFSET_2 = 2
/** Byte offset 3 property. */
private const val BYTE_OFFSET_3 = 3
/** Word lag 16 property. */
private const val WORD_LAG_16 = 16
/** Word lag 15 property. */
private const val WORD_LAG_15 = 15
/** Word lag 7 property. */
private const val WORD_LAG_7 = 7
/** Word lag 2 property. */
private const val WORD_LAG_2 = 2
/** State 0 property. */
private const val STATE_0 = 0
/** State 1 property. */
private const val STATE_1 = 1
/** State 2 property. */
private const val STATE_2 = 2
/** State 3 property. */
private const val STATE_3 = 3
/** State 4 property. */
private const val STATE_4 = 4
/** State 5 property. */
private const val STATE_5 = 5
/** State 6 property. */
private const val STATE_6 = 6
/** State 7 property. */
private const val STATE_7 = 7
/** Byte mask property. */
private const val BYTE_MASK = 0xFF
/** Single bit pad property. */
private const val SINGLE_BIT_PAD = 0x80
/** Shift 24 property. */
private const val SHIFT_24 = 24
/** Shift 16 property. */
private const val SHIFT_16 = 16
/** Shift 8 property. */
private const val SHIFT_8 = 8
/** Rot 2 property. */
private const val ROT_2 = 2
/** Rot 6 property. */
private const val ROT_6 = 6
/** Rot 7 property. */
private const val ROT_7 = 7
/** Rot 11 property. */
private const val ROT_11 = 11
/** Rot 13 property. */
private const val ROT_13 = 13
/** Rot 17 property. */
private const val ROT_17 = 17
/** Rot 18 property. */
private const val ROT_18 = 18
/** Rot 19 property. */
private const val ROT_19 = 19
/** Rot 22 property. */
private const val ROT_22 = 22
/** Rot 25 property. */
private const val ROT_25 = 25
/** Shr 3 property. */
private const val SHR_3 = 3
/** Shr 10 property. */
private const val SHR_10 = 10
/** Hex nibble mask property. */
private const val HEX_NIBBLE_MASK = 0x0F
/** Hex high shift property. */
private const val HEX_HIGH_SHIFT = 4
/** Hex alphabet property. */
private const val HEX_ALPHABET = "0123456789abcdef"

/** Initial hash property. */
@Suppress("MagicNumber")
private val INITIAL_HASH: IntArray = intArrayOf(
    0x6a09e667,
    -0x4498517b,
    0x3c6ef372,
    -0x5ab00ac6,
    0x510e527f,
    -0x64fa9774,
    0x1f83d9ab,
    0x5be0cd19
)

/** Round constants property. */
@Suppress("MagicNumber")
private val ROUND_CONSTANTS: IntArray = intArrayOf(
    0x428a2f98, 0x71374491, -0x4a3f0431, -0x164a245b, 0x3956c25b, 0x59f111f1, -0x6dc07d5c, -0x54e3a12b,
    -0x27f85568, 0x12835b01, 0x243185be, 0x550c7dc3, 0x72be5d74, -0x7f214e02, -0x6423f959, -0x3e640e8c,
    -0x1b64963f, -0x1041b87a, 0x0fc19dc6, 0x240ca1cc, 0x2de92c6f, 0x4a7484aa, 0x5cb0a9dc, 0x76f988da,
    -0x67c1aeae, -0x57ce3993, -0x4ffcd838, -0x40a68039, -0x391ff40d, -0x2a586eb9, 0x06ca6351, 0x14292967,
    0x27b70a85, 0x2e1b2138, 0x4d2c6dfc, 0x53380d13, 0x650a7354, 0x766a0abb, -0x7e3d36d2, -0x6d8dd37b,
    -0x5d40175f, -0x57e599b5, -0x3db47490, -0x3893ae5d, -0x2e6d17e7, -0x2966f9dc, -0xbf1ca7b, 0x106aa070,
    0x19a4c116, 0x1e376c08, 0x2748774c, 0x34b0bcb5, 0x391c0cb3, 0x4ed8aa4a, 0x5b9cca4f, 0x682e6ff3,
    0x748f82ee, 0x78a5636f, -0x7b3787ec, -0x7338fdf8, -0x6f410006, -0x5baf9315, -0x41065c09, -0x398e870e
)

/**
 * Pads [input] according to FIPS 180-4 section 5.1.1 (1-bit marker + zero fill + 64-bit big-endian bit length).
 *
 * @param input Raw message bytes.
 * @return Padded byte array whose length is an exact multiple of 64 bytes.
 */
internal fun padSha256Message(input: ByteArray): ByteArray {
    val rem = (input.size + 1) % BLOCK_BYTES
    val zeroPad = if (rem <= LENGTH_PAD_THRESHOLD) {
        LENGTH_PAD_THRESHOLD - rem
    } else {
        BLOCK_BYTES + LENGTH_PAD_THRESHOLD - rem
    }
    val totalLen = input.size + 1 + zeroPad + LENGTH_BYTES
    val padded = ByteArray(totalLen)
    input.copyInto(padded, destinationOffset = 0)
    padded[input.size] = SINGLE_BIT_PAD.toByte()

    val bitLen = input.size.toLong() * BITS_PER_BYTE
    for (idx in 0 until LENGTH_BYTES) {
        val shift = (MAX_LEN_BYTE_IDX - idx) * BITS_PER_BYTE_INT
        padded[totalLen - LENGTH_BYTES + idx] = ((bitLen ushr shift) and BYTE_MASK.toLong()).toByte()
    }
    return padded
}

/**
 * Expands a single 64-byte block in [padded] starting at [offset] into the 64-word SHA-256 message schedule.
 *
 * @param padded Padded message byte array.
 * @param offset Starting byte index of the 64-byte block.
 * @return 64-element 32-bit integer message schedule.
 */
internal fun buildMessageSchedule(padded: ByteArray, offset: Int): IntArray {
    val w = IntArray(SCHEDULE_WORDS)
    for (i in 0 until INITIAL_WORDS) {
        val base = offset + (i * BYTES_PER_WORD)
        w[i] = ((padded[base].toInt() and BYTE_MASK) shl SHIFT_24) or
            ((padded[base + BYTE_OFFSET_1].toInt() and BYTE_MASK) shl SHIFT_16) or
            ((padded[base + BYTE_OFFSET_2].toInt() and BYTE_MASK) shl SHIFT_8) or
            (padded[base + BYTE_OFFSET_3].toInt() and BYTE_MASK)
    }
    for (i in INITIAL_WORDS until SCHEDULE_WORDS) {
        val prev15 = w[i - WORD_LAG_15]
        val prev2 = w[i - WORD_LAG_2]
        val s0 = prev15.rotateRight(ROT_7) xor prev15.rotateRight(ROT_18) xor (prev15 ushr SHR_3)
        val s1 = prev2.rotateRight(ROT_17) xor prev2.rotateRight(ROT_19) xor (prev2 ushr SHR_10)
        w[i] = w[i - WORD_LAG_16] + s0 + w[i - WORD_LAG_7] + s1
    }
    return w
}

/**
 * Compresses a single 64-word message schedule [w] into the 8-word SHA-256 state vector [state].
 *
 * @param state Mutable 8-element SHA-256 working state array.
 * @param w 64-element expanded message schedule.
 */
internal fun compressSha256Block(state: IntArray, w: IntArray) {
    var a = state[STATE_0]
    var b = state[STATE_1]
    var c = state[STATE_2]
    var d = state[STATE_3]
    var e = state[STATE_4]
    var f = state[STATE_5]
    var g = state[STATE_6]
    var h = state[STATE_7]

    for (i in 0 until SCHEDULE_WORDS) {
        val sigma1 = e.rotateRight(ROT_6) xor e.rotateRight(ROT_11) xor e.rotateRight(ROT_25)
        val ch = (e and f) xor (e.inv() and g)
        val temp1 = h + sigma1 + ch + ROUND_CONSTANTS[i] + w[i]
        val sigma0 = a.rotateRight(ROT_2) xor a.rotateRight(ROT_13) xor a.rotateRight(ROT_22)
        val maj = (a and b) xor (a and c) xor (b and c)
        val temp2 = sigma0 + maj

        h = g
        g = f
        f = e
        e = d + temp1
        d = c
        c = b
        b = a
        a = temp1 + temp2
    }

    state[STATE_0] += a
    state[STATE_1] += b
    state[STATE_2] += c
    state[STATE_3] += d
    state[STATE_4] += e
    state[STATE_5] += f
    state[STATE_6] += g
    state[STATE_7] += h
}

/**
 * Computes the FIPS 180-4 SHA-256 cryptographic digest of [bytes] as a 64-character lowercase hex string.
 *
 * @param bytes Binary payload to hash.
 * @return 64-character lowercase hexadecimal SHA-256 digest.
 */
fun computeSha256Hex(bytes: ByteArray): String {
    val padded = padSha256Message(bytes)
    val state = INITIAL_HASH.copyOf()

    var offset = 0
    while (offset < padded.size) {
        val schedule = buildMessageSchedule(padded, offset)
        compressSha256Block(state, schedule)
        offset += BLOCK_BYTES
    }

    val chars = CharArray(BLOCK_BYTES)
    var charIdx = 0
    for (word in state) {
        for (byteShift in intArrayOf(SHIFT_24, SHIFT_16, SHIFT_8, 0)) {
            val bVal = (word ushr byteShift) and BYTE_MASK
            chars[charIdx++] = HEX_ALPHABET[(bVal ushr HEX_HIGH_SHIFT) and HEX_NIBBLE_MASK]
            chars[charIdx++] = HEX_ALPHABET[bVal and HEX_NIBBLE_MASK]
        }
    }
    return chars.concatToString()
}
