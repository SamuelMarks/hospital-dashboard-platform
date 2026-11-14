/**
 * @fileoverview Unit tests for HomeComponent.
 */

import { provideHttpClient, withXhr } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { HomeComponent } from './home.component';
import { DashboardsService, DashboardResponse } from '../api-client';
import { provideRouter, Router } from '@angular/router';
import { MatDialog } from '@angular/material/dialog';
import { MatSnackBar } from '@angular/material/snack-bar';
import { TestbedHarnessEnvironment } from '@angular/cdk/testing/testbed';
import { MatMenuHarness } from '@angular/material/menu/testing';
import { By } from '@angular/platform-browser';
import { of, throwError, Subject } from 'rxjs';
import { signal, WritableSignal } from '@angular/core';
import { AskDataService } from '../global/ask-data.service';
import { AuthService } from '../core/auth/auth.service';
import { ThemeService } from '../core/theme/theme.service';
import { OnboardingService } from '../shared/components/onboarding/onboarding.service';
import { PromptDialogComponent } from '../shared/components/dialogs/prompt-dialog.component';
import { DashboardCreateDialog } from './dashboard-create.dialog';
import { vi } from 'vitest';

describe('HomeComponent', () => {
  let component: HomeComponent;
  let fixture: ComponentFixture<HomeComponent>;
  let mockDashApi: {
    listDashboardsApiV1DashboardsGet: ReturnType<typeof vi.fn>;
    updateDashboardApiV1DashboardsDashboardIdPut: ReturnType<typeof vi.fn>;
    deleteDashboardApiV1DashboardsDashboardIdDelete: ReturnType<typeof vi.fn>;
    cloneDashboardApiV1DashboardsDashboardIdClonePost: ReturnType<typeof vi.fn>;
    restoreDefaultDashboardApiV1DashboardsRestoreDefaultsPost: ReturnType<typeof vi.fn>;
  };
  let mockDialog: { open: ReturnType<typeof vi.fn> };
  let mockSnackBar: {
    open: ReturnType<typeof vi.fn>;
    _action$: Subject<void>;
  };
  let mockAskDataService: { open: ReturnType<typeof vi.fn> };
  let mockAuthService: {
    currentUser: WritableSignal<{ id: string; email: string; is_admin: boolean } | null>;
    isAuthenticated: WritableSignal<boolean>;
    logout: ReturnType<typeof vi.fn>;
  };
  let mockThemeService: {
    isDark: ReturnType<typeof signal<boolean>>;
    mode: ReturnType<typeof signal<'light'>>;
    seedColor: ReturnType<typeof signal<string>>;
    isTvMode: ReturnType<typeof signal<boolean>>;
    toggle: ReturnType<typeof vi.fn>;
  };
  let mockOnboardingService: {
    isVisible: ReturnType<typeof signal<boolean>>;
    isComplete: ReturnType<typeof signal<boolean>>;
    currentStepIndex: ReturnType<typeof signal<number>>;
    currentStep: ReturnType<
      typeof signal<{ id: string; title: string; description: string; icon: string }>
    >;
    totalSteps: ReturnType<typeof signal<number>>;
    hasNext: ReturnType<typeof signal<boolean>>;
    hasPrev: ReturnType<typeof signal<boolean>>;
    progress: ReturnType<typeof signal<number>>;
    next: ReturnType<typeof vi.fn>;
    prev: ReturnType<typeof vi.fn>;
    skip: ReturnType<typeof vi.fn>;
    complete: ReturnType<typeof vi.fn>;
    start: ReturnType<typeof vi.fn>;
    goToStep: ReturnType<typeof vi.fn>;
    reset: ReturnType<typeof vi.fn>;
  };
  let router: Router;

  const mockFirstDashboard: DashboardResponse = {
    id: 'd1',
    name: 'Finance',
    owner_id: 'u1',
    widgets: [],
  };
  const mockDashboardList: DashboardResponse[] = [
    mockFirstDashboard,
    { id: 'd2', name: 'Operations', owner_id: 'u1', widgets: [] },
  ];

  beforeEach(async () => {
    mockDashApi = {
      listDashboardsApiV1DashboardsGet: vi.fn().mockReturnValue(of(mockDashboardList)),
      updateDashboardApiV1DashboardsDashboardIdPut: vi.fn(),
      deleteDashboardApiV1DashboardsDashboardIdDelete: vi.fn(),
      cloneDashboardApiV1DashboardsDashboardIdClonePost: vi.fn(),
      restoreDefaultDashboardApiV1DashboardsRestoreDefaultsPost: vi.fn(),
    };
    mockDialog = { open: vi.fn() };
    mockAskDataService = { open: vi.fn() };
    mockAuthService = {
      currentUser: signal(null),
      isAuthenticated: signal(false),
      logout: vi.fn(),
    };

    // We need to trigger the onAction observable from the snackbar
    const snackBarAction$ = new Subject<void>();
    mockSnackBar = {
      open: vi.fn().mockReturnValue({
        onAction: () => snackBarAction$.asObservable(),
      }),
      _action$: snackBarAction$, // expose for tests
    };
    mockThemeService = {
      isDark: signal(false),
      mode: signal('light' as const),
      seedColor: signal('#1565c0'),
      isTvMode: signal(false),
      toggle: vi.fn(),
    };
    mockOnboardingService = {
      isVisible: signal(false),
      isComplete: signal(true),
      currentStepIndex: signal(0),
      currentStep: signal({ id: 'welcome', title: 'Welcome', description: 'Desc', icon: 'home' }),
      totalSteps: signal(5),
      hasNext: signal(true),
      hasPrev: signal(false),
      progress: signal(20),
      next: vi.fn(),
      prev: vi.fn(),
      skip: vi.fn(),
      complete: vi.fn(),
      start: vi.fn(),
      goToStep: vi.fn(),
      reset: vi.fn(),
    };

    await TestBed.configureTestingModule({
      imports: [HomeComponent],
      providers: [
        provideRouter([{ path: 'dashboard/:id', component: HomeComponent }]),
        provideHttpClient(withXhr()),
        provideHttpClientTesting(),
        { provide: DashboardsService, useValue: mockDashApi },
        { provide: MatDialog, useValue: mockDialog },
        { provide: AskDataService, useValue: mockAskDataService },
        {
          provide: AuthService,
          useValue: mockAuthService,
        },
        { provide: ThemeService, useValue: mockThemeService },
        { provide: OnboardingService, useValue: mockOnboardingService },
        { provide: MatSnackBar, useValue: mockSnackBar },
      ],
    })
      .overrideProvider(MatDialog, { useValue: mockDialog })
      .overrideProvider(MatSnackBar, { useValue: mockSnackBar })
      .compileComponents();

    fixture = TestBed.createComponent(HomeComponent);
    component = fixture.componentInstance;
    router = TestBed.inject(Router);
    vi.spyOn(router, 'navigate').mockResolvedValue(true);
    fixture.detectChanges();
  });

  // --- loadDashboards ---
  it('should handle loadDashboards error and retry', () => {
    const consoleSpy = vi.spyOn(console, 'error').mockImplementation(() => {});
    mockDashApi.listDashboardsApiV1DashboardsGet.mockReturnValueOnce(
      throwError(() => new Error('load err')),
    );

    component.loadDashboards();
    expect(mockSnackBar.open).toHaveBeenCalledWith('Failed to load dashboards', 'Retry', {
      duration: 5000,
    });
    expect(component.isLoading()).toBe(false);

    // Simulate clicking retry
    mockDashApi.listDashboardsApiV1DashboardsGet.mockReturnValueOnce(of(mockDashboardList));
    mockSnackBar._action$.next();

    expect(mockDashApi.listDashboardsApiV1DashboardsGet).toHaveBeenCalledTimes(3); // 1 init, 1 err, 1 retry
    consoleSpy.mockRestore();
  });

  // --- openCreateDialog ---
  it('should open create dialog and navigate on success', () => {
    const newDash = { id: 'd3', name: 'New Dash' };
    mockDialog.open.mockReturnValue({ afterClosed: () => of(newDash) });

    component.openCreateDialog();

    expect(mockDialog.open).toHaveBeenCalledWith(DashboardCreateDialog, {
      width: '400px',
      autoFocus: 'first-tabbable',
    });
    expect(component.dashboards()).toContainEqual(newDash);
    expect(router.navigate).toHaveBeenCalledWith(['/dashboard', 'd3']);
  });

  it('should handle openCreateDialog without result', () => {
    mockDialog.open.mockReturnValue({ afterClosed: () => of(null) });
    component.openCreateDialog();
    expect(router.navigate).not.toHaveBeenCalledWith(['/dashboard', undefined]);
  });

  // --- restoreDefaults ---
  it('should restore default dashboard successfully', () => {
    const newDash = { id: 'd-def', name: 'Default' };
    mockDashApi.restoreDefaultDashboardApiV1DashboardsRestoreDefaultsPost.mockReturnValue(
      of(newDash),
    );

    component.restoreDefaults();

    expect(component.dashboards()[0]).toEqual(newDash);
    expect(router.navigate).toHaveBeenCalledWith(['/dashboard', 'd-def']);
    expect(mockSnackBar.open).toHaveBeenCalledWith('Default dashboard created.', 'Close', {
      duration: 3000,
    });
  });

  it('should handle error when restoring defaults', () => {
    const consoleSpy = vi.spyOn(console, 'error').mockImplementation(() => {});
    mockDashApi.restoreDefaultDashboardApiV1DashboardsRestoreDefaultsPost.mockReturnValue(
      throwError(() => new Error('restore err')),
    );

    component.restoreDefaults();

    expect(mockSnackBar.open).toHaveBeenCalledWith('Failed to restore defaults.', 'Close');
    consoleSpy.mockRestore();
  });

  // --- renameDashboard ---
  it('should ignore rename when dialog cancelled', () => {
    mockDialog.open.mockReturnValue({ afterClosed: () => of(undefined) });
    component.renameDashboard(mockFirstDashboard);
    expect(mockDashApi.updateDashboardApiV1DashboardsDashboardIdPut).not.toHaveBeenCalled();
  });

  it('should rename when dialog confirmed', () => {
    mockDialog.open.mockReturnValue({ afterClosed: () => of('New Name') });
    mockDashApi.updateDashboardApiV1DashboardsDashboardIdPut.mockReturnValue(of({}));

    component.renameDashboard(mockFirstDashboard);

    expect(mockDialog.open).toHaveBeenCalledWith(PromptDialogComponent, {
      data: {
        title: 'Rename Dashboard',
        value: mockFirstDashboard.name,
        label: 'Name',
      },
    });
    expect(mockDashApi.updateDashboardApiV1DashboardsDashboardIdPut).toHaveBeenCalledWith('d1', {
      name: 'New Name',
    });
    // Check optimistic update
    expect(component.dashboards().find((d) => d.id === 'd1')?.name).toBe('New Name');
  });

  it('should revert rename when API fails', () => {
    const consoleSpy = vi.spyOn(console, 'error').mockImplementation(() => {});
    mockDialog.open.mockReturnValue({ afterClosed: () => of('New Name') });
    mockDashApi.updateDashboardApiV1DashboardsDashboardIdPut.mockReturnValue(
      throwError(() => new Error('update err')),
    );

    component.renameDashboard(mockFirstDashboard);

    // Should revert back to original
    expect(component.dashboards().find((d) => d.id === 'd1')?.name).toBe('Finance');
    expect(mockSnackBar.open).toHaveBeenCalledWith('Rename failed. Reverted.', 'Close', {
      duration: 5000,
    });
    consoleSpy.mockRestore();
  });

  // --- cloneDashboard ---
  it('should clone dashboard successfully', () => {
    const clonedDash = { id: 'd1-clone', name: 'Finance (Clone)' };
    mockDashApi.cloneDashboardApiV1DashboardsDashboardIdClonePost.mockReturnValue(of(clonedDash));

    component.cloneDashboard(mockFirstDashboard);

    expect(component.dashboards()).toContainEqual(clonedDash);
    expect(mockSnackBar.open).toHaveBeenCalledWith('Cloned "Finance" successfully', 'Close', {
      duration: 3000,
    });
  });

  it('should handle clone dashboard error', () => {
    const consoleSpy = vi.spyOn(console, 'error').mockImplementation(() => {});
    mockDashApi.cloneDashboardApiV1DashboardsDashboardIdClonePost.mockReturnValue(
      throwError(() => new Error('clone err')),
    );

    component.cloneDashboard(mockFirstDashboard);

    expect(mockSnackBar.open).toHaveBeenCalledWith('Failed to clone.', 'Close', { duration: 5000 });
    consoleSpy.mockRestore();
  });

  // --- deleteDashboard ---
  it('should delete dashboard successfully', () => {
    mockDialog.open.mockReturnValue({ afterClosed: () => of(true) });
    mockDashApi.deleteDashboardApiV1DashboardsDashboardIdDelete.mockReturnValue(of({}));

    component.deleteDashboard(mockFirstDashboard);

    // Check it's removed
    expect(component.dashboards().find((d) => d.id === 'd1')).toBeUndefined();
  });

  it('should optimistic delete and revert on error', () => {
    const consoleSpy = vi.spyOn(console, 'error').mockImplementation(() => {});

    mockDialog.open.mockReturnValue({ afterClosed: () => of(true) });
    mockDashApi.deleteDashboardApiV1DashboardsDashboardIdDelete.mockReturnValue(
      throwError(() => new Error('fail')),
    );

    // Initial State: 2 items
    expect(component.dashboards().length).toBe(2);

    component.deleteDashboard(mockFirstDashboard);

    // Check restore happened
    expect(mockSnackBar.open).toHaveBeenCalledWith('Failed to delete. Restored item.', 'Close', {
      duration: 5000,
    });
    expect(component.dashboards().length).toBe(2);

    consoleSpy.mockRestore();
  });

  it('should do nothing if delete is cancelled', () => {
    mockDialog.open.mockReturnValue({ afterClosed: () => of(false) });
    component.deleteDashboard(mockFirstDashboard);
    expect(mockDashApi.deleteDashboardApiV1DashboardsDashboardIdDelete).not.toHaveBeenCalled();
  });

  it('should navigate via openDashboard and format getDashboardOptionsAriaLabel', () => {
    component.openDashboard('d1');
    expect(router.navigate).toHaveBeenCalledWith(['/dashboard', 'd1']);
    expect(component.getDashboardOptionsAriaLabel(mockFirstDashboard)).toBe('Options for Finance');
  });

  it('should conditionally render Admin button based on currentUser.is_admin', () => {
    expect(fixture.debugElement.query(By.css('button[routerLink="/admin"]'))).toBeNull();

    mockAuthService.currentUser.set({
      id: 'u1',
      email: 'viewer@hospital.org',
      is_admin: false,
    });
    fixture.detectChanges();
    expect(fixture.debugElement.query(By.css('button[routerLink="/admin"]'))).toBeNull();

    mockAuthService.currentUser.set({
      id: 'u2',
      email: 'admin@hospital.org',
      is_admin: true,
    });
    fixture.detectChanges();
    expect(fixture.debugElement.query(By.css('button[routerLink="/admin"]'))).toBeTruthy();
  });

  it('should trigger header Ask AI, Restore Defaults spinner state, and New Dashboard buttons in DOM', () => {
    const headerButtons = fixture.debugElement.queryAll(By.css('.btn-group button'));
    const askAiBtn = headerButtons.find((btnDe) => {
      const raw: unknown = btnDe.nativeElement;
      return raw instanceof HTMLButtonElement && (raw.textContent ?? '').includes('Ask AI');
    });
    expect(askAiBtn).toBeTruthy();
    askAiBtn?.triggerEventHandler('click', new MouseEvent('click'));
    expect(mockAskDataService.open).toHaveBeenCalledTimes(1);

    const pendingRestore$ = new Subject<DashboardResponse>();
    mockDashApi.restoreDefaultDashboardApiV1DashboardsRestoreDefaultsPost.mockReturnValue(
      pendingRestore$.asObservable(),
    );

    const restoreBtn = headerButtons.find((btnDe) => {
      const raw: unknown = btnDe.nativeElement;
      return (
        raw instanceof HTMLButtonElement && (raw.textContent ?? '').includes('Restore Defaults')
      );
    });
    expect(restoreBtn).toBeTruthy();
    restoreBtn?.triggerEventHandler('click', new MouseEvent('click'));
    fixture.detectChanges();

    expect(component.isRestoring()).toBe(true);
    expect(
      fixture.debugElement.query(By.css('mat-spinner[aria-label="Restoring..."]')),
    ).toBeTruthy();

    pendingRestore$.next({ id: 'd-restored', name: 'Default', owner_id: 'u1', widgets: [] });
    pendingRestore$.complete();
    fixture.detectChanges();

    expect(component.isRestoring()).toBe(false);
    expect(fixture.debugElement.query(By.css('mat-spinner[aria-label="Restoring..."]'))).toBeNull();

    mockDialog.open.mockReturnValue({ afterClosed: () => of(null) });
    const createBtn = fixture.debugElement.query(By.css('[data-testid="btn-create"]'));
    expect(createBtn).toBeTruthy();
    createBtn.triggerEventHandler('click', new MouseEvent('click'));
    expect(mockDialog.open).toHaveBeenCalledWith(DashboardCreateDialog, {
      width: '400px',
      autoFocus: 'first-tabbable',
    });
  });

  it('should render loading skeleton cards while dashboards are loading', () => {
    const pendingLoad$ = new Subject<DashboardResponse[]>();
    mockDashApi.listDashboardsApiV1DashboardsGet.mockReturnValueOnce(pendingLoad$.asObservable());

    component.loadDashboards();
    fixture.detectChanges();

    expect(fixture.debugElement.query(By.css('[data-testid="loading-state"]'))).toBeTruthy();
    expect(fixture.debugElement.query(By.css('[data-testid="dashboard-grid"]'))).toBeNull();
    expect(fixture.debugElement.queryAll(By.css('app-skeleton-loader')).length).toBe(3);

    pendingLoad$.next(mockDashboardList);
    pendingLoad$.complete();
    fixture.detectChanges();

    expect(fixture.debugElement.query(By.css('[data-testid="loading-state"]'))).toBeNull();
    expect(fixture.debugElement.query(By.css('[data-testid="dashboard-grid"]'))).toBeTruthy();
  });

  it('should handle dashboard card click, title link stopPropagation, and card menu actions in DOM', async () => {
    const cardDe = fixture.debugElement.query(By.css('[data-testid="dash-card-d1"]'));
    expect(cardDe).toBeTruthy();
    cardDe.triggerEventHandler('click', new MouseEvent('click'));
    expect(router.navigate).toHaveBeenCalledWith(['/dashboard', 'd1']);

    const titleLinkDe = cardDe.query(By.css('.card-title-link'));
    expect(titleLinkDe).toBeTruthy();
    const linkClickEvent = new MouseEvent('click');
    const stopPropSpy = vi.spyOn(linkClickEvent, 'stopPropagation');
    titleLinkDe.triggerEventHandler('click', linkClickEvent);
    expect(stopPropSpy).toHaveBeenCalledTimes(1);

    const loader = TestbedHarnessEnvironment.loader(fixture);
    const menu = await loader.getHarness(MatMenuHarness);

    mockDialog.open.mockReturnValue({ afterClosed: () => of(undefined) });
    await menu.open();
    await menu.clickItem({ text: /Rename/ });
    expect(mockDialog.open).toHaveBeenCalledTimes(1);

    mockDashApi.cloneDashboardApiV1DashboardsDashboardIdClonePost.mockReturnValue(
      of({ id: 'd1-copy', name: 'Finance (Copy)', owner_id: 'u1', widgets: [] }),
    );
    await menu.open();
    await menu.clickItem({ text: /Duplicate/ });
    expect(mockDashApi.cloneDashboardApiV1DashboardsDashboardIdClonePost).toHaveBeenCalledWith(
      'd1',
    );

    mockDialog.open.mockReturnValue({ afterClosed: () => of(false) });
    await menu.open();
    await menu.clickItem({ text: /Delete/ });
    expect(mockDialog.open).toHaveBeenCalledTimes(2);
  });

  it('should render singular widget plural branch and fallback for undefined widgets array', () => {
    mockDashApi.listDashboardsApiV1DashboardsGet.mockReturnValueOnce(
      of([
        {
          id: 'd-single',
          name: 'Single Widget Dash',
          owner_id: 'u1',
          widgets: [
            {
              id: 'w1',
              dashboard_id: 'd-single',
              title: 'Occupancy',
              type: 'SQL',
              visualization: 'metric',
              config: {},
            },
          ],
        },
        {
          id: 'd-undef',
          name: 'Undefined Widgets Dash',
          owner_id: 'u1',
        },
      ]),
    );

    component.loadDashboards();
    fixture.detectChanges();

    const singleCardDe = fixture.debugElement.query(By.css('[data-testid="dash-card-d-single"]'));
    const undefCardDe = fixture.debugElement.query(By.css('[data-testid="dash-card-d-undef"]'));
    const rawSingle: unknown = singleCardDe?.nativeElement;
    const rawUndef: unknown = undefCardDe?.nativeElement;

    expect(rawSingle).toBeInstanceOf(HTMLElement);
    expect(rawUndef).toBeInstanceOf(HTMLElement);
    if (rawSingle instanceof HTMLElement) {
      expect(rawSingle.textContent).toContain('1 Widget Configured');
    }
    if (rawUndef instanceof HTMLElement) {
      expect(rawUndef.textContent).toContain('0 Widgets Configured');
    }
  });

  it('should render empty state and trigger default and custom creation buttons in DOM', () => {
    component.dashboards.set([]);
    fixture.detectChanges();

    const emptyStateDe = fixture.debugElement.query(By.css('[data-testid="empty-state"]'));
    expect(emptyStateDe).toBeTruthy();

    const emptyButtons = emptyStateDe.queryAll(By.css('button'));
    expect(emptyButtons.length).toBe(2);

    mockDialog.open.mockReturnValue({ afterClosed: () => of(null) });
    emptyButtons[1]?.triggerEventHandler('click', new MouseEvent('click'));
    expect(mockDialog.open).toHaveBeenCalledWith(DashboardCreateDialog, {
      width: '400px',
      autoFocus: 'first-tabbable',
    });

    mockDashApi.restoreDefaultDashboardApiV1DashboardsRestoreDefaultsPost.mockReturnValue(
      of({ id: 'd-def', name: 'Default', owner_id: 'u1', widgets: [] }),
    );
    emptyButtons[0]?.triggerEventHandler('click', new MouseEvent('click'));
    expect(
      mockDashApi.restoreDefaultDashboardApiV1DashboardsRestoreDefaultsPost,
    ).toHaveBeenCalledTimes(1);
  });
});

