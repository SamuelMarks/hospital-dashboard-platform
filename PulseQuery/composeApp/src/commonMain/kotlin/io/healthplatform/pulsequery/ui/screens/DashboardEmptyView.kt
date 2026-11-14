/**
 * Loading, error, empty-dashboard, empty-widget, and Add Widget call-to-action views for [DashboardScreen].
 */
package io.healthplatform.pulsequery.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Button
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.NonRestartableComposable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import io.healthplatform.pulsequery.ui.components.DashboardGridSkeleton
import org.jetbrains.compose.resources.stringResource
import pulsequery.composeapp.generated.resources.Res
import pulsequery.composeapp.generated.resources.add_widget_prompt_subtitle
import pulsequery.composeapp.generated.resources.add_widget_prompt_title
import pulsequery.composeapp.generated.resources.browse_template_marketplace
import pulsequery.composeapp.generated.resources.create_dashboard
import pulsequery.composeapp.generated.resources.dashboard_is_empty
import pulsequery.composeapp.generated.resources.no_dashboards_found
import pulsequery.composeapp.generated.resources.retry
import pulsequery.composeapp.generated.resources.source_custom_sql

/**
 * Renders the dashboard loading spinner and grid skeleton with polite live-region semantics.
 */
@Composable
internal fun DashboardLoadingView() {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
    ) {
        CircularProgressIndicator()
        DashboardGridSkeleton()
    }
}

/**
 * Renders an inline dashboard load error banner with a 48.dp Retry button.
 *
 * @param currentError Localized or diagnostic error message.
 * @param onRetryLoadDashboards Callback invoked when Retry is clicked.
 */
@Composable
@NonRestartableComposable
internal fun DashboardErrorView(
    currentError: String,
    onRetryLoadDashboards: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Assertive }
    ) {
        Text(
            text = currentError,
            color = MaterialTheme.colorScheme.error,
            textAlign = TextAlign.Center
        )
        Button(
            onClick = onRetryLoadDashboards,
            modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
        ) {
            Text(stringResource(Res.string.retry))
        }
    }
}

/**
 * Renders the empty state when the user has zero dashboards.
 *
 * @param onOpenCreateDashboard Callback invoked to open the Create Dashboard dialog.
 */
@Composable
internal fun DashboardNoDashboardsView(onOpenCreateDashboard: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = stringResource(Res.string.no_dashboards_found),
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.semantics { heading() }
        )
        Spacer(modifier = Modifier.height(16.dp))
        Button(
            onClick = onOpenCreateDashboard,
            modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
        ) {
            Text(stringResource(Res.string.create_dashboard))
        }
    }
}

/**
 * Renders the empty active dashboard view with [AddWidgetPromptCard].
 *
 * @param onAddWidget Callback invoked to launch the widget creation wizard.
 */
@Composable
@NonRestartableComposable
internal fun DashboardEmptyWidgetsView(onAddWidget: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically)
    ) {
        Text(
            text = stringResource(Res.string.dashboard_is_empty),
            modifier = Modifier.semantics { heading() }
        )
        AddWidgetPromptCard(onAddWidget = onAddWidget)
    }
}

/**
 * Prominent call-to-action card rendered when a dashboard has fewer than 2 widgets (`0` or `1` widget),
 * making it immediately obvious how to add a new widget from templates or custom SQL/Markdown.
 *
 * @param onAddWidget Callback invoked when the user clicks to add a widget.
 * @param modifier Optional [Modifier] applied to the card.
 */
@Composable
@NonRestartableComposable
fun AddWidgetPromptCard(
    onAddWidget: () -> Unit,
    modifier: Modifier = Modifier
) {
    val promptTitle = stringResource(Res.string.add_widget_prompt_title)
    val promptSubtitle = stringResource(Res.string.add_widget_prompt_subtitle)
    OutlinedCard(
        modifier = modifier
            .fillMaxWidth()
            .testTag("add_widget_cta_card")
            .semantics { contentDescription = promptTitle },
        colors = CardDefaults.outlinedCardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(32.dp)
            )
            Text(
                text = promptTitle,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
                modifier = Modifier.semantics { heading() }
            )
            Text(
                text = promptSubtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = onAddWidget,
                    modifier = Modifier
                        .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                        .testTag("cta_browse_templates_btn")
                ) {
                    Text(stringResource(Res.string.browse_template_marketplace))
                }
                OutlinedButton(
                    onClick = onAddWidget,
                    modifier = Modifier
                        .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                        .testTag("cta_custom_sql_btn")
                ) {
                    Text(stringResource(Res.string.source_custom_sql))
                }
            }
        }
    }
}
