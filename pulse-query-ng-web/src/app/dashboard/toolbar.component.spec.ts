/**
 * @fileoverview Unit tests for ToolbarComponent.
 */

import { ComponentFixture, TestBed } from '@angular/core/testing';
import { HttpClient } from '@angular/common/http';
import { ToolbarComponent } from './toolbar.component';
import { DashboardStore } from './dashboard.store';
import { AskDataService } from '../global/ask-data.service';
import { AuthService } from '../core/auth/auth.service';
import { ThemeService } from '../core/theme/theme.service';
import { DashboardsService, DashboardResponse, WidgetResponse } from '../api-client';
import { MatDialog } from '@angular/material/dialog';
import { MatMenuTrigger } from '@angular/material/menu';
import { MatSnackBar } from '@angular/material/snack-bar';
import { signal, WritableSignal } from '@angular/core';
import { By } from '@angular/platform-browser';
import { Router, NavigationEnd, ActivatedRoute, Event as RouterEvent } from '@angular/router';
import { vi } from 'vitest';
import { of, Subject, throwError } from 'rxjs';
import { QueryCartService } from '../global/query-cart.service';
import { createMockInputEvent } from '../../test-utils/mock-factories';
import { CollaboratorPresenceComponent } from './collaborator-presence/collaborator-presence.component';
import { UndoRedoButtonsComponent } from '../shared/components/undo-redo-buttons.component';
import { ThemeColorPickerDialogComponent } from './theme-picker/theme-color-picker.dialog';

/** Lightweight mock dashboard representation for unit testing toolbar state. */
type MockDashboard = Omit<Partial<DashboardResponse>, 'widgets'> & {
  /** Optional array of partial widget definitions for testing widget count thresholds. */
  widgets?: Partial<WidgetResponse>[];
};

/**
 * Extracts the host HTMLElement from a ComponentFixture safely.
 *
 * @param targetFixture - Angular ComponentFixture under test.
 * @returns Host HTMLElement of the component fixture.
 */
function getHostElement(targetFixture: ComponentFixture<ToolbarComponent>): HTMLElement {
  const rawEl: unknown = targetFixture.debugElement.nativeElement;
  if (!(rawEl instanceof HTMLElement)) {
    throw new Error('Expected fixture host to be an HTMLElement');
  }
  return rawEl;
}

/**
 * Queries a required HTMLButtonElement matching a CSS selector within a root ParentNode.
 *
 * @param root - Root DOM node to search within.
 * @param selector - CSS selector targeting the button element.
 * @returns Matched HTMLButtonElement instance.
 */
function getRequiredButton(root: ParentNode, selector: string): HTMLButtonElement {
  const el = root.querySelector(selector);
  if (!(el instanceof HTMLButtonElement)) {
    throw new Error(`Expected HTMLButtonElement for selector: ${selector}`);
  }
  return el;
}

/**
 * Queries a required HTMLInputElement matching a CSS selector within a root ParentNode.
 *
 * @param root - Root DOM node to search within.
 * @param selector - CSS selector targeting the input element.
 * @returns Matched HTMLInputElement instance.
 */
function getRequiredInput(root: ParentNode, selector: string): HTMLInputElement {
  const el = root.querySelector(selector);
  if (!(el instanceof HTMLInputElement)) {
    throw new Error(`Expected HTMLInputElement for selector: ${selector}`);
  }
  return el;
}

