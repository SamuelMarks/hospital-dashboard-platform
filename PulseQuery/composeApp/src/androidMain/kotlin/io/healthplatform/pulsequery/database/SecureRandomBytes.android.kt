/**
 * Android OS CSPRNG implementation of [secureRandomBytesResult] backed by `java.security.SecureRandom`.
 */
package io.healthplatform.pulsequery.database

import io.healthplatform.pulsequery.core.result.flatMap
import io.healthplatform.pulsequery.core.result.runCatchingPulse
import java.security.SecureRandom

/** Shared thread-safe JCA [SecureRandom] instance backed by Android `/dev/urandom` / BoringSSL entropy. */
private val androidSecureRandom = SecureRandom()

/**
 * Generates [size] cryptographically strong random bytes on Android via [SecureRandom].
 *
 * @param size Number of random bytes to generate (`>= 0`).
 * @return [Result] containing [size] random bytes or a [io.healthplatform.pulsequery.core.error.PulseQueryError] when negative.
 */
actual fun secureRandomBytesResult(size: Int): Result<ByteArray> =
    validateCsprngSizeResult(size).flatMap { validSize ->
        runCatchingPulse {
            ByteArray(validSize).also { buf ->
                if (validSize > 0) {
                    androidSecureRandom.nextBytes(buf)
                }
            }
        }
    }
