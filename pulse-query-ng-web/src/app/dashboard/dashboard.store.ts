/**
 * @fileoverview Centralized reactive state store for Hospital Dashboards and Widgets.
 *
 * Focuses on reactive signal state, grid layout/drag-drop command orchestration
 * (`DashboardLayoutHistoryService`), filter updates (`DashboardFilterPersistenceService`),
 * and polling lifecycle, while delegating HTTP CRUD and execution synchronization to
 * `DashboardCrudSyncService` and widget-level optimistic mutations to `DashboardWidgetMutationService`.
 */

import { DATE_NOW } from '../core/time.token';
import { DestroyRef, computed, inject, OnDestroy, Service } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { Router } from '@angular/router';
import { EMPTY, Subject, of, timer } from 'rxjs';
import { switchMap, catchError, takeUntil, tap, filter } from 'rxjs/operators';
import { DashboardResponse, WidgetResponse } from '../api-client';
import { createSignalStateContainer } from '../core/state/signal-store.utils';
import { DashboardCrudSyncService } from './dashboard-crud-sync.service';
import { sortWidgetsByOrder } from './dashboard-grid-layout.utils';
import { DashboardFilterPersistenceService } from './dashboard-filter-persistence.service';
import { DashboardLayoutHistoryService } from './dashboard-layout-history.service';
import {
  DashboardWidgetMutationHost,
  DashboardWidgetMutationService,
} from './dashboard-widget-mutation.service';
import {
  GlobalFilterParams,
  WidgetExecutionPayload,
  WidgetLayoutPatch,
  WidgetRefreshOptions,
} from './dashboard.models';

/**
 * Immutable state snapshot managed by `DashboardStore`.
 */
export interface DashboardState {
  /** Currently active dashboard metadata and widget list. */
  dashboard: DashboardResponse | null;
  /** Active widgets belonging to the current dashboard. */
  widgets: WidgetResponse[];
  /** Map of widget UUIDs to their latest execution payloads. */
  dataMap: Record<string, WidgetExecutionPayload>;
  /** Whether a dashboard load or full refresh is currently in flight. */
  isLoading: boolean;
  /** Set of widget UUIDs currently refreshing individually. */
  loadingWidgetIds: ReadonlySet<string>;
  /** Latest user-facing error message, or `null` if healthy. */
  error: string | null;
  /** Global filter parameters injected into SQL widgets (`department`, `date_range`, etc.). */
  globalParams: GlobalFilterParams;
  /** Whether the dashboard layout is currently in drag-and-drop edit mode. */
  isEditMode: boolean;
  /** UUID of the currently keyboard-focused widget, or `null`. */
  focusedWidgetId: string | null;
  /** Timestamp of the most recent widget data refresh. */
  lastUpdated: Date | null;
  /** Whether periodic background auto-refresh polling is enabled. */
  isAutoRefreshEnabled: boolean;
}

/** Default initial state for the dashboard store. */
const initialState: DashboardState = {
  dashboard: null,
  widgets: [],
  dataMap: {},
  isLoading: false,
  loadingWidgetIds: new Set(),
  error: null,
  globalParams: {},
  isEditMode: false,
  focusedWidgetId: null,
  lastUpdated: null,
  isAutoRefreshEnabled: true,
};

/** Default interval in milliseconds between automatic background dashboard refreshes. */
const DEFAULT_REFRESH_RATE = 300_000;

/**
 * Signal-based store orchestrating layout/drag-drop commands, focus/edit state, and polling,
 * delegating HTTP CRUD & execution synchronization to `DashboardCrudSyncService` and
 * widget-level optimistic mutations to `DashboardWidgetMutationService`.
 */
@Service()
export class DashboardStore implements OnDestroy {
  /** Injected clock factory returning the current `Date`. */
  private readonly dateNow = inject(DATE_NOW);
  /** Angular DestroyRef for declarative RxJS stream teardown. */
  private readonly destroyRef = inject(DestroyRef);
  /** HTTP CRUD and execution synchronization collaborator. */
  private readonly crudSync = inject(DashboardCrudSyncService);
  /** Angular router used when navigating to newly restored default dashboards. */
  private readonly router = inject(Router);
  /** Service managing global filter persistence and equality checks. */
  private readonly filterPersistence = inject(DashboardFilterPersistenceService);
  /** Service managing layout undo/redo command execution. */
  private readonly layoutHistory = inject(DashboardLayoutHistoryService);
  /** Collaborator managing optimistic widget mutations and single-widget refreshes. */
  private readonly widgetMutations = inject(DashboardWidgetMutationService);

