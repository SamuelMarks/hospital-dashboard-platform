/**
 * @fileoverview Dashboard widget container component responsible for rendering the appropriate
 * visualization (table, chart, metric, pie, heatmap, scalar, markdown), SQL-to-visualization
 * compatibility validation, skeleton loading states, safe-mode error recovery, and widget toolbar actions.
 */
import { Component, input, output, inject, computed, linkedSignal, signal } from '@angular/core';
import { DOCUMENT } from '@angular/common';
import { MatCardModule } from '@angular/material/card';
import { MatIconModule } from '@angular/material/icon';
import { Router } from '@angular/router';
import { MatButtonModule } from '@angular/material/button';
import { MatDialog } from '@angular/material/dialog';
import { extractEventInputValue } from '../shared/utils/dom-event.utils';

import { DashboardStore } from '../dashboard/dashboard.store';
import { WidgetExecutionPayload } from '../dashboard/dashboard.models';
import { WidgetResponse } from '../api-client';
import { ConnectionStatusService } from '../core/health/connection-status.service';
import {
  ProcessorCatalogService,
  ProcessorOption,
} from '../shared/services/processor-catalog.service';
import {
  SkeletonLoaderComponent,
  SkeletonVariant,
} from '../shared/components/skeleton-loader.component';
import { ErrorBoundaryDirective } from '../core/error/error-boundary.directive';
import { ConfirmDialogComponent } from '../shared/components/dialogs/confirm-dialog.component';

import { VizTableComponent } from '../shared/visualizations/viz-table/viz-table.component';
import { VizMetricComponent } from '../shared/visualizations/viz-metric/viz-metric.component';
import { VizChartComponent } from '../shared/visualizations/viz-chart/viz-chart.component';
import { VizPieComponent } from '../shared/visualizations/viz-pie/viz-pie.component';
import { VizHeatmapComponent } from '../shared/visualizations/viz-heatmap/viz-heatmap.component';
import { VizScalarComponent } from '../shared/visualizations/viz-scalar/viz-scalar.component';
import { VizMarkdownComponent } from '../shared/visualizations/viz-markdown/viz-markdown.component';
import { WidgetErrorStateComponent } from './widget-error-state.component';
import { WidgetHeaderActionsComponent } from './widget-header-actions.component';
import { WidgetNaturalQueryBarComponent } from './widget-natural-query-bar.component';
import {
  CanonicalVisualizationType,
  formatVizLabel,
  NormalizedVisualizationType,
  normalizeVisualizationType,
  validateVisualizationCompatibility,
} from '../shared/visualizations/viz-compatibility.utils';
import { serializeTableToCsv, triggerBlobDownload } from '../shared/utils/csv-export.utils';
import { hasActiveCdkOverlay } from '../core/accessibility/cdk-overlay-state.utils';
import {
  extractExecutionErrorMessage,
  extractMarkdownContent,
  extractTabularExportRows,
  narrowRecordPayload,
  parseChartConfig,
  parseMetricConfig,
  parseMetricData,
  parseScalarData,
  parseSqlWidgetConfig,
  parseTableConfig,
  parseTableDataSet,
} from './widget-data.guards';

/**
 * Default placeholder widget configuration used before a parent component binds `[widget]`.
 */
const DEFAULT_WIDGET: WidgetResponse = {
  id: '',
  dashboard_id: '',
  title: '',
  type: 'SQL',
  visualization: 'table',
  config: {},
};

/**
 * Renders a single dashboard widget card with dynamic visualization switching,
 * SQL-to-visualization compatibility validation, and error recovery.
 */
@Component({
  selector: 'app-widget',
  imports: [
    MatCardModule,
    MatIconModule,
    MatButtonModule,
    SkeletonLoaderComponent,
    ErrorBoundaryDirective,
    VizTableComponent,
    VizMetricComponent,
    VizChartComponent,
    VizPieComponent,
    VizHeatmapComponent,
    VizScalarComponent,
    VizMarkdownComponent,
    WidgetHeaderActionsComponent,
    WidgetNaturalQueryBarComponent,
    WidgetErrorStateComponent,
  ],

  host: {
    tabindex: '0',
    role: 'region',
    class: 'widget-host',
    '[attr.aria-label]': 'widgetInput().title || "Dashboard widget"',
    '(keydown.escape)': 'onEscape($event)',
    '(focus)': 'onFocus()',
    '(blur)': 'onBlur()',
  },
  templateUrl: './widget.component.html',
  styleUrl: './widget.component.scss',
})
export class WidgetComponent {
  /** Active dashboard state store. */
  private readonly store = inject(DashboardStore);
  /** Material dialog service for confirmation modals. */
  private readonly dialog = inject(MatDialog);
  /** Angular router for navigating to the scenario simulator. */
  private readonly router = inject(Router);
  /** Injected DOM document reference. */
  private readonly document = inject(DOCUMENT);
  /** Processor catalog service providing `SQL [no model]`, Ollama, and `any-llm` options. */
  readonly processorCatalog = inject(ProcessorCatalogService);
  /** Service monitoring backend and database connection health. */
  readonly connectionService = inject(ConnectionStatusService);

