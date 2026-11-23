/**
 * Kotlin/JS CSPRNG implementation of [secureRandomBytesResult] backed by WebCrypto `crypto.getRandomValues`.
 */
package io.healthplatform.pulsequery.database

import io.healthplatform.pulsequery.core.result.flatMap
import io.healthplatform.pulsequery.core.result.runCatchingPulse
import org.khronos.webgl.Uint8Array
import org.khronos.webgl.get

/**
 * Typed external declaration for the W3C Web Cryptography `Crypto` object exposed on `globalThis.crypto`.
 */
private external interface JsWebCrypto {
    /**
     * Populates [array] in-place with cryptographically strong random values.
     *
     * @param array Target [Uint8Array] buffer to fill.
     * @return Same [Uint8Array] populated with OS entropy.
     */
    fun getRandomValues(array: Uint8Array): Uint8Array
}

/**
 * Resolves the active W3C [JsWebCrypto] instance from `globalThis.crypto`.
 *
 * @return Active [JsWebCrypto] provider.
 */
@Suppress("UnsafeCastFromDynamic")
private fun resolveJsWebCrypto(): JsWebCrypto = js("globalThis.crypto")

/**
 * Generates [size] cryptographically strong random bytes on Kotlin/JS via WebCrypto `crypto.getRandomValues`.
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
                val uint8 = Uint8Array(validSize)
                resolveJsWebCrypto().getRandomValues(uint8)
                ByteArray(validSize) { idx -> uint8[idx] }
            }
        }
    }
