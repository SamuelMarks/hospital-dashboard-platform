/**
 * @fileoverview Unit tests for AskDataComponent.
 */

import { ComponentFixture, TestBed } from '@angular/core/testing';
import { AskDataComponent } from './ask-data.component';
import { AskDataService } from './ask-data.service';
import { QueryCartService } from './query-cart.service';
import { DashboardsService, WidgetResponse } from '../api-client';
import { AuthService } from '../core/auth/auth.service';
import { of, throwError } from 'rxjs';
import { By } from '@angular/platform-browser';
import { signal, WritableSignal, PLATFORM_ID } from '@angular/core';
import { SqlBuilderComponent } from '../editors/sql-builder.component';
import { createMockDashboard } from '../../test-utils/mock-factories';
import { vi } from 'vitest';
import { MatSnackBar } from '@angular/material/snack-bar';

const MOCK_DASH_ID = 'temp-dash-123';
const MOCK_WIDGET_ID = 'temp-widget-456';
/**
 * Builds a mock `WidgetResponse` fixture with optional field overrides.
 *
 * @param overrides - Partial `WidgetResponse` fields to override defaults.
 * @returns Populated `WidgetResponse` test fixture.
 */
const makeWidget = (overrides: Partial<WidgetResponse> = {}): WidgetResponse => ({
  id: 'w1',
  dashboard_id: MOCK_DASH_ID,
  title: 'Widget',
  type: 'SQL',
  visualization: 'table',
  config: {},
  ...overrides,
});

