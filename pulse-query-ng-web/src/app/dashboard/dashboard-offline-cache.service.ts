/**
 * @fileoverview Service for persisting and restoring offline dashboard snapshots in `localStorage`.
 */

import { inject, Service } from '@angular/core';
import { DashboardResponse } from '../api-client';
import { safeStorage } from '../core/storage.utils';
import { DATE_NOW } from '../core/time.token';
import { parseDashboardExecutionMap, type WidgetExecutionPayload } from './dashboard.models';

/**
 * Serialized snapshot of a dashboard and its last known widget execution results.
 */
export interface DashboardOfflineSnapshot {
  /** Cached dashboard response metadata and widget definitions. */
  dashboard: DashboardResponse;
  /** Cached widget execution results keyed by widget UUID. */
  dataMap: Record<string, WidgetExecutionPayload>;
  /** ISO-8601 timestamp when the snapshot was persisted. */
  savedAt: string;
}

/** LocalStorage key prefix used for persisted dashboard offline snapshots. */
const CACHE_KEY_PREFIX = 'pulse_dashboard_snapshot_';

/**
 * Runtime type guard verifying whether a parsed JSON value contains a valid `DashboardResponse` root.
 *
 * @param val - Parsed JSON candidate.
 * @returns True if `val` has a valid `dashboard` object with non-empty string `id`.
 */
function isOfflineSnapshotRecord(val: unknown): val is {
  dashboard: DashboardResponse;
  dataMap?: unknown;
  savedAt?: unknown;
} {
  return (
    typeof val === 'object' &&
    val !== null &&
    'dashboard' in val &&
    typeof val.dashboard === 'object' &&
    val.dashboard !== null &&
    'id' in val.dashboard &&
    typeof val.dashboard.id === 'string' &&
    val.dashboard.id.length > 0
  );
}

/**
 * Service encapsulating local storage serialization and retrieval for offline dashboard mode.
 */
@Service()
export class DashboardOfflineCacheService {
  /** Injected clock provider returning the current Date instance. */
  private readonly dateNow = inject(DATE_NOW);

  /**
   * Saves a dashboard and its execution data map to `localStorage`.
   *
   * @param dashboard - Dashboard metadata and widget list to cache.
   * @param dataMap - Map of widget IDs to execution payloads.
   * @param now - Optional timestamp for deterministic testing.
   */
  saveSnapshot(
    dashboard: DashboardResponse,
    dataMap: Record<string, WidgetExecutionPayload>,
    now: Date = this.dateNow(),
  ): void {
    const snapshot: DashboardOfflineSnapshot = {
      dashboard,
      dataMap,
      savedAt: now.toISOString(),
    };
    safeStorage.setItem(`${CACHE_KEY_PREFIX}${dashboard.id}`, JSON.stringify(snapshot));
  }

  /**
   * Loads a previously cached dashboard snapshot by `dashboardId`.
   *
   * @param dashboardId - Target dashboard UUID.
   * @returns Parsed `DashboardOfflineSnapshot`, or `null` if unavailable or malformed.
   */
  loadSnapshot(dashboardId: string): DashboardOfflineSnapshot | null {
    const raw = safeStorage.getItem(`${CACHE_KEY_PREFIX}${dashboardId}`);
    if (!raw) {
      return null;
    }
    try {
      const parsed: unknown = JSON.parse(raw);
      if (isOfflineSnapshotRecord(parsed)) {
        return {
          dashboard: parsed.dashboard,
          dataMap: parseDashboardExecutionMap(parsed.dataMap),
          savedAt: typeof parsed.savedAt === 'string' ? parsed.savedAt : '',
        };
      }
      return null;
    } catch {
      return null;
    }
  }

  /**
   * Removes a cached dashboard snapshot from `localStorage`.
   *
   * @param dashboardId - Target dashboard UUID to evict.
   */
  clearSnapshot(dashboardId: string): void {
    safeStorage.removeItem(`${CACHE_KEY_PREFIX}${dashboardId}`);
  }
}
