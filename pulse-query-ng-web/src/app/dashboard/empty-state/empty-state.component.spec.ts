/**
 * @fileoverview Unit tests for EmptyStateComponent.
 * Includes manual mocking of @material/material-color-utilities.
 */

import { ComponentFixture, TestBed } from '@angular/core/testing';
import { EmptyStateComponent } from './empty-state.component';
import { DashboardStore } from '../dashboard.store';
import { AskDataService } from '../../global/ask-data.service';
import { MatDialog } from '@angular/material/dialog';
import { signal, WritableSignal } from '@angular/core';
import { By } from '@angular/platform-browser';
import { WidgetBuilderComponent } from '../widget-builder/widget-builder.component';
import { of } from 'rxjs';
import { vi } from 'vitest';

describe('EmptyStateComponent', () => {
  let component: EmptyStateComponent;
  let fixture: ComponentFixture<EmptyStateComponent>;
  let mockStore: {
    dashboard: WritableSignal<{ id: string } | null>;
    isLoading: WritableSignal<boolean>;
    isEditMode: WritableSignal<boolean>;
    toggleEditMode: ReturnType<typeof vi.fn>;
    createDefaultDashboard: ReturnType<typeof vi.fn>;
    loadDashboard: ReturnType<typeof vi.fn>;
  };
  let mockAskData: {
    open: ReturnType<typeof vi.fn>;
  };
  let mockDialog: {
    open: ReturnType<typeof vi.fn>;
  };

  beforeEach(async () => {
    mockStore = {
      dashboard: signal({ id: 'd1' }),
      isLoading: signal(false),
      isEditMode: signal(false),
      toggleEditMode: vi.fn(),
      createDefaultDashboard: vi.fn(),
      loadDashboard: vi.fn(),
    };

    mockAskData = {
      open: vi.fn(),
    };

    mockDialog = {
      open: vi.fn().mockReturnValue({
        afterClosed: () => of(true),
      }),
    };

    await TestBed.configureTestingModule({
      imports: [EmptyStateComponent],
      providers: [
        { provide: DashboardStore, useValue: mockStore },
        { provide: AskDataService, useValue: mockAskData },
        { provide: MatDialog, useValue: mockDialog },
      ],
    }).compileComponents();

    fixture = TestBed.createComponent(EmptyStateComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should open wizard on template card click', () => {
    const btn = fixture.debugElement.queryAll(By.css('.card-action-btn'))[0];
    btn?.triggerEventHandler('click', null);

    expect(mockStore.toggleEditMode).toHaveBeenCalled(); // Should auto-enable edit
    expect(mockDialog.open).toHaveBeenCalledWith(WidgetBuilderComponent, {
      data: { dashboardId: 'd1' },
      width: '1200px',
      maxWidth: '95vw',
      height: '90vh',
      panelClass: 'no-padding-dialog',
    });
  });

  it('should open AI sidebar on AI card click', () => {
    const btn = fixture.debugElement.queryAll(By.css('.card-action-btn'))[1];
    btn?.triggerEventHandler('click', null);

    expect(mockAskData.open).toHaveBeenCalled();
  });

  it('should trigger seeder on sample card click', () => {
    const btn = fixture.debugElement.queryAll(By.css('.card-action-btn'))[2];
    btn?.triggerEventHandler('click', null);

    expect(mockStore.createDefaultDashboard).toHaveBeenCalled();
  });

  it('should not open wizard when dashboard missing', () => {
    mockStore.dashboard.set(null);
    component.openWizard();
    expect(mockDialog.open).not.toHaveBeenCalled();
  });

  it('should not toggle edit mode when already in edit mode', () => {
    mockStore.isEditMode.set(true);
    component.openWizard();
    expect(mockStore.toggleEditMode).not.toHaveBeenCalled();
  });

  it('should load dashboard after wizard closes with true', () => {
    mockDialog.open.mockReturnValue({ afterClosed: () => of(true) });
    component.openWizard();
    expect(mockStore.loadDashboard).toHaveBeenCalledWith('d1');
  });

  it('should not load dashboard when wizard closes falsy', () => {
    mockStore.loadDashboard.mockClear();
    mockDialog.open.mockReturnValue({ afterClosed: () => of(false) });
    component.openWizard();
    expect(mockStore.loadDashboard).not.toHaveBeenCalled();
  });

  it('should not load dashboard when wizard closes with false', () => {
    mockDialog.open.mockReturnValue({ afterClosed: () => of(false) });
    component.openWizard();
    expect(mockStore.loadDashboard).not.toHaveBeenCalled();
  });

  it('should not load samples when loading', () => {
    mockStore.isLoading.set(true);
    fixture.detectChanges();

    const sampleBtn = fixture.debugElement.queryAll(By.css('.card-action-btn'))[2];
    const rawBtn: unknown = sampleBtn?.nativeElement;
    expect(rawBtn).toBeInstanceOf(HTMLButtonElement);
    if (rawBtn instanceof HTMLButtonElement) {
      expect(rawBtn.disabled).toBe(true);
      expect(rawBtn.textContent?.trim()).toBe('Loading...');
    }

    component.loadSamples();
    expect(mockStore.createDefaultDashboard).not.toHaveBeenCalled();

    mockStore.isLoading.set(false);
    fixture.detectChanges();
    if (rawBtn instanceof HTMLButtonElement) {
      expect(rawBtn.disabled).toBe(false);
      expect(rawBtn.textContent?.trim()).toBe('Auto-Fill');
    }
  });

  it('should open wizard when clicking the primary hero add widget button in DOM', () => {
    const primaryAddBtn = fixture.debugElement.query(
      By.css('[data-testid="empty-state-primary-add-btn"]'),
    );
    expect(primaryAddBtn).toBeTruthy();
    primaryAddBtn.triggerEventHandler('click', new MouseEvent('click'));

    expect(mockStore.toggleEditMode).toHaveBeenCalledTimes(1);
    expect(mockDialog.open).toHaveBeenCalledWith(WidgetBuilderComponent, {
      data: { dashboardId: 'd1' },
      width: '1200px',
      maxWidth: '95vw',
      height: '90vh',
      panelClass: 'no-padding-dialog',
    });
  });

  it('should enable drag and drop gallery when clicking the hero gallery button in DOM', () => {
    const dragGalleryBtn = fixture.debugElement.query(
      By.css('[data-testid="empty-state-drag-gallery-btn"]'),
    );
    expect(dragGalleryBtn).toBeTruthy();
    dragGalleryBtn.triggerEventHandler('click', new MouseEvent('click'));

    expect(mockStore.toggleEditMode).toHaveBeenCalledTimes(1);
  });

  it('should toggle edit mode when enableDragAndDropGallery is called and not in edit mode', () => {
    mockStore.isEditMode.set(false);
    component.enableDragAndDropGallery();
    expect(mockStore.toggleEditMode).toHaveBeenCalledTimes(1);

    mockStore.isEditMode.set(true);
    mockStore.toggleEditMode.mockClear();
    component.enableDragAndDropGallery();
    expect(mockStore.toggleEditMode).not.toHaveBeenCalled();
  });
});
