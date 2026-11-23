/**
 * Export dropdown menu and multi-format export orchestration (`pdf`, `csv`, `json`) for [DashboardScreen].
 */
package io.healthplatform.pulsequery.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import io.healthplatform.pulsequery.di.AppDependencies
import io.healthplatform.pulsequery.saveFileToDevice
import io.healthplatform.pulsequery.ui.screens.dashboard.DashboardExportHelper
import org.jetbrains.compose.resources.stringResource
import pulsequery.composeapp.generated.resources.Res
import pulsequery.composeapp.generated.resources.export_csv_failed
import pulsequery.composeapp.generated.resources.export_csv_snapshot
import pulsequery.composeapp.generated.resources.export_dashboard
import pulsequery.composeapp.generated.resources.export_json_failed
import pulsequery.composeapp.generated.resources.export_json_snapshot
import pulsequery.composeapp.generated.resources.export_pdf_failed
import pulsequery.composeapp.generated.resources.export_pdf_report

/**
 * Resolves the export failure message, falling back to [fallbackErrorMsg] when [errorMessage] is null.
 *
 * @param errorMessage Exception message or null.
 * @param fallbackErrorMsg Localized fallback error string.
 * @return Non-null error message string.
 */
internal fun resolveExportErrorMessage(
    errorMessage: String?,
    fallbackErrorMsg: String
): String {
    return errorMessage ?: fallbackErrorMsg
}

/**
 * Executes a dashboard export format (`pdf`, `csv`, or `json`), persists the exported artifact
 * locally and to device storage via [deviceSaver], and returns the resulting snackbar status message.
 *
 * @param dashboardId Target dashboard ID.
 * @param format Export format (`pdf`, `csv`, or `json`).
 * @param fallbackErrorMsg Localized fallback error string when export fails without a message.
 * @param dependencies Active [AppDependencies] providing [io.healthplatform.pulsequery.api.apis.DashboardsApi] and [io.healthplatform.pulsequery.database.KeyValueStorage].
 * @param deviceSaver Function persisting bytes to the device file system.
 * @return Status message to display in the snackbar.
 */
internal suspend fun performDashboardExportAction(
    dashboardId: String,
    format: String,
    fallbackErrorMsg: String,
    dependencies: AppDependencies,
    deviceSaver: (String, String, ByteArray) -> Result<String> = ::saveFileToDevice
): String {
    val label = format.uppercase()
    val isPdf = format.equals("pdf", ignoreCase = true)
    val exportResult = if (isPdf) {
        DashboardExportHelper.exportDashboardPdf(dashboardId, dependencies.dashboardsApi)
    } else {
        DashboardExportHelper.exportDashboard(dashboardId, format, dependencies.dashboardsApi)
    }
    return exportResult.fold(
        onSuccess = { artifact ->
            val cachePayload = if (isPdf) "binary_pdf_cached" else artifact.content
            val cacheRes = DashboardExportHelper.saveExportedFile(
                artifact.filename,
                cachePayload,
                dependencies.keyValueStorage
            )
            cacheRes.fold(onSuccess = {}, onFailure = {})
            val saveRes = deviceSaver(artifact.filename, artifact.mimeType, artifact.bytes)
            val prefix = if (isPdf) "Report" else label
            if (saveRes.isSuccess) {
                "$prefix saved to ${artifact.filename}"
            } else {
                "$prefix exported locally: ${artifact.filename}"
            }
        },
        onFailure = { err ->
            resolveExportErrorMessage(err.message, fallbackErrorMsg)
        }
    )
}

/**
 * Renders the Export Dashboard icon button and format dropdown menu (`PDF`, `CSV`, `JSON`).
 *
 * @param dashboardId Active dashboard UUID.
 * @param onExportFormat Callback invoked with `(dashboardId, format, fallbackErrorMsg)` when a format is selected.
 */
@Composable
internal fun DashboardExportDropdownButton(
    dashboardId: String,
    onExportFormat: (String, String, String) -> Unit
) {
    var showExportMenu by remember { mutableStateOf(false) }
    val errExportPdf = stringResource(Res.string.export_pdf_failed)
    val errExportCsv = stringResource(Res.string.export_csv_failed)
    val errExportJson = stringResource(Res.string.export_json_failed)

    Box {
        IconButton(onClick = { showExportMenu = true }) {
            Icon(
                Icons.Filled.FileDownload,
                contentDescription = stringResource(Res.string.export_dashboard)
            )
        }
        DropdownMenu(
            expanded = showExportMenu,
            onDismissRequest = { showExportMenu = false }
        ) {
            DropdownMenuItem(
                text = { Text(stringResource(Res.string.export_pdf_report)) },
                onClick = {
                    showExportMenu = false
                    onExportFormat(dashboardId, "pdf", errExportPdf)
                }
            )
            DropdownMenuItem(
                text = { Text(stringResource(Res.string.export_csv_snapshot)) },
                onClick = {
                    showExportMenu = false
                    onExportFormat(dashboardId, "csv", errExportCsv)
                }
            )
            DropdownMenuItem(
                text = { Text(stringResource(Res.string.export_json_snapshot)) },
                onClick = {
                    showExportMenu = false
                    onExportFormat(dashboardId, "json", errExportJson)
                }
            )
        }
    }
}
