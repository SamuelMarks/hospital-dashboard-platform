/**
 * Dashboard Export Helper module providing cross-platform file export actions
 * returning typed [Result] and [PulseQueryError] instances.
 */
package io.healthplatform.pulsequery.ui.screens.dashboard

import io.healthplatform.pulsequery.api.apis.DashboardsApi
import io.healthplatform.pulsequery.core.error.PulseQueryError
import io.healthplatform.pulsequery.core.result.mapError
import io.healthplatform.pulsequery.database.KeyValueStorage

/**
 * Immutable artifact payload returned from a successful dashboard export operation.
 *
 * @property format Export wire format (`"json"`, `"csv"`, or `"pdf"`).
 * @property content Textual payload content for JSON or CSV exports.
 * @property bytes Binary payload bytes for file saving across platforms.
 * @property filename Suggested destination filename including file extension.
 * @property mimeType Standard MIME content type for the exported file.
 */
class DashboardExportArtifact(
    val format: String,
    val content: String = "",
    val bytes: ByteArray = ByteArray(0),
    val filename: String = "",
    val mimeType: String = "application/json"
)

/**
 * Helper object providing export capabilities for Dashboards in JSON, CSV, and PDF formats.
 */
object DashboardExportHelper {
    /**
     * Fetches the exported dashboard data from the backend API wrapped in a [Result].
     *
     * @param dashboardId The UUID of the dashboard to export.
     * @param format Export format: `"json"` or `"csv"`.
     * @param dashboardsApi Constructor-injected [DashboardsApi] client.
     * @return [Result] containing [DashboardExportArtifact] on success or [PulseQueryError] on failure.
     */
    suspend fun exportDashboard(
        dashboardId: String,
        format: String = "json",
        dashboardsApi: DashboardsApi
    ): Result<DashboardExportArtifact> {
        return dashboardsApi
            .exportDashboardApiV1DashboardsDashboardIdExportGet(dashboardId, format)
            .map { content ->
                val isCsv = format.equals("csv", ignoreCase = true)
                val extension = if (isCsv) "csv" else "json"
                val mime = if (isCsv) "text/csv" else "application/json"
                val filename = "dashboard-$dashboardId.$extension"
                DashboardExportArtifact(
                    format = format,
                    content = content,
                    bytes = content.encodeToByteArray(),
                    filename = filename,
                    mimeType = mime
                )
            }
            .mapError { err ->
                if (err is PulseQueryError.Http) {
                    PulseQueryError.fromHttpStatus(
                        err.statusCode,
                        "Export failed with HTTP ${err.statusCode}"
                    )
                } else {
                    err
                }
            }
    }

    /**
     * Fetches the exported dashboard clinical PDF report from the backend API wrapped in a [Result].
     *
     * @param dashboardId The UUID of the dashboard to export as a formatted clinical PDF.
     * @param dashboardsApi Constructor-injected [DashboardsApi] client.
     * @return [Result] containing binary [DashboardExportArtifact] on success or [PulseQueryError] on failure.
     */
    suspend fun exportDashboardPdf(
        dashboardId: String,
        dashboardsApi: DashboardsApi
    ): Result<DashboardExportArtifact> {
        return dashboardsApi
            .exportDashboardPdfApiV1DashboardsDashboardIdExportPdfGet(dashboardId)
            .map { bytes ->
                val filename = "clinical-report-$dashboardId.pdf"
                DashboardExportArtifact(
                    format = "pdf",
                    bytes = bytes,
                    filename = filename,
                    mimeType = "application/pdf"
                )
            }
            .mapError { err ->
                if (err is PulseQueryError.Http) {
                    PulseQueryError.fromHttpStatus(
                        err.statusCode,
                        "PDF export failed with HTTP ${err.statusCode}"
                    )
                } else {
                    err
                }
            }
    }

    /**
     * Persists or stages exported content into the supplied [keyValueStorage].
     *
     * @param filename Target filename.
     * @param content Exported payload string.
     * @param keyValueStorage Encrypted [KeyValueStorage] instance, or null when offline storage is uninitialized.
     * @return [Result] of [Unit] on success, or a [PulseQueryError.Storage.WriteFailure] on failure.
     */
    fun saveExportedFile(
        filename: String,
        content: String,
        keyValueStorage: KeyValueStorage?
    ): Result<Unit> {
        if (keyValueStorage == null) {
            return Result.success(Unit)
        }
        return keyValueStorage.saveResult("export_$filename", content).fold(
            onSuccess = { Result.success(Unit) },
            onFailure = { error ->
                Result.failure(PulseQueryError.Storage.WriteFailure(filename, "keyValueStorage", error))
            }
        )
    }
}
