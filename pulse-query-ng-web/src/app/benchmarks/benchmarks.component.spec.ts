/**
 * @fileoverview Unit tests for [BenchmarksComponent].
 */

import { ComponentFixture, TestBed } from '@angular/core/testing';
import { of, Subject, throwError } from 'rxjs';
import { vi, describe, beforeEach, it, expect, afterEach } from 'vitest';
import { signal } from '@angular/core';
import { By } from '@angular/platform-browser';
import { MatTabGroup } from '@angular/material/tabs';
import { Router } from '@angular/router';

import { BenchmarksComponent } from './benchmarks.component';
import { BenchmarksService, OptimizationBenchmark, SqlBenchmark } from './benchmarks.service';
import { BenchmarkProgressService, BenchmarkProgress } from './benchmark-progress.service';

describe('BenchmarksComponent', () => {
  let component: BenchmarksComponent;
  let fixture: ComponentFixture<BenchmarksComponent>;
  let mockService: {
    getSqlBenchmarks: ReturnType<typeof vi.fn>;
    getOptimizationBenchmarks: ReturnType<typeof vi.fn>;
  };
  let mockProgressService: {
    connect: ReturnType<typeof vi.fn>;
    disconnect: ReturnType<typeof vi.fn>;
    progress: ReturnType<typeof signal<BenchmarkProgress | null>>;
  };
  let mockRouter: { navigate: ReturnType<typeof vi.fn> };

  beforeEach(async () => {
    mockService = {
      getSqlBenchmarks: vi
        .fn()
        .mockReturnValue(
          of([
            { _meta: 'ignored' },
            { theme: 'T1', question: 'Q1', complexity: 'Low', gold_sql: 'S1' },
          ]),
        ),
      getOptimizationBenchmarks: vi.fn().mockReturnValue(
        of([
          {
            id: 'opt-uc1-001',
            use_case: 'service_unit',
            institution_id: 'stanford_childrens',
            theme: 'Service-Unit Reassignment',
            prompt: 'Place all Gen Peds on PCU 350',
          },
        ]),
      ),
    };

    mockProgressService = {
      connect: vi.fn().mockReturnValue(of({ active: false })),
      disconnect: vi.fn(),
      progress: signal<BenchmarkProgress | null>(null),
    };

    mockRouter = { navigate: vi.fn() };

    await TestBed.configureTestingModule({
      imports: [BenchmarksComponent],
      providers: [
        { provide: BenchmarksService, useValue: mockService },
        { provide: BenchmarkProgressService, useValue: mockProgressService },
        { provide: Router, useValue: mockRouter },
      ],
    }).compileComponents();

    fixture = TestBed.createComponent(BenchmarksComponent);
    component = fixture.componentInstance;
  });

  afterEach(() => {
    vi.restoreAllMocks();
  });

  it('should initialize and load benchmarks', () => {
    fixture.detectChanges();

    expect(component.loading()).toBe(false);
    expect(component.error()).toBeNull();
    expect(component.sqlCount()).toBe(1);
    expect(component.optimizationCount()).toBe(1);
    expect(component.sqlBenchmarks().length).toBe(2);
    expect(mockProgressService.connect).toHaveBeenCalled();
  });

  it('should compute progressPercent correctly', () => {
    fixture.detectChanges();

    expect(component.progressPercent()).toBe(0);

    mockProgressService.progress.set({
      active: true,
      completed: 0,
      total: 0,
      current_model: 'test',
      status: 'idle',
      eta_seconds: 0,
    });
    expect(component.progressPercent()).toBe(0);

    mockProgressService.progress.set({
      active: true,
      completed: 4,
      total: 10,
      current_model: 'gemini-2.5-pro',
      status: 'running',
      eta_seconds: 20,
    });
    expect(component.progressPercent()).toBe(40);
  });

  it('should handle error during load', () => {
    mockService.getSqlBenchmarks.mockReturnValue(throwError(() => new Error('Network error')));
    fixture.detectChanges();

    expect(component.loading()).toBe(false);
    expect(component.error()).toBe('Network error');
  });

  it('should navigate on optimization scenario click with explicit and default use_case', () => {
    fixture.detectChanges();
    component.launchOptimizationScenario({
      id: 'opt-uc2-001',
      use_case: 'surgical_scheduling',
      theme: 'POINTS',
      prompt: 'Smooth CVICU admits',
    });
    expect(mockRouter.navigate).toHaveBeenCalledWith(['/optimization'], {
      queryParams: { prompt: 'Smooth CVICU admits', useCase: 'surgical_scheduling' },
    });

    component.launchOptimizationScenario({
      id: 'opt-uc1-default',
      theme: 'Default UC',
      prompt: 'Default prompt',
    });
    expect(mockRouter.navigate).toHaveBeenCalledWith(['/optimization'], {
      queryParams: { prompt: 'Default prompt', useCase: 'service_unit' },
    });
  });

  it('should handle error without message during load', () => {
    mockService.getSqlBenchmarks.mockReturnValue(throwError(() => ({})));
    fixture.detectChanges();

    expect(component.loading()).toBe(false);
    expect(component.error()).toBe('Failed to load benchmarks.');
  });

  it('should clean up progress stream on destroy', () => {
    fixture.detectChanges();
    component.ngOnDestroy();

    expect(mockProgressService.disconnect).toHaveBeenCalled();
  });

  it('should gracefully handle SSE connection failure', () => {
    mockProgressService.connect.mockReturnValue(throwError(() => new Error('SSE failed')));
    fixture.detectChanges();

    expect(component.loading()).toBe(false);
  });

  it('should render loading spinner while benchmarks are in flight', () => {
    const sql$ = new Subject<SqlBenchmark[]>();
    mockService.getSqlBenchmarks.mockReturnValue(sql$);
    fixture.detectChanges();

    const rootEl = fixture.nativeElement as HTMLElement;
    expect(component.loading()).toBe(true);
    expect(rootEl.querySelector('.loading-box')).toBeTruthy();

    sql$.next([{ theme: 'T1', question: 'Q1', complexity: 'Low', gold_sql: 'S1' }]);
    sql$.complete();
    fixture.detectChanges();

    expect(component.loading()).toBe(false);
    expect(rootEl.querySelector('.loading-box')).toBeNull();
  });

  it('should render active progress card with zero and positive ETA seconds', () => {
    fixture.detectChanges();
    const rootEl = fixture.nativeElement as HTMLElement;

    mockProgressService.progress.set({
      active: false,
      completed: 0,
      total: 10,
      current_model: 'idle-model',
      status: 'idle',
      eta_seconds: 0,
    });
    fixture.detectChanges();
    expect(rootEl.querySelector('.progress-card')).toBeNull();

    mockProgressService.progress.set({
      active: true,
      completed: 3,
      total: 10,
      current_model: 'gemini-2.5-pro',
      status: 'running',
      eta_seconds: 0,
    });
    fixture.detectChanges();
    const cardZeroEta = rootEl.querySelector('.progress-card');
    expect(cardZeroEta).toBeTruthy();
    expect(cardZeroEta?.textContent).toContain('Active Benchmark Run: gemini-2.5-pro');
    expect(cardZeroEta?.textContent).not.toContain('Est. Time Remaining:');

    mockProgressService.progress.set({
      active: true,
      completed: 6,
      total: 10,
      current_model: 'gemini-2.5-pro',
      status: 'running',
      eta_seconds: 45,
    });
    fixture.detectChanges();
    const cardPositiveEta = rootEl.querySelector('.progress-card');
    expect(cardPositiveEta?.textContent).toContain('Est. Time Remaining: 45s');
  });

  it('should render optimization tab fallbacks and launch scenario when clicking DOM button', async () => {
    const scenarios: OptimizationBenchmark[] = [
      {
        id: 'opt-explicit',
        use_case: 'surgical_scheduling',
        institution_id: 'stanford_main',
        theme: 'Explicit Scenario',
        complexity: 'High',
        prompt: 'Smooth OR schedule',
      },
      {
        id: 'opt-fallback',
        theme: 'Fallback Scenario',
        complexity: 'Medium',
        prompt: 'Default bed allocation',
      },
    ];
    mockService.getOptimizationBenchmarks.mockReturnValue(of(scenarios));

    const optFixture = TestBed.createComponent(BenchmarksComponent);
    optFixture.detectChanges();

    const tabs = optFixture.debugElement.queryAll(By.css('.mat-mdc-tab'));
    const secondTabNode: unknown = tabs[1]?.nativeElement;
    if (secondTabNode instanceof HTMLElement) {
      secondTabNode.click();
    }
    const tabGroupDe = optFixture.debugElement.query(By.directive(MatTabGroup));
    const tabGroup = tabGroupDe.injector.get(MatTabGroup);
    tabGroup.selectedIndex = 1;
    optFixture.detectChanges();
    await optFixture.whenStable();
    optFixture.detectChanges();

    const rootNode: unknown = optFixture.nativeElement;
    if (!(rootNode instanceof HTMLElement)) {
      throw new Error('Expected host HTMLElement');
    }
    const metaGrids = rootNode.querySelectorAll('.scenario-meta-grid');
    expect(metaGrids.length).toBe(2);
    expect(metaGrids[1]?.textContent).toContain('service_unit');
    expect(metaGrids[1]?.textContent).toContain('stanford_childrens');

    const launchButtons = rootNode.querySelectorAll<HTMLButtonElement>(
      '[data-testid="btn-launch-scenario"]',
    );
    expect(launchButtons.length).toBe(2);

    launchButtons[0]?.click();
    expect(mockRouter.navigate).toHaveBeenCalledWith(['/optimization'], {
      queryParams: { prompt: 'Smooth OR schedule', useCase: 'surgical_scheduling' },
    });

    launchButtons[1]?.click();
    expect(mockRouter.navigate).toHaveBeenCalledWith(['/optimization'], {
      queryParams: { prompt: 'Default bed allocation', useCase: 'service_unit' },
    });

    optFixture.destroy();
  });
});
