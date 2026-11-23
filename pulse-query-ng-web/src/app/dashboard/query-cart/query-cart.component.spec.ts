/**
 * @fileoverview Unit tests for QueryCartComponent.
 */

import { ComponentFixture, TestBed } from '@angular/core/testing';
import { QueryCartComponent } from './query-cart.component';
import { QueryCartService } from '../../global/query-cart.service';
import { QueryCartProvisioningService } from '../query-cart-provisioning.service';
import { DashboardStore } from '../dashboard.store';
import { QUERY_CART_ITEM_KIND, type QueryCartItem } from '../../global/query-cart.models';
import { computed, signal, Signal, ViewContainerRef, WritableSignal } from '@angular/core';
import { By } from '@angular/platform-browser';
import { CdkDragPlaceholder, CdkDragPreview } from '@angular/cdk/drag-drop';
import { of, throwError } from 'rxjs';
import { MatSnackBar } from '@angular/material/snack-bar';
import { MatDialog } from '@angular/material/dialog';
import { PromptDialogComponent } from '../../shared/components/dialogs/prompt-dialog.component';
import { ConfirmDialogComponent } from '../../shared/components/dialogs/confirm-dialog.component';
import { vi } from 'vitest';

/**
 * Builds a mock `QueryCartItem` fixture with optional property overrides.
 *
 * @param overrides - Partial `QueryCartItem` properties to override defaults.
 * @returns Populated `QueryCartItem` test fixture.
 */
const makeItem = (overrides: Partial<QueryCartItem> = {}): QueryCartItem => ({
  id: 'q1',
  title: 'Old',
  sql: 'SELECT 1',
  createdAt: '2026-01-01T00:00:00Z',
  kind: QUERY_CART_ITEM_KIND,
  ...overrides,
});

