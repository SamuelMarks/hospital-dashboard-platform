/**
 * Kotlin/Wasm (`wasmJs`) CSPRNG implementation of [secureRandomBytesResult] backed by WebCrypto `crypto.getRandomValues`.
 */
@file:OptIn(kotlin.js.ExperimentalWasmJsInterop::class)

package io.healthplatform.pulsequery.database

import io.healthplatform.pulsequery.core.result.flatMap
import io.healthplatform.pulsequery.core.result.runCatchingPulse
import okio.ByteString.Companion.decodeHex

/**
 * Invokes `globalThis.crypto.getRandomValues` from Wasm host JS and returns [size] random bytes as lowercase hex.
 *
 * @param size Positive number of random bytes to sample from WebCrypto.
 * @return Hexadecimal representation of [size] cryptographically random bytes.
 */
@JsFun(
    """(size) => {
        const cryptoObj = globalThis.crypto;
        if (!cryptoObj || typeof cryptoObj.getRandomValues !== 'function') {
            throw new Error('WebCrypto getRandomValues unavailable');
        }
        const arr = new Uint8Array(size);
        cryptoObj.getRandomValues(arr);
        let out = '';
        for (let i = 0; i < size; i++) {
            out += arr[i].toString(16).padStart(2, '0');
        }
        return out;
    }"""
)
private external fun wasmCryptoRandomHex(size: Int): String

/**
 * Generates [size] cryptographically strong random bytes on Kotlin/Wasm via WebCrypto `crypto.getRandomValues`.
 *
 * @param size Number of random bytes to generate (`>= 0`).
 * @return [Result] containing [size] random bytes or a [io.healthplatform.pulsequery.core.error.PulseQueryError] on failure.
 */
actual fun secureRandomBytesResult(size: Int): Result<ByteArray> =
    validateCsprngSizeResult(size).flatMap { validSize ->
        if (validSize == 0) {
            Result.success(ByteArray(0))
        } else {
            runCatchingPulse {
                wasmCryptoRandomHex(validSize).decodeHex().toByteArray()
            }
        }
    }
