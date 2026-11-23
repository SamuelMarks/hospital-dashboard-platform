/**
 * TV Form Factor module providing 10-foot viewing distance layouts and D-pad navigation,
 * delegating state and dashboard retrieval to [TvDashboardViewModel].
 */
package io.healthplatform.pulsequery.ui.screens.tv

import androidx.compose.foundation.border
import androidx.compose.foundation.focusable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.SuggestionChipDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.NonRestartableComposable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.healthplatform.pulsequery.api.models.WidgetResponse
import io.healthplatform.pulsequery.core.model.VisualizationType
import io.healthplatform.pulsequery.core.result.runCatchingPulse
import io.healthplatform.pulsequery.di.LocalAppDependencies
import io.healthplatform.pulsequery.ui.components.DashboardGridSkeleton
import io.healthplatform.pulsequery.ui.components.WidgetSkeletonPlaceholder
import io.healthplatform.pulsequery.ui.components.asComposeString
import io.healthplatform.pulsequery.ui.screens.dashboard.extractWidgetSubtitle
import org.jetbrains.compose.resources.stringResource
import pulsequery.composeapp.generated.resources.Res
import pulsequery.composeapp.generated.resources.clinical_status_wallboard
import pulsequery.composeapp.generated.resources.exit_wallboard
import pulsequery.composeapp.generated.resources.live_telemetry_feed
import pulsequery.composeapp.generated.resources.no_telemetry_widgets
import pulsequery.composeapp.generated.resources.press_ok_to_inspect
import pulsequery.composeapp.generated.resources.tv_live_view_subtitle
import pulsequery.composeapp.generated.resources.tv_wallboard
import pulsequery.composeapp.generated.resources.use_dpad_to_select

/** Theme color token applied to tv surface bg. */
private val TV_SURFACE_BG = Color(0xFF0A0E14)
/** Theme color token applied to tv accent green. */
private val TV_ACCENT_GREEN = Color(0xFF4CAF50)
/** Theme color token applied to tv subtitle gray. */
private val TV_SUBTITLE_GRAY = Color(0xFF90A4AE)
/** Theme color token applied to tv chip bg. */
private val TV_CHIP_BG = Color(0xFF1E293B)
/** Theme color token applied to tv card idle bg. */
private val TV_CARD_IDLE_BG = Color(0xFF131B26)
/** Theme color token applied to tv card idle border. */
private val TV_CARD_IDLE_BORDER = Color(0xFF334155)
/** Theme color token applied to tv card subtitle color. */
private val TV_CARD_SUBTITLE_COLOR = Color(0xFF94A3B8)
/** Theme color token applied to tv viz chip bg. */
private val TV_VIZ_CHIP_BG = Color(0xFF1E3A2F)
/** Theme color token applied to tv viz chip fg. */
private val TV_VIZ_CHIP_FG = Color(0xFF81C784)
/** Theme color token applied to tv feed label color. */
private val TV_FEED_LABEL_COLOR = Color(0xFF64748B)
/** Theme color token applied to tv dpad idle color. */
private val TV_DPAD_IDLE_COLOR = Color(0xFF475569)
/** Layout dimension constant specifying tv header icon size. */
private val TV_HEADER_ICON_SIZE = 40.dp
/** Layout dimension constant specifying tv card width. */
private val TV_CARD_WIDTH = 420.dp
/** Layout dimension constant specifying tv card height. */
private val TV_CARD_HEIGHT = 340.dp
/** Compile-time constant defining tv card title font sp (`22`). */
private const val TV_CARD_TITLE_FONT_SP = 22
/** Compile-time constant defining tv wallboard message font sp (`24`). */
private const val TV_WALLBOARD_MESSAGE_FONT_SP = 24

/**
 * Resolves the TV wallboard header title, preferring the active dashboard name when available.
 *
 * @param dashboardName Active dashboard name, or null.
 * @param defaultTitle Localized fallback wallboard title.
 * @return Resolved wallboard header title.
 */
internal fun resolveTvWallboardTitle(dashboardName: String?, defaultTitle: String): String {
    return dashboardName ?: defaultTitle
}

