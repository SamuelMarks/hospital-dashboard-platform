/**
 * Tests verifying fallback in-memory behavior for KeyValueStorage and WidgetCacheStorage.
 */
package io.healthplatform.pulsequery.database

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * Validates in-memory storage operations when native SQLDelight database is uninitialized.
 */
class FallbackStorageTest {

    /** Verifies key value storage in memory crud. */
    @Test
    fun testKeyValueStorageInMemoryCRUD() {
        val storage = KeyValueStorage()

        assertNull(storage.getResult("missing_key").getOrNull())

        assertTrue(storage.saveResult("theme", "dark").isSuccess)
        assertEquals("dark", storage.getResult("theme").getOrNull())

        assertTrue(storage.saveResult("theme", "light").isSuccess)
        assertEquals("light", storage.getResult("theme").getOrNull())

        assertTrue(storage.removeResult("theme").isSuccess)
        assertNull(storage.getResult("theme").getOrNull())

        // Removing non-existent key succeeds cleanly
        assertTrue(storage.removeResult("missing_key").isSuccess)
    }

    /** Verifies widget cache storage in memory operations. */
    @Test
    fun testWidgetCacheStorageInMemoryOperations() {
        val cache = WidgetCacheStorage()

        assertTrue(cache.getCachedWidgets("dash_1").isEmpty())

        cache.cacheWidget(
            widgetId = "w1",
            dashboardId = "dash_1",
            dataJson = """{"value": 42}""",
            updatedAt = 1000L
        )

        val list = cache.getCachedWidgets("dash_1")
        assertEquals(1, list.size)
        assertEquals("w1", list[0].widget_id)
        assertEquals("dash_1", list[0].dashboard_id)
        assertEquals("""{"value": 42}""", list[0].data_json)
        assertEquals(1000L, list[0].updated_at)

        // Overwrite existing widget with default updatedAt
        cache.cacheWidget(
            widgetId = "w1",
            dashboardId = "dash_1",
            dataJson = """{"value": 43}"""
        )
        assertEquals(1, cache.getCachedWidgets("dash_1").size)
        assertEquals("""{"value": 43}""", cache.getCachedWidgets("dash_1")[0].data_json)
        assertTrue(cache.getCachedWidgets("dash_1")[0].updated_at > 0L)

        // Add second widget on dash_1 and another widget on dash_2
        cache.cacheWidget(
            widgetId = "w2",
            dashboardId = "dash_1",
            dataJson = """{"value": 99}""",
            updatedAt = 2000L
        )
        cache.cacheWidget(
            widgetId = "w3",
            dashboardId = "dash_2",
            dataJson = """{"value": 100}""",
            updatedAt = 3000L
        )
        assertEquals(2, cache.getCachedWidgets("dash_1").size)
        assertEquals(1, cache.getCachedWidgets("dash_2").size)

        // Clear specific widget across all dashboards
        cache.clearWidget("w1")
        val remaining = cache.getCachedWidgets("dash_1")
        assertEquals(1, remaining.size)
        assertEquals("w2", remaining[0].widget_id)
        assertEquals(1, cache.getCachedWidgets("dash_2").size)

        // Clear dashboard widgets
        cache.clearDashboardWidgets("dash_1")
        assertTrue(cache.getCachedWidgets("dash_1").isEmpty())
        assertEquals(1, cache.getCachedWidgets("dash_2").size)
    }
}