  /** Widget configuration and metadata model passed from the parent dashboard grid. */
  readonly widgetInput = input<WidgetResponse>(DEFAULT_WIDGET, { alias: 'widget' });
  /** Optional preview execution payload override used by the Widget Builder live preview step. */
  readonly dataOverride = input<WidgetExecutionPayload>(undefined);
  /** Whether the widget host element currently holds DOM keyboard/pointer focus. */
  readonly isHostFocused = signal(false);
  /** Emits when the user clicks the edit action on the widget. */
  readonly edit = output<void>();
  /** Emits when the user clicks the duplicate action on the widget. */
  readonly duplicate = output<void>();
  /** Emits when the user requests to delete the widget. */
  readonly delete = output<void>();

  /** Optional temporary visualization override selected from the incompatibility fallback banner. */
  readonly fallbackVizOverride = linkedSignal<NormalizedVisualizationType | null>(() => {
    this.widgetInput();
    return null;
  });

  /** Whether this specific widget is currently refreshing its data. */
  readonly isLoadingLocal = computed(() => this.store.isWidgetLoading()(this.widgetInput().id));
  /** Raw execution result payload for this widget from `dataOverride` or the dashboard store. */
  readonly rawResult = computed(() =>
    narrowRecordPayload(this.dataOverride() ?? this.store.dataMap()[this.widgetInput().id]),
  );
  /** Signal indicating whether the parent dashboard is in edit mode. */
  readonly isEditMode = this.store.isEditMode;
  /** Whether this widget currently holds keyboard/selection focus in the dashboard store. */
  readonly isFocused = computed(() => this.store.focusedWidgetId() === this.widgetInput().id);
  /** Computed localized label for the focus/fullscreen toggle button. */
  readonly focusLabel = computed(() =>
    this.isFocused()
      ? $localize`:@@msg_minimize_2a6f9d:Minimize`
      : $localize`:@@msg_full_screen_8481a2:Full Screen`,
  );

  /** Execution error message extracted from the widget's latest result payload, if any. */
  readonly errorMessage = computed(() => extractExecutionErrorMessage(this.rawResult()));

  /** Whether the widget error indicates a missing DuckDB table. */
  readonly isMissingTableError = computed(() => {
    const err = this.errorMessage();
    return err ? err.includes('does not exist') || err.includes('TABLE_NOT_FOUND') : false;
  });

  /** Whether the widget error indicates the database engine is locked or unavailable. */
  readonly isDbUnavailableError = computed(() => {
    const err = this.errorMessage();
    return err
      ? err.includes('DATABASE_ERROR') || err.includes('database engine') || err.includes('locked')
      : false;
  });

  /** Normalized canonical visualization type identifier for template switching. */
  readonly visualizationType = computed<NormalizedVisualizationType>(() => {
    const override = this.fallbackVizOverride();
    if (override) {
      return override;
    }
    return normalizeVisualizationType(this.widgetInput().visualization, this.widgetInput().type);
  });

  /** Resolves the widget's subtitle or caption from top-level `subtitle` or `config` metadata. */
  readonly widgetSubtitle = computed<string | null>(() => {
    const w = this.widgetInput();
    if (typeof w.subtitle === 'string' && w.subtitle.trim().length > 0) {
      return w.subtitle.trim();
    }
    const cfg = w.config;
    const rawSub = cfg?.['subtitle'];
    if (typeof rawSub === 'string' && rawSub.trim().length > 0) {
      return rawSub.trim();
    }
    const rawDesc = cfg?.['description'];
    if (typeof rawDesc === 'string' && rawDesc.trim().length > 0) {
      return rawDesc.trim();
    }
    return null;
  });