describe('ToolbarComponent', () => {
  let component: ToolbarComponent;
  let fixture: ComponentFixture<ToolbarComponent>;
  let mockSnackBar: { open: ReturnType<typeof vi.fn> };
  let mockDialog: { open: ReturnType<typeof vi.fn> };
  let mockAskDataService: { open: ReturnType<typeof vi.fn> };
  let mockCartService: { count: WritableSignal<number> };
  let mockAuthService: {
    currentUser: WritableSignal<Record<string, unknown> | null>;
    logout: ReturnType<typeof vi.fn>;
  };
  let mockThemeService: {
    isDark: WritableSignal<boolean>;
    seedColor: WritableSignal<string>;
    toggle: ReturnType<typeof vi.fn>;
    setSeedColor: ReturnType<typeof vi.fn>;
  };
  let routerEvents$: Subject<RouterEvent>;
  let mockStore: {
    dashboard: WritableSignal<MockDashboard | null>;
    isLoading: WritableSignal<boolean>;
    isEditMode: WritableSignal<boolean>;
    refreshAll: ReturnType<typeof vi.fn>;
    loadDashboard: ReturnType<typeof vi.fn>;
    toggleEditMode: ReturnType<typeof vi.fn>;
  };
  let mockRouter: {
    events: ReturnType<Subject<RouterEvent>['asObservable']>;
    url: string;
    navigate: ReturnType<typeof vi.fn>;
    createUrlTree: ReturnType<typeof vi.fn>;
    serializeUrl: ReturnType<typeof vi.fn>;
  };
  let mockHttp: { get: ReturnType<typeof vi.fn> };

  beforeEach(async () => {
    mockHttp = {
      get: vi.fn(),
    };

    mockStore = {
      dashboard: signal(null),
      isLoading: signal(false),
      isEditMode: signal(false),
      refreshAll: vi.fn(),
      loadDashboard: vi.fn(),
      toggleEditMode: vi.fn(),
    };

    const snackRefMock = {
      onAction: vi.fn().mockReturnValue(of(undefined)),
    };

    mockSnackBar = {
      open: vi.fn().mockReturnValue(snackRefMock),
    };
    mockDialog = {
      open: vi.fn(),
    };
    mockAskDataService = {
      open: vi.fn(),
    };
    mockCartService = {
      count: signal(0),
    };
    mockAuthService = {
      currentUser: signal({}),
      logout: vi.fn(),
    };
    mockThemeService = {
      isDark: signal(false),
      seedColor: signal(''),
      toggle: vi.fn(),
      setSeedColor: vi.fn(),
    };

    routerEvents$ = new Subject();
    mockRouter = {
      events: routerEvents$.asObservable(),
      url: '/',
      navigate: vi.fn(),
      createUrlTree: vi.fn().mockReturnValue({}),
      serializeUrl: vi.fn().mockReturnValue('/'),
    };

    await TestBed.configureTestingModule({
      imports: [ToolbarComponent],
      providers: [
        { provide: DashboardStore, useValue: mockStore },
        { provide: DashboardsService, useValue: {} },
        { provide: AskDataService, useValue: mockAskDataService },
        { provide: MatDialog, useValue: mockDialog },
        { provide: AuthService, useValue: mockAuthService },
        { provide: ThemeService, useValue: mockThemeService },
        { provide: QueryCartService, useValue: mockCartService },
        { provide: MatSnackBar, useValue: mockSnackBar },
        { provide: HttpClient, useValue: mockHttp },
        { provide: Router, useValue: mockRouter },
        { provide: ActivatedRoute, useValue: { snapshot: {}, params: of({}) } },
      ],
    })
      .overrideProvider(MatSnackBar, { useValue: mockSnackBar })
      .overrideComponent(CollaboratorPresenceComponent, { set: { template: '', imports: [] } })
      .overrideComponent(UndoRedoButtonsComponent, { set: { template: '', imports: [] } })
      .compileComponents();

    fixture = TestBed.createComponent(ToolbarComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  afterEach(() => {
    fixture.destroy();
  });

  it('should show hint when opening cart off dashboard', async () => {
    mockStore.dashboard.set(null);
    mockRouter.url = '/home';

    routerEvents$.next(new NavigationEnd(1, '/home', '/home'));

    fixture.detectChanges();
    await fixture.whenStable();

    component.openCart();

    expect(mockStore.toggleEditMode).not.toHaveBeenCalled();

    expect(mockSnackBar.open).toHaveBeenCalledWith(
      'Open a dashboard to place items from the cart.',
      'Go to Home',
      { duration: 4000 },
    );
    expect(mockRouter.navigate).toHaveBeenCalledWith(['/']);
  });

  it('should toggle edit mode when opening cart ON dashboard', async () => {
    const dash = { id: 'd1', name: 'Dash' };
    mockStore.dashboard.set(dash);
    mockRouter.url = '/dashboard/d1';
    routerEvents$.next(new NavigationEnd(1, '/dashboard/d1', '/dashboard/d1'));

    fixture.detectChanges();
    await fixture.whenStable();

    component.openCart();

    expect(mockStore.toggleEditMode).toHaveBeenCalled();
    expect(mockSnackBar.open).not.toHaveBeenCalled();
  });

  it('should do nothing when opening cart on dashboard if edit mode is already true', async () => {
    const dash = { id: 'd1', name: 'Dash' };
    mockStore.dashboard.set(dash);
    mockStore.isEditMode.set(true);
    mockRouter.url = '/dashboard/d1';
    routerEvents$.next(new NavigationEnd(1, '/dashboard/d1', '/dashboard/d1'));

    fixture.detectChanges();
    await fixture.whenStable();

    component.openCart();

    expect(mockStore.toggleEditMode).not.toHaveBeenCalled();
  });

  it('should logout via auth service', () => {
    component.logout();
    expect(mockAuthService.logout).toHaveBeenCalled();
  });

  it('should update theme color', () => {
    component.updateTheme('#ff0000');
    expect(mockThemeService.setSeedColor).toHaveBeenCalledWith('#ff0000');
  });

  it('should handle color picker changes', () => {
    component.onColorPickerChange(createMockInputEvent('#00ff00'));
    expect(mockThemeService.setSeedColor).toHaveBeenCalledWith('#00ff00');
  });

  it('should ignore empty color picker changes', () => {
    component.onColorPickerChange(createMockInputEvent(''));
    expect(mockThemeService.setSeedColor).not.toHaveBeenCalled();
  });

  it('should open widget builder dialog', () => {
    const dash = { id: 'd1' };
    mockStore.dashboard.set(dash);
    mockDialog.open.mockReturnValue({
      afterClosed: () => of(true),
    });

    component.openWidgetBuilder();

    expect(mockDialog.open).toHaveBeenCalled();
    expect(mockStore.loadDashboard).toHaveBeenCalledWith('d1');
  });

  it('should open widget builder dialog but not load dashboard if false is returned', () => {
    const dash = { id: 'd1' };
    mockStore.dashboard.set(dash);
    mockDialog.open.mockReturnValue({
      afterClosed: () => of(false),
    });

    Object.defineProperty(document, 'activeElement', { value: null, configurable: true });
    component.openWidgetBuilder();
    Reflect.deleteProperty(document, 'activeElement');

    expect(mockDialog.open).toHaveBeenCalled();
    expect(mockStore.loadDashboard).not.toHaveBeenCalled();
  });

  it('should not open widget builder if dashboard missing', () => {
    mockStore.dashboard.set(null);

    component.openWidgetBuilder();
    expect(mockDialog.open).not.toHaveBeenCalled();
  });

  it('should download authorized blob stream for csv, json, and pdf exports', () => {
    const createUrlSpy = vi.spyOn(window.URL, 'createObjectURL').mockReturnValue('blob:test-url');
    const revokeUrlSpy = vi.spyOn(window.URL, 'revokeObjectURL').mockImplementation(() => {});
    const mockBlob = new Blob(['test data'], { type: 'text/csv' });
    mockHttp.get.mockReturnValue(of(mockBlob));

    mockStore.dashboard.set({ id: 'd123', name: 'Clinical Overview' });

    component.exportDashboard('csv');
    expect(mockHttp.get).toHaveBeenCalledWith('/api/v1/dashboards/d123/export?format=csv', {
      responseType: 'blob',
    });
    expect(createUrlSpy).toHaveBeenCalledWith(mockBlob);
    expect(revokeUrlSpy).toHaveBeenCalledWith('blob:test-url');

    component.exportDashboard('json');
    expect(mockHttp.get).toHaveBeenCalledWith('/api/v1/dashboards/d123/export?format=json', {
      responseType: 'blob',
    });

    component.exportDashboard('pdf');
    expect(mockHttp.get).toHaveBeenCalledWith('/api/v1/dashboards/d123/export/pdf', {
      responseType: 'blob',
    });

    mockStore.dashboard.set({ id: 'd123', name: '' });
    component.exportDashboard('csv');
    expect(mockHttp.get).toHaveBeenCalledWith('/api/v1/dashboards/d123/export?format=csv', {
      responseType: 'blob',
    });

    mockStore.dashboard.set(null);
    component.exportDashboard('csv');
    expect(mockHttp.get).toHaveBeenCalledTimes(4);

    createUrlSpy.mockRestore();
    revokeUrlSpy.mockRestore();
  });

  it('should display snackbar error on export HTTP failure', () => {
    mockHttp.get.mockReturnValue(throwError(() => new Error('Export failed')));
    mockStore.dashboard.set({ id: 'd123', name: 'Clinical Overview' });

    component.exportDashboard('pdf');

    expect(mockSnackBar.open).toHaveBeenCalledWith(
      'Failed to export dashboard. Please try again.',
      'Dismiss',
      { duration: 4000 },
    );
  });

  it('should open share dialog when openShareDialog is called', () => {
    const dash = { id: 'd1', name: 'Clinical Ops' };
    mockStore.dashboard.set(dash);

    component.openShareDialog();

    expect(mockDialog.open).toHaveBeenCalled();

    mockStore.dashboard.set(null);
    component.openShareDialog();
    expect(mockDialog.open).toHaveBeenCalledTimes(1);
  });

  it('should open theme dialog when openThemeDialog is called', () => {
    const dash = { id: 'd1', name: 'Clinical Ops' };
    mockStore.dashboard.set(dash);

    component.openThemeDialog();

    expect(mockDialog.open).toHaveBeenCalledWith(ThemeColorPickerDialogComponent, {
      data: {
        dashboardId: 'd1',
        dashboardName: 'Clinical Ops',
        currentColor: '',
      },
      width: '480px',
      maxWidth: '95vw',
    });

    mockStore.dashboard.set(null);
    component.openThemeDialog();
    expect(mockDialog.open).toHaveBeenCalledWith(ThemeColorPickerDialogComponent, {
      data: {
        dashboardId: '',
        dashboardName: 'Dashboard',
        currentColor: '',
      },
      width: '480px',
      maxWidth: '95vw',
    });
  });

  it('should compute refreshAriaLabel and format getColorAriaLabel', () => {
    mockStore.isLoading.set(false);
    expect(component.refreshAriaLabel()).toBe('Refresh Dashboard');
    mockStore.isLoading.set(true);
    expect(component.refreshAriaLabel()).toBe('Refreshing Data');
    expect(component.getColorAriaLabel('#1565c0')).toBe('Set theme color to Ocean Blue');
    expect(component.getColorAriaLabel('#123456')).toBe('Set theme color to #123456');
  });

  it('should render dashboard route states and trigger toolbar action controls', () => {
    const hostEl = getHostElement(fixture);

    mockRouter.url = '/dashboard/d1';
    routerEvents$.next(new NavigationEnd(1, '/dashboard/d1', '/dashboard/d1'));
    mockStore.dashboard.set(null);
    mockStore.isLoading.set(true);
    mockAuthService.currentUser.set(null);
    mockCartService.count.set(2);
    fixture.detectChanges();

    expect(hostEl.textContent).toContain('Loading...');
    expect(hostEl.querySelector('mat-spinner')).not.toBeNull();
    expect(hostEl.querySelectorAll('nav .nav-link')).toHaveLength(5);

    const addWidgetBtn = getRequiredButton(hostEl, '[data-testid="btn-add-widget"]');
    const refreshBtn = getRequiredButton(hostEl, '[data-testid="btn-refresh"]');
    expect(addWidgetBtn.disabled).toBe(true);
    expect(addWidgetBtn.style.fontWeight).toBe('600');
    expect(refreshBtn.disabled).toBe(true);

    mockAuthService.currentUser.set({ email: 'admin@hospital.org', is_admin: true });
    mockStore.isLoading.set(false);
    mockStore.dashboard.set({ id: 'd1', name: '' });
    fixture.detectChanges();
    expect(hostEl.textContent).toContain('Loading...');
    expect(hostEl.querySelectorAll('nav .nav-link')).toHaveLength(6);

    mockStore.dashboard.set({ id: 'd1', name: 'ICU Ops', widgets: [{}] });
    fixture.detectChanges();
    expect(hostEl.textContent).toContain('ICU Ops');
    expect(hostEl.querySelector('mat-spinner')).toBeNull();
    expect(addWidgetBtn.disabled).toBe(false);
    expect(addWidgetBtn.style.fontWeight).toBe('600');

    mockStore.dashboard.set({ id: 'd1', name: 'ICU Ops', widgets: [{}, {}] });
    fixture.detectChanges();
    expect(addWidgetBtn.style.fontWeight).toBe('');

    getRequiredButton(hostEl, '[data-testid="btn-cart-location"]').click();
    expect(mockStore.toggleEditMode).toHaveBeenCalledTimes(1);

    const toggleDebugEl = fixture.debugElement.query(By.css('[data-testid="toggle-edit-mode"]'));
    toggleDebugEl.triggerEventHandler('change', undefined);
    expect(mockStore.toggleEditMode).toHaveBeenCalledTimes(2);

    mockStore.isEditMode.set(true);
    fixture.detectChanges();
    expect(hostEl.querySelector('app-undo-redo-buttons')).not.toBeNull();

    mockDialog.open.mockReturnValue({ afterClosed: () => of(false) });
    addWidgetBtn.focus();
    addWidgetBtn.click();
    expect(mockDialog.open).toHaveBeenCalledTimes(1);

    refreshBtn.click();
    expect(mockStore.refreshAll).toHaveBeenCalledTimes(1);

    getRequiredButton(hostEl, '[data-testid="btn-share-dashboard"]').click();
    expect(mockDialog.open).toHaveBeenCalledTimes(2);

    getRequiredButton(hostEl, '[data-testid="btn-ask"]').click();
    expect(mockAskDataService.open).toHaveBeenCalledTimes(1);
  });

  it('should open exportMenu and trigger CSV, JSON, and PDF exports', () => {
    const createUrlSpy = vi.spyOn(window.URL, 'createObjectURL').mockReturnValue('blob:menu-url');
    const revokeUrlSpy = vi.spyOn(window.URL, 'revokeObjectURL').mockImplementation(() => {});
    mockHttp.get.mockReturnValue(of(new Blob(['export'], { type: 'text/plain' })));

    mockRouter.url = '/dashboard/d1';
    routerEvents$.next(new NavigationEnd(1, '/dashboard/d1', '/dashboard/d1'));
    mockStore.dashboard.set({ id: 'd1', name: 'ICU Ops' });
    fixture.detectChanges();

    const exportTrigger = fixture.debugElement
      .query(By.css('[data-testid="btn-export-dashboard"]'))
      .injector.get(MatMenuTrigger);

    exportTrigger.openMenu();
    fixture.detectChanges();

    const csvBtn = getRequiredButton(document, '[data-testid="btn-export-csv"]');
    const jsonBtn = getRequiredButton(document, '[data-testid="btn-export-json"]');
    const pdfBtn = getRequiredButton(document, '[data-testid="btn-export-pdf"]');

    csvBtn.click();
    jsonBtn.click();
    pdfBtn.click();
    fixture.detectChanges();

    expect(mockHttp.get).toHaveBeenCalledWith('/api/v1/dashboards/d1/export?format=csv', {
      responseType: 'blob',
    });
    expect(mockHttp.get).toHaveBeenCalledWith('/api/v1/dashboards/d1/export?format=json', {
      responseType: 'blob',
    });
    expect(mockHttp.get).toHaveBeenCalledWith('/api/v1/dashboards/d1/export/pdf', {
      responseType: 'blob',
    });

    createUrlSpy.mockRestore();
    revokeUrlSpy.mockRestore();
  });

  it('should open themeMenu across dark and light states and trigger theme actions', () => {
    mockThemeService.isDark.set(false);
    mockThemeService.seedColor.set('');
    fixture.detectChanges();

    const themeTrigger = fixture.debugElement
      .query(By.css('[data-testid="btn-theme-menu"]'))
      .injector.get(MatMenuTrigger);

    themeTrigger.openMenu();
    fixture.detectChanges();
    expect(document.body.textContent).toContain('Dark Mode');

    mockThemeService.isDark.set(true);
    mockThemeService.seedColor.set('#1565c0');
    fixture.detectChanges();
    expect(document.body.textContent).toContain('Light Mode');

    getRequiredButton(document, '.cdk-overlay-container button.color-dot').click();
    fixture.detectChanges();
    expect(mockThemeService.setSeedColor).toHaveBeenCalledWith('#1565c0');

    const colorInput = getRequiredInput(document, '.cdk-overlay-container .custom-color-input');
    colorInput.value = '#abcdef';
    colorInput.dispatchEvent(new Event('input', { bubbles: true }));
    fixture.detectChanges();
    expect(mockThemeService.setSeedColor).toHaveBeenCalledWith('#abcdef');

    const toggleThemeBtn = getRequiredButton(
      document,
      '.cdk-overlay-container button[mat-menu-item]',
    );
    const openThemeDialogBtn = getRequiredButton(document, '[data-testid="btn-open-theme-dialog"]');

    toggleThemeBtn.click();
    openThemeDialogBtn.click();
    fixture.detectChanges();

    expect(mockThemeService.toggle).toHaveBeenCalledTimes(1);
    expect(mockDialog.open).toHaveBeenCalledWith(ThemeColorPickerDialogComponent, {
      data: {
        dashboardId: '',
        dashboardName: 'Dashboard',
        currentColor: '#1565c0',
      },
      width: '480px',
      maxWidth: '95vw',
    });
  });

  it('should open userMenu across null and admin users and trigger logout', () => {
    mockAuthService.currentUser.set(null);
    fixture.detectChanges();

    const userTrigger = fixture.debugElement
      .query(By.css('[data-testid="btn-user-menu"]'))
      .injector.get(MatMenuTrigger);

    userTrigger.openMenu();
    fixture.detectChanges();
    expect(document.body.textContent).not.toContain('Admin Settings');

    mockAuthService.currentUser.set({ email: 'staff@hospital.org', is_admin: false });
    fixture.detectChanges();
    expect(document.body.textContent).toContain('staff@hospital.org');
    expect(document.body.textContent).not.toContain('Admin Settings');

    mockAuthService.currentUser.set({ email: 'admin@hospital.org', is_admin: true });
    fixture.detectChanges();
    expect(document.body.textContent).toContain('admin@hospital.org');
    expect(document.body.textContent).toContain('Admin Settings');

    const menuButtons = Array.from(
      document.querySelectorAll<HTMLButtonElement>('.cdk-overlay-container button[mat-menu-item]'),
    );
    const logoutBtn = menuButtons.find((btn) => String(btn.textContent).includes('Logout'));
    if (!logoutBtn) {
      throw new Error('Expected Logout button in userMenu');
    }
    logoutBtn.click();
    fixture.detectChanges();

    expect(mockAuthService.logout).toHaveBeenCalledTimes(1);
  });
});
