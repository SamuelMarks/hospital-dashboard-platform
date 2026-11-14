/**
 * Submission status views (loading, submitting, success confirmation, error retry)
 * and action footer bar for the widget creation wizard.
 */
package io.healthplatform.pulsequery.ui.screens.wizard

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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.NonRestartableComposable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import io.healthplatform.pulsequery.ui.components.TemplateListSkeleton
import org.jetbrains.compose.resources.stringResource
import pulsequery.composeapp.generated.resources.Res
import pulsequery.composeapp.generated.resources.back
import pulsequery.composeapp.generated.resources.create_widget_button
import pulsequery.composeapp.generated.resources.creating_widget
import pulsequery.composeapp.generated.resources.loading_templates
import pulsequery.composeapp.generated.resources.ok
import pulsequery.composeapp.generated.resources.retry
import pulsequery.composeapp.generated.resources.widget_created_success

/**
 * Renders the Back and Create Widget footer buttons with 48.dp touch targets.
 *
 * @param onBack Callback invoked when Back is clicked.
 * @param onSubmit Callback invoked when Create Widget is clicked.
 */
@Composable
@NonRestartableComposable
internal fun WizardActionFooterRow(
    onBack: () -> Unit,
    onSubmit: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        OutlinedButton(
            onClick = onBack,
            modifier = Modifier.weight(1f).defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
        ) {
            Text(stringResource(Res.string.back))
        }

        Button(
            onClick = onSubmit,
            modifier = Modifier.weight(1f).defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
        ) {
            Text(stringResource(Res.string.create_widget_button))
        }
    }
}

/**
 * Renders the initial template loading skeleton and polite live-region progress indicator.
 */
@Composable
internal fun WizardLoadingStepView() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .semantics { liveRegion = LiveRegionMode.Polite },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Spacer(modifier = Modifier.height(8.dp))
        CircularProgressIndicator()
        Text(stringResource(Res.string.loading_templates))
        TemplateListSkeleton()
    }
}

/**
 * Renders the widget submission progress indicator.
 */
@Composable
internal fun WizardSubmittingStepView() {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
    ) {
        CircularProgressIndicator()
        Text(stringResource(Res.string.creating_widget))
    }
}

/**
 * Renders the widget creation confirmation view.
 *
 * @param onComplete Callback invoked when OK is clicked.
 */
@Composable
@NonRestartableComposable
internal fun WizardSuccessStepView(onComplete: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier
            .padding(24.dp)
            .semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite }
    ) {
        Icon(
            imageVector = Icons.Default.CheckCircle,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(64.dp)
        )
        Text(
            text = stringResource(Res.string.widget_created_success),
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.semantics { heading() }
        )
        Button(
            onClick = onComplete,
            modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
        ) {
            Text(stringResource(Res.string.ok))
        }
    }
}

/**
 * Renders the error state view with a Retry action button.
 *
 * @param message Localized or diagnostic error message.
 * @param onRetry Callback invoked when Retry is clicked.
 */
@Composable
@NonRestartableComposable
internal fun WizardErrorStepView(
    message: String,
    onRetry: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier
            .padding(24.dp)
            .semantics { liveRegion = LiveRegionMode.Assertive }
    ) {
        Text(
            text = message,
            color = MaterialTheme.colorScheme.error,
            textAlign = TextAlign.Center
        )
        Button(
            onClick = onRetry,
            modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
        ) {
            Text(stringResource(Res.string.retry))
        }
    }
}
