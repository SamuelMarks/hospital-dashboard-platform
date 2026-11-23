/**
 * Unit tests for [PulseQueryDatabase], [KeyValueStorage], and [WidgetCacheStorage] backed by JVM SQLite.
 */
package io.healthplatform.pulsequery.database

import app.cash.sqldelight.Query
import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * Verifies SQLDelight schema creation, query execution, query listeners, and storage adapters.
 */
class AppDatabaseTest {

    /** Tracks database (`PulseQueryDatabase`) for `AppDatabaseTest`. */
    private lateinit var database: PulseQueryDatabase

    /**
     * Initializes an in-memory JDBC SQLite database before each test.
     */
    @BeforeTest
    fun setUp() {
        val driver = JdbcSqliteDriver(JdbcSqliteDriver.IN_MEMORY)
        PulseQueryDatabase.Schema.create(driver)
        database = PulseQueryDatabase(driver)
    }

    /**
     * Verifies inserting and retrieving a configuration entry along with query listener lifecycle.
     */
    @Test
    fun testInsertAndGetConfig() {
        val queries = database.appDatabaseQueries
        val configQuery = queries.getConfig("theme")
        val listener = Query.Listener {}
        configQuery.addListener(listener)
        assertTrue(configQuery.toString().contains("getConfig"))

        queries.insertConfig("theme", "dark")

        val result = configQuery.executeAsOneOrNull()
        assertEquals("dark", result)
        configQuery.removeListener(listener)
    }

    /**
     * Verifies clearing a configuration key removes the stored value.
     */
    @Test
    fun testClearConfig() {
        val queries = database.appDatabaseQueries
        queries.insertConfig("theme", "light")
        queries.clearConfig("theme")

        val result = queries.getConfig("theme").executeAsOneOrNull()
        assertNull(result)
    }

    /**
     * Verifies both SQLite-backed and in-memory fallback modes of [KeyValueStorage] and [WidgetCacheStorage].
     */
    @Test
    fun testCachedWidgetQueriesAndBothStorageModes() {
        val widgetQuery = database.appDatabaseQueries.getCachedWidgetsForDashboard("d1")
        val listener = Query.Listener {}
        widgetQuery.addListener(listener)
        assertTrue(widgetQuery.toString().contains("getCachedWidgetsForDashboard"))
        widgetQuery.removeListener(listener)

        // Test SQLite-backed and null-database fallback side by side
        val dbKv = KeyValueStorage(database)
        val fallbackKv = KeyValueStorage(null)

        assertTrue(dbKv.saveResult("k1", "v1").isSuccess)
        assertTrue(fallbackKv.saveResult("k1", "v1").isSuccess)
        assertEquals("v1", dbKv.getResult("k1").getOrNull())
        assertEquals("v1", fallbackKv.getResult("k1").getOrNull())

        assertTrue(dbKv.removeResult("k1").isSuccess)
        assertTrue(fallbackKv.removeResult("k1").isSuccess)
        assertNull(dbKv.getResult("k1").getOrNull())
        assertNull(fallbackKv.getResult("k1").getOrNull())

        val dbWidgetCache = WidgetCacheStorage(database)
        val fallbackWidgetCache = WidgetCacheStorage(null)

        dbWidgetCache.cacheWidget("w1", "d1", """{"ok":true}""", 123L)
        fallbackWidgetCache.cacheWidget("w1", "d1", """{"ok":true}""", 123L)

        assertEquals(1, dbWidgetCache.getCachedWidgets("d1").size)
        assertEquals(1, fallbackWidgetCache.getCachedWidgets("d1").size)

        dbWidgetCache.clearWidget("w1")
        fallbackWidgetCache.clearWidget("w1")
        assertTrue(dbWidgetCache.getCachedWidgets("d1").isEmpty())
        assertTrue(fallbackWidgetCache.getCachedWidgets("d1").isEmpty())
    }
}
