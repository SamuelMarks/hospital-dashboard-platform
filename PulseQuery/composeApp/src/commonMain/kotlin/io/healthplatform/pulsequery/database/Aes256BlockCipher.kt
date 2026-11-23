/**
 * Pure Kotlin Multiplatform FIPS-197 `AES-256` block cipher and 256-bit key schedule
 * supporting authenticated `AES-256-GCM` encryption in [SecureEnvelopeCipher].
 */
package io.healthplatform.pulsequery.database

/** AES block size in bytes (128 bits). */
internal const val AES_BLOCK_BYTES = 16

/** AES-256 key size in bytes (256 bits). */
internal const val AES_256_KEY_BYTES = 32

/** Number of 32-bit key words in an AES-256 cipher key (`Nk = 8`). */
private const val AES_256_KEY_WORDS = 8

/** Number of rounds in AES-256 (`Nr = 14`). */
private const val AES_256_ROUNDS = 14

/** Total 32-bit expanded round-key words for AES-256 (`4 * (Nr + 1) = 60`). */
private const val EXPANDED_KEY_WORDS = 60

/** Mid-cycle SubWord trigger offset in AES-256 key expansion (`Nk / 2 = 4`). */
private const val SUBWORD_OFFSET = 4

/** Number of 32-bit columns in the AES state matrix (`Nb = 4`). */
private const val STATE_COLUMNS = 4

/** Bit shift for extracting the high bit of a byte in `GF(2^8)` `xtime`. */
private const val SHIFT_7 = 7

/** Bit shift for byte 1 of a 32-bit big-endian word. */
private const val SHIFT_8 = 8

/** Bit shift for byte 2 of a 32-bit big-endian word. */
private const val SHIFT_16 = 16

/** Bit shift for byte 3 (MSB) of a 32-bit big-endian word. */
private const val SHIFT_24 = 24

/** Unsigned 8-bit mask (`0xFF`). */
private const val BYTE_MASK = 0xFF

/** Irreducible `GF(2^8)` reduction constant (`0x1B` for `x^8 + x^4 + x^3 + x + 1`). */
private const val AES_POLY_REDUCE = 0x1B

/** State index 1 (column 0, row 1). */
private const val IDX_1 = 1

/** State index 2 (column 0, row 2). */
private const val IDX_2 = 2

/** State index 3 (column 0, row 3). */
private const val IDX_3 = 3

/** State index 5 (column 1, row 1). */
private const val IDX_5 = 5

/** State index 6 (column 1, row 2). */
private const val IDX_6 = 6

/** State index 7 (column 1, row 3). */
private const val IDX_7 = 7

/** State index 9 (column 2, row 1). */
private const val IDX_9 = 9

/** State index 10 (column 2, row 2). */
private const val IDX_10 = 10

/** State index 11 (column 2, row 3). */
private const val IDX_11 = 11

/** State index 13 (column 3, row 1). */
private const val IDX_13 = 13

/** State index 14 (column 3, row 2). */
private const val IDX_14 = 14

/** State index 15 (column 3, row 3). */
private const val IDX_15 = 15

/** FIPS-197 AES round constants `Rcon[1..7]` for 256-bit key expansion. */
private val RCON = intArrayOf(0x00, 0x01, 0x02, 0x04, 0x08, 0x10, 0x20, 0x40)