  /** Shared reactive signal state container managing `DashboardState` patches and error formatting. */
  private readonly stateContainer = createSignalStateContainer<DashboardState>(initialState);
  /** Internal writable state signal. */
  private readonly _state = this.stateContainer.writableState;

  /** Stream triggering full dashboard execution refreshes. */
  private readonly refreshTrigger$ = new Subject<void>();
  /** Stream emitted when switching dashboards to cancel stale in-flight requests. */
  private readonly dashboardSwitch$ = new Subject<void>();
  /** Stream emitted when the store is destroyed. */
  private readonly destroy$ = new Subject<void>();
  /** Stream controlling whether periodic background polling is active (`true`) or stopped (`false`). */
  private readonly pollingControl$ = new Subject<boolean>();

  /** Read-only view of the complete `DashboardState`. */
  readonly state = this._state.asReadonly();
  /** Currently loaded dashboard metadata, or `null`. */
  readonly dashboard = computed(() => this._state().dashboard);
  /** Unsorted array of widgets belonging to the active dashboard. */
  readonly widgets = computed(() => this._state().widgets);
  /** Map of widget UUIDs to their latest execution payloads. */
  readonly dataMap = computed(() => this._state().dataMap);
  /** Whether a dashboard load or batch refresh is currently in progress. */
  readonly isLoading = computed(() => this._state().isLoading);
  /** Latest error message string, or `null`. */
  readonly error = computed(() => this._state().error);
  /** Active global filter parameters. */
  readonly globalParams = computed(() => this._state().globalParams);
  /** Whether edit mode is currently active. */
  readonly isEditMode = computed(() => this._state().isEditMode);
  /** Currently focused widget UUID, or `null`. */
  readonly focusedWidgetId = computed(() => this._state().focusedWidgetId);
  /** Timestamp of the last completed refresh, or `null`. */
  readonly lastUpdated = computed(() => this._state().lastUpdated);
  /** Widgets sorted in ascending order by `config.order`. */
  readonly sortedWidgets = computed(() => sortWidgetsByOrder(this._state().widgets));
  /** Predicate function returning `true` if a given widget UUID is currently refreshing. */
  readonly isWidgetLoading = computed(() => (id: string) => this._state().loadingWidgetIds.has(id));
  /** Currently focused `WidgetResponse` object, or `null` if none is focused. */
  readonly focusedWidget = computed(() => {
    const id = this.focusedWidgetId();
    if (!id) return null;
    return this.widgets().find((w) => w.id === id) || null;
  });

  /** Host adapter bridged into `DashboardWidgetMutationService`. */
  private readonly mutationHost: DashboardWidgetMutationHost = {
    dashboard: this.dashboard,
    widgets: this.widgets,
    getLoadingWidgetIds: () => this._state().loadingWidgetIds,
    globalParams: this.globalParams,
    dashboardSwitch$: this.dashboardSwitch$,
    destroy$: this.destroy$,
    setWidgets: (widgets: WidgetResponse[]) => this.setWidgets(widgets),
    loadDashboard: (dashboardId: string) => this.loadDashboard(dashboardId),
    optimisticRemoveWidget: (id: string) => this.optimisticRemoveWidget(id),
    optimisticRestoreWidget: (widget: WidgetResponse) => this.optimisticRestoreWidget(widget),
    patchWidgetsAndError: (widgets: WidgetResponse[], error: string | null) =>
      this.patch({ widgets, error }),
    patchLoadingWidgetIds: (ids: ReadonlySet<string>, clearError: boolean) =>
      this.patch(clearError ? { loadingWidgetIds: ids, error: null } : { loadingWidgetIds: ids }),
    recordWidgetExecution: (widgetId: string, payload: WidgetExecutionPayload, updatedAt: Date) =>
      this.patch({
        dataMap: { ...this._state().dataMap, [widgetId]: payload },
        lastUpdated: updatedAt,
      }),
    clearError: () => this.patch({ error: null }),
    handleError: (err: unknown) => this.handleError(err),
  };

  /**
   * Initializes the reactive refresh and polling pipelines and starts background auto-refresh polling.
   */
  constructor() {
    this.setupRefreshPipeline();
    this.setupPollingPipeline();
    this.startPolling();
  }

  /**
   * Cancels all active streams and stops polling when the store is destroyed.
   */
  ngOnDestroy(): void {
    this.stopPolling();
    this.dashboardSwitch$.next();
    this.dashboardSwitch$.complete();
    this.destroy$.next();
    this.destroy$.complete();
    this.pollingControl$.complete();
  }

  /**
   * Explicitly updates the `isLoading` state flag.
   *
   * @param isLoading - New loading state boolean.
   */
  setLoading(isLoading: boolean): void {
    this.patch({ isLoading });
  }