describe('AskDataComponent', () => {
  let component: AskDataComponent;
  let fixture: ComponentFixture<AskDataComponent>;
  let mockDashApi: {
    listDashboardsApiV1DashboardsGet: ReturnType<typeof vi.fn>;
    createDashboardApiV1DashboardsPost: ReturnType<typeof vi.fn>;
    createWidgetApiV1DashboardsDashboardIdWidgetsPost: ReturnType<typeof vi.fn>;
    deleteDashboardApiV1DashboardsDashboardIdDelete: ReturnType<typeof vi.fn>;
  };
  let mockAskService: {
    close: ReturnType<typeof vi.fn>;
    isOpen: WritableSignal<boolean>;
    pendingSql: WritableSignal<string | null>;
  };
  let mockAuthService: {
    isAuthenticated: WritableSignal<boolean>;
  };
  let mockCartService: {
    add: ReturnType<typeof vi.fn>;
    count: WritableSignal<number>;
  };
  let mockSnackBar: {
    open: ReturnType<typeof vi.fn>;
  };
  let isAuthenticatedSig: WritableSignal<boolean>;

  beforeEach(async () => {
    mockDashApi = {
      listDashboardsApiV1DashboardsGet: vi.fn(),
      createDashboardApiV1DashboardsPost: vi.fn(),
      createWidgetApiV1DashboardsDashboardIdWidgetsPost: vi.fn(),
      deleteDashboardApiV1DashboardsDashboardIdDelete: vi.fn(),
    };
    mockAskService = {
      close: vi.fn(),
      isOpen: signal(true),
      pendingSql: signal(null),
    };
    mockCartService = {
      add: vi.fn(),
      count: signal(0),
    };
    mockSnackBar = {
      open: vi.fn(),
    };

    isAuthenticatedSig = signal(false);
    mockAuthService = { isAuthenticated: isAuthenticatedSig };

    mockDashApi.listDashboardsApiV1DashboardsGet.mockReturnValue(of([]));
    mockDashApi.createDashboardApiV1DashboardsPost.mockReturnValue(of({ id: MOCK_DASH_ID }));
    mockDashApi.createWidgetApiV1DashboardsDashboardIdWidgetsPost.mockReturnValue(
      of({ id: MOCK_WIDGET_ID }),
    );
    mockDashApi.deleteDashboardApiV1DashboardsDashboardIdDelete.mockReturnValue(of(null));

    await TestBed.configureTestingModule({
      imports: [AskDataComponent],
      providers: [
        { provide: DashboardsService, useValue: mockDashApi },
        { provide: AuthService, useValue: mockAuthService },
        { provide: AskDataService, useValue: mockAskService },
        { provide: QueryCartService, useValue: mockCartService },
        { provide: MatSnackBar, useValue: mockSnackBar },
        { provide: PLATFORM_ID, useValue: 'browser' },
      ],
    })
      .overrideComponent(SqlBuilderComponent, {
        set: { template: '<div data-testid="mock-sql-builder"></div>', imports: [] },
      })
      .compileComponents();

    fixture = TestBed.createComponent(AskDataComponent);
    component = fixture.componentInstance;
  });

  afterEach(() => {
    fixture?.destroy();
  });

  describe('Initialization', () => {
    it('should Create new scratchpad if none exist', () => {
      mockDashApi.listDashboardsApiV1DashboardsGet.mockReturnValue(
        of([createMockDashboard({ id: 'other', name: 'Other Dash', owner_id: 'u1' })]),
      );

      mockDashApi.createDashboardApiV1DashboardsPost.mockReturnValue(
        of(
          createMockDashboard({
            id: MOCK_DASH_ID,
            name: 'Scratchpad (Temp)',
            owner_id: 'u1',
            widgets: [],
          }),
        ),
      );
      mockDashApi.createWidgetApiV1DashboardsDashboardIdWidgetsPost.mockReturnValue(
        of(makeWidget({ id: MOCK_WIDGET_ID })),
      );

      fixture.detectChanges();
      // Trigger effect: Not Auth -> Auth
      isAuthenticatedSig.set(true);
      fixture.detectChanges();
      TestBed.flushEffects();

      expect(mockDashApi.listDashboardsApiV1DashboardsGet).toHaveBeenCalled();
      expect(mockDashApi.createDashboardApiV1DashboardsPost).toHaveBeenCalled();
      expect(component.scratchpadIds()).toEqual({
        dashboardId: MOCK_DASH_ID,
        widgetId: MOCK_WIDGET_ID,
      });
    });

    it('should use existing scratchpad if one exists without widgets', () => {
      mockDashApi.listDashboardsApiV1DashboardsGet.mockReturnValue(
        of([
          {
            id: MOCK_DASH_ID,
            name: 'Scratchpad (Temp)',
            owner_id: 'u1',
          },
        ]),
      );
      mockDashApi.createWidgetApiV1DashboardsDashboardIdWidgetsPost.mockReturnValue(
        of(makeWidget({ id: MOCK_WIDGET_ID })),
      );

      fixture.detectChanges();
      isAuthenticatedSig.set(true);
      fixture.detectChanges();
      TestBed.flushEffects();

      expect(mockDashApi.listDashboardsApiV1DashboardsGet).toHaveBeenCalled();
      expect(mockDashApi.createDashboardApiV1DashboardsPost).not.toHaveBeenCalled();
      expect(mockDashApi.createWidgetApiV1DashboardsDashboardIdWidgetsPost).toHaveBeenCalled();
      expect(component.scratchpadIds()).toEqual({
        dashboardId: MOCK_DASH_ID,
        widgetId: MOCK_WIDGET_ID,
      });
    });

    it('should use existing scratchpad if one exists with the AdHoc Query widget', () => {
      mockDashApi.listDashboardsApiV1DashboardsGet.mockReturnValue(
        of([
          createMockDashboard({
            id: MOCK_DASH_ID,
            name: 'Scratchpad (Temp)',
            owner_id: 'u1',
            widgets: [makeWidget({ id: MOCK_WIDGET_ID, title: 'AdHoc Query' })],
          }),
        ]),
      );

      fixture.detectChanges();
      isAuthenticatedSig.set(true);
      fixture.detectChanges();
      TestBed.flushEffects();

      expect(mockDashApi.listDashboardsApiV1DashboardsGet).toHaveBeenCalled();
      expect(mockDashApi.createDashboardApiV1DashboardsPost).not.toHaveBeenCalled();
      expect(mockDashApi.createWidgetApiV1DashboardsDashboardIdWidgetsPost).not.toHaveBeenCalled();
      expect(component.scratchpadIds()).toEqual({
        dashboardId: MOCK_DASH_ID,
        widgetId: MOCK_WIDGET_ID,
      });
    });

    it('should show error state on failure', async () => {
      // Silence console error for this expected error test
      const consoleSpy = vi.spyOn(console, 'error').mockImplementation(() => {});

      mockDashApi.listDashboardsApiV1DashboardsGet.mockReturnValue(throwError(() => 'API Error'));

      fixture.detectChanges();
      isAuthenticatedSig.set(true);

      // Allow effect to run and signals to settle
      fixture.detectChanges();
      TestBed.flushEffects();
      await fixture.whenStable();
      fixture.detectChanges();

      expect(component.contextError()).toContain('Failed to check');
      const errEl = fixture.debugElement.query(By.css('[data-testid="error-state"]'));
      expect(errEl).toBeTruthy();

      consoleSpy.mockRestore();
    });

    it('should handle createDashboard error', async () => {
      const consoleSpy = vi.spyOn(console, 'error').mockImplementation(() => {});
      mockDashApi.listDashboardsApiV1DashboardsGet.mockReturnValue(of([]));
      mockDashApi.createDashboardApiV1DashboardsPost.mockReturnValue(
        throwError(() => 'Create Dash Error'),
      );

      fixture.detectChanges();
      isAuthenticatedSig.set(true);
      fixture.detectChanges();
      TestBed.flushEffects();
      await fixture.whenStable();

      expect(component.contextError()).toContain('Failed to initialize');
      consoleSpy.mockRestore();
    });

    it('should handle createWidget error', async () => {
      const consoleSpy = vi.spyOn(console, 'error').mockImplementation(() => {});
      mockDashApi.listDashboardsApiV1DashboardsGet.mockReturnValue(of([]));
      mockDashApi.createDashboardApiV1DashboardsPost.mockReturnValue(of({ id: MOCK_DASH_ID }));
      mockDashApi.createWidgetApiV1DashboardsDashboardIdWidgetsPost.mockReturnValue(
        throwError(() => 'Create Widget Error'),
      );

      fixture.detectChanges();
      isAuthenticatedSig.set(true);
      fixture.detectChanges();
      TestBed.flushEffects();
      await fixture.whenStable();

      expect(component.contextError()).toContain('Failed to create scratchpad widget');
      consoleSpy.mockRestore();
    });

    it('should reset context when no longer authenticated', () => {
      // First authenticate to get a context
      mockDashApi.listDashboardsApiV1DashboardsGet.mockReturnValue(
        of([
          createMockDashboard({
            id: MOCK_DASH_ID,
            name: 'Scratchpad (Temp)',
            owner_id: 'u1',
            widgets: [makeWidget({ id: MOCK_WIDGET_ID, title: 'AdHoc Query' })],
          }),
        ]),
      );

      fixture.detectChanges();
      isAuthenticatedSig.set(true);
      fixture.detectChanges();
      TestBed.flushEffects();

      expect(component.scratchpadIds()).toBeTruthy();

      // Now de-authenticate
      isAuthenticatedSig.set(false);
      fixture.detectChanges();
      TestBed.flushEffects();

      expect(component.scratchpadIds()).toBeNull();
      expect(component.loadingContext()).toBe(true);
      expect(component.contextError()).toBeNull();
    });
  });

  describe('ngOnDestroy', () => {
    it('should clean up scratchpad on destroy if scratchpadIds exists', () => {
      component.scratchpadIds.set({ dashboardId: MOCK_DASH_ID, widgetId: MOCK_WIDGET_ID });
      fixture.destroy();
      expect(mockDashApi.deleteDashboardApiV1DashboardsDashboardIdDelete).toHaveBeenCalledWith(
        MOCK_DASH_ID,
      );
    });

    it('should do nothing on destroy if scratchpadIds is null', () => {
      component.scratchpadIds.set(null);
      fixture.destroy();
      expect(mockDashApi.deleteDashboardApiV1DashboardsDashboardIdDelete).not.toHaveBeenCalled();
    });

    it('should log a warning if clean up fails', () => {
      const consoleSpy = vi.spyOn(console, 'warn').mockImplementation(() => {});
      mockDashApi.deleteDashboardApiV1DashboardsDashboardIdDelete.mockReturnValue(
        throwError(() => 'Delete Error'),
      );
      component.scratchpadIds.set({ dashboardId: MOCK_DASH_ID, widgetId: MOCK_WIDGET_ID });
      fixture.destroy();
      expect(consoleSpy).toHaveBeenCalledWith('Failed to clean up scratchpad', 'Delete Error');
      component.scratchpadIds.set(null);
      consoleSpy.mockRestore();
    });
  });

  describe('handleSaveToCart', () => {
    it('should add to cart and show snackbar', () => {
      component.handleSaveToCart('SELECT * FROM data');
      expect(mockCartService.add).toHaveBeenCalledWith('SELECT * FROM data');
      expect(mockSnackBar.open).toHaveBeenCalledWith(
        'Query saved to Cart. Open dashboard editor to use.',
        'OK',
        { duration: 3000 },
      );
    });

    it('should handle saveToCart output emitted from app-sql-builder and bind pendingSql', () => {
      mockDashApi.listDashboardsApiV1DashboardsGet.mockReturnValue(
        of([
          createMockDashboard({
            id: MOCK_DASH_ID,
            name: 'Scratchpad (Temp)',
            owner_id: 'u1',
            widgets: [makeWidget({ id: MOCK_WIDGET_ID, title: 'AdHoc Query' })],
          }),
        ]),
      );
      mockAskService.pendingSql.set('SELECT id FROM hospital_data');
      fixture.detectChanges();
      isAuthenticatedSig.set(true);
      fixture.detectChanges();
      TestBed.flushEffects();
      fixture.detectChanges();

      const builderDe = fixture.debugElement.query(By.directive(SqlBuilderComponent));
      expect(builderDe).toBeTruthy();
      const builderInstance = builderDe.componentInstance as SqlBuilderComponent;
      builderInstance.saveToCart.emit('SELECT id FROM hospital_data');

      expect(mockCartService.add).toHaveBeenCalledWith('SELECT id FROM hospital_data');
      expect(mockSnackBar.open).toHaveBeenCalledWith(
        'Query saved to Cart. Open dashboard editor to use.',
        'OK',
        { duration: 3000 },
      );
    });

    it('should change cart icon and active class when count > 0', () => {
      mockCartService.count.set(1);
      fixture.detectChanges();
      const cartBtn = fixture.debugElement.query(By.css('.cart-btn'));
      expect(cartBtn.classes['active']).toBeTruthy();
    });
  });

  describe('Close actions', () => {
    it('should call vis.close when toolbar close button is clicked', () => {
      fixture.detectChanges();
      const rootEl = fixture.nativeElement as HTMLElement;
      const closeBtn = rootEl.querySelector<HTMLButtonElement>('[data-testid="close-btn"]');
      expect(closeBtn).toBeTruthy();
      closeBtn?.click();
      expect(mockAskService.close).toHaveBeenCalledTimes(1);
    });

    it('should call vis.close when error state close button is clicked', () => {
      component.loadingContext.set(false);
      component.contextError.set('Scratchpad error');
      fixture.detectChanges();

      const rootEl = fixture.nativeElement as HTMLElement;
      const errorCloseBtn = rootEl.querySelector<HTMLButtonElement>(
        '[data-testid="error-state"] button',
      );
      expect(errorCloseBtn).toBeTruthy();
      errorCloseBtn?.click();
      expect(mockAskService.close).toHaveBeenCalledTimes(1);
    });
  });

  it('should show loading overlay when initializing', () => {
    component.loadingContext.set(true);
    component.contextError.set(null);
    component.scratchpadIds.set(null);
    fixture.detectChanges();
    expect(fixture.debugElement.query(By.css('[data-testid="loading-state"]'))).toBeTruthy();
  });
});

