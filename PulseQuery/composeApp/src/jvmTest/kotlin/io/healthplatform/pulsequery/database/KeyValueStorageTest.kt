/**
 * JVM SQLite unit tests for [KeyValueStorage] persistent key-value CRUD operations.
 */
package io.healthplatform.pulsequery.database

import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * Validates the KeyValueStorage SQL queries using an in-memory JVM SQLite Driver.
 */
class KeyValueStorageTest {

    /** Tracks database (`PulseQueryDatabase`) for `KeyValueStorageTest`. */
    private lateinit var database: PulseQueryDatabase
    /** Tracks storage (`KeyValueStorage`) for `KeyValueStorageTest`. */
    private lateinit var storage: KeyValueStorage

    /** Initializes isolated test state and mock dependencies before each `KeyValueStorageTest` case. */
    @BeforeTest
    fun setup() {
        val driver: SqlDriver = JdbcSqliteDriver(JdbcSqliteDriver.IN_MEMORY)
        PulseQueryDatabase.Schema.create(driver)
        database = PulseQueryDatabase(driver)
        storage = KeyValueStorage(database)
    }

    /**
     * Verifies that values can be written to and read from the cache table via [Result].
     */
    @Test
    fun testSaveAndGetConfig() {
        assertTrue(storage.saveResult("auth_token", "abc-123").isSuccess)
        val result = storage.getResult("auth_token").getOrNull()

        assertEquals("abc-123", result, "Storage should return the exact value saved.")
    }

    /**
     * Verifies that clearing a config successfully removes it from the table via [Result].
     */
    @Test
    fun testClearConfig() {
        assertTrue(storage.saveResult("theme", "dark").isSuccess)
        assertTrue(storage.removeResult("theme").isSuccess)
        val result = storage.getResult("theme").getOrNull()

        assertNull(result, "Storage should return null after the key is deleted.")
    }
}