  /**
   * Subscribes to `refreshTrigger$` and executes batch dashboard refreshes via `DashboardCrudSyncService`.
   */
  private setupRefreshPipeline(): void {
    this.refreshTrigger$
      .pipe(
        takeUntil(this.destroy$),
        takeUntilDestroyed(this.destroyRef),
        tap(() => this.patch({ isLoading: true, error: null })),
        switchMap(() => {
          const dash = this._state().dashboard;
          if (!dash) return of(null);
          return this.crudSync.refreshAllWidgets$(dash.id, this._state().globalParams).pipe(
            catchError((err: unknown) => {
              this.handleError(err);
              return of(null);
            }),
          );
        }),
      )
      .subscribe((nextDataMap) => {
        if (nextDataMap) {
          const now = this.dateNow();
          this.patch({ isLoading: false, dataMap: nextDataMap, lastUpdated: now });
          const dash = this._state().dashboard;
          if (dash) {
            this.crudSync.saveCachedSnapshot(dash, nextDataMap, now);
          }
        } else {
          this.patch({ isLoading: false });
        }
      });
  }

  /**
   * Sets up the reactive background polling pipeline controlled by `pollingControl$`.
   */
  private setupPollingPipeline(): void {
    this.pollingControl$
      .pipe(
        switchMap((active) => (active ? timer(DEFAULT_REFRESH_RATE, DEFAULT_REFRESH_RATE) : EMPTY)),
        filter(() => this._state().isAutoRefreshEnabled && !this._state().isEditMode),
        takeUntil(this.destroy$),
        takeUntilDestroyed(this.destroyRef),
      )
      .subscribe(() => {
        this.refreshTrigger$.next();
      });
  }

  /**
   * Starts or restarts the periodic background timer that triggers refreshes when auto-refresh is enabled.
   */
  startPolling(): void {
    this.pollingControl$.next(true);
  }

  /**
   * Stops the periodic background polling timer.
   */
  private stopPolling(): void {
    this.pollingControl$.next(false);
  }

  /**
   * Loads a dashboard by ID via `DashboardCrudSyncService` (falling back to offline cache on error).
   *
   * @param dashboardId - Target dashboard UUID to load.
   */
  loadDashboard(dashboardId: string): void {
    this.dashboardSwitch$.next();
    this.patch({ isLoading: true, error: null, focusedWidgetId: null });
    this.crudSync
      .fetchDashboard$(dashboardId)
      .pipe(
        takeUntil(this.dashboardSwitch$),
        takeUntil(this.destroy$),
        takeUntilDestroyed(this.destroyRef),
      )
      .subscribe({
        next: (res) => {
          this.patch({ isLoading: false, dashboard: res, widgets: res.widgets || [] });
          this.refreshTrigger$.next();
        },
        error: (err: unknown) => {
          const cached = this.crudSync.loadCachedSnapshot(dashboardId);
          if (cached) {
            this.patch({
              isLoading: false,
              dashboard: cached.dashboard,
              widgets: cached.dashboard.widgets || [],
              dataMap: cached.dataMap,
            });
          } else {
            this.patch({ isLoading: false });
          }
          this.handleError(err);
        },
      });
  }

  /**
   * Duplicates an existing widget with optimistic insertion and undo-history recording.
   *
   * @param source - Widget to duplicate.
   */
  duplicateWidget(source: WidgetResponse): void {
    this.widgetMutations.duplicateWidget(source, this.mutationHost, this.destroyRef);
  }

  /**
   * Optimistically updates a widget's layout configuration and syncs via `DashboardCrudSyncService`.
   *
   * @param widgetId - Target widget UUID.
   * @param layoutPatch - Partial config key-value pairs to merge into the widget's config.
   */
  updateWidgetLayout(widgetId: string, layoutPatch: WidgetLayoutPatch): void {
    this.widgetMutations.updateWidgetLayout(
      widgetId,
      layoutPatch,
      this.mutationHost,
      this.destroyRef,
    );
  }

  /**
   * Resets a widget's configuration and visualization to safe-mode defaults and reloads the dashboard.
   *
   * @param widget - Target widget model to reset.
   */
  resetWidgetToSafeMode(widget: WidgetResponse): void {
    this.widgetMutations.resetWidgetToSafeMode(widget, this.mutationHost, this.destroyRef);
  }

  /**
   * Optimistically deletes a widget by ID and syncs deletion via `DashboardCrudSyncService`.
   *
   * @param widgetId - UUID of the widget to delete.
   */
  deleteWidget(widgetId: string): void {
    this.widgetMutations.deleteWidget(widgetId, this.mutationHost, this.destroyRef);
  }