describe('HomeComponent onboarding wizard visibility', () => {
  it('should render app-onboarding-wizard when OnboardingService.isVisible is true', async () => {
    const snackBarAction$ = new Subject<void>();
    const localSnackBar = {
      open: vi.fn().mockReturnValue({ onAction: () => snackBarAction$.asObservable() }),
    };
    const localDialog = { open: vi.fn() };

    await TestBed.configureTestingModule({
      imports: [HomeComponent],
      providers: [
        provideRouter([{ path: 'dashboard/:id', component: HomeComponent }]),
        provideHttpClient(withXhr()),
        provideHttpClientTesting(),
        {
          provide: DashboardsService,
          useValue: {
            listDashboardsApiV1DashboardsGet: vi.fn().mockReturnValue(of([])),
            updateDashboardApiV1DashboardsDashboardIdPut: vi.fn(),
            deleteDashboardApiV1DashboardsDashboardIdDelete: vi.fn(),
            cloneDashboardApiV1DashboardsDashboardIdClonePost: vi.fn(),
            restoreDefaultDashboardApiV1DashboardsRestoreDefaultsPost: vi.fn(),
          },
        },
        { provide: MatDialog, useValue: localDialog },
        { provide: AskDataService, useValue: { open: vi.fn() } },
        {
          provide: AuthService,
          useValue: { currentUser: signal(null), isAuthenticated: signal(false), logout: vi.fn() },
        },
        {
          provide: ThemeService,
          useValue: {
            isDark: signal(false),
            mode: signal('light' as const),
            seedColor: signal('#1565c0'),
            isTvMode: signal(false),
            toggle: vi.fn(),
          },
        },
        { provide: MatSnackBar, useValue: localSnackBar },
      ],
    })
      .overrideProvider(MatDialog, { useValue: localDialog })
      .overrideProvider(MatSnackBar, { useValue: localSnackBar })
      .compileComponents();

    const onboardingService = TestBed.inject(OnboardingService);
    onboardingService.reset();
    onboardingService.start();

    const localFixture = TestBed.createComponent(HomeComponent);
    localFixture.detectChanges();

    expect(localFixture.debugElement.query(By.css('app-onboarding-wizard'))).toBeTruthy();

    onboardingService.skip();
    localFixture.detectChanges();
    expect(localFixture.debugElement.query(By.css('app-onboarding-wizard'))).toBeNull();
  });
});
