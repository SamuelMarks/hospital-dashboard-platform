/**
 * @fileoverview Unit tests for FilterRibbonComponent.
 */

import { ComponentFixture, TestBed } from '@angular/core/testing';
import { FilterRibbonComponent } from './filter-ribbon.component';
import { DashboardStore } from './dashboard.store';
import { ActivatedRoute, Router } from '@angular/router';
import { signal, WritableSignal } from '@angular/core';
import { By } from '@angular/platform-browser';
import { TestbedHarnessEnvironment } from '@angular/cdk/testing/testbed';
import { MatSelectHarness } from '@angular/material/select/testing';
import { BehaviorSubject } from 'rxjs';
import { vi } from 'vitest';

describe('FilterRibbonComponent', () => {
  let component: FilterRibbonComponent;
  let fixture: ComponentFixture<FilterRibbonComponent>;

  let mockStore: {
    globalParams: WritableSignal<Record<string, unknown>>;
  };
  let mockRouter: {
    navigate: ReturnType<typeof vi.fn>;
  };
  let queryParamsSub: BehaviorSubject<{ get: (key: string) => string | null }>;

  // Store Signals
  let globalParamsSig: WritableSignal<Record<string, unknown>>;

  beforeEach(async () => {
    globalParamsSig = signal({});
    mockStore = {
      globalParams: globalParamsSig,
    };

    queryParamsSub = new BehaviorSubject<{ get: (key: string) => string | null }>({
      get: (_key: string) => null,
    });

    mockRouter = {
      navigate: vi.fn(),
    };

    await TestBed.configureTestingModule({
      imports: [FilterRibbonComponent],
      providers: [
        { provide: DashboardStore, useValue: mockStore },
        { provide: Router, useValue: mockRouter },
        {
          provide: ActivatedRoute,
          useValue: { queryParamMap: queryParamsSub.asObservable() },
        },
      ],
    }).compileComponents();

    fixture = TestBed.createComponent(FilterRibbonComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create with default null Signal Form values', () => {
    expect(component.ribbonForm.dept().value()).toBeNull();
    expect(component.ribbonForm.startDate().value()).toBeNull();
    expect(component.ribbonForm.endDate().value()).toBeNull();
  });

  it('should initialize and synchronize controls from URL query params via linkedSignal without emitting navigation', () => {
    // Simulate URL being loaded with ?dept=Cardiology
    queryParamsSub.next({
      get: (key: string) => {
        if (key === 'dept') return 'Cardiology';
        if (key === 'start_date') return '2023-01-01';
        if (key === 'end_date') return '2023-01-31';
        return null;
      },
    });

    // Check if form control updated via linkedSignal without triggering router.navigate
    expect(component.ribbonForm.dept().value()).toBe('Cardiology');
    expect(component.ribbonForm.startDate().value()?.toISOString().startsWith('2023-01-01')).toBe(
      true,
    );
    expect(component.ribbonForm.endDate().value()?.toISOString().startsWith('2023-01-31')).toBe(
      true,
    );
    expect(mockRouter.navigate).not.toHaveBeenCalled();
  });

  it('should navigate when Department changes', () => {
    component.onDeptChange('Neurology');

    // Check Router Navigation
    expect(mockRouter.navigate).toHaveBeenCalledWith(
      [],
      expect.objectContaining({
        queryParams: { dept: 'Neurology' },
        queryParamsHandling: 'merge',
      }),
    );
  });

  it('should navigate when BOTH dates are set via onStartDateChange and onEndDateChange', () => {
    const d1 = new Date('2023-01-01');
    const d2 = new Date('2023-01-31');

    component.onStartDateChange(d1);
    expect(mockRouter.navigate).not.toHaveBeenCalled();

    component.onEndDateChange(d2);

    expect(mockRouter.navigate).toHaveBeenCalledWith(
      [],
      expect.objectContaining({
        queryParams: {
          start_date: '2023-01-01',
          end_date: '2023-01-31',
        },
      }),
    );
  });

  it('should NOT navigate if only Start Date is set', () => {
    component.formModel.update((m) => ({ ...m, startDate: new Date('2023-01-01') }));
    component.onDateChange();
    expect(mockRouter.navigate).not.toHaveBeenCalled();
  });

  it('should clear filters when clearFilters() called', () => {
    component.clearFilters();

    expect(mockRouter.navigate).toHaveBeenCalledWith(
      [],
      expect.objectContaining({
        queryParams: { start_date: null, end_date: null, dept: null },
      }),
    );
  });

  it('should update filter with null value', () => {
    component.onDeptChange(null);
    expect(mockRouter.navigate).toHaveBeenCalledWith(
      [],
      expect.objectContaining({
        queryParams: { dept: null },
      }),
    );
  });

  it('should cleanup subscriptions on destroy', () => {
    fixture.destroy();
    queryParamsSub.next({
      get: (key: string) => (key === 'dept' ? 'Emergency' : null),
    });
    expect(component.ribbonForm.dept().value()).toBeNull();
  });

  it('should trigger onDeptChange from mat-select selectionChange in DOM', async () => {
    const loader = TestbedHarnessEnvironment.loader(fixture);
    const select = await loader.getHarness(MatSelectHarness);
    await select.open();
    await select.clickOptions({ text: 'Cardiology' });
    fixture.detectChanges();

    expect(mockRouter.navigate).toHaveBeenCalledWith(
      [],
      expect.objectContaining({
        queryParams: { dept: 'Cardiology' },
        queryParamsHandling: 'merge',
      }),
    );
  });

  it('should trigger onStartDateChange and onEndDateChange from date inputs in DOM', () => {
    const startDe = fixture.debugElement.query(By.css('input[matStartDate]'));
    const endDe = fixture.debugElement.query(By.css('input[matEndDate]'));
    expect(startDe).toBeTruthy();
    expect(endDe).toBeTruthy();

    startDe.triggerEventHandler('dateChange', { value: new Date('2023-03-01') });
    endDe.triggerEventHandler('dateChange', { value: new Date('2023-03-31') });
    fixture.detectChanges();

    expect(mockRouter.navigate).toHaveBeenCalledWith(
      [],
      expect.objectContaining({
        queryParams: {
          start_date: '2023-03-01',
          end_date: '2023-03-31',
        },
      }),
    );
  });

  it('should render clear button when globalParams has dept or start_date and clear filters on click', () => {
    expect(fixture.debugElement.query(By.css('button[aria-label="Clear all filters"]'))).toBeNull();

    globalParamsSig.set({ dept: 'Neurology' });
    fixture.detectChanges();

    const clearBtnDe = fixture.debugElement.query(By.css('button[aria-label="Clear all filters"]'));
    expect(clearBtnDe).toBeTruthy();
    clearBtnDe.triggerEventHandler('click', new MouseEvent('click'));

    expect(mockRouter.navigate).toHaveBeenCalledWith(
      [],
      expect.objectContaining({
        queryParams: { start_date: null, end_date: null, dept: null },
      }),
    );

    globalParamsSig.set({ start_date: '2023-03-01' });
    fixture.detectChanges();
    expect(
      fixture.debugElement.query(By.css('button[aria-label="Clear all filters"]')),
    ).toBeTruthy();
  });
});
