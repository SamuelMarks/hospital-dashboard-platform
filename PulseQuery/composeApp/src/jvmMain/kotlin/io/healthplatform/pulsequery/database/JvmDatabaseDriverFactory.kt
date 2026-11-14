/**
 * JVM / Desktop SQLDelight JDBC database driver factory implementation module.
 */
package io.healthplatform.pulsequery.database

import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import io.healthplatform.pulsequery.core.result.runCatchingPulse
import java.io.File

/**
 * JVM / Desktop implementation of [DatabaseDriverFactory] using [JdbcSqliteDriver].
 *
 * @property dbFile Optional custom file location for the SQLite database. If null, uses in-memory database.
 */
class JvmDatabaseDriverFactory(private val dbFile: File? = null) : DatabaseDriverFactory {
    /**
     * Safely creates and configures the JVM SQLite driver wrapped in [Result], ensuring the schema is initialized.
     *
     * @return [Result] containing initialized [SqlDriver] backed by JDBC SQLite, or [io.healthplatform.pulsequery.core.error.PulseQueryError].
     */
    override fun createDriverResult(): Result<SqlDriver> = runCatchingPulse {
        val url = if (dbFile != null) {
            "jdbc:sqlite:${dbFile.absolutePath}"
        } else {
            JdbcSqliteDriver.IN_MEMORY
        }
        val driver = JdbcSqliteDriver(url)
        if (dbFile == null || !dbFile.exists()) {
            PulseQueryDatabase.Schema.create(driver)
        }
        driver
    }
}
