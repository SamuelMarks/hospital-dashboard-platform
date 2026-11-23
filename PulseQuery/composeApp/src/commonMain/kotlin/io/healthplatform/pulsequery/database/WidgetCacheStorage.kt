/**
 * Encrypted Widget Cache Storage module for offline clinical query snapshots in Pulse Query.
 */
package io.healthplatform.pulsequery.database

import io.healthplatform.pulsequery.core.result.flatMap
import io.healthplatform.pulsequery.core.result.runCatchingPulse
import kotlin.time.Clock

/**
 * Encrypted cache storage for clinical widget query snapshots supporting offline viewing in KMP.
 * Encrypts `data_json` payloads at rest via [PlatformVaultProvider] before persisting into `pulsequery.db`
 * (or encrypted in-memory storage when no SQLite driver is attached).
 *
 * @property database Optional SQLDelight database instance containing database queries.
 * @property vault Cryptographic [PlatformVaultProvider] encrypting cached widget payloads at rest.
 */
class WidgetCacheStorage(
    private val database: PulseQueryDatabase? = null,
    private val vault: PlatformVaultProvider = getPlatformVault()
) {
    /** In-memory mutable lookup table storing memory widgets. */
    private val memoryWidgets: MutableMap<String, MutableMap<String, CachedWidget>> = mutableMapOf()

    /**
     * Encrypts and persists the cached JSON snapshot of a widget.
     *
     * @param widgetId Unique ID of the widget.
     * @param dashboardId ID of the parent dashboard.
     * @param dataJson Serialized JSON payload of the widget's clinical query results.
     * @param updatedAt Epoch milliseconds when the cache entry was created or updated.
     */
    fun cacheWidget(
        widgetId: String,
        dashboardId: String,
        dataJson: String,
        updatedAt: Long = Clock.System.now().toEpochMilliseconds()
    ) {
        cacheWidgetResult(widgetId, dashboardId, dataJson, updatedAt)
            .fold(onSuccess = {}, onFailure = {})
    }

    /**
     * Safely encrypts and persists the cached JSON snapshot of a widget wrapped in a [Result].
     *
     * @param widgetId Unique ID of the widget.
     * @param dashboardId ID of the parent dashboard.
     * @param dataJson Serialized JSON payload of the widget's query results or configuration.
     * @param updatedAt Epoch milliseconds when the cache entry was created or updated.
     * @return [Result] containing [Unit] on success or [io.healthplatform.pulsequery.core.error.PulseQueryError] on failure.
     */
    fun cacheWidgetResult(
        widgetId: String,
        dashboardId: String,
        dataJson: String,
        updatedAt: Long = Clock.System.now().toEpochMilliseconds()
    ): Result<Unit> {
        val contextKey = "widget_cache:$widgetId"
        return vault.encryptValueResult(contextKey, dataJson).flatMap { encryptedPayload ->
            runCatchingPulse {
                val db = database
                if (db != null) {
                    db.appDatabaseQueries.insertCachedWidget(
                        widget_id = widgetId,
                        dashboard_id = dashboardId,
                        data_json = encryptedPayload,
                        updated_at = updatedAt
                    )
                } else {
                    val map = memoryWidgets.getOrPut(dashboardId) { mutableMapOf() }
                    map[widgetId] = CachedWidget(
                        widget_id = widgetId,
                        dashboard_id = dashboardId,
                        data_json = encryptedPayload,
                        updated_at = updatedAt
                    )
                }
                Unit
            }
        }
    }

    /**
     * Retrieves and decrypts all cached widget entries for a specific dashboard.
     *
     * @param dashboardId ID of the dashboard.
     * @return List of decrypted [CachedWidget] items associated with the dashboard.
     */
    fun getCachedWidgets(dashboardId: String): List<CachedWidget> {
        val db = database
        val rawRows = if (db != null) {
            db.appDatabaseQueries.getCachedWidgetsForDashboard(dashboardId).executeAsList()
        } else {
            val widgets = memoryWidgets[dashboardId]
            if (widgets != null) widgets.values.toList() else emptyList()
        }
        return rawRows.map { row ->
            val contextKey = "widget_cache:${row.widget_id}"
            val decrypted = vault.decryptValueResult(contextKey, row.data_json)
                .getOrElse { row.data_json }
            row.copy(data_json = decrypted)
        }
    }

    /**
     * Safely retrieves and decrypts all cached widget entries for a specific dashboard wrapped in a [Result].
     *
     * @param dashboardId ID of the dashboard.
     * @return [Result] containing the list of [CachedWidget] items or [io.healthplatform.pulsequery.core.error.PulseQueryError].
     */
    fun getCachedWidgetsResult(dashboardId: String): Result<List<CachedWidget>> =
        runCatchingPulse { getCachedWidgets(dashboardId) }

    /**
     * Deletes all cached widgets for a specific dashboard.
     *
     * @param dashboardId ID of the dashboard whose cached widgets should be removed.
     */
    fun clearDashboardWidgets(dashboardId: String) {
        val db = database
        if (db != null) {
            db.appDatabaseQueries.deleteCachedWidgetsForDashboard(dashboardId)
        } else {
            memoryWidgets.remove(dashboardId)
        }
    }

    /**
     * Safely deletes all cached widgets for a specific dashboard wrapped in a [Result].
     *
     * @param dashboardId ID of the dashboard whose cached widgets should be removed.
     * @return [Result] containing [Unit] on success or [io.healthplatform.pulsequery.core.error.PulseQueryError] on failure.
     */
    fun clearDashboardWidgetsResult(dashboardId: String): Result<Unit> =
        runCatchingPulse { clearDashboardWidgets(dashboardId) }

    /**
     * Deletes a single cached widget entry.
     *
     * @param widgetId ID of the widget to delete from cache.
     */
    fun clearWidget(widgetId: String) {
        val db = database
        if (db != null) {
            db.appDatabaseQueries.deleteCachedWidget(widgetId)
        } else {
            for (map in memoryWidgets.values) {
                map.remove(widgetId)
            }
        }
    }

    /**
     * Safely deletes a single cached widget entry wrapped in a [Result].
     *
     * @param widgetId ID of the widget to delete from cache.
     * @return [Result] containing [Unit] on success or [io.healthplatform.pulsequery.core.error.PulseQueryError] on failure.
     */
    fun clearWidgetResult(widgetId: String): Result<Unit> =
        runCatchingPulse { clearWidget(widgetId) }
}
