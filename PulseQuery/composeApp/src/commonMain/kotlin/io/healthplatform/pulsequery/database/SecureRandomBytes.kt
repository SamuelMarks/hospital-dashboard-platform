/**
 * Cross-platform Cryptographically Secure Pseudo-Random Number Generator (CSPRNG) contract
 * (`secureRandomBytesResult`) backed by OS-native entropy sources across all KMP targets.
 */
package io.healthplatform.pulsequery.database

import io.healthplatform.pulsequery.core.error.PulseQueryError

/** Domain context identifier attached to CSPRNG [PulseQueryError.Storage] failures. */
internal const val CSPRNG_CONTEXT_KEY = "csprng"

/**
 * Validates that a requested random byte count [size] is non-negative before invoking OS entropy APIs.
 *
 * @param size Requested number of cryptographically random bytes.
 * @return [Result] containing [size] when `size >= 0`, or [PulseQueryError.Storage.WriteFailure] when negative.
 */
internal fun validateCsprngSizeResult(size: Int): Result<Int> =
    if (size < 0) {
        Result.failure(
            PulseQueryError.Storage.WriteFailure(CSPRNG_CONTEXT_KEY, "Requested negative CSPRNG byte count: $size")
        )
    } else {
        Result.success(size)
    }

/**
 * Generates [size] cryptographically secure random bytes from the operating system CSPRNG
 * (`SecureRandom` on Android/JVM, `SecRandomCopyBytes` on iOS/Darwin, `crypto.getRandomValues` on JS/WasmJS)
 * without using non-cryptographic `kotlin.random.Random.Default`.
 *
 * @param size Number of random bytes to generate (`>= 0`).
 * @return [Result] containing a freshly generated [ByteArray] of length [size], or a [PulseQueryError] on failure.
 */
expect fun secureRandomBytesResult(size: Int): Result<ByteArray>
