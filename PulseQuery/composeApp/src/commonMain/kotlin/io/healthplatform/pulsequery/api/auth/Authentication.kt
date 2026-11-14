/**
 * Authentication strategy contract for applying credentials to outgoing HTTP requests.
 */
package io.healthplatform.pulsequery.api.auth

import io.healthplatform.pulsequery.core.result.runCatchingPulse

/**
 * Contract for applying authentication credentials to HTTP request query parameters and headers.
 */
interface Authentication {

    /**
     * Applies authentication settings to [query] and [headers].
     *
     * @param query Mutable map of multi-valued query parameters.
     * @param headers Mutable map of HTTP request headers.
     */
    fun apply(query: MutableMap<String, List<String>>, headers: MutableMap<String, String>)
}

/**
 * Applies authentication settings to [query] and [headers], capturing any failure in a [Result].
 *
 * @param query Mutable map of multi-valued query parameters.
 * @param headers Mutable map of HTTP request headers.
 * @return [Result] containing [Unit] on success or a typed [io.healthplatform.pulsequery.core.error.PulseQueryError].
 */
fun Authentication.applyResult(
    query: MutableMap<String, List<String>>,
    headers: MutableMap<String, String>
): Result<Unit> = runCatchingPulse { apply(query, headers) }