describe('QueryCartComponent', () => {
  let fixture: ComponentFixture<QueryCartComponent>;
  let component: QueryCartComponent;
  let itemsSig: WritableSignal<QueryCartItem[]>;
  let mockCart: {
    items: Signal<QueryCartItem[]>;
    count: Signal<number>;
    clear: ReturnType<typeof vi.fn>;
    remove: ReturnType<typeof vi.fn>;
    rename: ReturnType<typeof vi.fn>;
  };
  let mockDialog: { open: ReturnType<typeof vi.fn> };
  let mockProvisioning: { addToDashboard: ReturnType<typeof vi.fn> };
  let mockStore: { loadDashboard: ReturnType<typeof vi.fn> };
  let mockSnackBar: { open: ReturnType<typeof vi.fn> };

  beforeEach(async () => {
    itemsSig = signal<QueryCartItem[]>([]);
    mockCart = {
      items: itemsSig.asReadonly(),
      count: computed(() => itemsSig().length),
      clear: vi.fn(),
      remove: vi.fn(),
      rename: vi.fn(),
    };
    mockDialog = { open: vi.fn() };
    mockProvisioning = { addToDashboard: vi.fn() };
    mockStore = { loadDashboard: vi.fn() };
    mockSnackBar = { open: vi.fn() };

    await TestBed.configureTestingModule({
      imports: [QueryCartComponent],
      providers: [
        { provide: QueryCartService, useValue: mockCart },
        { provide: QueryCartProvisioningService, useValue: mockProvisioning },
        { provide: DashboardStore, useValue: mockStore },
        { provide: MatDialog, useValue: mockDialog },
        { provide: MatSnackBar, useValue: mockSnackBar },
      ],
    })
      .overrideProvider(MatSnackBar, { useValue: mockSnackBar })
      .compileComponents();

    fixture = TestBed.createComponent(QueryCartComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should clear cart via dialog if confirmed', () => {
    mockDialog.open.mockReturnValue({ afterClosed: () => of(true) });
    component.clear();
    expect(mockDialog.open).toHaveBeenCalledWith(ConfirmDialogComponent, {
      data: {
        title: 'Clear Cart',
        message: 'Remove all saved queries?',
        isDestructive: true,
      },
      restoreFocus: true,
    });
    expect(mockCart.clear).toHaveBeenCalled();
  });

  it('should not clear cart via dialog if not confirmed', () => {
    mockDialog.open.mockReturnValue({ afterClosed: () => of(false) });
    component.clear();
    expect(mockDialog.open).toHaveBeenCalledWith(ConfirmDialogComponent, {
      data: {
        title: 'Clear Cart',
        message: 'Remove all saved queries?',
        isDestructive: true,
      },
      restoreFocus: true,
    });
    expect(mockCart.clear).not.toHaveBeenCalled();
  });

  it('should remove item', () => {
    const item = makeItem({ id: 'q1' });
    component.remove(item);
    expect(mockCart.remove).toHaveBeenCalledWith('q1');
  });

  it('should rename via dialog if confirmed', () => {
    mockDialog.open.mockReturnValue({ afterClosed: () => of('New') });
    const item = makeItem({ id: 'q1', title: 'Old' });
    component.rename(item);
    expect(mockDialog.open).toHaveBeenCalledWith(PromptDialogComponent, {
      data: {
        title: 'Rename Query',
        value: 'Old',
        label: 'Title',
      },
      restoreFocus: true,
    });
    expect(mockCart.rename).toHaveBeenCalledWith('q1', 'New');
  });

  it('should not rename via dialog if not confirmed', () => {
    mockDialog.open.mockReturnValue({ afterClosed: () => of(null) });
    const item = makeItem({ id: 'q1', title: 'Old' });
    component.rename(item);
    expect(mockDialog.open).toHaveBeenCalledWith(PromptDialogComponent, {
      data: {
        title: 'Rename Query',
        value: 'Old',
        label: 'Title',
      },
      restoreFocus: true,
    });
    expect(mockCart.rename).not.toHaveBeenCalled();
  });

  it('should do nothing when adding to dashboard if no dashboardId', () => {
    component.addToDashboard(makeItem());
    expect(mockProvisioning.addToDashboard).not.toHaveBeenCalled();
  });

  it('should add to dashboard successfully', () => {
    fixture.componentRef.setInput('dashboardId', 'dash-1');
    fixture.detectChanges();

    mockProvisioning.addToDashboard.mockReturnValue(of({}));
    const item = makeItem({ id: 'q1', title: 'Test' });
    component.addToDashboard(item);

    expect(mockProvisioning.addToDashboard).toHaveBeenCalledWith(item, 'dash-1');
    expect(mockSnackBar.open).toHaveBeenCalledWith('Added query: Test', 'OK', { duration: 3000 });
    expect(mockStore.loadDashboard).toHaveBeenCalledWith('dash-1');
  });

  it('should show error when adding to dashboard fails', () => {
    fixture.componentRef.setInput('dashboardId', 'dash-1');
    fixture.detectChanges();

    mockProvisioning.addToDashboard.mockReturnValue(throwError(() => new Error('Error')));
    const item = makeItem({ id: 'q1', title: 'Test' });
    component.addToDashboard(item);

    expect(mockProvisioning.addToDashboard).toHaveBeenCalledWith(item, 'dash-1');
    expect(mockSnackBar.open).toHaveBeenCalledWith('Failed to add query to dashboard', 'Close');
  });

  it('should preview sql (short)', () => {
    const sql = 'SELECT * FROM test';
    expect(component.previewSql(sql)).toBe('SELECT * FROM test');
  });

  it('should preview sql (long)', () => {
    const sql = 'SELECT * FROM test WHERE 1 = 1 AND 2 = 2 AND 3 = 3 AND 4 = 4 AND 5 = 5 AND 6 = 6';
    expect(component.previewSql(sql)).toBe(
      'SELECT * FROM test WHERE 1 = 1 AND 2 = 2 AND 3 = 3 AND 4 = 4 AND 5 = 5...',
    );
  });

  it('should restore focus on destroy and when restoreFocus is called with an element or null', () => {
    const btn = document.createElement('button');
    const focusSpy = vi.spyOn(btn, 'focus');
    component.restoreFocus(btn);
    expect(focusSpy).toHaveBeenCalled();
    component.restoreFocus(null);
    component.ngOnDestroy();

    Object.defineProperty(document, 'activeElement', { value: null, configurable: true });
    const f2 = TestBed.createComponent(QueryCartComponent);
    mockDialog.open.mockReturnValue({ afterClosed: () => of(false) });
    f2.componentInstance.clear();
    f2.componentInstance.rename(makeItem());
    Reflect.deleteProperty(document, 'activeElement');
  });

  it('should render non-empty items, handle action button clicks, and instantiate drag templates', () => {
    itemsSig.set([makeItem({ id: 'q1', title: 'ICU Census', sql: 'SELECT * FROM icu' })]);
    fixture.detectChanges();

    fixture.componentRef.setInput('dashboardId', 'dash-1');
    fixture.detectChanges();

    expect(fixture.debugElement.query(By.css('[data-testid="cart-empty"]'))).toBeNull();
    expect(fixture.debugElement.query(By.css('[data-testid="cart-item-q1"]'))).toBeTruthy();

    mockProvisioning.addToDashboard.mockReturnValue(of({}));
    mockDialog.open
      .mockReturnValueOnce({ afterClosed: () => of('Renamed Query') })
      .mockReturnValueOnce({ afterClosed: () => of(true) });

    const addBtn = fixture.debugElement.query(By.css('[data-testid="add-to-dashboard"]'));
    expect(addBtn.nativeElement instanceof HTMLButtonElement).toBe(true);
    if (addBtn.nativeElement instanceof HTMLButtonElement) {
      addBtn.nativeElement.click();
    }
    expect(mockProvisioning.addToDashboard).toHaveBeenCalled();

    const renameBtn = fixture.debugElement.query(By.css('button[aria-label="Rename"]'));
    if (renameBtn.nativeElement instanceof HTMLButtonElement) {
      renameBtn.nativeElement.click();
    }
    expect(mockCart.rename).toHaveBeenCalledWith('q1', 'Renamed Query');

    const removeBtn = fixture.debugElement.query(By.css('[data-testid="remove-item"]'));
    if (removeBtn.nativeElement instanceof HTMLButtonElement) {
      removeBtn.nativeElement.click();
    }
    expect(mockCart.remove).toHaveBeenCalledWith('q1');

    const clearBtn = fixture.debugElement.query(By.css('[data-testid="clear-cart"]'));
    if (clearBtn.nativeElement instanceof HTMLButtonElement) {
      clearBtn.nativeElement.click();
    }
    expect(mockCart.clear).toHaveBeenCalled();

    const vcr = fixture.debugElement.injector.get(ViewContainerRef);
    const placeholderNodes = fixture.debugElement.queryAllNodes(By.directive(CdkDragPlaceholder));
    const previewNodes = fixture.debugElement.queryAllNodes(By.directive(CdkDragPreview));
    expect(placeholderNodes.length).toBe(1);
    expect(previewNodes.length).toBe(1);

    const placeholderNode = placeholderNodes[0];
    const previewNode = previewNodes[0];
    if (!placeholderNode || !previewNode) {
      throw new Error('Expected CdkDragPlaceholder and CdkDragPreview nodes');
    }

    const placeholderDir =
      placeholderNode.injector.get<CdkDragPlaceholder<unknown>>(CdkDragPlaceholder);
    const previewDir = previewNode.injector.get<CdkDragPreview<unknown>>(CdkDragPreview);

    const placeholderView = vcr.createEmbeddedView(placeholderDir.templateRef);
    const previewView = vcr.createEmbeddedView(previewDir.templateRef);
    placeholderView.detectChanges();
    previewView.detectChanges();
    fixture.detectChanges();

    const placeholderRoot = placeholderView.rootNodes.find(
      (n: unknown): n is HTMLElement => n instanceof HTMLElement,
    );
    const previewRoot = previewView.rootNodes.find(
      (n: unknown): n is HTMLElement => n instanceof HTMLElement,
    );
    expect(placeholderRoot?.textContent).toContain('ICU Census');
    expect(previewRoot?.textContent).toContain('Drop to add');

    placeholderView.destroy();
    previewView.destroy();
  });
});
