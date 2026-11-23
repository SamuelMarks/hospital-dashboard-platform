/**
 * @fileoverview Domain collaborator (`DashboardWidgetMutationService`) managing optimistic
 * widget-level CRUD mutations (duplication, layout patching, safe-mode reset, deletion) and
 * single-widget execution refreshes on behalf of `DashboardStore`.
 */

import { DestroyRef, inject, Service, Signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { Observable } from 'rxjs';
import { finalize, takeUntil } from 'rxjs/operators';

import { DashboardResponse, WidgetResponse } from '../api-client';
import { DATE_NOW } from '../core/time.token';
import { DashboardCommandStore } from '../core/undo/dashboard-commands';
import { DashboardCrudSyncService } from './dashboard-crud-sync.service';
import {
  buildDuplicateWidgetPayload,
  buildOptimisticDuplicateWidget,
  buildSafeModeWidgetConfig,
} from './dashboard-grid-layout.utils';
import { DashboardLayoutHistoryService } from './dashboard-layout-history.service';
import {
  GlobalFilterParams,
  WidgetExecutionPayload,
  WidgetLayoutPatch,
  WidgetRefreshOptions,
} from './dashboard.models';

/**
 * Narrow state-mutation contract exposed by `DashboardStore` to `DashboardWidgetMutationService`.
 */
export interface DashboardWidgetMutationHost extends DashboardCommandStore {
  /** Signal returning the currently active dashboard or `null`. */
  readonly dashboard: Signal<DashboardResponse | null>;
  /** Returns the current set of individually loading widget UUIDs. */
  readonly getLoadingWidgetIds: () => ReadonlySet<string>;
  /** Signal returning the active global SQL filter parameters. */
  readonly globalParams: Signal<GlobalFilterParams>;
  /** Stream emitted when switching dashboards to cancel stale in-flight requests. */
  readonly dashboardSwitch$: Observable<void>;
  /** Stream emitted when the parent store is destroyed. */
  readonly destroy$: Observable<void>;
  /** Patches widget list and error state simultaneously. */
  readonly patchWidgetsAndError: (widgets: WidgetResponse[], error: string | null) => void;
  /** Updates the set of loading widget UUIDs and optionally clears `error`. */
  readonly patchLoadingWidgetIds: (ids: ReadonlySet<string>, clearError: boolean) => void;
  /** Merges a single widget's execution payload and updates `lastUpdated`. */
  readonly recordWidgetExecution: (
    widgetId: string,
    payload: WidgetExecutionPayload,
    updatedAt: Date,
  ) => void;
  /** Clears the store-level error state. */
  readonly clearError: () => void;
  /** Formats and records an API error on the store. */
  readonly handleError: (err: unknown) => void;
}

/**
 * Service encapsulating optimistic widget duplication, layout updates, safe-mode resets,
 * deletions, and single-widget refreshes.
 */
@Service()
export class DashboardWidgetMutationService {
  /** Injected clock factory returning the current `Date`. */
  private readonly dateNow = inject(DATE_NOW);
  /** HTTP CRUD and execution synchronization collaborator. */
  private readonly crudSync = inject(DashboardCrudSyncService);
  /** Service managing layout undo/redo command execution. */
  private readonly layoutHistory = inject(DashboardLayoutHistoryService);

  /**
   * Duplicates an existing widget with optimistic insertion and undo-history recording.
   *
   * @param source - Widget to duplicate.
   * @param host - Parent `DashboardStore` mutation adapter.
   * @param destroyRef - Parent `DestroyRef` for subscription cleanup.
   */
  duplicateWidget(
    source: WidgetResponse,
    host: DashboardWidgetMutationHost,
    destroyRef: DestroyRef,
  ): void {
    const dash = host.dashboard();
    if (!dash) return;

    const { payload, offsetConfig } = buildDuplicateWidgetPayload(source);
    const tempId = `temp-${this.dateNow().getTime()}`;
    const tempWidget = buildOptimisticDuplicateWidget(
      source,
      dash.id,
      tempId,
      payload.title,
      offsetConfig,
    );

    host.setWidgets([...host.widgets(), tempWidget]);

    this.crudSync
      .createWidget$(dash.id, payload)
      .pipe(
        takeUntil(host.dashboardSwitch$),
        takeUntil(host.destroy$),
        takeUntilDestroyed(destroyRef),
      )
      .subscribe({
        next: (realWidget: WidgetResponse) => {
          const updatedWidgets = host.widgets().map((w) => (w.id === tempId ? realWidget : w));
          host.setWidgets(updatedWidgets);
          this.refreshWidget(realWidget.id, false, undefined, host, destroyRef);
          this.layoutHistory.recordWidgetAddition(realWidget, host);
        },
        error: (err: unknown) => {
          host.handleError(err);
          host.optimisticRemoveWidget(tempId);
        },
      });
  }

  /**
   * Optimistically updates a widget's layout configuration and syncs via `DashboardCrudSyncService`.
   *
   * @param widgetId - Target widget UUID.
   * @param layoutPatch - Partial config key-value pairs to merge into the widget's config.
   * @param host - Parent `DashboardStore` mutation adapter.
   * @param destroyRef - Parent `DestroyRef` for subscription cleanup.
   */
  updateWidgetLayout(
    widgetId: string,
    layoutPatch: WidgetLayoutPatch,
    host: DashboardWidgetMutationHost,
    destroyRef: DestroyRef,
  ): void {
    const previousWidgets = [...host.widgets()];
    const target = previousWidgets.find((w) => w.id === widgetId);
    if (!target) return;

    const mergedConfig: Record<string, unknown> = { ...target.config, ...layoutPatch };
    const optimisticWidgets = previousWidgets.map((w) =>
      w.id === widgetId ? { ...w, config: mergedConfig } : w,
    );
    host.patchWidgetsAndError(optimisticWidgets, null);

    this.crudSync
      .updateWidget$(widgetId, { config: mergedConfig })
      .pipe(
        takeUntil(host.dashboardSwitch$),
        takeUntil(host.destroy$),
        takeUntilDestroyed(destroyRef),
      )
      .subscribe({
        next: (updated: WidgetResponse) => {
          if (updated && updated.id) {
            host.setWidgets(host.widgets().map((w) => (w.id === widgetId ? updated : w)));
          }
        },
        error: (err: unknown) => {
          host.setWidgets(previousWidgets);
          host.handleError(err);
        },
      });
  }

  /**
   * Resets a widget's configuration and visualization to safe-mode defaults and reloads the dashboard.
   *
   * @param widget - Target widget model to reset.
   * @param host - Parent `DashboardStore` mutation adapter.
   * @param destroyRef - Parent `DestroyRef` for subscription cleanup.
   */
  resetWidgetToSafeMode(
    widget: WidgetResponse,
    host: DashboardWidgetMutationHost,
    destroyRef: DestroyRef,
  ): void {
    const safeConfig = buildSafeModeWidgetConfig(widget);
    this.crudSync
      .updateWidget$(widget.id, { visualization: 'table', config: safeConfig })
      .pipe(
        takeUntil(host.dashboardSwitch$),
        takeUntil(host.destroy$),
        takeUntilDestroyed(destroyRef),
      )
      .subscribe({
        next: () => host.loadDashboard(widget.dashboard_id),
        error: (err: unknown) => host.handleError(err),
      });
  }

  /**
   * Optimistically deletes a widget by ID and syncs deletion via `DashboardCrudSyncService`.
   *
   * @param widgetId - UUID of the widget to delete.
   * @param host - Parent `DashboardStore` mutation adapter.
   * @param destroyRef - Parent `DestroyRef` for subscription cleanup.
   */
  deleteWidget(widgetId: string, host: DashboardWidgetMutationHost, destroyRef: DestroyRef): void {
    const target = host.widgets().find((w) => w.id === widgetId);
    if (!target) return;

    host.optimisticRemoveWidget(widgetId);
    host.clearError();

    this.crudSync
      .deleteWidget$(widgetId)
      .pipe(
        takeUntil(host.dashboardSwitch$),
        takeUntil(host.destroy$),
        takeUntilDestroyed(destroyRef),
      )
      .subscribe({
        error: (err: unknown) => {
          host.optimisticRestoreWidget(target);
          host.handleError(err);
        },
      });
  }

  /**
   * Refreshes query execution data for a single widget via `DashboardCrudSyncService`.
   *
   * @param widgetId - Unique UUID of the widget to refresh.
   * @param forceRefresh - Whether to bypass cached results.
   * @param options - Optional natural text prompt/SQL and processor ID.
   * @param host - Parent `DashboardStore` mutation adapter.
   * @param destroyRef - Parent `DestroyRef` for subscription cleanup.
   */
  refreshWidget(
    widgetId: string,
    forceRefresh: boolean,
    options: WidgetRefreshOptions | undefined,
    host: DashboardWidgetMutationHost,
    destroyRef: DestroyRef,
  ): void {
    const dash = host.dashboard();
    if (!dash || !widgetId) return;

    const currentLoading = new Set(host.getLoadingWidgetIds());
    currentLoading.add(widgetId);
    host.patchLoadingWidgetIds(currentLoading, true);

    this.crudSync
      .refreshSingleWidget$(dash.id, widgetId, forceRefresh, host.globalParams(), options)
      .pipe(
        takeUntil(host.dashboardSwitch$),
        takeUntil(host.destroy$),
        takeUntilDestroyed(destroyRef),
        finalize(() => {
          const updatedLoading = new Set(host.getLoadingWidgetIds());
          updatedLoading.delete(widgetId);
          host.patchLoadingWidgetIds(updatedLoading, false);
        }),
      )
      .subscribe({
        next: (widgetPayload) => {
          if (widgetPayload) {
            host.recordWidgetExecution(widgetId, widgetPayload, this.dateNow());
          }
        },
        error: (err: unknown) => host.handleError(err),
      });
  }
}
