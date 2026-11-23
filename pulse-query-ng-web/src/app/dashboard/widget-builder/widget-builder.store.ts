/**
 * @fileoverview Signal-based store for the Widget Builder wizard (`WidgetBuilderComponent`).
 *
 * Composes `WidgetBuilderMarketplaceStore` for template marketplace discovery and
 * `widget-builder-draft.utils` for client-memory draft initialization, preview merging,
 * SQL compatibility evaluation, and final widget persistence.
 */

import { DestroyRef, Service, computed, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { MatStepper } from '@angular/material/stepper';
import { finalize } from 'rxjs/operators';
import {
  AiService,
  DashboardsService,
  TemplateResponse,
  WidgetResponse,
  WidgetUpdate,
} from '../../api-client';
import { LoggerService } from '../../core/logging/logger.service';
import { interpolateSqlTemplate } from '../dashboard-grid-layout.utils';
import { extractWidgetColumns } from '../dashboard.models';
import { DashboardStore } from '../dashboard.store';
import {
  normalizeVisualizationType,
  VisualizationCompatibilityResult,
} from '../../shared/visualizations/viz-compatibility.utils';
import { parseTableDataSet, narrowRecordPayload } from '../../widget/widget-data.guards';
import { VisualizationOption } from './widget-builder-visualize-step.component';
import {
  buildPreviewWidgetSnapshot,
  buildWidgetCreatePayload,
  CANONICAL_VISUALIZATIONS,
  createInitialDraftWidget,
  evaluateDraftVizCompatibility,
  extractDraftStringField,
  LOCAL_DRAFT_WIDGET_ID,
  WidgetBuilderVizFormValue,
} from './widget-builder-draft.utils';
import { WidgetBuilderMarketplaceStore } from './widget-builder-marketplace.store';

export { CANONICAL_VISUALIZATIONS, LOCAL_DRAFT_WIDGET_ID } from './widget-builder-draft.utils';

/**
 * Signal-based store managing `WidgetBuilderComponent` wizard state and API interactions.
 */
@Service()
export class WidgetBuilderStore {
  /** DestroyRef used for declarative RxJS stream teardown. */
  private readonly destroyRef = inject(DestroyRef);
  /** Dashboard CRUD API client. */
  private readonly dashboardApi = inject(DashboardsService);
  /** AI single-query preview execution API client. */
  private readonly aiApi = inject(AiService);
  /** Active dashboard state store. */
  private readonly dashboardStore = inject(DashboardStore);
  /** Centralized diagnostic logger. */
  private readonly logger = inject(LoggerService);
  /** Delegated Marketplace Template discovery and filtering sub-store. */
  private readonly marketplaceStore = inject(WidgetBuilderMarketplaceStore);

  /** Active wizard mode (Template vs Custom). */
  readonly activeMode = signal<'template' | 'custom' | null>(null);
  /** Currently selected template object. */
  readonly selectedTemplate = signal<TemplateResponse | null>(null);
  /** Currently selected custom type. */
  readonly selectedCustomType = signal<'SQL' | 'HTTP' | 'TEXT' | null>(null);
  /** The client-memory (or persisted) draft widget being configured. */
  readonly draftWidget = signal<WidgetResponse | null>(null);
  /** Whether the widget allows the user to enter natural text on the dashboard. */
  readonly allowNaturalText = signal<boolean>(false);
  /** Selected processor ID (`'SQL'`, `'ollama:<model>'`, or `'<provider>:<model>'`). */
  readonly selectedProcessor = signal<string>('SQL');
  /** Default or saved natural text prompt for this widget. */
  readonly naturalTextPrompt = signal<string>('');
  /** Optional custom placeholder text for the widget's natural text input. */
  readonly placeholderText = signal<string>('');

  /** List of available templates delegated to `WidgetBuilderMarketplaceStore`. */
  readonly templates = this.marketplaceStore.templates;
  /** Template loading state delegated to `WidgetBuilderMarketplaceStore`. */
  readonly loadingTemplates = this.marketplaceStore.loadingTemplates;
  /** Global busy/saving state. */
  readonly isBusy = signal(false);
  /** Filter categories for templates delegated to `WidgetBuilderMarketplaceStore`. */
  readonly categories = this.marketplaceStore.categories;
  /** Currently active category filter delegated to `WidgetBuilderMarketplaceStore`. */
  readonly selectedCategory = this.marketplaceStore.selectedCategory;
  /** Debounced template search query signal delegated to `WidgetBuilderMarketplaceStore`. */
  readonly searchQuery = this.marketplaceStore.searchQuery;

  /** ID of the selected template. */
  readonly selectedTemplateId = computed(() => this.selectedTemplate()?.id);
  /** ID of the current draft widget. */
  readonly draftWidgetId = computed(() => this.draftWidget()?.id);
  /** Parameters schema from selected template. */
  readonly paramsSchema = computed(() => this.selectedTemplate()?.parameters_schema || {});

  /** Computed property resolving the current widget type active in the builder. */
  readonly currentType = computed(() => this.draftWidget()?.type || 'SQL');
  /** Alias for template usage to match `selectedType()` calls in HTML. */
  readonly selectedType = this.currentType;

  /** Parameter values for template injection. */
  readonly templateParams = signal<Record<string, unknown>>({});
  /** Validity of the parameter form. */
  readonly templateFormValid = signal(true);

  /** Signal model for visual configurations. */
  readonly vizFormModel = signal<WidgetBuilderVizFormValue>({
    title: '',
    subtitle: '',
    xKey: null,
    yKey: null,
  });

  /** Canonical list of supported visualizations. */
  readonly visualizations: VisualizationOption[] = CANONICAL_VISUALIZATIONS;

  /** Final compiled SQL string. */
  readonly finalSql = signal('');
  /** Latest single-query execution result. */
  readonly executionResult = signal<{
    error?: string;
    columns?: string[];
    data?: Record<string, unknown>[];
  } | null>(null);

  /** Active Tab Index. */
  readonly selectedTab = signal(0);

  /** Whether to show axis config options. */
  readonly showAxesConfig = computed(() => {
    const w = this.draftWidget();
    if (!w || w.type === 'TEXT') return false;
    const norm = normalizeVisualizationType(w.visualization, w.type);
    return ['bar_chart', 'pie_chart', 'line_chart', 'heatmap'].includes(norm);
  });

  /** Whether visualization is Pie chart. */
  readonly isPie = computed(() => {
    const w = this.draftWidget();
    if (!w) return false;
    return normalizeVisualizationType(w.visualization, w.type) === 'pie_chart';
  });

  /** Available columns from single-query preview execution or dashboard store dataMap. */
  readonly availableColumns = computed(() => {
    const previewCols = this.executionResult()?.columns;
    if (previewCols && previewCols.length > 0) {
      return previewCols;
    }
    const id = this.draftWidgetId();
    if (!id) return [];
    return extractWidgetColumns(this.dashboardStore.dataMap()[id]);
  });

  /** Whether data config step is valid. */
  readonly dataConfigured = computed(() => {
    return this.activeMode() === 'template' ? this.templateFormValid() : true;
  });

  /** Strongly typed computed table dataset derived from `executionResult` or `dashboardStore.dataMap`. */
  readonly previewTableData = computed(() => {
    const res = this.executionResult();
    if (res) {
      return {
        columns: res.columns ?? [],
        data: res.data ?? [],
      };
    }
    const id = this.draftWidgetId();
    const storeTable = id
      ? parseTableDataSet(narrowRecordPayload(this.dashboardStore.dataMap()[id]))
      : undefined;
    return storeTable ?? { columns: [], data: [] };
  });

  /** Computed SQL-to-visualization compatibility status for the active draft widget and preview dataset. */
  readonly vizCompatibility = computed<VisualizationCompatibilityResult>(() =>
    evaluateDraftVizCompatibility(this.draftWidget(), this.vizFormModel(), this.previewTableData()),
  );

  /** Computed widget snapshot merging `draftWidget` with live `vizFormModel` and natural-text settings. */
  readonly previewWidget = computed<WidgetResponse | null>(() =>
    buildPreviewWidgetSnapshot(this.draftWidget(), this.vizFormModel(), {
      allowNaturalText: this.allowNaturalText(),
      selectedProcessor: this.selectedProcessor(),
      naturalTextPrompt: this.naturalTextPrompt(),
      placeholderText: this.placeholderText(),
    }),
  );

  /**
   * Loads widget templates from the backend API filtered by category and search query.
   *
   * @param search - Optional search query string.
   */
  loadTemplates(search?: string): void {
    this.marketplaceStore.loadTemplates(search);
  }

  /**
   * Updates the `searchQuery` signal to trigger a debounced template search.
   *
   * @param query - Search query string.
   */
  setSearchQuery(query: string): void {
    this.marketplaceStore.setSearchQuery(query);
  }

  /**
   * Toggles the active template category filter and reloads templates.
   *
   * @param cat - The category name to toggle.
   */
  toggleCategory(cat: string): void {
    this.marketplaceStore.toggleCategory(cat);
  }

  /**
   * Selects a widget template and switches the builder into template mode.
   *
   * @param t - The selected template response object.
   */
  selectTemplate(t: TemplateResponse): void {
    this.selectedTemplate.set(t);
    this.activeMode.set('template');
    this.selectedCustomType.set(null);
  }

  /**
   * Selects a custom widget data source type and switches the builder into custom mode.
   *
   * @param type - The custom widget type ('SQL', 'HTTP', or 'TEXT').
   */
  selectCustomType(type: 'SQL' | 'HTTP' | 'TEXT'): void {
    this.selectedCustomType.set(type);
    this.activeMode.set('custom');
    this.selectedTemplate.set(null);
  }

  /** Validates parameters based on mode. */
  parseParams(): void {
    if (this.activeMode() !== 'template') {
      this.templateParams.set({});
      this.templateFormValid.set(true);
    }
  }

  /**
   * Initializes the draft widget in client memory and advances the wizard stepper.
   *
   * @param dashboardId - Active dashboard UUID.
   * @param stepper - Optional Material stepper instance to advance.
   */
  initializeDraft(dashboardId: string, stepper?: Pick<MatStepper, 'next'>): void {
    const { draft, subtitle } = createInitialDraftWidget(
      dashboardId,
      this.selectedTemplate(),
      this.selectedCustomType(),
    );

    this.draftWidget.set(draft);
    this.vizFormModel.update((m) => ({
      ...m,
      title: draft.title,
      subtitle,
    }));
    if (stepper) {
      stepper.next();
    }
  }

  /**
   * Compiles template SQL with parameters and executes a single-query preview via `/api/v1/ai/execute`.
   */
  renderPreview(): void {
    const t = this.selectedTemplate();
    if (!t) return;

    const sql = interpolateSqlTemplate(t.sql_template, this.templateParams());
    this.finalSql.set(sql);
    this.executeDraft(sql);
  }

  /**
   * Executes a single-query SQL preview against `/api/v1/ai/execute`.
   *
   * @param sql - The compiled SQL query string to preview.
   */
  executeDraft(sql: string): void {
    const draft = this.draftWidget();
    if (!draft) return;

    this.draftWidget.set({ ...draft, config: { ...draft.config, query: sql } });
    this.isBusy.set(true);
    this.aiApi
      .executeSqlPreviewApiV1AiExecutePost({ sql })
      .pipe(
        finalize(() => this.isBusy.set(false)),
        takeUntilDestroyed(this.destroyRef),
      )
      .subscribe({
        next: (res) => {
          this.executionResult.set({
            columns: res.columns,
            data: res.data,
            ...(res.error ? { error: res.error } : {}),
          });
        },
        error: () => this.isBusy.set(false),
      });
  }

  /**
   * Injects template parameters into the SQL template, runs a single-query preview, and advances the stepper.
   *
   * @param stepper - Material stepper instance to advance once the query executes.
   */
  runTemplateQuery(stepper: Pick<MatStepper, 'next'>): void {
    const w = this.draftWidget();
    const t = this.selectedTemplate();
    if (!w || !t) return;

    const sql = interpolateSqlTemplate(t.sql_template, this.templateParams());
    this.draftWidget.set({ ...w, config: { ...w.config, query: sql } });
    this.isBusy.set(true);
    this.aiApi
      .executeSqlPreviewApiV1AiExecutePost({ sql })
      .pipe(
        finalize(() => this.isBusy.set(false)),
        takeUntilDestroyed(this.destroyRef),
      )
      .subscribe({
        next: (res) => {
          this.executionResult.set({
            columns: res.columns,
            data: res.data,
            ...(res.error ? { error: res.error } : {}),
          });
          stepper.next();
        },
        error: () => this.isBusy.set(false),
      });
  }

  /**
   * Validates or refreshes the draft widget's data and advances the stepper to the visualization step.
   *
   * @param stepper - Material stepper instance to advance.
   */
  validateDataPresence(stepper: Pick<MatStepper, 'next'>): void {
    const w = this.draftWidget();
    if (w) {
      const sqlQuery = extractDraftStringField(w, 'query');
      if (w.id !== LOCAL_DRAFT_WIDGET_ID) {
        this.dashboardStore.refreshWidget(w.id);
      } else if (w.type === 'SQL' && sqlQuery.length > 0) {
        this.executeDraft(sqlQuery);
      }
    }
    stepper.next();
  }

  /**
   * Persists the configured widget to the backend and invokes `onSaved` on success.
   *
   * @param dashboardId - Target dashboard UUID.
   * @param onSaved - Callback invoked after successful persistence.
   */
  saveAndClose(dashboardId: string, onSaved: () => void): void {
    const w = this.previewWidget();
    if (!w) return;

    this.isBusy.set(true);
    const resolvedTitle = this.vizFormModel().title || w.title;
    const resolvedSubtitle = this.vizFormModel().subtitle.trim() || null;

    if (w.id === LOCAL_DRAFT_WIDGET_ID) {
      const payload = buildWidgetCreatePayload(w, resolvedTitle, resolvedSubtitle);
      this.dashboardApi
        .createWidgetApiV1DashboardsDashboardIdWidgetsPost(dashboardId, payload)
        .pipe(
          finalize(() => this.isBusy.set(false)),
          takeUntilDestroyed(this.destroyRef),
        )
        .subscribe({
          next: () => {
            this.draftWidget.set(null);
            onSaved();
          },
          error: (e: unknown) => this.logger.error('Failed to save widget', e),
        });
      return;
    }

    const update: WidgetUpdate = {
      title: resolvedTitle,
      visualization: w.visualization,
      config: w.config,
    };

    this.dashboardApi
      .updateWidgetApiV1DashboardsWidgetsWidgetIdPut(w.id, update)
      .pipe(
        finalize(() => this.isBusy.set(false)),
        takeUntilDestroyed(this.destroyRef),
      )
      .subscribe({
        next: () => {
          this.draftWidget.set(null);
          onSaved();
        },
        error: (e: unknown) => this.logger.error('Failed to save widget', e),
      });
  }

  /**
   * Discards the current draft widget (deleting on the server only if a pre-existing server ID was loaded).
   */
  cancelDraft(): void {
    const id = this.draftWidgetId();
    if (id && id !== LOCAL_DRAFT_WIDGET_ID) {
      this.dashboardApi
        .deleteWidgetApiV1DashboardsWidgetsWidgetIdDelete(id)
        .pipe(takeUntilDestroyed(this.destroyRef))
        .subscribe();
    }
    this.draftWidget.set(null);
  }
}