  /**
   * Restores the default Hospital Command Center dashboard and navigates to it.
   */
  createDefaultDashboard(): void {
    this.patch({ isLoading: true, error: null });
    this.crudSync
      .restoreDefaultDashboard$()
      .pipe(takeUntil(this.destroy$), takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (newDash: DashboardResponse) => {
          this.router.navigate(['/dashboard', newDash.id]).then(() => {
            this.patch({ isLoading: false });
          });
        },
        error: (err: unknown) => {
          this.handleError(err);
          this.patch({ isLoading: false });
        },
      });
  }

  /** Toggles dashboard layout edit mode on or off. */
  toggleEditMode(): void {
    this.patch({ isEditMode: !this._state().isEditMode });
  }

  /** Toggles background auto-refresh polling on or off. */
  toggleAutoRefresh(): void {
    this.patch({ isAutoRefreshEnabled: !this._state().isAutoRefreshEnabled });
  }

  /**
   * Sets the currently keyboard-focused widget ID.
   *
   * @param id - Widget UUID to focus, or `null` to clear focus.
   */
  setFocusedWidget(id: string | null): void {
    this.patch({ focusedWidgetId: id });
  }

  /**
   * Updates global SQL filter parameters, persists them, and triggers a dashboard refresh if changed.
   *
   * @param params - Map of global filter key-value pairs.
   */
  setGlobalParams(params: GlobalFilterParams): void {
    const current = this._state().globalParams;
    if (!this.filterPersistence.areFiltersEqual(current, params)) {
      this.patch({ globalParams: params });
      const dash = this._state().dashboard;
      if (dash) {
        this.filterPersistence.saveFilters(dash.id, params);
      }
      this.refreshTrigger$.next();
    }
  }

  /** Triggers an immediate batch refresh of all widgets on the active dashboard. */
  refreshAll(): void {
    this.refreshTrigger$.next();
  }

  /**
   * Refreshes query execution data for a single widget via `DashboardWidgetMutationService`.
   *
   * @param widgetId - Unique UUID of the widget to refresh.
   * @param forceRefresh - Whether to bypass cached results.
   * @param options - Optional natural text prompt/SQL and processor ID.
   */
  refreshWidget(widgetId: string, forceRefresh = false, options?: WidgetRefreshOptions): void {
    this.widgetMutations.refreshWidget(
      widgetId,
      forceRefresh,
      options,
      this.mutationHost,
      this.destroyRef,
    );
  }

  /**
   * Sets the complete widget array in store state.
   *
   * @param widgets - New widget array.
   */
  setWidgets(widgets: WidgetResponse[]): void {
    this.patch({ widgets });
  }

  /** Resets store state to `initialState` and restarts polling. */
  reset(): void {
    this.dashboardSwitch$.next();
    this.stopPolling();
    this._state.set(initialState);
    this.startPolling();
  }

  /**
   * Reorders widgets from `previousIndex` to `currentIndex` via `DashboardLayoutHistoryService`.
   *
   * @param previousIndex - Starting index in `sortedWidgets()`.
   * @param currentIndex - Target index in `sortedWidgets()`.
   */
  updateWidgetOrder(previousIndex: number, currentIndex: number): void {
    const currentDashboard = this.dashboard();
    if (!currentDashboard) return;
    this.layoutHistory.reorderWidgets(
      currentDashboard.id,
      this.sortedWidgets(),
      previousIndex,
      currentIndex,
      this,
    );
  }

  /**
   * Optimistically removes a widget from local state by ID.
   *
   * @param id - Widget UUID to remove.
   */
  optimisticRemoveWidget(id: string): void {
    this.patch({ widgets: this._state().widgets.filter((w) => w.id !== id) });
  }

  /**
   * Optimistically appends a restored widget back into local state.
   *
   * @param widget - `WidgetResponse` to restore.
   */
  optimisticRestoreWidget(widget: WidgetResponse): void {
    this.patch({ widgets: [...this._state().widgets, widget] });
  }

  /**
   * Merges a partial state update into `_state`.
   *
   * @param p - Partial `DashboardState` fields to update.
   */
  patch(p: Partial<DashboardState>): void {
    this.stateContainer.patch(p);
  }

  /**
   * Formats an API error and updates the `error` state.
   *
   * @param e - Caught error value.
   */
  handleError(e: unknown): void {
    this.stateContainer.patchError(
      e,
      $localize`:@@msg_an_unexpected_error_occurred_d49205:An unexpected error occurred`,
    );
  }
}
