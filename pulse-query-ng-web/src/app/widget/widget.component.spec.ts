/**
 * @fileoverview Unit tests for WidgetComponent.
 * Includes manual mocking of @material/material-color-utilities.
 */

import { ComponentFixture, TestBed } from '@angular/core/testing';
import { WidgetComponent } from './widget.component';
import { DashboardStore } from '../dashboard/dashboard.store';
import { WidgetResponse, DashboardsService } from '../api-client';
import { signal, WritableSignal, ErrorHandler, TemplateRef, ViewContainerRef } from '@angular/core';
import { By } from '@angular/platform-browser';
import { VizTableComponent } from '../shared/visualizations/viz-table/viz-table.component';
import { VizChartComponent } from '../shared/visualizations/viz-chart/viz-chart.component';
import { VizPieComponent } from '../shared/visualizations/viz-pie/viz-pie.component';
import { VizHeatmapComponent } from '../shared/visualizations/viz-heatmap/viz-heatmap.component';
import { ConnectionStatusService } from '../core/health/connection-status.service';
import {
  ProcessorCatalogService,
  SQL_NO_MODEL_OPTION,
} from '../shared/services/processor-catalog.service';
import { VizScalarComponent } from '../shared/visualizations/viz-scalar/viz-scalar.component';
import { VizMarkdownComponent } from '../shared/visualizations/viz-markdown/viz-markdown.component';
import { createMockInputEvent } from '../../test-utils/mock-factories';
import { vi } from 'vitest';
import { of } from 'rxjs';
import { MatDialog } from '@angular/material/dialog';
import { ConfirmDialogComponent } from '../shared/components/dialogs/confirm-dialog.component';
import { Router } from '@angular/router';

/**
 * Context object supplied to the widget safe-mode fallback template.
 */
interface SafeModeTemplateContext {
  /** Rendering error object, string message, or null when unspecified. */
  $implicit: Error | string | null;
  /** Callback invoked when the user clicks the Retry button. */
  retry: () => void;
}

/**
 * Checks whether a candidate local template reference is an Angular TemplateRef.
 *
 * @param value - Candidate value read from a DebugNode local reference map.
 * @returns True when the candidate is a TemplateRef instance.
 */
function isSafeModeTemplateRef(value: unknown): value is TemplateRef<SafeModeTemplateContext> {
  return value instanceof TemplateRef;
}