/** FIPS-197 forward AES substitution box (`S-box`) decoded from canonical hexadecimal table. */
private val SBOX: IntArray = (
    "637c777bf26b6fc53001672bfed7ab76ca82c97dfa5947f0add4a2af9ca472c0" +
        "b7fd9326363ff7cc34a5e5f171d8311504c723c31896059a071280e2eb27b275" +
        "09832c1a1b6e5aa0523bd6b329e32f8453d100ed20fcb15b6acbbe394a4c58cf" +
        "d0efaafb434d338545f9027f503c9fa851a3408f929d38f5bcb6da2110fff3d2" +
        "cd0c13ec5f974417c4a77e3d645d197360814fdc222a908846eeb814de5e0bdb" +
        "e0323a0a4906245cc2d3ac629195e479e7c8376d8dd54ea96c56f4ea657aae08" +
        "ba78252e1ca6b4c6e8dd741f4bbd8b8a703eb5664803f60e613557b986c11d9e" +
        "e1f8981169d98e949b1e87e9ce5528df8ca1890dbfe6426841992d0fb054bb16"
).chunked(2).map { it.toInt(radix = 16) }.toIntArray()

/**
 * Stateless FIPS-197 `AES-256` single-block encryption primitive used by [SecureEnvelopeCipher]
 * for NIST SP 800-38D `AES-256-GCM` counter keystream and GHASH subkey generation.
 */
internal object Aes256BlockCipher {
    /**
     * Expands a 32-byte (`256-bit`) [key] into 60 32-bit round-key words per FIPS-197 Section 5.2.
     *
     * @param key Raw 32-byte AES-256 secret key.
     * @return Expanded 60-word round-key schedule.
     */
    fun expandKey256(key: ByteArray): IntArray {
        val words = IntArray(EXPANDED_KEY_WORDS)
        for (i in 0 until AES_256_KEY_WORDS) {
            val base = i * STATE_COLUMNS
            words[i] = ((key[base].toInt() and BYTE_MASK) shl SHIFT_24) or
                ((key[base + 1].toInt() and BYTE_MASK) shl SHIFT_16) or
                ((key[base + 2].toInt() and BYTE_MASK) shl SHIFT_8) or
                (key[base + 3].toInt() and BYTE_MASK)
        }
        for (i in AES_256_KEY_WORDS until EXPANDED_KEY_WORDS) {
            var temp = words[i - 1]
            if (i % AES_256_KEY_WORDS == 0) {
                temp = subWord(rotWord(temp)) xor (RCON[i / AES_256_KEY_WORDS] shl SHIFT_24)
            } else if (i % AES_256_KEY_WORDS == SUBWORD_OFFSET) {
                temp = subWord(temp)
            }
            words[i] = words[i - AES_256_KEY_WORDS] xor temp
        }
        return words
    }

    /**
     * Encrypts a single 16-byte [block] under the expanded AES-256 [roundKeys] schedule.
     *
     * @param roundKeys 60-word expanded key schedule produced by [expandKey256].
     * @param block 16-byte input block.
     * @return Encrypted 16-byte output block.
     */
    fun encryptBlock(roundKeys: IntArray, block: ByteArray): ByteArray {
        val state = IntArray(AES_BLOCK_BYTES) { block[it].toInt() and BYTE_MASK }
        addRoundKey(state, roundKeys, 0)
        for (round in 1 until AES_256_ROUNDS) {
            subBytes(state)
            shiftRows(state)
            mixColumns(state)
            addRoundKey(state, roundKeys, round)
        }
        subBytes(state)
        shiftRows(state)
        addRoundKey(state, roundKeys, AES_256_ROUNDS)
        return ByteArray(AES_BLOCK_BYTES) { state[it].toByte() }
    }

    /**
     * Rotates a 32-bit word left by one byte (`[a0, a1, a2, a3] -> [a1, a2, a3, a0]`).
     *
     * @param word Input 32-bit word.
     * @return Byte-rotated 32-bit word.
     */
    private fun rotWord(word: Int): Int = (word shl SHIFT_8) or (word ushr SHIFT_24)

    /**
     * Applies the FIPS-197 [SBOX] byte substitution independently to each byte of [word].
     *
     * @param word Input 32-bit word.
     * @return Substituted 32-bit word.
     */
    private fun subWord(word: Int): Int =
        (SBOX[(word ushr SHIFT_24) and BYTE_MASK] shl SHIFT_24) or
            (SBOX[(word ushr SHIFT_16) and BYTE_MASK] shl SHIFT_16) or
            (SBOX[(word ushr SHIFT_8) and BYTE_MASK] shl SHIFT_8) or
            SBOX[word and BYTE_MASK]

