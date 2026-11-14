/**
 * Cross-platform SQLDelight database driver factory contract and database creation helpers.
 */
package io.healthplatform.pulsequery.database

import app.cash.sqldelight.db.SqlDriver
import io.healthplatform.pulsequery.core.result.runCatchingPulse

/**
 * Interface that provides a platform-specific SQLDelight driver wrapped in [Result]
 * so SQLite initialization failures never throw uncaught platform exceptions.
 */
interface DatabaseDriverFactory {
    /**
     * Safely creates and configures the SQLDelight driver for this platform wrapped in a [Result].
     *
     * @return [Result] containing the initialized [SqlDriver] or a [io.healthplatform.pulsequery.core.error.PulseQueryError].
     */
    fun createDriverResult(): Result<SqlDriver>
}

/**
 * Safely creates the database instance wrapped in a [Result].
 *
 * @param driverFactory Factory producing the platform-specific SQL driver.
 * @return [Result] containing the initialized [PulseQueryDatabase] or a [io.healthplatform.pulsequery.core.error.PulseQueryError].
 */
fun createDatabaseResult(driverFactory: DatabaseDriverFactory): Result<PulseQueryDatabase> =
    driverFactory.createDriverResult().fold(
        onSuccess = { driver -> runCatchingPulse { PulseQueryDatabase(driver) } },
        onFailure = { error -> Result.failure(error) }
    )
