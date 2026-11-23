/**
 * iOS / Darwin CSPRNG implementation of [secureRandomBytesResult] backed by Apple Security `SecRandomCopyBytes`.
 */
package io.healthplatform.pulsequery.database

import io.healthplatform.pulsequery.core.error.PulseQueryError
import io.healthplatform.pulsequery.core.result.flatMap
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.usePinned
import platform.Security.SecRandomCopyBytes
import platform.Security.errSecSuccess
import platform.Security.kSecRandomDefault

/**
 * Generates [size] cryptographically strong random bytes on iOS / Darwin via `SecRandomCopyBytes`.
 *
 * @param size Number of random bytes to generate (`>= 0`).
 * @return [Result] containing [size] random bytes, or [PulseQueryError.Storage.WriteFailure] on OS entropy failure.
 */
@OptIn(ExperimentalForeignApi::class)
actual fun secureRandomBytesResult(size: Int): Result<ByteArray> =
    validateCsprngSizeResult(size).flatMap { validSize ->
        if (validSize == 0) {
            Result.success(ByteArray(0))
        } else {
            val buffer = ByteArray(validSize)
            val status = buffer.usePinned { pinned ->
                SecRandomCopyBytes(kSecRandomDefault, validSize.toULong(), pinned.addressOf(0))
            }
            if (status == errSecSuccess) {
                Result.success(buffer)
            } else {
                Result.failure(
                    PulseQueryError.Storage.WriteFailure(
                        CSPRNG_CONTEXT_KEY,
                        "SecRandomCopyBytes failed with OSStatus=$status"
                    )
                )
            }
        }
    }