  /** Skeleton loader variant matching the widget's visualization type. */
  readonly skeletonType = computed<SkeletonVariant>(() => {
    const viz = this.visualizationType();
    if (viz === 'bar_chart' || viz === 'line_chart') return 'chart';
    if (viz === 'pie_chart') return 'pie';
    if (viz === 'heatmap') return 'heatmap';
    if (viz === 'metric' || viz === 'scalar') return 'metric';
    if (viz === 'table') return 'table';
    return 'card';
  });

  /** Execution result typed as a `TableDataSet` for tabular and chart visualizations. */
  readonly typedDataAsTable = computed(() => parseTableDataSet(this.rawResult()));
  /** Execution result typed as `MetricData` for KPI metric visualizations. */
  readonly typedDataAsMetric = computed(() => parseMetricData(this.rawResult()));
  /** Execution result typed as `ScalarData` for scalar gauge visualizations. */
  readonly typedDataAsScalar = computed(() => parseScalarData(this.rawResult()));
  /** Visualization configuration dictionary extracted from the widget model. */
  readonly chartConfig = computed(() => parseChartConfig(this.widgetInput().config));
  /** Table threshold configuration extracted from the widget model. */
  readonly tableConfig = computed(() => parseTableConfig(this.widgetInput().config));
  /** Metric threshold configuration extracted from the widget model. */
  readonly metricConfig = computed(() => parseMetricConfig(this.widgetInput().config));
  /** Markdown content string extracted from the widget configuration. */
  readonly markdownContent = computed(() => extractMarkdownContent(this.widgetInput().config));

  /**
   * SQL-to-visualization compatibility evaluation for the active widget and dataset.
   */
  readonly compatibility = computed(() =>
    validateVisualizationCompatibility(
      this.visualizationType(),
      this.typedDataAsTable(),
      this.chartConfig(),
      this.widgetInput().type,
    ),
  );

  /**
   * Switches the rendered visualization in-place to a compatible suggested representation.
   *
   * @param viz - Suggested canonical visualization type.
   */
  switchToSuggestedViz(viz: CanonicalVisualizationType): void {
    this.fallbackVizOverride.set(viz);
  }

  /**
   * Formats a suggested canonical visualization type into a localized button label.
   *
   * @param viz - Suggested canonical visualization type.
   * @returns Localized display label.
   */
  formatSuggestedVizLabel(viz: CanonicalVisualizationType): string {
    return formatVizLabel(viz);
  }

  /** Strongly typed SQL configuration fields parsed from `widgetInput().config`. */
  readonly sqlConfig = computed(() => parseSqlWidgetConfig(this.widgetInput().config));

  /** Whether this widget is configured to accept interactive natural text input on the dashboard. */
  readonly allowsNaturalText = computed(() => this.sqlConfig().allowNaturalText);

  /** Configured processor identifier (`'SQL'`, `'ollama:<model>'`, or `'<provider>:<model>'`). */
  readonly configuredProcessor = computed(() => this.sqlConfig().processor);

  /** Active processor identifier bound to the widget's interactive execution bar. */
  readonly activeProcessor = linkedSignal<string>(() => this.configuredProcessor());

  /** Selectable processor options for the interactive widget bar (always includes `SQL [no model]`). */
  readonly availableProcessors = computed<ProcessorOption[]>(() =>
    this.processorCatalog.processors(),
  );

  /**
   * Updates `activeProcessor` from the widget processor selector dropdown.
   *
   * @param event - DOM change event from the processor `<select>` element.
   */
  updateActiveProcessor(event: Event): void {
    const val = extractEventInputValue(event).trim();
    if (val) {
      this.activeProcessor.set(val);
    }
  }

  /** Current user-entered natural text (or SQL) inside the widget input bar. */
  readonly naturalTextInput = linkedSignal<string>(() => this.sqlConfig().naturalTextPrompt);

  /** Placeholder text displayed in the widget's natural text input field. */
  readonly placeholderText = computed(() => {
    const custom = this.sqlConfig().placeholderText;
    if (custom) {
      return custom;
    }
    return this.activeProcessor() === 'SQL'
      ? $localize`:@@msg_enter_duckdb_sql_query_8b8aef:Enter DuckDB SQL query...`
      : $localize`:@@msg_ask_in_natural_language_534c89:Ask in natural language...`;
  });

  /** SQL query generated by the LLM during the latest natural-text execution (null when direct SQL is used). */
  readonly generatedSql = computed(() => {
    if (this.processorUsed().toUpperCase() === 'SQL') {
      return null;
    }
    const raw: unknown = this.rawResult()?.['generated_sql'];
    return typeof raw === 'string' && raw.length > 0 ? raw : null;
  });

