/**
 * @fileoverview Unit tests for `DashboardCrudSyncService`.
 */

import { TestBed } from '@angular/core/testing';
import { of } from 'rxjs';
import { vi } from 'vitest';
import {
  DashboardResponse,
  DashboardsService,
  ExecutionService,
  WidgetIn,
  WidgetResponse,
} from '../api-client';
import { DashboardCrudSyncService } from './dashboard-crud-sync.service';
import { DashboardOfflineCacheService } from './dashboard-offline-cache.service';

describe('DashboardCrudSyncService', () => {
  let service: DashboardCrudSyncService;
  let mockDashApi: {
    getDashboardApiV1DashboardsDashboardIdGet: ReturnType<typeof vi.fn>;
    createWidgetApiV1DashboardsDashboardIdWidgetsPost: ReturnType<typeof vi.fn>;
    updateWidgetApiV1DashboardsWidgetsWidgetIdPut: ReturnType<typeof vi.fn>;
    deleteWidgetApiV1DashboardsWidgetsWidgetIdDelete: ReturnType<typeof vi.fn>;
    restoreDefaultDashboardApiV1DashboardsRestoreDefaultsPost: ReturnType<typeof vi.fn>;
  };
  let mockExecApi: {
    refreshDashboardApiV1DashboardsDashboardIdRefreshPost: ReturnType<typeof vi.fn>;
    refreshWidgetApiV1DashboardsDashboardIdWidgetsWidgetIdRefreshPost: ReturnType<typeof vi.fn>;
  };
  let mockOfflineCache: {
    loadSnapshot: ReturnType<typeof vi.fn>;
    saveSnapshot: ReturnType<typeof vi.fn>;
  };

  const sampleDash: DashboardResponse = {
    id: 'd1',
    name: 'Clinical Ops',
    owner_id: 'u1',
    widgets: [],
  };

  const sampleWidget: WidgetResponse = {
    id: 'w1',
    dashboard_id: 'd1',
    title: 'Admissions',
    type: 'SQL',
    visualization: 'table',
    config: { query: 'SELECT 1' },
  };

  beforeEach(() => {
    mockDashApi = {
      getDashboardApiV1DashboardsDashboardIdGet: vi.fn().mockReturnValue(of(sampleDash)),
      createWidgetApiV1DashboardsDashboardIdWidgetsPost: vi.fn().mockReturnValue(of(sampleWidget)),
      updateWidgetApiV1DashboardsWidgetsWidgetIdPut: vi.fn().mockReturnValue(of(sampleWidget)),
      deleteWidgetApiV1DashboardsWidgetsWidgetIdDelete: vi.fn().mockReturnValue(of(null)),
      restoreDefaultDashboardApiV1DashboardsRestoreDefaultsPost: vi
        .fn()
        .mockReturnValue(of(sampleDash)),
    };
    mockExecApi = {
      refreshDashboardApiV1DashboardsDashboardIdRefreshPost: vi
        .fn()
        .mockReturnValue(of({ w1: { columns: ['c'], data: [{ c: 1 }] } })),
      refreshWidgetApiV1DashboardsDashboardIdWidgetsWidgetIdRefreshPost: vi
        .fn()
        .mockReturnValue(of({ w1: { columns: ['c'], data: [{ c: 2 }] } })),
    };
    mockOfflineCache = {
      loadSnapshot: vi.fn().mockReturnValue(null),
      saveSnapshot: vi.fn(),
    };

    TestBed.configureTestingModule({
      providers: [
        DashboardCrudSyncService,
        { provide: DashboardsService, useValue: mockDashApi },
        { provide: ExecutionService, useValue: mockExecApi },
        { provide: DashboardOfflineCacheService, useValue: mockOfflineCache },
      ],
    });

    service = TestBed.inject(DashboardCrudSyncService);
  });

  it('delegates dashboard fetch, offline cache read/write, and restore default dashboard', () => {
    let loaded: DashboardResponse | undefined;
    service.fetchDashboard$('d1').subscribe((res) => (loaded = res));
    expect(loaded).toEqual(sampleDash);

    expect(service.loadCachedSnapshot('d1')).toBeNull();
    const now = new Date('2026-11-13T00:00:00Z');
    service.saveCachedSnapshot(sampleDash, {}, now);
    expect(mockOfflineCache.saveSnapshot).toHaveBeenCalledWith(sampleDash, {}, now);

    let restored: DashboardResponse | undefined;
    service.restoreDefaultDashboard$().subscribe((res) => (restored = res));
    expect(restored).toEqual(sampleDash);
  });

  it('delegates batch and single widget refreshes including null single-widget response', () => {
    let batchMap: Record<string, unknown> = {};
    service.refreshAllWidgets$('d1', { dept: 'ICU' }).subscribe((res) => (batchMap = res));
    expect(batchMap['w1']).toEqual({ columns: ['c'], data: [{ c: 1 }] });

    let singleRes: unknown;
    service
      .refreshSingleWidget$('d1', 'w1', true, { dept: 'ICU' }, { processor: 'SQL' })
      .subscribe((res) => (singleRes = res));
    expect(singleRes).toEqual({ columns: ['c'], data: [{ c: 2 }] });

    mockExecApi.refreshWidgetApiV1DashboardsDashboardIdWidgetsWidgetIdRefreshPost.mockReturnValueOnce(
      of(null),
    );
    service.refreshSingleWidget$('d1', 'w1', false, {}).subscribe((res) => (singleRes = res));
    expect(singleRes).toBeNull();
  });

  it('delegates widget create, update, and delete endpoints', () => {
    const createPayload: WidgetIn = {
      title: 'Admissions',
      type: 'SQL',
      visualization: 'table',
      config: { query: 'SELECT 1' },
    };
    let created: WidgetResponse | undefined;
    service.createWidget$('d1', createPayload).subscribe((res) => (created = res));
    expect(created).toEqual(sampleWidget);

    let updated: WidgetResponse | undefined;
    service.updateWidget$('w1', { visualization: 'bar_chart' }).subscribe((res) => (updated = res));
    expect(updated).toEqual(sampleWidget);

    let deleted = false;
    service.deleteWidget$('w1').subscribe(() => (deleted = true));
    expect(deleted).toBe(true);
  });
});