/**
 * Builds the accessibility content description for a TV wallboard widget card.
 *
 * @param widgetTitle Title of the widget.
 * @return Accessibility announcement string.
 */
internal fun buildTvCardAccessibilityDescription(widgetTitle: String): String {
    return "TV Card: $widgetTitle"
}

/**
 * Requests initial D-pad focus on a [FocusRequester] when [isFirst] is true, safely catching layout exceptions.
 *
 * @param isFirst Whether the card is the first item in the carousel.
 * @param focusRequester Target [FocusRequester] instance.
 * @return [Result] indicating whether focus was requested cleanly.
 */
internal fun requestInitialTvCardFocus(
    isFirst: Boolean,
    focusRequester: FocusRequester
): Result<Unit> {
    return runCatchingPulse {
        if (isFirst) {
            focusRequester.requestFocus()
        }
    }
}

/**
 * TV Wallboard dashboard screen optimized for passive 10-foot nursing station displays,
 * featuring large high-contrast KPI cards and D-pad directional navigation focus states.
 *
 * @param onExit Optional callback to exit TV mode.
 * @param viewModel Optional [TvDashboardViewModel] instance for state orchestration.
 */
@Composable
@NonRestartableComposable
fun TvDashboardScreen(
    onExit: (() -> Unit)? = null,
    viewModel: TvDashboardViewModel? = null
) {
    val resolvedExit = onExit ?: {}
    val coroutineScope = rememberCoroutineScope()
    val dependencies = LocalAppDependencies.current
    val vm = remember(viewModel, coroutineScope, dependencies) {
        viewModel ?: TvDashboardViewModel(scope = coroutineScope, dependencies = dependencies)
    }

    val uiState by vm.state.collectAsState()

    LaunchedEffect(vm) {
        vm.performLoadDashboard()
    }

    Surface(
        color = TV_SURFACE_BG,
        modifier = Modifier.fillMaxSize()
    ) {
        TvDashboardContent(
            uiState = uiState,
            onExit = resolvedExit
        )
    }
}

/**
 * Renders the interior wallboard header and body content inside [TvDashboardScreen].
 *
 * @param uiState Current [TvDashboardUiState].
 * @param onExit Callback invoked when exiting wallboard mode.
 */
@Composable
private fun TvDashboardContent(
    uiState: TvDashboardUiState,
    onExit: () -> Unit
) {
    val headerTitle = resolveTvWallboardTitle(
        dashboardName = uiState.activeDashboard?.name,
        defaultTitle = stringResource(Res.string.clinical_status_wallboard)
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Tv,
                    contentDescription = stringResource(Res.string.tv_wallboard),
                    tint = TV_ACCENT_GREEN,
                    modifier = Modifier.size(TV_HEADER_ICON_SIZE)
                )
                Column {
                    Text(
                        text = headerTitle,
                        style = MaterialTheme.typography.headlineLarge.copy(
                            fontSize = 32.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = Color.White,
                        modifier = Modifier.semantics { heading() }
                    )
                    Text(
                        text = stringResource(Res.string.tv_live_view_subtitle),
                        style = MaterialTheme.typography.bodyLarge,
                        color = TV_SUBTITLE_GRAY
                    )
                }
            }
            SuggestionChip(
                onClick = onExit,
                label = { Text(stringResource(Res.string.exit_wallboard), color = Color.White) },
                colors = SuggestionChipDefaults.suggestionChipColors(containerColor = TV_CHIP_BG),
                modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        when {
            uiState.isLoading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .semantics { liveRegion = LiveRegionMode.Polite },
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(color = TV_ACCENT_GREEN, modifier = Modifier.size(64.dp))
                        DashboardGridSkeleton()
                    }
                }
            }
            uiState.errorMessage != null -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .semantics { liveRegion = LiveRegionMode.Assertive },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = uiState.errorMessage.asComposeString(),
                        color = MaterialTheme.colorScheme.error,
                        fontSize = TV_WALLBOARD_MESSAGE_FONT_SP.sp
                    )
                }
            }
            else -> {
                val widgets = uiState.activeDashboard?.widgets ?: emptyList()
                if (widgets.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(
                            stringResource(Res.string.no_telemetry_widgets),
                            color = Color.White,
                            fontSize = TV_WALLBOARD_MESSAGE_FONT_SP.sp
                        )
                    }
                } else {
                    TvWidgetCarousel(widgets = widgets)
                }
            }
        }
    }
}