  /** Processor identifier used for the most recent execution. */
  readonly processorUsed = computed(() => {
    const raw: unknown = this.rawResult()?.['processor_used'];
    return typeof raw === 'string' && raw.length > 0 ? raw : this.activeProcessor();
  });

  /** Localized display label for `processorUsed()` in the widget header chip. */
  readonly processorDisplayLabel = computed(() => {
    const proc = this.processorUsed();
    return proc === 'SQL' ? $localize`:@@msg_sql_no_model_f2e3b4:SQL [no model]` : proc;
  });

  /**
   * Updates `naturalTextInput` from a DOM input event.
   *
   * @param event - DOM input event from the natural text field.
   */
  updateNaturalTextInput(event: Event): void {
    this.naturalTextInput.set(extractEventInputValue(event));
  }

  /**
   * Submits the current `naturalTextInput` to the backend via `DashboardStore.refreshWidget`
   * using `activeProcessor()`.
   */
  submitNaturalText(): void {
    const text = this.naturalTextInput().trim();
    if (!text) return;
    this.store.refreshWidget(this.widgetInput().id, true, {
      naturalText: text,
      processor: this.activeProcessor(),
    });
  }

  /** Triggers an immediate data refresh for this widget. */
  manualRefresh(): void {
    this.store.refreshWidget(this.widgetInput().id);
  }

  /** Opens the system connection diagnostics dialog. */
  openDiagnostics(): void {
    this.connectionService.openDiagnosticsDialog();
  }

  /** Navigates to the optimization workspace pre-populated with this widget's SQL query or template ID. */
  simulateWidget(): void {
    const widget = this.widgetInput();
    const cfg = this.sqlConfig();
    if (widget.type === 'SQL' && cfg.query) {
      this.router.navigate(['/optimization'], {
        queryParams: { prompt: cfg.query },
      });
    } else if (widget.type === 'TEMPLATE' && cfg.templateId) {
      this.router.navigate(['/optimization'], {
        queryParams: { templateId: cfg.templateId },
      });
    }
  }

  /** Toggles the focused state of this widget in the dashboard store. */
  toggleFocus(): void {
    const id = this.widgetInput().id;
    const current = this.store.focusedWidgetId();
    this.store.setFocusedWidget(current === id ? null : id);
  }

  /**
   * Handles the Escape key press to clear widget fullscreen focus when no higher-layer CDK dialog/menu overlay is open.
   *
   * @param event - Keyboard event triggered by pressing Escape.
   */
  onEscape(event: Event): void {
    if (this.isFocused() && !hasActiveCdkOverlay(this.document)) {
      event.stopPropagation();
      this.store.setFocusedWidget(null);
    }
  }

  /**
   * Marks the widget host element as focused when it receives DOM focus.
   *
   * @param _event - Optional DOM focus event.
   */
  onFocus(_event?: FocusEvent): void {
    this.isHostFocused.set(true);
  }

  /**
   * Clears the host focus indicator when DOM focus leaves the widget host element.
   *
   * @param _event - Optional DOM blur event.
   */
  onBlur(_event?: FocusEvent): void {
    this.isHostFocused.set(false);
  }

  /** Prompts for confirmation and resets the widget configuration to safe-mode defaults. */
  resetWidget(): void {
    this.dialog
      .open(ConfirmDialogComponent, {
        data: {
          title: $localize`:@@msg_reset_widget_ec55ba:Reset Widget`,
          message: $localize`:@@msg_this_will_reset_configuration_to_cbdb99:This will reset configuration to defaults. Continue?`,
          isDestructive: true,
          confirmJson: $localize`:@@msg_reset_374cab:Reset`,
        },
      })
      .afterClosed()
      .subscribe((res) => {
        if (res) {
          this.store.resetWidgetToSafeMode(this.widgetInput());
        }
      });
  }

  /**
   * Exports the widget's current tabular dataset to a downloadable CSV file.
   */
  exportWidgetData(): void {
    const raw = extractTabularExportRows(this.rawResult());
    const csvContent = serializeTableToCsv(raw);
    if (!csvContent) return;

    const blob = new Blob([csvContent], { type: 'text/csv' });
    const filename = `${this.widgetInput().title || 'widget'}_export.csv`;
    triggerBlobDownload(this.document, blob, filename, false);
  }
}
