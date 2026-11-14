/**
 * @fileoverview Unit tests for `DashboardLayoutComponent`.
 */

import { ComponentFixture, TestBed } from '@angular/core/testing';
import { of, Subject, throwError } from 'rxjs';
import { DebugElement, signal, ViewContainerRef, WritableSignal } from '@angular/core';
import { By } from '@angular/platform-browser';
import { CdkDragPlaceholder } from '@angular/cdk/drag-drop';
import { DashboardLayoutComponent } from './dashboard-layout.component';
import { FilterRibbonComponent } from './filter-ribbon.component';
import { WidgetGalleryComponent } from './widget-gallery/widget-gallery.component';
import { EmptyStateComponent } from './empty-state/empty-state.component';
import { WidgetComponent } from '../widget/widget.component';
import { DashboardStore } from './dashboard.store';
import { DashboardsService, TemplateResponse, WidgetResponse } from '../api-client';
import { ProvisioningService } from './provisioning.service';
import { QueryCartProvisioningService } from './query-cart-provisioning.service';
import { MatDialog } from '@angular/material/dialog';
import { MatSnackBar } from '@angular/material/snack-bar';
import { ThemeService } from '../core/theme/theme.service';
import { ActivatedRoute } from '@angular/router';
import { QUERY_CART_ITEM_KIND, type QueryCartItem } from '../global/query-cart.models';
import { ConfirmDialogComponent } from '../shared/components/dialogs/confirm-dialog.component';
import { DashboardCollaborationService } from '../core/collaboration/dashboard-collaboration.service';
import { vi } from 'vitest';

/**
 * Minimal dashboard summary shape stored in the mocked `DashboardStore`.
 */
interface MockDashboardSummary {
  /** Unique identifier of the mocked dashboard. */
  id: string;
  /** Optional human-readable dashboard name. */
  name?: string;
}

/**
 * Strongly typed mock contract for `DashboardStore` used across unit and template specs.
 */
interface MockDashboardStore {
  /** Active dashboard signal or null when unloaded. */
  dashboard: WritableSignal<MockDashboardSummary | null>;
  /** Whether dashboard edit mode is active. */
  isEditMode: WritableSignal<boolean>;
  /** Whether dashboard data is currently loading. */
  isLoading: WritableSignal<boolean>;
  /** Latest store error message, if any. */
  error: WritableSignal<string | null>;
  /** Currently focused widget for zen/modal view, or null. */
  focusedWidget: WritableSignal<WidgetResponse | null>;
  /** Identifier of the currently focused widget, or null. */
  focusedWidgetId: WritableSignal<string | null>;
  /** Timestamp of the last widget refresh, or null. */
  lastUpdated: WritableSignal<Date | null>;
  /** Selector signal returning whether a given widget ID is currently loading. */
  isWidgetLoading: WritableSignal<(widgetId: string) => boolean>;
  /** Map of widget execution result payloads keyed by widget ID. */
  dataMap: WritableSignal<Record<string, unknown>>;
  /** Unsorted widgets belonging to the active dashboard. */
  widgets: WritableSignal<WidgetResponse[]>;
  /** Widgets sorted in display order for the grid. */
  sortedWidgets: WritableSignal<WidgetResponse[]>;
  /** Resets store state prior to loading a new dashboard. */
  reset: ReturnType<typeof vi.fn>;
  /** Loads a dashboard by ID. */
  loadDashboard: ReturnType<typeof vi.fn>;
  /** Refreshes a single widget's execution data. */
  refreshWidget: ReturnType<typeof vi.fn>;
  /** Updates global filter query parameters. */
  setGlobalParams: ReturnType<typeof vi.fn>;
  /** Reorders a widget from previous index to current index. */
  updateWidgetOrder: ReturnType<typeof vi.fn>;
  /** Sets the loading state flag. */
  setLoading: ReturnType<typeof vi.fn>;
  /** Sets or clears the focused widget modal target. */
  setFocusedWidget: ReturnType<typeof vi.fn>;
  /** Duplicates an existing widget onto the dashboard. */
  duplicateWidget: ReturnType<typeof vi.fn>;
  /** Toggles dashboard edit mode on and off. */
  toggleEditMode: ReturnType<typeof vi.fn>;
  /** Optimistically removes a widget by ID. */
  optimisticRemoveWidget: ReturnType<typeof vi.fn>;
  /** Optimistically inserts or restores a widget. */
  optimisticRestoreWidget: ReturnType<typeof vi.fn>;
}

/**
 * Builds a sample `QueryCartItem` fixture for drag-and-drop provisioning tests.
 *
 * @returns Sample query cart item.
 */
const makeCartItem = (): QueryCartItem => ({
  id: 'q1',
  title: 'Cart Query',
  sql: 'SELECT 1',
  createdAt: '2024-01-01T00:00:00Z',
  kind: QUERY_CART_ITEM_KIND,
});

/**
 * Builds a sample `TemplateResponse` fixture for template provisioning tests.
 *
 * @returns Sample widget template response.
 */
const makeTemplate = (): TemplateResponse => ({
  id: 't1',
  title: 'Template A',
  category: 'Clinical',
  description: 'desc',
  sql_template: 'SELECT 1',
  parameters_schema: {},
});

/**
 * Builds a sample `WidgetResponse` fixture with optional property overrides.
 *
 * @param overrides - Partial widget properties to override defaults.
 * @returns Complete widget response fixture.
 */