/**
 * Horizontal carousel row displaying large TV cards with D-pad focus highlight support.
 *
 * @param widgets List of [WidgetResponse] instances to render.
 */
@Composable
fun TvWidgetCarousel(widgets: List<WidgetResponse>) {
    val scrollState = rememberScrollState()

    Row(
        modifier = Modifier
            .fillMaxSize()
            .horizontalScroll(scrollState),
        horizontalArrangement = Arrangement.spacedBy(24.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        widgets.forEachIndexed { index, widget ->
            TvCardItem(widget = widget, isFirst = index == 0)
        }
    }
}

/**
 * High-contrast card designed for 10-foot readability with D-pad focus visual cues.
 *
 * @param widget The widget payload to display.
 * @param isFirst Whether this item should request initial focus.
 */
@Composable
fun TvCardItem(widget: WidgetResponse, isFirst: Boolean = false) {
    var isFocused by remember { mutableStateOf(false) }
    val focusRequester = remember { FocusRequester() }
    val cardDesc = buildTvCardAccessibilityDescription(widget.title)

    LaunchedEffect(isFirst) {
        requestInitialTvCardFocus(isFirst, focusRequester)
    }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isFocused) TV_CHIP_BG else TV_CARD_IDLE_BG
        ),
        modifier = Modifier
            .width(TV_CARD_WIDTH)
            .height(TV_CARD_HEIGHT)
            .focusRequester(focusRequester)
            .onFocusChanged { isFocused = it.isFocused }
            .focusable()
            .border(
                width = if (isFocused) 3.dp else 1.dp,
                color = if (isFocused) TV_ACCENT_GREEN else TV_CARD_IDLE_BORDER,
                shape = RoundedCornerShape(16.dp)
            )
            .semantics {
                contentDescription = cardDesc
            }
    ) {
        TvCardItemBody(widget = widget, isFocused = isFocused)
    }
}

/**
 * Renders the interior content of [TvCardItem].
 *
 * @param widget The widget payload to display.
 * @param isFocused Whether this card currently holds D-pad focus.
 */
@Composable
private fun TvCardItemBody(
    widget: WidgetResponse,
    isFocused: Boolean
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Text(
                text = widget.title,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontSize = TV_CARD_TITLE_FONT_SP.sp,
                    fontWeight = FontWeight.Bold
                ),
                color = Color.White,
                maxLines = 1,
                modifier = Modifier.semantics { heading() }
            )
            extractWidgetSubtitle(widget)?.let { sub ->
                Text(
                    text = sub,
                    style = MaterialTheme.typography.bodySmall,
                    color = TV_CARD_SUBTITLE_COLOR,
                    maxLines = 2,
                    modifier = Modifier.testTag("widget_subtitle_${widget.id}")
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            SuggestionChip(
                onClick = {},
                label = { TvVisualizationChipLabel(visualization = widget.visualization) },
                colors = SuggestionChipDefaults.suggestionChipColors(containerColor = TV_VIZ_CHIP_BG)
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentAlignment = Alignment.Center
        ) {
            WidgetSkeletonPlaceholder(
                visualization = VisualizationType.fromWire(widget.visualization)
            )
            Text(
                text = stringResource(Res.string.live_telemetry_feed),
                style = MaterialTheme.typography.bodyLarge,
                color = TV_FEED_LABEL_COLOR
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (isFocused) {
                    stringResource(Res.string.press_ok_to_inspect)
                } else {
                    stringResource(Res.string.use_dpad_to_select)
                },
                style = MaterialTheme.typography.labelSmall,
                color = if (isFocused) TV_ACCENT_GREEN else TV_DPAD_IDLE_COLOR
            )
        }
    }
}

/**
 * Renders the uppercase visualization chip text inside [TvCardItemBody].
 *
 * @param visualization Raw visualization identifier string.
 */
@Composable
private fun TvVisualizationChipLabel(visualization: String) {
    Text(visualization.uppercase(), fontSize = 12.sp, color = TV_VIZ_CHIP_FG)
}