    /**
     * Applies [SBOX] substitution across all 16 bytes of [state].
     *
     * @param state Mutable 16-byte AES state array.
     */
    private fun subBytes(state: IntArray) {
        for (i in state.indices) {
            state[i] = SBOX[state[i]]
        }
    }

    /**
     * Cyclically shifts rows 1, 2, and 3 of the column-major 4x4 [state] matrix left by 1, 2, and 3 offsets.
     *
     * @param state Mutable 16-byte column-major AES state array.
     */
    private fun shiftRows(state: IntArray) {
        val r1 = state[IDX_1]
        state[IDX_1] = state[IDX_5]
        state[IDX_5] = state[IDX_9]
        state[IDX_9] = state[IDX_13]
        state[IDX_13] = r1

        val r2a = state[IDX_2]
        val r2b = state[IDX_6]
        state[IDX_2] = state[IDX_10]
        state[IDX_6] = state[IDX_14]
        state[IDX_10] = r2a
        state[IDX_14] = r2b

        val r3 = state[IDX_15]
        state[IDX_15] = state[IDX_11]
        state[IDX_11] = state[IDX_7]
        state[IDX_7] = state[IDX_3]
        state[IDX_3] = r3
    }

    /**
     * Multiplies [value] by `x` (`0x02`) in `GF(2^8)` without data-dependent branches.
     *
     * @param value Unsigned byte (`0..255`).
     * @return Product `(value * 2) mod (x^8 + x^4 + x^3 + x + 1)`.
     */
    private fun gfMul2(value: Int): Int =
        ((value shl 1) xor (((value ushr SHIFT_7) and 1) * AES_POLY_REDUCE)) and BYTE_MASK

    /**
     * Transforms each 4-byte column of [state] via the FIPS-197 `MixColumns` matrix over `GF(2^8)`.
     *
     * @param state Mutable 16-byte column-major AES state array.
     */
    private fun mixColumns(state: IntArray) {
        for (col in 0 until STATE_COLUMNS) {
            val base = col * STATE_COLUMNS
            val s0 = state[base]
            val s1 = state[base + 1]
            val s2 = state[base + 2]
            val s3 = state[base + 3]
            val totalXor = s0 xor s1 xor s2 xor s3
            state[base] = s0 xor totalXor xor gfMul2(s0 xor s1)
            state[base + 1] = s1 xor totalXor xor gfMul2(s1 xor s2)
            state[base + 2] = s2 xor totalXor xor gfMul2(s2 xor s3)
            state[base + 3] = s3 xor totalXor xor gfMul2(s3 xor s0)
        }
    }

    /**
     * XORs the 128-bit round key for [round] from [roundKeys] into [state].
     *
     * @param state Mutable 16-byte column-major AES state array.
     * @param roundKeys Expanded 60-word key schedule.
     * @param round Active round index (`0..14`).
     */
    private fun addRoundKey(state: IntArray, roundKeys: IntArray, round: Int) {
        val wordBase = round * STATE_COLUMNS
        for (col in 0 until STATE_COLUMNS) {
            val word = roundKeys[wordBase + col]
            val stateBase = col * STATE_COLUMNS
            state[stateBase] = state[stateBase] xor ((word ushr SHIFT_24) and BYTE_MASK)
            state[stateBase + 1] = state[stateBase + 1] xor ((word ushr SHIFT_16) and BYTE_MASK)
            state[stateBase + 2] = state[stateBase + 2] xor ((word ushr SHIFT_8) and BYTE_MASK)
            state[stateBase + 3] = state[stateBase + 3] xor (word and BYTE_MASK)
        }
    }
}