describe('WidgetComponent', () => {
  let component: WidgetComponent;
  let fixture: ComponentFixture<WidgetComponent>;
  let dataMapSig: WritableSignal<Record<string, unknown>>;
  let isLoadingSig: WritableSignal<boolean>;
  let isEditModeSig: WritableSignal<boolean>;
  let focusedWidgetIdSig: WritableSignal<string | null>;
  const mockWidget: WidgetResponse = {
    id: 'w1',
    dashboard_id: 'd1',
    title: 'Test Widget',
    type: 'SQL',
    visualization: 'table',
    config: { query: 'SELECT 1' },
  };
  let mockStore: {
    dataMap: WritableSignal<Record<string, unknown>>;
    isLoading: WritableSignal<boolean>;
    isEditMode: WritableSignal<boolean>;
    focusedWidgetId: WritableSignal<string | null>;
    isWidgetLoading: WritableSignal<() => boolean>;
    refreshWidget: ReturnType<typeof vi.fn>;
    setFocusedWidget: ReturnType<typeof vi.fn>;
    duplicateWidget: ReturnType<typeof vi.fn>;
    loadDashboard: ReturnType<typeof vi.fn>;
    resetWidgetToSafeMode: ReturnType<typeof vi.fn>;
  };
  let mockDashApi: {
    updateWidgetApiV1DashboardsWidgetsWidgetIdPut: ReturnType<typeof vi.fn>;
  };
  let mockDialog: { open: ReturnType<typeof vi.fn> };
  let mockRouter: { navigate: ReturnType<typeof vi.fn> };
  let mockConnectionService: { openDiagnosticsDialog: ReturnType<typeof vi.fn> };

  beforeEach(async () => {
    dataMapSig = signal({});
    isLoadingSig = signal(false);
    isEditModeSig = signal(false);
    focusedWidgetIdSig = signal(null);
    mockDialog = { open: vi.fn() };
    mockRouter = { navigate: vi.fn() };
    mockConnectionService = { openDiagnosticsDialog: vi.fn() };

    mockStore = {
      dataMap: dataMapSig,
      isLoading: isLoadingSig,
      isEditMode: isEditModeSig,
      focusedWidgetId: focusedWidgetIdSig,
      isWidgetLoading: signal(() => false),
      refreshWidget: vi.fn(),
      setFocusedWidget: vi.fn(),
      duplicateWidget: vi.fn(),
      loadDashboard: vi.fn(),
      resetWidgetToSafeMode: vi.fn(),
    };
    mockDashApi = {
      updateWidgetApiV1DashboardsWidgetsWidgetIdPut: vi.fn().mockReturnValue(of({})),
    };

    await TestBed.configureTestingModule({
      imports: [WidgetComponent],
      providers: [
        { provide: DashboardStore, useValue: mockStore },
        { provide: DashboardsService, useValue: mockDashApi },
        { provide: ErrorHandler, useValue: { clearError: vi.fn(), handleError: vi.fn() } },
        { provide: MatDialog, useValue: mockDialog },
        { provide: Router, useValue: mockRouter },
        { provide: ConnectionStatusService, useValue: mockConnectionService },
        {
          provide: ProcessorCatalogService,
          useValue: { processors: signal([SQL_NO_MODEL_OPTION]) },
        },
      ],
    })
      .overrideComponent(VizTableComponent, {
        set: { template: '<div data-testid="viz-table"></div>', imports: [] },
      })
      .overrideComponent(VizChartComponent, {
        set: { template: '<div data-testid="viz-chart"></div>', imports: [] },
      })
      .overrideComponent(VizPieComponent, {
        set: { template: '<div data-testid="viz-pie"></div>', imports: [] },
      })
      .overrideComponent(VizHeatmapComponent, {
        set: { template: '<div data-testid="viz-heatmap"></div>', imports: [] },
      })
      .overrideComponent(VizMarkdownComponent, {
        set: { template: '<div data-testid="viz-markdown"></div>', imports: [] },
      })
      .compileComponents();

    fixture = TestBed.createComponent(WidgetComponent);
    component = fixture.componentInstance;
    fixture.componentRef.setInput('widget', mockWidget);
    fixture.detectChanges();
  });

  it('should create with initial widget input and default visualization state', () => {
    expect(component).toBeTruthy();
    expect(component.widgetInput().id).toBe('w1');
    expect(component.widgetInput().title).toBe('Test Widget');
    expect(component.visualizationType()).toBe('table');
    expect(component.isFocused()).toBe(false);
  });

  it('should hidden config buttons in Read-Only Mode (default)', () => {
    isEditModeSig.set(false);
    fixture.detectChanges();

    expect(fixture.debugElement.query(By.css('[data-testid="btn-edit"]'))).toBeFalsy();
    expect(fixture.debugElement.query(By.css('[data-testid="btn-delete"]'))).toBeFalsy();
    expect(fixture.debugElement.query(By.css('[data-testid="btn-duplicate"]'))).toBeFalsy();
  });

  it('should show config buttons in Edit Mode', () => {
    isEditModeSig.set(true);
    fixture.detectChanges();

    expect(fixture.debugElement.query(By.css('[data-testid="btn-edit"]'))).toBeTruthy();
    expect(fixture.debugElement.query(By.css('[data-testid="btn-delete"]'))).toBeTruthy();
    expect(fixture.debugElement.query(By.css('[data-testid="btn-duplicate"]'))).toBeTruthy();
  });

  it('should emit duplicate event when clicked', () => {
    isEditModeSig.set(true);
    fixture.detectChanges();

    let emitted = false;
    component.duplicate.subscribe(() => (emitted = true));

    const btn = fixture.debugElement.query(By.css('[data-testid="btn-duplicate"]'));
    btn.triggerEventHandler('click', null);

    expect(emitted).toBe(true);
  });

  it('should render In-Place Error Recovery button when error active', () => {
    dataMapSig.set({ w1: { error: 'Syntax Error in SQL' } });
    isEditModeSig.set(true);
    fixture.detectChanges();

    const errorState = fixture.debugElement.query(By.css('[data-testid="error-state"]'));
    expect(errorState).toBeTruthy();
    expect((errorState.nativeElement as HTMLElement).textContent).toContain('Syntax Error');

    const fixBtn = fixture.debugElement.query(By.css('[data-testid="btn-fix-query"]'));
    expect(fixBtn).toBeTruthy();

    let editEmitted = false;
    component.edit.subscribe(() => (editEmitted = true));
    fixBtn.triggerEventHandler('click', null);
    expect(editEmitted).toBe(true);
  });

  it('should handle keyboard escape event logic', () => {
    let deleteEmitted = false;
    component.delete.subscribe(() => (deleteEmitted = true));

    const event = new KeyboardEvent('keydown', { key: 'Escape' });
    vi.spyOn(event, 'stopPropagation');

    focusedWidgetIdSig.set('w1');
    fixture.detectChanges();
    component.onEscape(event);
    expect(mockStore.setFocusedWidget).toHaveBeenCalledWith(null);
    expect(deleteEmitted).toBe(false);

    mockStore.setFocusedWidget.mockClear();
    const overlay = document.createElement('div');
    overlay.className = 'cdk-overlay-container';
    const dialogEl = document.createElement('div');
    dialogEl.setAttribute('role', 'dialog');
    overlay.appendChild(dialogEl);
    document.body.appendChild(overlay);
    component.onEscape(event);
    expect(mockStore.setFocusedWidget).not.toHaveBeenCalled();
    overlay.remove();

    focusedWidgetIdSig.set(null);
    isEditModeSig.set(true);
    fixture.detectChanges();
    component.onEscape(event);
    expect(deleteEmitted).toBe(false);
  });

  it('should ignore escape when not focused and not edit mode', () => {
    const event = new KeyboardEvent('keydown', { key: 'Escape' });
    vi.spyOn(event, 'stopPropagation');
    focusedWidgetIdSig.set(null);
    isEditModeSig.set(false);
    component.onEscape(event);
    expect(mockStore.setFocusedWidget).not.toHaveBeenCalledWith(null);
  });

  it('should toggle focus when button clicked', () => {
    focusedWidgetIdSig.set(null);
    fixture.detectChanges();
    component.toggleFocus();
    expect(mockStore.setFocusedWidget).toHaveBeenCalledWith('w1');

    focusedWidgetIdSig.set('w1');
    fixture.detectChanges();
    component.toggleFocus();
    expect(mockStore.setFocusedWidget).toHaveBeenCalledWith(null);
  });

  it('should render VizTable when visualization is "table"', () => {
    dataMapSig.set({ w1: { columns: ['a'], data: [{ a: 1 }] } });
    fixture.detectChanges();

    const viz = fixture.debugElement.query(By.directive(VizTableComponent));
    expect(viz).toBeTruthy();
  });

  it('should track local host focus on focus and blur without mutating fullscreen store state', () => {
    const freshFixture = TestBed.createComponent(WidgetComponent);
    expect(freshFixture.componentInstance.widgetInput().id).toBe('');

    focusedWidgetIdSig.set(null);
    mockStore.setFocusedWidget.mockClear();

    expect(component.isHostFocused()).toBe(false);
    component.onFocus();
    expect(component.isHostFocused()).toBe(true);
    expect(mockStore.setFocusedWidget).not.toHaveBeenCalled();

    component.onBlur();
    expect(component.isHostFocused()).toBe(false);
    freshFixture.destroy();
  });

  it('should compute visualization type for text widgets', () => {
    const textWidget = { ...mockWidget, type: 'TEXT', visualization: undefined };
    fixture.componentRef.setInput('widget', textWidget);
    fixture.detectChanges();
    expect(component.visualizationType()).toBe('markdown');
  });

  it('should compute skeleton type for various visualizations', () => {
    fixture.componentRef.setInput('widget', { ...mockWidget, visualization: 'bar_chart' });
    fixture.detectChanges();
    expect(component.skeletonType()).toBe('chart');

    fixture.componentRef.setInput('widget', { ...mockWidget, visualization: 'pie' });
    fixture.detectChanges();
    expect(component.skeletonType()).toBe('pie');

    fixture.componentRef.setInput('widget', { ...mockWidget, visualization: 'metric' });
    fixture.detectChanges();
    expect(component.skeletonType()).toBe('metric');

    fixture.componentRef.setInput('widget', { ...mockWidget, visualization: undefined });
    fixture.detectChanges();
    expect(component.skeletonType()).toBe('table');
  });

  it('should fallback skeleton type for unknown visualizations', () => {
    fixture.componentRef.setInput('widget', { ...mockWidget, visualization: 'custom' });
    fixture.detectChanges();
    expect(component.skeletonType()).toBe('card');
  });

  it('should refresh widget manually', () => {
    component.manualRefresh();
    expect(mockStore.refreshWidget).toHaveBeenCalledWith('w1');
  });

  it('should trigger template click handlers for focus and refresh', () => {
    const buttons = fixture.debugElement.queryAll(By.css('button[mat-icon-button]'));
    buttons[0]?.triggerEventHandler('click', null);
    buttons[buttons.length - 1]?.triggerEventHandler('click', null);
    expect(mockStore.setFocusedWidget).toHaveBeenCalled();
    expect(mockStore.refreshWidget).toHaveBeenCalledWith('w1');
  });

  it('should emit edit and delete events from template buttons', () => {
    isEditModeSig.set(true);
    fixture.detectChanges();
    const editSpy = vi.fn();
    const deleteSpy = vi.fn();
    component.edit.subscribe(editSpy);
    component.delete.subscribe(deleteSpy);
    fixture.debugElement
      .query(By.css('[data-testid="btn-edit"]'))
      .triggerEventHandler('click', null);
    fixture.debugElement
      .query(By.css('[data-testid="btn-delete"]'))
      .triggerEventHandler('click', null);
    expect(editSpy).toHaveBeenCalled();
    expect(deleteSpy).toHaveBeenCalled();
  });

  it('should open confirm dialog on reset', () => {
    mockDialog.open.mockReturnValue({ afterClosed: () => of(true) });
    component.resetWidget();
    expect(mockDialog.open).toHaveBeenCalledWith(ConfirmDialogComponent, {
      data: {
        title: 'Reset Widget',
        message: 'This will reset configuration to defaults. Continue?',
        isDestructive: true,
        confirmJson: 'Reset',
      },
    });
    expect(mockStore.resetWidgetToSafeMode).toHaveBeenCalledWith(mockWidget);
  });

  it('should not reset widget when confirm is false', () => {
    mockDialog.open.mockReturnValue({ afterClosed: () => of(false) });
    component.resetWidget();
    expect(mockStore.resetWidgetToSafeMode).not.toHaveBeenCalled();
  });

  it('should simulate widget if SQL', () => {
    component.simulateWidget();
    expect(mockRouter.navigate).toHaveBeenCalledWith(['/optimization'], {
      queryParams: { prompt: 'SELECT 1' },
    });
  });

  it('should navigate to optimization with templateId if widget is TEMPLATE', () => {
    fixture.componentRef.setInput('widget', {
      ...mockWidget,
      type: 'TEMPLATE',
      config: { template_id: 'tpl-123' },
    });
    fixture.detectChanges();

    component.simulateWidget();
    expect(mockRouter.navigate).toHaveBeenCalledWith(['/optimization'], {
      queryParams: { templateId: 'tpl-123' },
    });
  });

  it('should not navigate on simulateWidget if neither SQL query nor TEMPLATE id is present', () => {
    fixture.componentRef.setInput('widget', {
      ...mockWidget,
      type: 'HTTP',
      config: {},
    });
    fixture.detectChanges();
    component.simulateWidget();
    expect(mockRouter.navigate).toHaveBeenCalledTimes(0);
  });

  it('should reset non-SQL widget', () => {
    mockDialog.open.mockReturnValue({ afterClosed: () => of(true) });
    const textWidget: WidgetResponse = { ...mockWidget, type: 'TEXT' };
    fixture.componentRef.setInput('widget', textWidget);
    component.resetWidget();
    expect(mockStore.resetWidgetToSafeMode).toHaveBeenCalledWith(textWidget);
  });

  it('should ignore simulate if SQL but no query', () => {
    fixture.componentRef.setInput('widget', { ...mockWidget, type: 'SQL', config: {} });
    component.simulateWidget();
    expect(mockRouter.navigate).not.toHaveBeenCalled();
  });

  it('should do nothing on unknown type in simulate', () => {
    fixture.componentRef.setInput('widget', { ...mockWidget, type: 'TEXT' });
    component.simulateWidget();
    expect(mockRouter.navigate).not.toHaveBeenCalled();
  });

  it('should export widget data to csv', () => {
    // 1. When data is empty
    component.exportWidgetData();

    // 2. When data is present
    const createObjectURLMock = vi.fn().mockReturnValue('blob:http://localhost/mock-blob');
    const revokeObjectURLMock = vi.fn();
    window.URL.createObjectURL = createObjectURLMock;
    window.URL.revokeObjectURL = revokeObjectURLMock;

    dataMapSig.set({
      w1: {
        data: [
          {
            col1: 'val,with,comma',
            col2: 'with"quotes"',
            col3: 'with\nnewline',
            col4: null,
            col5: undefined,
            col6: 'plain',
          },
        ],
      },
    });
    fixture.detectChanges();

    component.exportWidgetData();
    expect(createObjectURLMock).toHaveBeenCalled();
    expect(revokeObjectURLMock).toHaveBeenCalledWith('blob:http://localhost/mock-blob');

    // Without title fallback
    fixture.componentRef.setInput('widget', { ...mockWidget, title: '' });
    component.exportWidgetData();
    expect(createObjectURLMock).toHaveBeenCalledTimes(2);
  });

  it('should call openDiagnosticsDialog when openDiagnostics is invoked', () => {
    component.openDiagnostics();
    expect(mockConnectionService.openDiagnosticsDialog).toHaveBeenCalled();
  });

  it('should compute error flags for table not found and db locked', () => {
    dataMapSig.set({
      w1: { error: 'TABLE_NOT_FOUND: table missing' },
    });
    expect(component.isMissingTableError()).toBe(true);

    dataMapSig.set({
      w1: { error: 'table does not exist' },
    });
    expect(component.isMissingTableError()).toBe(true);

    dataMapSig.set({
      w1: { error: 'DATABASE_ERROR: connection refused' },
    });
    expect(component.isDbUnavailableError()).toBe(true);

    dataMapSig.set({
      w1: { error: 'database engine is down' },
    });
    expect(component.isDbUnavailableError()).toBe(true);

    dataMapSig.set({
      w1: { error: 'file is locked' },
    });
    expect(component.isDbUnavailableError()).toBe(true);

    dataMapSig.set({
      w1: { error: 'unrelated syntax error' },
    });
    expect(component.isMissingTableError()).toBe(false);
    expect(component.isDbUnavailableError()).toBe(false);

    dataMapSig.set({
      w1: { data: [] },
    });
    expect(component.isMissingTableError()).toBe(false);
    expect(component.isDbUnavailableError()).toBe(false);

    // Empty object in dataMap for exportWidgetData
    dataMapSig.set({ w1: {} });
    component.exportWidgetData();

    // Data explicitly null
    dataMapSig.set({ w1: { data: null } });
    component.exportWidgetData();

    // Completely empty dataMap (res is undefined)
    dataMapSig.set({});
    component.exportWidgetData();
    expect(component.typedDataAsMetric()).toBeUndefined();
    expect(component.typedDataAsScalar()).toBeUndefined();
    expect(component.markdownContent()).toBeUndefined();
  });

  it('should render and submit natural text input when allow_natural_text is enabled', () => {
    fixture.componentRef.setInput('widget', {
      ...mockWidget,
      config: {
        query: 'SELECT 1',
        allow_natural_text: true,
        processor: 'ollama:llama3',
        natural_text_prompt: 'Initial question',
      },
    });
    dataMapSig.set({
      w1: {
        columns: ['a'],
        data: [{ a: 1 }],
        generated_sql: 'SELECT 1 AS a',
        processor_used: 'ollama:llama3',
      },
    });
    fixture.detectChanges();

    expect(component.allowsNaturalText()).toBe(true);
    expect(component.configuredProcessor()).toBe('ollama:llama3');
    expect(component.activeProcessor()).toBe('ollama:llama3');
    expect(component.naturalTextInput()).toBe('Initial question');
    expect(component.placeholderText()).toBe('Ask in natural language...');
    expect(component.generatedSql()).toBe('SELECT 1 AS a');
    expect(component.processorUsed()).toBe('ollama:llama3');

    const inputEl = fixture.debugElement.query(By.css('[data-testid="widget-natural-text-input"]'));
    expect(inputEl).toBeTruthy();
    expect(component.availableProcessors().length).toBeGreaterThanOrEqual(1);

    component.updateActiveProcessor(createMockInputEvent('SQL'));
    expect(component.activeProcessor()).toBe('SQL');
    component.updateActiveProcessor(createMockInputEvent('   '));
    expect(component.activeProcessor()).toBe('SQL');
    component.updateActiveProcessor(createMockInputEvent('ollama:llama3'));
    expect(component.activeProcessor()).toBe('ollama:llama3');

    component.updateNaturalTextInput(createMockInputEvent('Show ICU beds'));
    expect(component.naturalTextInput()).toBe('Show ICU beds');

    component.submitNaturalText();
    expect(mockStore.refreshWidget).toHaveBeenCalledWith('w1', true, {
      naturalText: 'Show ICU beds',
      processor: 'ollama:llama3',
    });

    // Empty input does not submit
    mockStore.refreshWidget.mockClear();
    component.naturalTextInput.set('   ');
    component.submitNaturalText();
    expect(mockStore.refreshWidget).not.toHaveBeenCalled();

    // Custom placeholder and SQL processor placeholder
    fixture.componentRef.setInput('widget', {
      ...mockWidget,
      config: {
        query: 'SELECT 1',
        allow_natural_text: true,
        processor: 'SQL',
        placeholder_text: 'Custom hint',
      },
    });
    fixture.detectChanges();
    expect(component.placeholderText()).toBe('Custom hint');

    fixture.componentRef.setInput('widget', {
      ...mockWidget,
      config: {
        query: 'SELECT 1',
        allow_natural_text: true,
      },
    });
    dataMapSig.set({
      w1: {
        columns: ['a'],
        data: [{ a: 1 }],
        processor_used: 'ollama:llama3',
      },
    });
    fixture.detectChanges();
    expect(component.processorUsed()).toBe('ollama:llama3');
    expect(component.generatedSql()).toBeNull();

    dataMapSig.set({
      w1: {
        columns: ['a'],
        data: [{ a: 1 }],
        generated_sql: 'SELECT 1 AS a',
        processor_used: 'SQL',
      },
    });
    fixture.detectChanges();
    expect(component.processorUsed()).toBe('SQL');
    expect(component.generatedSql()).toBeNull();

    dataMapSig.set({ w1: { columns: ['a'], data: [{ a: 1 }] } });
    fixture.detectChanges();
    expect(component.configuredProcessor()).toBe('SQL');
    expect(component.placeholderText()).toBe('Enter DuckDB SQL query...');
    expect(component.generatedSql()).toBeNull();
    expect(component.processorUsed()).toBe('SQL');

    // Test widgetSubtitle and heatmap skeletonType branches
    fixture.componentRef.setInput('widget', {
      ...mockWidget,
      subtitle: '  Top-level subtitle  ',
      visualization: 'heatmap',
      config: {},
    });
    expect(component.widgetSubtitle()).toBe('Top-level subtitle');
    expect(component.skeletonType()).toBe('heatmap');

    fixture.componentRef.setInput('widget', {
      ...mockWidget,
      subtitle: null,
      config: { subtitle: '  Config subtitle  ' },
    });
    expect(component.widgetSubtitle()).toBe('Config subtitle');

    fixture.componentRef.setInput('widget', {
      ...mockWidget,
      subtitle: '',
      config: { description: '  Description fallback  ' },
    });
    expect(component.widgetSubtitle()).toBe('Description fallback');

    // Test pie_chart, line_chart, heatmap, scalar, metric, dataOverride, and incompatibility fallback
    fixture.componentRef.setInput('dataOverride', {
      columns: ['service', 'cnt'],
      data: [
        { service: 'ICU', cnt: 10 },
        { service: 'ER', cnt: 20 },
      ],
    });
    fixture.componentRef.setInput('widget', {
      ...mockWidget,
      visualization: 'pie_chart',
    });
    fixture.detectChanges();
    expect(component.visualizationType()).toBe('pie_chart');
    expect(fixture.debugElement.query(By.directive(VizPieComponent))).toBeTruthy();

    fixture.componentRef.setInput('widget', {
      ...mockWidget,
      visualization: 'line_chart',
    });
    fixture.detectChanges();
    expect(component.visualizationType()).toBe('line_chart');
    expect(fixture.debugElement.query(By.directive(VizChartComponent))).toBeTruthy();

    // Test incompatibility state and switchToSuggestedViz fallback
    fixture.componentRef.setInput('dataOverride', {
      columns: ['only_one_col'],
      data: [{ only_one_col: 42 }],
    });
    fixture.componentRef.setInput('widget', {
      ...mockWidget,
      visualization: 'pie_chart',
    });
    fixture.detectChanges();
    expect(component.compatibility().compatible).toBe(false);
    const incompEl = fixture.debugElement.query(
      By.css('[data-testid="viz-incompatibility-state"]'),
    );
    expect(incompEl).toBeTruthy();

    expect(component.formatSuggestedVizLabel('table')).toBe('Table');
    const fallbackBtn = fixture.debugElement.query(By.css('[data-testid="btn-fallback-table"]'));
    expect(fallbackBtn).toBeTruthy();
    fallbackBtn.triggerEventHandler('click', null);
    fixture.detectChanges();
    expect(component.visualizationType()).toBe('table');
    expect(fixture.debugElement.query(By.directive(VizTableComponent))).toBeTruthy();

    // Cover host aria-label fallback when widget title is empty and host keydown.escape binding
    fixture.componentRef.setInput('widget', { ...mockWidget, title: '' });
    fixture.detectChanges();
    expect((fixture.nativeElement as HTMLElement).getAttribute('aria-label')).toBe(
      'Dashboard widget',
    );
    fixture.debugElement.triggerEventHandler('focus', new Event('focus'));
    fixture.debugElement.triggerEventHandler('blur', new Event('blur'));
    fixture.debugElement.triggerEventHandler(
      'keydown.escape',
      new KeyboardEvent('keydown', { key: 'Escape' }),
    );
  });

  it('should cover header/query-bar/error outputs, loading skeleton, scalar/heatmap views, and safeModeTpl', () => {
    const duplicateSpy = vi.fn();
    const editSpy = vi.fn();
    const deleteSpy = vi.fn();
    component.duplicate.subscribe(duplicateSpy);
    component.edit.subscribe(editSpy);
    component.delete.subscribe(deleteSpy);

    const headerDebug = fixture.debugElement.query(By.css('app-widget-header-actions'));
    headerDebug.triggerEventHandler('toggleFocus', undefined);
    headerDebug.triggerEventHandler('simulate', undefined);
    headerDebug.triggerEventHandler('exportData', undefined);
    headerDebug.triggerEventHandler('duplicate', undefined);
    headerDebug.triggerEventHandler('edit', undefined);
    headerDebug.triggerEventHandler('delete', undefined);
    headerDebug.triggerEventHandler('refresh', undefined);

    expect(mockStore.setFocusedWidget).toHaveBeenCalledWith('w1');
    expect(mockRouter.navigate).toHaveBeenCalledWith(['/optimization'], {
      queryParams: { prompt: 'SELECT 1' },
    });
    expect(duplicateSpy).toHaveBeenCalledTimes(1);
    expect(editSpy).toHaveBeenCalledTimes(1);
    expect(deleteSpy).toHaveBeenCalledTimes(1);
    expect(mockStore.refreshWidget).toHaveBeenCalledWith('w1');

    // Natural query bar two-way bindings and runQuery output
    fixture.componentRef.setInput('widget', {
      ...mockWidget,
      config: { query: 'SELECT 1', allow_natural_text: true },
    });
    fixture.detectChanges();

    const queryBarDebug = fixture.debugElement.query(By.css('app-widget-natural-query-bar'));
    queryBarDebug.triggerEventHandler('activeProcessorChange', 'ollama:llama3');
    queryBarDebug.triggerEventHandler('naturalTextInputChange', 'Count ICU admissions');
    fixture.detectChanges();
    expect(component.activeProcessor()).toBe('ollama:llama3');
    expect(component.naturalTextInput()).toBe('Count ICU admissions');

    mockStore.refreshWidget.mockClear();
    queryBarDebug.triggerEventHandler('runQuery', undefined);
    expect(mockStore.refreshWidget).toHaveBeenCalledWith('w1', true, {
      naturalText: 'Count ICU admissions',
      processor: 'ollama:llama3',
    });

    // Error state child component outputs
    dataMapSig.set({ w1: { error: 'DATABASE_ERROR: connection lost' } });
    fixture.detectChanges();
    const errorStateDebug = fixture.debugElement.query(By.css('app-widget-error-state'));
    mockStore.refreshWidget.mockClear();
    errorStateDebug.triggerEventHandler('retry', undefined);
    errorStateDebug.triggerEventHandler('openDiagnostics', undefined);
    errorStateDebug.triggerEventHandler('fixQuery', undefined);
    expect(mockStore.refreshWidget).toHaveBeenCalledWith('w1');
    expect(mockConnectionService.openDiagnosticsDialog).toHaveBeenCalledTimes(1);
    expect(editSpy).toHaveBeenCalledTimes(2);

    // Loading skeleton branch
    dataMapSig.set({});
    isLoadingSig.set(true);
    mockStore.isWidgetLoading.set(() => true);
    fixture.detectChanges();
    expect(fixture.debugElement.query(By.css('[data-testid="loading-state"]'))).toBeTruthy();

    isLoadingSig.set(false);
    mockStore.isWidgetLoading.set(() => false);

    // Scalar visualization branch (using real unstripped VizScalarComponent)
    fixture.componentRef.setInput('widget', { ...mockWidget, visualization: 'scalar' });
    dataMapSig.set({});
    fixture.detectChanges();
    expect(fixture.debugElement.query(By.directive(VizScalarComponent))).toBeTruthy();

    dataMapSig.set({ w1: { columns: ['total'], data: [{ total: 42 }] } });
    fixture.detectChanges();
    expect(fixture.debugElement.query(By.directive(VizScalarComponent))).toBeTruthy();

    dataMapSig.set({ w1: { value: 42, label: 'Total' } });
    fixture.detectChanges();

    // Heatmap visualization branch
    fixture.componentRef.setInput('widget', { ...mockWidget, visualization: 'heatmap' });
    dataMapSig.set({});
    fixture.detectChanges();
    expect(fixture.debugElement.query(By.directive(VizHeatmapComponent))).toBeTruthy();

    dataMapSig.set({
      w1: {
        columns: ['day', 'shift', 'cnt'],
        data: [{ day: 'Mon', shift: 'Day', cnt: 12 }],
      },
    });
    fixture.detectChanges();
    expect(fixture.debugElement.query(By.directive(VizHeatmapComponent))).toBeTruthy();

    // Safe-mode fallback template (#safeModeTpl) across Error, string, null, and edit-mode branches
    const tplNode = fixture.debugElement.childNodes.find((n) =>
      isSafeModeTemplateRef(n.references['safeModeTpl']),
    );
    const safeModeTplCandidate: unknown = tplNode?.references['safeModeTpl'];
    expect(isSafeModeTemplateRef(safeModeTplCandidate)).toBe(true);
    if (isSafeModeTemplateRef(safeModeTplCandidate)) {
      const vcr = fixture.debugElement.injector.get(ViewContainerRef);
      const retrySpy = vi.fn();

      isEditModeSig.set(false);
      const viewWithError = vcr.createEmbeddedView(safeModeTplCandidate, {
        $implicit: new Error('Crash details'),
        retry: retrySpy,
      });
      fixture.detectChanges();
      const errorRoot = viewWithError.rootNodes.find(
        (n): n is HTMLElement => n instanceof HTMLElement,
      );
      expect(errorRoot?.textContent).toContain('Crash details');
      expect(errorRoot?.querySelectorAll('button').length).toBe(1);
      errorRoot?.querySelector<HTMLButtonElement>('button')?.click();
      expect(retrySpy).toHaveBeenCalledTimes(1);

      mockDialog.open.mockReturnValue({ afterClosed: () => of(true) });
      isEditModeSig.set(true);
      fixture.detectChanges();
      viewWithError.detectChanges();
      const actionButtons = errorRoot?.querySelectorAll<HTMLButtonElement>('button');
      expect(actionButtons?.length).toBe(2);
      actionButtons?.[1]?.click();
      expect(mockStore.resetWidgetToSafeMode).toHaveBeenCalledTimes(1);
      viewWithError.destroy();

      const viewWithString = vcr.createEmbeddedView(safeModeTplCandidate, {
        $implicit: 'String crash fallback',
        retry: retrySpy,
      });
      fixture.detectChanges();
      const stringRoot = viewWithString.rootNodes.find(
        (n): n is HTMLElement => n instanceof HTMLElement,
      );
      expect(stringRoot?.textContent).toContain('String crash fallback');
      viewWithString.destroy();

      const viewWithNull = vcr.createEmbeddedView(safeModeTplCandidate, {
        $implicit: null,
        retry: retrySpy,
      });
      fixture.detectChanges();
      viewWithNull.destroy();
    }
  });
});
