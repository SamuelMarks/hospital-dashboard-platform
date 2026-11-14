/**
 * @fileoverview HTTP CRUD & execution synchronization collaborator for `DashboardStore`.
 *
 * Isolates REST interactions (`DashboardsService`, `ExecutionService`) and offline snapshot
 * caching (`DashboardOfflineCacheService`) from reactive layout/drag-drop command orchestration.
 */

import { Service, inject } from '@angular/core';
import { Observable, map } from 'rxjs';
import {
  DashboardResponse,
  DashboardsService,
  ExecutionService,
  WidgetIn,
  WidgetResponse,
  WidgetUpdate,
} from '../api-client';
import {
  DashboardOfflineCacheService,
  DashboardOfflineSnapshot,
} from './dashboard-offline-cache.service';
import {
  extractWidgetExecutionPayload,
  GlobalFilterParams,
  invokeSingleWidgetRefresh,
  parseDashboardExecutionMap,
  WidgetExecutionPayload,
  WidgetRefreshOptions,
} from './dashboard.models';

/**
 * Single-responsibility HTTP synchronization service for dashboard CRUD, widget execution,
 * and offline snapshot persistence.
 */
@Service()
export class DashboardCrudSyncService {
  /** Generated OpenAPI client for dashboard and widget CRUD operations. */
  private readonly dashboardApi = inject(DashboardsService);

  /** Generated OpenAPI client for dashboard and widget execution endpoints. */
  private readonly executionApi = inject(ExecutionService);

  /** Offline snapshot cache service backed by `localStorage`. */
  private readonly offlineCache = inject(DashboardOfflineCacheService);

  /**
   * Fetches a dashboard by ID from the backend API.
   *
   * @param dashboardId - Target dashboard UUID.
   * @returns Observable emitting the fetched `DashboardResponse`.
   */
  fetchDashboard$(dashboardId: string): Observable<DashboardResponse> {
    return this.dashboardApi.getDashboardApiV1DashboardsDashboardIdGet(dashboardId);
  }

  /**
   * Reads a cached offline snapshot for `dashboardId` when an HTTP fetch fails.
   *
   * @param dashboardId - Target dashboard UUID.
   * @returns Cached `DashboardOfflineSnapshot`, or `null` if unavailable.
   */
  loadCachedSnapshot(dashboardId: string): DashboardOfflineSnapshot | null {
    return this.offlineCache.loadSnapshot(dashboardId);
  }

  /**
   * Persists a refreshed dashboard and widget execution map into the offline cache.
   *
   * @param dashboard - Active dashboard response model.
   * @param dataMap - Normalized map of widget execution payloads.
   * @param timestamp - Refresh completion timestamp.
   */
  saveCachedSnapshot(
    dashboard: DashboardResponse,
    dataMap: Record<string, WidgetExecutionPayload>,
    timestamp: Date,
  ): void {
    this.offlineCache.saveSnapshot(dashboard, dataMap, timestamp);
  }

  /**
   * Executes a full batch refresh of all widgets on `dashboardId` and normalizes the payload map.
   *
   * @param dashboardId - Target dashboard UUID.
   * @param globalParams - Active global filter parameters injected into SQL queries.
   * @returns Observable emitting normalized widget execution payloads keyed by widget ID.
   */
  refreshAllWidgets$(
    dashboardId: string,
    globalParams: GlobalFilterParams,
  ): Observable<Record<string, WidgetExecutionPayload>> {
    return this.executionApi
      .refreshDashboardApiV1DashboardsDashboardIdRefreshPost(
        dashboardId,
        undefined,
        undefined,
        undefined,
        globalParams,
      )
      .pipe(map((raw) => parseDashboardExecutionMap(raw)));
  }

  /**
   * Executes a single widget refresh and extracts its typed `WidgetExecutionPayload` (or `null` when empty).
   *
   * @param dashboardId - Parent dashboard UUID.
   * @param widgetId - Target widget UUID.
   * @param forceRefresh - Whether server-side caches should be bypassed.
   * @param globalParams - Active global filter parameters.
   * @param options - Optional natural-language prompt and LLM processor overrides.
   * @returns Observable emitting the extracted `WidgetExecutionPayload` or `null`.
   */
  refreshSingleWidget$(
    dashboardId: string,
    widgetId: string,
    forceRefresh: boolean,
    globalParams: GlobalFilterParams,
    options?: WidgetRefreshOptions,
  ): Observable<WidgetExecutionPayload | null> {
    return invokeSingleWidgetRefresh(
      this.executionApi,
      dashboardId,
      widgetId,
      forceRefresh,
      globalParams,
      options,
    ).pipe(map((raw) => (raw ? extractWidgetExecutionPayload(raw, widgetId) : null)));
  }

  /**
   * Creates a new widget on `dashboardId`.
   *
   * @param dashboardId - Parent dashboard UUID.
   * @param payload - Polymorphic SQL, HTTP, or Markdown widget creation payload.
   * @returns Observable emitting the persisted `WidgetResponse`.
   */
  createWidget$(dashboardId: string, payload: WidgetIn): Observable<WidgetResponse> {
    return this.dashboardApi.createWidgetApiV1DashboardsDashboardIdWidgetsPost(
      dashboardId,
      payload,
    );
  }

  /**
   * Updates an existing widget's configuration or visualization metadata.
   *
   * @param widgetId - Target widget UUID.
   * @param update - Partial `WidgetUpdate` payload.
   * @returns Observable emitting the updated `WidgetResponse`.
   */
  updateWidget$(widgetId: string, update: WidgetUpdate): Observable<WidgetResponse> {
    return this.dashboardApi.updateWidgetApiV1DashboardsWidgetsWidgetIdPut(widgetId, update);
  }

  /**
   * Deletes an existing widget on the backend.
   *
   * @param widgetId - Target widget UUID to delete.
   * @returns Observable completing once deletion succeeds.
   */
  deleteWidget$(widgetId: string): Observable<unknown> {
    return this.dashboardApi.deleteWidgetApiV1DashboardsWidgetsWidgetIdDelete(widgetId);
  }

  /**
   * Restores the default Hospital Command Center dashboard for the current user.
   *
   * @returns Observable emitting the newly created default `DashboardResponse`.
   */
  restoreDefaultDashboard$(): Observable<DashboardResponse> {
    return this.dashboardApi.restoreDefaultDashboardApiV1DashboardsRestoreDefaultsPost();
  }
}