const makeWidget = (overrides: Partial<WidgetResponse> = {}): WidgetResponse => ({
  id: 'w1',
  dashboard_id: 'd1',
  title: 'Widget',
  type: 'SQL',
  visualization: 'table',
  config: { w: 6, h: 3 },
  ...overrides,
});

/**
 * Queries a descendant `HTMLElement` matching a CSS selector using a runtime `instanceof` guard.
 *
 * @param root - Root `DebugElement` to search within.
 * @param selector - CSS selector to match.
 * @returns Matched `HTMLElement`.
 */
const queryHtmlElement = (root: DebugElement, selector: string): HTMLElement => {
  const debugEl: DebugElement | null = root.query(By.css(selector));
  if (!debugEl || !(debugEl.nativeElement instanceof HTMLElement)) {
    throw new Error(`Expected HTMLElement for selector: ${selector}`);
  }
  return debugEl.nativeElement;
};

describe('DashboardLayoutComponent', () => {
  let mockStore: MockDashboardStore;
  let mockDashApi: {
    updateWidgetApiV1DashboardsWidgetsWidgetIdPut: ReturnType<typeof vi.fn>;
    deleteWidgetApiV1DashboardsWidgetsWidgetIdDelete: ReturnType<typeof vi.fn>;
  };
  let mockProvisioning: { provisionWidget: ReturnType<typeof vi.fn> };
  let mockCartProvisioning: { addToDashboard: ReturnType<typeof vi.fn> };
  let mockDialog: { open: ReturnType<typeof vi.fn> };
  let mockSnackBar: { open: ReturnType<typeof vi.fn> };
  let mockTheme: { isTvMode: WritableSignal<boolean> };
  let mockCollab: {
    connect: ReturnType<typeof vi.fn>;
    disconnect: ReturnType<typeof vi.fn>;
    remoteWidgetUpdates$: ReturnType<Subject<string>['asObservable']>;
  };
  let remoteWidgetUpdates$: Subject<string>;
  let paramMap$: Subject<{ get: (key: string) => string | null }>;
  let queryParamMap$: Subject<{ keys: string[]; get: (key: string) => string | null }>;

  /**
   * Instantiates `DashboardLayoutComponent` inside the configured `TestBed` injection context.
   *
   * @returns Direct `DashboardLayoutComponent` instance.
   */
  const setup = (): DashboardLayoutComponent =>
    TestBed.runInInjectionContext(() => new DashboardLayoutComponent());

  /**
   * Compiles `DashboardLayoutComponent` with lightweight child stubs and runs initial change detection.
   *
   * @returns Initialized `ComponentFixture<DashboardLayoutComponent>`.
   */
  const createRenderedFixture = async (): Promise<ComponentFixture<DashboardLayoutComponent>> => {
    TestBed.overrideComponent(FilterRibbonComponent, { set: { template: '', imports: [] } });
    TestBed.overrideComponent(WidgetGalleryComponent, { set: { template: '', imports: [] } });
    await TestBed.compileComponents();
    const fixture = TestBed.createComponent(DashboardLayoutComponent);
    fixture.detectChanges();
    return fixture;
  };

  beforeEach(() => {
    paramMap$ = new Subject<{ get: (key: string) => string | null }>();
    queryParamMap$ = new Subject<{ keys: string[]; get: (key: string) => string | null }>();
    remoteWidgetUpdates$ = new Subject<string>();

    const initialWidgets = [makeWidget({ id: 'w1' }), makeWidget({ id: 'w2' })];
    mockStore = {
      dashboard: signal<MockDashboardSummary | null>({ id: 'd1' }),
      isEditMode: signal(true),
      isLoading: signal(false),
      error: signal<string | null>(null),
      focusedWidget: signal<WidgetResponse | null>(null),
      focusedWidgetId: signal<string | null>(null),
      lastUpdated: signal<Date | null>(new Date('2026-11-13T00:00:00Z')),
      isWidgetLoading: signal<(widgetId: string) => boolean>(() => false),
      dataMap: signal<Record<string, unknown>>({}),
      widgets: signal<WidgetResponse[]>(initialWidgets),
      sortedWidgets: signal<WidgetResponse[]>(initialWidgets),
      reset: vi.fn(),
      loadDashboard: vi.fn(),
      refreshWidget: vi.fn(),
      setGlobalParams: vi.fn(),
      updateWidgetOrder: vi.fn(),
      setLoading: vi.fn(),
      setFocusedWidget: vi.fn(),
      duplicateWidget: vi.fn(),
      toggleEditMode: vi.fn(),
      optimisticRemoveWidget: vi.fn(),
      optimisticRestoreWidget: vi.fn(),
    };
    mockDashApi = {
      updateWidgetApiV1DashboardsWidgetsWidgetIdPut: vi.fn().mockReturnValue(of({})),
      deleteWidgetApiV1DashboardsWidgetsWidgetIdDelete: vi.fn().mockReturnValue(of({})),
    };
    mockProvisioning = { provisionWidget: vi.fn() };
    mockCartProvisioning = { addToDashboard: vi.fn() };
    mockDialog = { open: vi.fn() };
    mockSnackBar = { open: vi.fn() };
    mockTheme = { isTvMode: signal(false) };
    mockCollab = {
      connect: vi.fn(),
      disconnect: vi.fn(),
      remoteWidgetUpdates$: remoteWidgetUpdates$.asObservable(),
    };

    TestBed.configureTestingModule({
      imports: [DashboardLayoutComponent],
      providers: [
        { provide: DashboardStore, useValue: mockStore },
        { provide: DashboardsService, useValue: mockDashApi },
        { provide: ProvisioningService, useValue: mockProvisioning },
        { provide: QueryCartProvisioningService, useValue: mockCartProvisioning },
        { provide: MatDialog, useValue: mockDialog },
        { provide: MatSnackBar, useValue: mockSnackBar },
        { provide: ThemeService, useValue: mockTheme },
        { provide: DashboardCollaborationService, useValue: mockCollab },
        {
          provide: ActivatedRoute,
          useValue: {
            paramMap: paramMap$.asObservable(),
            queryParamMap: queryParamMap$.asObservable(),
          },
        },
      ],
    })
      .overrideProvider(MatDialog, { useValue: mockDialog })
      .overrideProvider(MatSnackBar, { useValue: mockSnackBar });
  });

  it('should load dashboard and params on init', () => {
    const component = setup();
    component.ngOnInit();

    paramMap$.next({ get: (key: string) => (key === 'id' ? 'd9' : null) });
    queryParamMap$.next({
      keys: ['dept', 'mode'],
      get: (key: string) => (key === 'dept' ? 'Cardiology' : 'tv'),
    });

    expect(mockStore.reset).toHaveBeenCalled();
    expect(mockStore.loadDashboard).toHaveBeenCalledWith('d9');
    expect(mockCollab.connect).toHaveBeenCalledWith('d9');
    expect(mockStore.setGlobalParams).toHaveBeenCalledWith({ dept: 'Cardiology' });

    remoteWidgetUpdates$.next('widget-42');
    expect(mockStore.refreshWidget).toHaveBeenCalledWith('widget-42');

    component.ngOnDestroy();
    expect(mockCollab.disconnect).toHaveBeenCalled();
  });

  it('should skip loading when route id is missing', () => {
    const component = setup();
    component.ngOnInit();

    paramMap$.next({ get: () => null });

    expect(mockStore.loadDashboard).not.toHaveBeenCalled();
  });

  it('should no-op drop in TV mode', () => {
    const component = setup();
    mockTheme.isTvMode.set(true);

    component.onDrop({
      previousContainer: {},
      container: {},
      item: { data: makeCartItem() },
      previousIndex: 0,
      currentIndex: 0,
    });

    expect(mockStore.updateWidgetOrder).not.toHaveBeenCalled();
    expect(mockCartProvisioning.addToDashboard).not.toHaveBeenCalled();
  });

  it('should reorder when dropped within same container', () => {
    const component = setup();
    const container = {};

    component.onDrop({
      previousContainer: container,
      container,
      previousIndex: 1,
      currentIndex: 2,
    });

    expect(mockStore.updateWidgetOrder).toHaveBeenCalledWith(1, 2);
  });

  it('should return early when dashboard is missing', () => {
    const component = setup();
    mockStore.dashboard.set(null);

    component.onDrop({
      previousContainer: {},
      container: {},
      item: { data: makeTemplate() },
      previousIndex: 0,
      currentIndex: 0,
    });

    expect(mockProvisioning.provisionWidget).not.toHaveBeenCalled();
  });

  it('should return early when drop data is missing', () => {
    const component = setup();

    component.onDrop({
      previousContainer: {},
      container: {},
      item: { data: null },
      previousIndex: 0,
      currentIndex: 0,
    });

    expect(mockProvisioning.provisionWidget).not.toHaveBeenCalled();
    expect(mockCartProvisioning.addToDashboard).not.toHaveBeenCalled();
  });

  it('should provision query cart items on drop', () => {
    const component = setup();
    const item = makeCartItem();
    mockCartProvisioning.addToDashboard.mockReturnValue(of({ id: 'w1' }));

    component.onDrop({
      previousContainer: {},
      container: {},
      item: { data: item },
      previousIndex: 0,
      currentIndex: 0,
    });

    expect(mockStore.setLoading).toHaveBeenCalledWith(true);
    expect(mockCartProvisioning.addToDashboard).toHaveBeenCalledWith(item, 'd1');
    expect(mockSnackBar.open).toHaveBeenCalledWith(`Added query: ${item.title}`, 'OK', {
      duration: 3000,
    });
    expect(mockStore.loadDashboard).toHaveBeenCalledWith('d1');
  });

  it('should handle errors when cart provisioning fails', () => {
    const consoleSpy = vi.spyOn(console, 'error').mockImplementation(() => {});

    const component = setup();
    const item = makeCartItem();
    mockCartProvisioning.addToDashboard.mockReturnValue(throwError(() => new Error('fail')));

    component.onDrop({
      previousContainer: {},
      container: {},
      item: { data: item },
      previousIndex: 0,
      currentIndex: 0,
    });

    expect(mockSnackBar.open).toHaveBeenCalledWith('Failed to add query to dashboard', 'Close');
    expect(mockStore.setLoading).toHaveBeenCalledWith(false);

    consoleSpy.mockRestore();
  });

  it('should provision template widgets on drop', () => {
    const component = setup();
    const template = makeTemplate();
    mockProvisioning.provisionWidget.mockReturnValue(of({ id: 'w2' }));

    component.onDrop({
      previousContainer: {},
      container: {},
      item: { data: template },
      previousIndex: 0,
      currentIndex: 0,
    });

    expect(mockProvisioning.provisionWidget).toHaveBeenCalledWith(template, 'd1');
    expect(mockSnackBar.open).toHaveBeenCalledWith(`Added widget: ${template.title}`, 'OK', {
      duration: 3000,
    });
    expect(mockStore.loadDashboard).toHaveBeenCalledWith('d1');

    // Invalid drop payload is ignored cleanly by isTemplateResponse guard
    mockProvisioning.provisionWidget.mockClear();
    component.onDrop({
      previousContainer: {},
      container: {},
      item: { data: { invalid: true } },
      previousIndex: 0,
      currentIndex: 0,
    });
    expect(mockProvisioning.provisionWidget).not.toHaveBeenCalled();
  });

  it('should handle template provisioning errors', () => {
    const consoleSpy = vi.spyOn(console, 'error').mockImplementation(() => {});

    const component = setup();
    const template = makeTemplate();
    mockProvisioning.provisionWidget.mockReturnValue(throwError(() => new Error('fail')));

    component.onDrop({
      previousContainer: {},
      container: {},
      item: { data: template },
      previousIndex: 0,
      currentIndex: 0,
    });

    expect(mockSnackBar.open).toHaveBeenCalledWith(
      'Failed to create widget from template',
      'Close',
    );
    expect(mockStore.setLoading).toHaveBeenCalledWith(false);

    consoleSpy.mockRestore();
  });

  it('should identify query cart drag data', () => {
    const component = setup();
    expect(component.isQueryCartItem(null)).toBe(false);
    expect(component.isQueryCartItem('bad')).toBe(false);
    expect(component.isQueryCartItem(makeTemplate())).toBe(false);
    expect(component.isQueryCartItem(makeCartItem())).toBe(true);
  });

  it('should compute column and row spans', () => {
    const component = setup();
    expect(component.getColSpan(makeWidget({ config: { w: 2 } }))).toBe(2);
    expect(component.getColSpan(makeWidget({ config: { w: 20 } }))).toBe(12);
    expect(component.getColSpan(makeWidget({ config: {} }))).toBe(6);
    expect(component.getRowSpan(makeWidget({ config: { h: 1 } }))).toBe(1);
    expect(component.getRowSpan(makeWidget({ config: { h: 10 } }))).toBe(8);
    expect(component.getRowSpan(makeWidget({ config: {} }))).toBe(2);
  });

  it('should identify Hospital Command Center, open wizard, toggle gallery edit mode, and map skeleton variants', () => {
    const component = setup();
    expect(component.isHospitalCommandCenter()).toBe(false);
    mockStore.dashboard.set({ id: 'd1', name: 'Hospital Command Center' });
    expect(component.isHospitalCommandCenter()).toBe(true);
    mockStore.dashboard.set(null);
    expect(component.isHospitalCommandCenter()).toBe(false);

    // openWizard branches: TV mode, null dashboard, dialog closed true / false
    mockStore.dashboard.set({ id: 'd1' });
    mockTheme.isTvMode.set(true);
    component.openWizard();
    expect(mockDialog.open).not.toHaveBeenCalled();

    mockTheme.isTvMode.set(false);
    mockStore.dashboard.set(null);
    component.openWizard();
    expect(mockDialog.open).not.toHaveBeenCalled();

    mockStore.dashboard.set({ id: 'd1' });
    mockDialog.open.mockReturnValue({ afterClosed: () => of(true) });
    component.openWizard();
    expect(mockStore.loadDashboard).toHaveBeenCalledWith('d1');

    mockStore.loadDashboard.mockClear();
    mockDialog.open.mockReturnValue({ afterClosed: () => of(false) });
    component.openWizard();
    expect(mockStore.loadDashboard).not.toHaveBeenCalled();

    // enableEditModeAndFocusGallery branches
    mockTheme.isTvMode.set(true);
    component.enableEditModeAndFocusGallery();
    expect(mockStore.toggleEditMode).not.toHaveBeenCalled();

    mockTheme.isTvMode.set(false);
    mockStore.isEditMode.set(true);
    component.enableEditModeAndFocusGallery();
    expect(mockStore.toggleEditMode).not.toHaveBeenCalled();

    mockStore.isEditMode.set(false);
    component.enableEditModeAndFocusGallery();
    expect(mockStore.toggleEditMode).toHaveBeenCalledTimes(1);

    // getWidgetSkeletonVariant branches
    expect(component.getWidgetSkeletonVariant(makeWidget({ visualization: 'bar_chart' }))).toBe(
      'chart',
    );
    expect(component.getWidgetSkeletonVariant(makeWidget({ visualization: 'pie' }))).toBe('pie');
    expect(component.getWidgetSkeletonVariant(makeWidget({ visualization: 'heatmap' }))).toBe(
      'heatmap',
    );
    expect(component.getWidgetSkeletonVariant(makeWidget({ visualization: 'metric' }))).toBe(
      'metric',
    );
    expect(component.getWidgetSkeletonVariant(makeWidget({ visualization: 'table' }))).toBe(
      'table',
    );
    expect(component.getWidgetSkeletonVariant(makeWidget({ visualization: 'markdown' }))).toBe(
      'card',
    );
    expect(component.getWidgetSkeletonVariant(makeWidget({ visualization: '' }))).toBe('table');

    // Template drop with undefined description
    mockProvisioning.provisionWidget.mockReturnValue(of({ id: 'w3' }));
    component.onDrop({
      previousContainer: {},
      container: {},
      item: { data: { ...makeTemplate(), description: undefined } },
      previousIndex: 0,
      currentIndex: 0,
    });
  });

  it('should return early from startResizing in TV mode', () => {
    const component = setup();
    mockTheme.isTvMode.set(true);
    const spy = vi.spyOn(component, 'updateWidgetWidth');

    const detached = document.createElement('div');
    const event = new MouseEvent('mousedown', { clientX: 0 });
    Object.defineProperty(event, 'target', { value: detached });
    component.startResizing(event, makeWidget());

    expect(spy).not.toHaveBeenCalled();
  });

  it('should return early from startResizing when no container', () => {
    const component = setup();
    const spy = vi.spyOn(component, 'updateWidgetWidth');

    const detached = document.createElement('div');
    const event = new MouseEvent('mousedown', { clientX: 0 });
    Object.defineProperty(event, 'target', { value: detached });
    component.startResizing(event, makeWidget());

    const nullTargetEvent = new MouseEvent('mousedown', { clientX: 0 });
    Object.defineProperty(nullTargetEvent, 'target', { value: null });
    component.startResizing(nullTargetEvent, makeWidget());

    expect(spy).not.toHaveBeenCalled();
  });

  it('should update widget width when resizing changes columns', () => {
    const component = setup();
    const spy = vi.spyOn(component, 'updateWidgetWidth');

    const grid = document.createElement('div');
    grid.classList.add('dashboard-grid');
    Object.defineProperty(grid, 'clientWidth', { value: 1200 });

    const handle = document.createElement('div');
    grid.appendChild(handle);

    const event = new MouseEvent('mousedown', { clientX: 100 });
    Object.defineProperty(event, 'target', { value: handle });
    const targetWidget = makeWidget({ config: { w: 6 } });
    component.startResizing(event, targetWidget);

    document.dispatchEvent(new MouseEvent('mousemove', { clientX: 200 }));
    document.dispatchEvent(new MouseEvent('mouseup', { clientX: 300 }));

    expect(spy).toHaveBeenCalledWith(targetWidget, 8);
  });

  it('should skip update when resizing does not change columns', () => {
    const component = setup();
    const spy = vi.spyOn(component, 'updateWidgetWidth');

    const grid = document.createElement('div');
    grid.classList.add('dashboard-grid');
    Object.defineProperty(grid, 'clientWidth', { value: 1200 });

    const handle = document.createElement('div');
    grid.appendChild(handle);

    const event = new MouseEvent('mousedown', { clientX: 100 });
    Object.defineProperty(event, 'target', { value: handle });
    component.startResizing(event, makeWidget({ config: { w: 6 } }));

    document.dispatchEvent(new MouseEvent('mouseup', { clientX: 100 }));

    expect(spy).not.toHaveBeenCalled();
  });

  it('should update widget width and reload dashboard', () => {
    const component = setup();
    component.updateWidgetWidth(makeWidget(), 8);

    expect(mockDashApi.updateWidgetApiV1DashboardsWidgetsWidgetIdPut).toHaveBeenCalled();
    expect(mockStore.loadDashboard).toHaveBeenCalledWith('d1');
  });

  it('should skip reload when dashboard id is missing', () => {
    const component = setup();
    mockStore.dashboard.set(null);
    component.updateWidgetWidth(makeWidget(), 8);

    expect(mockStore.loadDashboard).not.toHaveBeenCalled();
  });

  it('should return early from editWidget in TV mode', () => {
    const component = setup();
    mockTheme.isTvMode.set(true);

    component.editWidget(makeWidget());

    expect(mockDialog.open).not.toHaveBeenCalled();
  });

  it('should return early from editWidget when dashboard missing', () => {
    const component = setup();
    mockStore.dashboard.set(null);

    component.editWidget(makeWidget());

    expect(mockDialog.open).not.toHaveBeenCalled();
  });

  it('should open editor dialog and reload on success', () => {
    const component = setup();
    mockDialog.open.mockReturnValue({ afterClosed: () => of(true) });

    component.editWidget(makeWidget());

    expect(mockDialog.open).toHaveBeenCalled();
    expect(mockStore.loadDashboard).toHaveBeenCalledWith('d1');
  });

  it('should not reload when editor dialog returns falsy', () => {
    const component = setup();
    mockDialog.open.mockReturnValue({ afterClosed: () => of(false) });

    component.editWidget(makeWidget());

    expect(mockDialog.open).toHaveBeenCalled();
    expect(mockStore.loadDashboard).not.toHaveBeenCalled();
  });

  it('should return early from confirmDeleteWidget in TV mode', () => {
    const component = setup();
    mockTheme.isTvMode.set(true);

    component.confirmDeleteWidget(makeWidget());

    expect(mockDialog.open).not.toHaveBeenCalled();
  });

  it('should open confirm dialog on delete', () => {
    const component = setup();
    mockDialog.open.mockReturnValue({ afterClosed: () => of(true) });
    const targetWidget = makeWidget();

    component.confirmDeleteWidget(targetWidget);

    expect(mockDialog.open).toHaveBeenCalledWith(ConfirmDialogComponent, {
      data: {
        title: 'Delete Widget',
        message: `Remove "${targetWidget.title}" from this dashboard?`,
        isDestructive: true,
        confirmJson: 'Delete',
      },
    });
    expect(mockStore.optimisticRemoveWidget).toHaveBeenCalled();
  });

  it('should return early when delete confirmation is cancelled', () => {
    const component = setup();
    mockDialog.open.mockReturnValue({ afterClosed: () => of(false) });

    component.confirmDeleteWidget(makeWidget());

    expect(mockStore.optimisticRemoveWidget).not.toHaveBeenCalled();
  });

  it('should restore widget on delete error', () => {
    const component = setup();
    mockDialog.open.mockReturnValue({ afterClosed: () => of(true) });
    mockDashApi.deleteWidgetApiV1DashboardsWidgetsWidgetIdDelete.mockReturnValue(
      throwError(() => new Error('fail')),
    );
    const targetWidget = makeWidget();

    component.confirmDeleteWidget(targetWidget);

    expect(mockStore.optimisticRemoveWidget).toHaveBeenCalledWith('w1');
    expect(mockStore.optimisticRestoreWidget).toHaveBeenCalledWith(targetWidget);
  });

  it('should update widget width when resizing via keyboard arrow keys', () => {
    const component = setup();
    const spy = vi.spyOn(component, 'updateWidgetWidth');
    const event = new KeyboardEvent('keydown', { key: 'ArrowRight', cancelable: true });
    const resizableWidget = makeWidget({ config: { w: 6 } });

    component.resizeByKeyboard(event, resizableWidget, 1);
    expect(spy).toHaveBeenCalledWith(resizableWidget, 7);

    // Clamping at max=12 should not call updateWidgetWidth when already 12
    spy.mockClear();
    component.resizeByKeyboard(event, makeWidget({ config: { w: 12 } }), 1);
    expect(spy).not.toHaveBeenCalled();

    // TV mode no-op
    mockTheme.isTvMode.set(true);
    component.resizeByKeyboard(event, makeWidget({ config: { w: 6 } }), 1);
    expect(spy).not.toHaveBeenCalled();
  });

  it('should reorder widgets via keyboard arrow keys on drag handle', () => {
    const component = setup();
    const event = new KeyboardEvent('keydown', { key: 'ArrowRight', cancelable: true });

    component.reorderByKeyboard(event, 0, 1);
    expect(mockStore.updateWidgetOrder).toHaveBeenCalledWith(0, 1);

    mockStore.updateWidgetOrder.mockClear();
    component.reorderByKeyboard(event, 0, -1);
    expect(mockStore.updateWidgetOrder).not.toHaveBeenCalled();

    mockStore.isEditMode.set(false);
    component.reorderByKeyboard(event, 0, 1);
    expect(mockStore.updateWidgetOrder).not.toHaveBeenCalled();
  });

  it('should close focus overlay when clicking directly on the backdrop', () => {
    const component = setup();
    const overlayEl = document.createElement('div');
    const childEl = document.createElement('div');

    const childClick = new MouseEvent('click');
    Object.defineProperty(childClick, 'target', { value: childEl });
    Object.defineProperty(childClick, 'currentTarget', { value: overlayEl });
    component.onFocusOverlayClick(childClick);
    expect(mockStore.setFocusedWidget).not.toHaveBeenCalled();
    const backdropClick = new MouseEvent('click');
    Object.defineProperty(backdropClick, 'target', { value: overlayEl });
    Object.defineProperty(backdropClick, 'currentTarget', { value: overlayEl });
    component.onFocusOverlayClick(backdropClick);
    expect(mockStore.setFocusedWidget).toHaveBeenCalledWith(null);
  });

  it('renders TV mode header, progress bar, skeleton grid, and null dashboard states', async () => {
    mockTheme.isTvMode.set(true);
    mockStore.isEditMode.set(true);
    mockStore.dashboard.set({ id: 'd1', name: 'TV Kiosk Board' });
    mockStore.lastUpdated.set(new Date('2026-11-13T00:00:00Z'));
    mockStore.isLoading.set(true);

    const fixture = await createRenderedFixture();

    expect(queryHtmlElement(fixture.debugElement, '.tv-dashboard-title').textContent).toContain(
      'TV Kiosk Board',
    );
    expect(fixture.debugElement.query(By.css('.tv-last-updated'))).toBeTruthy();
    expect(fixture.debugElement.query(By.css('mat-progress-bar'))).toBeTruthy();
    expect(fixture.debugElement.query(By.css('[data-testid="drag-handle"]'))).toBeNull();

    // TV mode with lastUpdated null and isLoading false
    mockStore.lastUpdated.set(null);
    mockStore.isLoading.set(false);
    fixture.detectChanges();
    expect(fixture.debugElement.query(By.css('.tv-last-updated'))).toBeNull();
    expect(fixture.debugElement.query(By.css('mat-progress-bar'))).toBeNull();

    // Skeleton grid when loading with null dashboard in TV mode and standard mode
    mockStore.dashboard.set(null);
    mockStore.isLoading.set(true);
    fixture.detectChanges();
    expect(fixture.debugElement.query(By.css('[data-testid="skeleton-grid"]'))).toBeTruthy();

    mockTheme.isTvMode.set(false);
    fixture.detectChanges();
    expect(queryHtmlElement(fixture.debugElement, 'h1.sr-only').textContent).toBe(
      'Hospital Dashboard',
    );
    expect(fixture.debugElement.query(By.css('[data-testid="skeleton-grid"]'))).toBeTruthy();
  });

  it('renders Hospital Command Center banner, CTA card actions, and empty state branches', async () => {
    const singleWidget = makeWidget({ id: 'w1', title: 'Capacity Metric' });
    mockTheme.isTvMode.set(false);
    mockStore.isEditMode.set(false);
    mockStore.dashboard.set({ id: 'd1', name: 'Hospital Command Center' });
    mockStore.widgets.set([singleWidget]);
    mockStore.sortedWidgets.set([singleWidget]);
    mockDialog.open.mockReturnValue({ afterClosed: () => of(true) });

    const fixture = await createRenderedFixture();
    const wizardSpy = vi.spyOn(fixture.componentInstance, 'openWizard');
    const askAiSpy = vi.spyOn(fixture.componentInstance.askDataService, 'open');

    expect(
      fixture.debugElement.query(By.css('[data-testid="command-center-banner"]')),
    ).toBeTruthy();
    expect(fixture.debugElement.query(By.css('[data-testid="add-widget-cta-card"]'))).toBeTruthy();
    expect(fixture.debugElement.query(By.directive(EmptyStateComponent))).toBeNull();

    queryHtmlElement(fixture.debugElement, '[data-testid="cta-btn-open-wizard"]').click();
    expect(wizardSpy).toHaveBeenCalledTimes(1);
    expect(mockDialog.open).toHaveBeenCalledTimes(1);
    expect(mockStore.loadDashboard).toHaveBeenCalledWith('d1');

    queryHtmlElement(fixture.debugElement, '[data-testid="cta-btn-browse-gallery"]').click();
    expect(mockStore.toggleEditMode).toHaveBeenCalledTimes(1);

    queryHtmlElement(fixture.debugElement, '[data-testid="cta-btn-ask-ai"]').click();
    expect(askAiSpy).toHaveBeenCalledTimes(1);

    // Non-command-center dashboard with 0 widgets and edit mode false -> empty state only
    mockStore.dashboard.set({ id: 'd1' });
    mockStore.widgets.set([]);
    mockStore.sortedWidgets.set([]);
    mockStore.isEditMode.set(false);
    fixture.detectChanges();

    expect(fixture.debugElement.query(By.css('[data-testid="command-center-banner"]'))).toBeNull();
    expect(fixture.debugElement.query(By.css('[data-testid="add-widget-cta-card"]'))).toBeNull();
    const emptyStateDe = fixture.debugElement.query(By.directive(EmptyStateComponent));
    expect(emptyStateDe).toBeTruthy();
    expect(emptyStateDe.injector.get(EmptyStateComponent)).toBeInstanceOf(EmptyStateComponent);

    // 0 widgets in edit mode -> both CTA card and empty state render
    mockStore.widgets.set([]);
    mockStore.sortedWidgets.set([]);
    mockStore.isEditMode.set(true);
    fixture.detectChanges();
    expect(fixture.debugElement.query(By.css('[data-testid="add-widget-cta-card"]'))).toBeTruthy();
    expect(fixture.debugElement.query(By.directive(EmptyStateComponent))).toBeTruthy();
  });

  it('renders *cdkDragPlaceholder, drag/resize handles, and grid widget outputs', async () => {
    const w1 = makeWidget({ id: 'w1', title: 'Widget One', config: { w: 6, h: 3 } });
    const w2 = makeWidget({ id: 'w2', title: 'Widget Two', config: { w: 6, h: 3 } });
    mockTheme.isTvMode.set(false);
    mockStore.isEditMode.set(true);
    mockStore.widgets.set([w1, w2]);
    mockStore.sortedWidgets.set([w1, w2]);
    mockDialog.open.mockReturnValue({ afterClosed: () => of(true) });

    const fixture = await createRenderedFixture();
    expect(fixture.debugElement.query(By.css('[data-testid="add-widget-cta-card"]'))).toBeNull();

    // Render *cdkDragPlaceholder embedded views via CdkDragPlaceholder + ViewContainerRef
    const placeholderNodes = fixture.debugElement.queryAllNodes(By.directive(CdkDragPlaceholder));
    expect(placeholderNodes.length).toBe(2);
    const placeholderViews = placeholderNodes.map((node) => {
      const placeholder = node.injector.get<CdkDragPlaceholder<unknown>>(CdkDragPlaceholder);
      const vcr = node.injector.get(ViewContainerRef);
      const view = vcr.createEmbeddedView(placeholder.templateRef);
      view.detectChanges();
      return view;
    });
    fixture.detectChanges();
    expect(
      queryHtmlElement(fixture.debugElement, '[data-testid="widget-drop-silhouette"]'),
    ).toBeTruthy();
    for (const view of placeholderViews) {
      view.destroy();
    }

    // cdkDropListDropped template listener
    const gridDe = fixture.debugElement.query(By.css('[data-testid="dashboard-grid"]'));
    const sameContainer = {};
    gridDe.triggerEventHandler('cdkDropListDropped', {
      previousContainer: sameContainer,
      container: sameContainer,
      previousIndex: 0,
      currentIndex: 1,
    });
    expect(mockStore.updateWidgetOrder).toHaveBeenCalledWith(0, 1);

    // Drag-handle 4 arrow keys
    const reorderSpy = vi.spyOn(fixture.componentInstance, 'reorderByKeyboard');
    const firstDragHandle = queryHtmlElement(
      fixture.debugElement,
      '[data-testid="widget-wrapper-w1"] [data-testid="drag-handle"]',
    );
    const secondDragHandle = queryHtmlElement(
      fixture.debugElement,
      '[data-testid="widget-wrapper-w2"] [data-testid="drag-handle"]',
    );
    firstDragHandle.dispatchEvent(
      new KeyboardEvent('keydown', { key: 'ArrowRight', bubbles: true, cancelable: true }),
    );
    firstDragHandle.dispatchEvent(
      new KeyboardEvent('keydown', { key: 'ArrowDown', bubbles: true, cancelable: true }),
    );
    secondDragHandle.dispatchEvent(
      new KeyboardEvent('keydown', { key: 'ArrowLeft', bubbles: true, cancelable: true }),
    );
    secondDragHandle.dispatchEvent(
      new KeyboardEvent('keydown', { key: 'ArrowUp', bubbles: true, cancelable: true }),
    );
    expect(reorderSpy).toHaveBeenCalledTimes(4);

    // .resize-handle mousedown + 4 arrow keys
    const startResizeSpy = vi.spyOn(fixture.componentInstance, 'startResizing');
    const resizeKeySpy = vi.spyOn(fixture.componentInstance, 'resizeByKeyboard');
    const gridEl = queryHtmlElement(fixture.debugElement, '[data-testid="dashboard-grid"]');
    Object.defineProperty(gridEl, 'clientWidth', { value: 1200, configurable: true });
    const resizeHandle = queryHtmlElement(
      fixture.debugElement,
      '[data-testid="widget-wrapper-w1"] .resize-handle',
    );
    resizeHandle.dispatchEvent(
      new MouseEvent('mousedown', { clientX: 100, bubbles: true, cancelable: true }),
    );
    document.dispatchEvent(new MouseEvent('mouseup', { clientX: 300 }));
    expect(startResizeSpy).toHaveBeenCalledTimes(1);

    for (const key of ['ArrowLeft', 'ArrowDown', 'ArrowRight', 'ArrowUp']) {
      resizeHandle.dispatchEvent(
        new KeyboardEvent('keydown', { key, bubbles: true, cancelable: true }),
      );
    }
    expect(resizeKeySpy).toHaveBeenCalledTimes(4);

    // Grid <app-widget> edit, delete, and duplicate outputs
    const editSpy = vi.spyOn(fixture.componentInstance, 'editWidget');
    const deleteSpy = vi.spyOn(fixture.componentInstance, 'confirmDeleteWidget');
    const gridWidgetDe = fixture.debugElement.query(
      By.css('[data-testid="widget-wrapper-w1"] app-widget'),
    );
    const gridWidget = gridWidgetDe.injector.get(WidgetComponent);
    gridWidget.edit.emit();
    expect(editSpy).toHaveBeenCalledWith(w1);

    gridWidget.delete.emit();
    expect(deleteSpy).toHaveBeenCalledWith(w1);

    gridWidget.duplicate.emit();
    expect(mockStore.duplicateWidget).toHaveBeenCalledWith(w1);
  });

  it('renders focusedWidget modal overlay and handles escape, backdrop click, close button, and widget outputs', async () => {
    const focused = makeWidget({ id: 'w-focus', title: 'Focused Metric' });
    mockStore.focusedWidget.set(focused);
    mockDialog.open.mockReturnValue({ afterClosed: () => of(true) });

    const fixture = await createRenderedFixture();
    const overlayClickSpy = vi.spyOn(fixture.componentInstance, 'onFocusOverlayClick');
    const editSpy = vi.spyOn(fixture.componentInstance, 'editWidget');
    const deleteSpy = vi.spyOn(fixture.componentInstance, 'confirmDeleteWidget');

    const overlayDe = fixture.debugElement.query(By.css('[data-testid="focused-widget-modal"]'));
    const overlayEl = queryHtmlElement(
      fixture.debugElement,
      '[data-testid="focused-widget-modal"]',
    );
    expect(overlayEl.getAttribute('aria-label')).toBe('Focused Metric');

    // (escape) output from appFocusTrap
    overlayDe.triggerEventHandler('escape', undefined);
    expect(mockStore.setFocusedWidget).toHaveBeenCalledWith(null);

    // (keydown.escape) directly on overlay
    mockStore.setFocusedWidget.mockClear();
    overlayEl.dispatchEvent(
      new KeyboardEvent('keydown', { key: 'Escape', bubbles: true, cancelable: true }),
    );
    expect(overlayClickSpy).toHaveBeenCalledTimes(1);
    expect(mockStore.setFocusedWidget).toHaveBeenCalledWith(null);

    // (click) directly on overlay backdrop
    mockStore.setFocusedWidget.mockClear();
    overlayEl.dispatchEvent(new MouseEvent('click', { bubbles: true, cancelable: true }));
    expect(overlayClickSpy).toHaveBeenCalledTimes(2);
    expect(mockStore.setFocusedWidget).toHaveBeenCalledWith(null);

    // Close button click
    mockStore.setFocusedWidget.mockClear();
    queryHtmlElement(fixture.debugElement, '[data-testid="close-focus-modal"]').click();
    expect(mockStore.setFocusedWidget).toHaveBeenCalledWith(null);

    // Inner <app-widget> edit and delete outputs
    const focusWidgetDe = fixture.debugElement.query(
      By.css('[data-testid="focused-widget-modal"] app-widget'),
    );
    const focusWidget = focusWidgetDe.injector.get(WidgetComponent);
    focusWidget.edit.emit();
    expect(editSpy).toHaveBeenCalledWith(focused);

    focusWidget.delete.emit();
    expect(deleteSpy).toHaveBeenCalledWith(focused);
  });
});
