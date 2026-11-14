/**
 * JVM SQLite unit tests for [createDatabaseResult], [JvmDatabaseDriverFactory], and [AppContainer.initDatabase].
 */
package io.healthplatform.pulsequery.database

import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import io.healthplatform.pulsequery.di.AppContainer
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * Tests verifying SQLDelight database driver creation, JvmDatabaseDriverFactory, and KeyValueStorage persistence.
 */
class DatabaseFactoryTest {

    /** Verifies create database and storage. */
    @Test
    fun testCreateDatabaseAndStorage() {
        val driver = JdbcSqliteDriver(JdbcSqliteDriver.IN_MEMORY)
        PulseQueryDatabase.Schema.create(driver)

        val factory = object : DatabaseDriverFactory {
            override fun createDriverResult() = Result.success(driver)
        }

        val db = createDatabaseResult(factory).getOrNull()
        assertNotNull(db)

        val storage = KeyValueStorage(db)
        assertNull(storage.getResult("token").getOrNull())

        assertTrue(storage.saveResult("token", "jwt-secret-value").isSuccess)
        assertEquals("jwt-secret-value", storage.getResult("token").getOrNull())

        assertTrue(storage.removeResult("token").isSuccess)
        assertNull(storage.getResult("token").getOrNull())
    }

    /** Verifies jvm database driver factory in memory. */
    @Test
    fun testJvmDatabaseDriverFactoryInMemory() {
        val factory = JvmDatabaseDriverFactory()
        val db = createDatabaseResult(factory).getOrNull()
        assertNotNull(db)

        val storage = KeyValueStorage(db)
        assertTrue(storage.saveResult("key1", "val1").isSuccess)
        assertEquals("val1", storage.getResult("key1").getOrNull())
    }

    /** Verifies jvm database driver factory with file. */
    @Test
    fun testJvmDatabaseDriverFactoryWithFile() {
        val tempFile = File.createTempFile("test_pulse_query_", ".db")
        tempFile.delete()
        try {
            val factory = JvmDatabaseDriverFactory(tempFile)
            val db = createDatabaseResult(factory).getOrNull()
            assertNotNull(db)

            val storage = KeyValueStorage(db)
            assertTrue(storage.saveResult("file_key", "file_val").isSuccess)
            assertEquals("file_val", storage.getResult("file_key").getOrNull())
        } finally {
            tempFile.delete()
        }
    }

    /** Verifies app container init database. */
    @Test
    fun testAppContainerInitDatabase() {
        val factory = JvmDatabaseDriverFactory()
        AppContainer.initDatabase(factory)

        assertNotNull(AppContainer.keyValueStorage)
        assertNotNull(AppContainer.widgetCacheStorage)

        assertTrue(AppContainer.keyValueStorage?.saveResult("session_test", "123")?.isSuccess == true)
        assertEquals("123", AppContainer.keyValueStorage?.getResult("session_test")?.getOrNull())
        assertTrue(AppContainer.keyValueStorage?.removeResult("session_test")?.isSuccess == true)
    }

    /** Verifies database and storage result methods. */
    @Test
    fun testDatabaseAndStorageResultMethods() {
        val factory = JvmDatabaseDriverFactory()
        val driverRes = factory.createDriverResult()
        assertNotNull(driverRes.getOrNull())

        val dbRes = createDatabaseResult(factory)
        val db = dbRes.getOrNull()
        assertNotNull(db)

        val kv = KeyValueStorage(db)
        assertTrue(kv.saveResult("k_res", "v_res").isSuccess)
        assertEquals("v_res", kv.getResult("k_res").getOrNull())
        assertTrue(kv.removeResult("k_res").isSuccess)
        assertNull(kv.getResult("k_res").getOrNull())

        val wc = WidgetCacheStorage(db)
        assertTrue(wc.cacheWidgetResult("w1", "d1", """{"a":1}""").isSuccess)
        assertTrue(wc.cacheWidgetResult("w2", "d1", """{"a":2}""", 1000L).isSuccess)
        val cachedList = wc.getCachedWidgetsResult("d1").getOrNull()
        assertNotNull(cachedList)
        assertEquals(2, cachedList.size)

        assertTrue(wc.clearWidgetResult("w1").isSuccess)
        assertEquals(1, wc.getCachedWidgetsResult("d1").getOrNull()?.size)

        assertTrue(wc.clearDashboardWidgetsResult("d1").isSuccess)
        assertEquals(0, wc.getCachedWidgetsResult("d1").getOrNull()?.size)
    }
}