describe('AskDataComponent - Platform Server', () => {
  let component: AskDataComponent;
  let fixture: ComponentFixture<AskDataComponent>;
  let mockDashApi: {
    deleteDashboardApiV1DashboardsDashboardIdDelete: ReturnType<typeof vi.fn>;
  };

  beforeEach(async () => {
    mockDashApi = {
      deleteDashboardApiV1DashboardsDashboardIdDelete: vi.fn(),
    };

    await TestBed.configureTestingModule({
      imports: [AskDataComponent],
      providers: [
        { provide: DashboardsService, useValue: mockDashApi },
        { provide: AuthService, useValue: { isAuthenticated: signal(true) } },
        { provide: AskDataService, useValue: { isOpen: signal(true), pendingSql: signal(null) } },
        { provide: QueryCartService, useValue: { count: signal(0) } },
        { provide: MatSnackBar, useValue: { open: vi.fn() } },
        { provide: PLATFORM_ID, useValue: 'server' }, // Set platform to server
      ],
    })
      .overrideComponent(SqlBuilderComponent, {
        set: { template: '<div data-testid="mock-sql-builder"></div>', imports: [] },
      })
      .compileComponents();

    fixture = TestBed.createComponent(AskDataComponent);
    component = fixture.componentInstance;
  });

  afterEach(() => {
    fixture?.destroy();
  });

  it('should set loadingContext to false and not initialize on server', () => {
    expect(component.loadingContext()).toBe(false);
  });

  it('should not call deleteDashboard on destroy on server', () => {
    component.scratchpadIds.set({ dashboardId: MOCK_DASH_ID, widgetId: MOCK_WIDGET_ID });
    component.ngOnDestroy();
    expect(mockDashApi.deleteDashboardApiV1DashboardsDashboardIdDelete).not.toHaveBeenCalled();
  });
});
