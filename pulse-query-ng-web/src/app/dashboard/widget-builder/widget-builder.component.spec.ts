/**
 * @fileoverview Unit tests for `WidgetBuilderComponent`.
 */

import { ComponentFixture, TestBed } from '@angular/core/testing';
import { NO_ERRORS_SCHEMA, signal } from '@angular/core';
import { By } from '@angular/platform-browser';
import { MatDialogRef, MAT_DIALOG_DATA } from '@angular/material/dialog';
import { MatStepper } from '@angular/material/stepper';
import { MatTabGroup } from '@angular/material/tabs';
import { of, throwError } from 'rxjs';
import { vi } from 'vitest';
import { WidgetBuilderComponent } from './widget-builder.component';
import { LOCAL_DRAFT_WIDGET_ID } from './widget-builder.store';
import {
  AiService,
  DashboardsService,
  ExecutionService,
  TemplatesService,
  WidgetResponse,
  TemplateResponse,
} from '../../api-client';
import { DashboardStore } from '../dashboard.store';
import { readWidgetConfigBoolean, readWidgetConfigString } from '../../widget/widget-data.guards';
import {
  ProcessorCatalogService,
  SQL_NO_MODEL_OPTION,
} from '../../shared/services/processor-catalog.service';
import { SqlBuilderComponent } from '../../editors/sql-builder.component';
import { HttpConfigComponent } from '../../editors/http-config.component';
import { TextEditorComponent } from '../../editors/text-editor.component';
import { WidgetBuilderMarketplaceStepComponent } from './widget-builder-marketplace-step.component';
import { WidgetBuilderCustomSourceStepComponent } from './widget-builder-custom-source-step.component';
import { WidgetBuilderVisualizeStepComponent } from './widget-builder-visualize-step.component';

const MOCK_TEMPLATE: TemplateResponse = {
  id: 't1',
  title: 'Admissions',
  category: 'Ops',
  sql_template: 'SELECT {{param}} FROM table',
  parameters_schema: {},
};
const MOCK_DRAFT: WidgetResponse = {
  id: 'draft-1',
  dashboard_id: 'd1',
  title: 'New Widget',
  type: 'SQL',
  visualization: 'table',
  config: { query: 'SELECT 1' },
};

/**
 * Extracts the host `HTMLElement` from a component fixture using a runtime type guard.
 *
 * @param targetFixture - Component fixture under test.
 * @returns The root `HTMLElement` of the fixture.
 */
function getHostElement(targetFixture: ComponentFixture<WidgetBuilderComponent>): HTMLElement {
  const native: unknown = targetFixture.debugElement.nativeElement;
  if (!(native instanceof HTMLElement)) {
    throw new Error('Expected fixture root to wrap an HTMLElement');
  }
  return native;
}

/**
 * Finds a rendered `HTMLButtonElement` whose trimmed text matches `label`.
 *
 * @param hostEl - Root `HTMLElement` to search within.
 * @param label - Expected button text label.
 * @returns Matching `HTMLButtonElement`.
 */
function findButtonByText(hostEl: HTMLElement, label: string): HTMLButtonElement {
  const match = Array.from(hostEl.querySelectorAll('button')).find(
    (btn) => btn.textContent?.trim() === label,
  );
  if (!match) {
    throw new Error(`Button with label "${label}" not found`);
  }
  return match;
}

describe('WidgetBuilderComponent', () => {
  let component: WidgetBuilderComponent;
  let fixture: ComponentFixture<WidgetBuilderComponent>;

  let mockDashApi: {
    createWidgetApiV1DashboardsDashboardIdWidgetsPost: ReturnType<typeof vi.fn>;
    updateWidgetApiV1DashboardsWidgetsWidgetIdPut: ReturnType<typeof vi.fn>;
    deleteWidgetApiV1DashboardsWidgetsWidgetIdDelete: ReturnType<typeof vi.fn>;
  };
  let mockExecApi: {
    refreshDashboardApiV1DashboardsDashboardIdRefreshPost: ReturnType<typeof vi.fn>;
  };
  let mockAiApi: {
    executeSqlPreviewApiV1AiExecutePost: ReturnType<typeof vi.fn>;
  };
  let mockTplApi: {
    listTemplatesApiV1TemplatesGet: ReturnType<typeof vi.fn>;
  };
  let mockDialogRef: {
    close: ReturnType<typeof vi.fn>;
    getState: ReturnType<typeof vi.fn>;
  };
  let mockStore: {
    dataMap: ReturnType<typeof signal<Record<string, { columns?: string[] }>>>;
    refreshWidget: ReturnType<typeof vi.fn>;
    loadDashboard: ReturnType<typeof vi.fn>;
  };

  beforeEach(async () => {
    mockDashApi = {
      createWidgetApiV1DashboardsDashboardIdWidgetsPost: vi.fn().mockReturnValue(of(MOCK_DRAFT)),
      updateWidgetApiV1DashboardsWidgetsWidgetIdPut: vi.fn().mockReturnValue(of({})),
      deleteWidgetApiV1DashboardsWidgetsWidgetIdDelete: vi.fn().mockReturnValue(of({})),
    };
    mockExecApi = {
      refreshDashboardApiV1DashboardsDashboardIdRefreshPost: vi
        .fn()
        .mockReturnValue(of({ 'draft-1': { data: 'test' } })),
    };
    mockAiApi = {
      executeSqlPreviewApiV1AiExecutePost: vi
        .fn()
        .mockReturnValue(of({ columns: ['A', 'B'], data: [{ A: 1, B: 2 }], error: null })),
    };
    mockTplApi = {
      listTemplatesApiV1TemplatesGet: vi.fn().mockReturnValue(of([MOCK_TEMPLATE])),
    };
    mockDialogRef = { close: vi.fn(), getState: vi.fn().mockReturnValue(0) };
    mockStore = {
      dataMap: signal({ 'draft-1': { columns: ['A', 'B'] } }),
      refreshWidget: vi.fn(),
      loadDashboard: vi.fn(),
    };

    await TestBed.configureTestingModule({
      imports: [WidgetBuilderComponent],
      schemas: [NO_ERRORS_SCHEMA],
      providers: [
        { provide: DashboardsService, useValue: mockDashApi },
        { provide: ExecutionService, useValue: mockExecApi },
        { provide: AiService, useValue: mockAiApi },
        { provide: TemplatesService, useValue: mockTplApi },
        { provide: DashboardStore, useValue: mockStore },
        {
          provide: ProcessorCatalogService,
          useValue: {
            processors: signal([SQL_NO_MODEL_OPTION]),
            sqlProcessors: signal([SQL_NO_MODEL_OPTION]),
            ollamaProcessors: signal([]),
            anyLlmProcessors: signal([]),
            loadProcessors: vi.fn(),
          },
        },
        { provide: MatDialogRef, useValue: mockDialogRef },
        { provide: MAT_DIALOG_DATA, useValue: { dashboardId: 'd1' } },
      ],
    })
      .overrideComponent(SqlBuilderComponent, { set: { template: '', imports: [] } })
      .overrideComponent(HttpConfigComponent, { set: { template: '', imports: [] } })
      .overrideComponent(TextEditorComponent, { set: { template: '', imports: [] } })
      .overrideComponent(WidgetBuilderVisualizeStepComponent, {
        set: { template: '', imports: [] },
      })
      .compileComponents();

    vi.spyOn(console, 'error').mockImplementation(() => undefined);
    vi.spyOn(console, 'warn').mockImplementation(() => undefined);
    vi.spyOn(console, 'info').mockImplementation(() => undefined);
    vi.spyOn(console, 'debug').mockImplementation(() => undefined);
    vi.spyOn(console, 'log').mockImplementation(() => undefined);
    fixture = TestBed.createComponent(WidgetBuilderComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  afterEach(() => {
    fixture?.destroy();
    vi.restoreAllMocks();
  });

  it('should initialize and load templates', () => {
    expect(component).toBeTruthy();
    expect(mockTplApi.listTemplatesApiV1TemplatesGet).toHaveBeenCalled();
    expect(component.templates().length).toBe(1);
    expect(component.visualizations.some((v) => v.id === 'pie_chart')).toBe(true);
    expect(component.visualizations.some((v) => v.id === 'line_chart')).toBe(true);
  });

  it('should sync local controls with previewWidget state on value changes', () => {
    component.draftWidget.set(MOCK_DRAFT);
    component.updateTitle('Updated Title');
    component.updateSubtitle('Updated Subtitle');
    fixture.detectChanges();
    expect(component.previewWidget()?.title).toBe('Updated Title');
    expect(component.previewWidget()?.subtitle).toBe('Updated Subtitle');

    component.updateTitle('');
    component.updateSubtitle('');
    expect(component.previewWidget()?.title).toBe('New Widget');
  });

  it('should sync local controls with previewWidget and syncVizConfig for xKey/yKey', () => {
    component.draftWidget.set(MOCK_DRAFT);
    component.updateXKey('x_col');
    fixture.detectChanges();
    expect(readWidgetConfigString(component.previewWidget()?.config, 'xKey')).toBe('x_col');
    component.updateYKey('y_col');
    fixture.detectChanges();
    expect(readWidgetConfigString(component.previewWidget()?.config, 'yKey')).toBe('y_col');

    component.syncVizConfig('x_col', 'y_col');
    expect(readWidgetConfigString(component.draftWidget()?.config, 'xKey')).toBe('x_col');
    expect(readWidgetConfigString(component.draftWidget()?.config, 'yKey')).toBe('y_col');
    component.syncVizConfig('x_col', 'y_col');
    expect(readWidgetConfigString(component.draftWidget()?.config, 'xKey')).toBe('x_col');
  });

  it('syncVizConfig should do nothing if no draft widget', () => {
    component.draftWidget.set(null);
    component.syncVizConfig(null, null);
    expect(component.draftWidget()).toBeNull();
  });

  it('DestroyRef should tear down searchQuery subscription when fixture is destroyed', () => {
    vi.useFakeTimers();
    fixture.destroy();
    mockTplApi.listTemplatesApiV1TemplatesGet.mockClear();
    const input = document.createElement('input');
    input.value = 'after-destroy';
    const event = new Event('input');
    Object.defineProperty(event, 'target', { value: input });
    component.updateSearch(event);
    vi.advanceTimersByTime(300);
    vi.useRealTimers();
    expect(mockTplApi.listTemplatesApiV1TemplatesGet).not.toHaveBeenCalled();
  });

  it('updateSearch should trigger debounced searchQuery signal', () => {
    vi.useFakeTimers();
    const input = document.createElement('input');
    input.value = 'search term';
    const event = new Event('input');
    Object.defineProperty(event, 'target', { value: input });
    component.updateSearch(event);
    vi.advanceTimersByTime(300);
    vi.useRealTimers();
    expect(mockTplApi.listTemplatesApiV1TemplatesGet).toHaveBeenCalledWith(
      undefined,
      'search term',
    );
  });

  it('toggleCategory should toggle category filter and reload templates', () => {
    component.toggleCategory('Ops');
    expect(component.selectedCategory()).toBe('Ops');
    expect(mockTplApi.listTemplatesApiV1TemplatesGet).toHaveBeenCalledWith('Ops', undefined);

    component.toggleCategory('Ops');
    expect(component.selectedCategory()).toBeNull();
  });

  it('selectTemplate should set template mode and select template', () => {
    component.selectTemplate(MOCK_TEMPLATE);
    expect(component.selectedTemplate()).toEqual(MOCK_TEMPLATE);
    expect(component.activeMode()).toBe('template');
    expect(component.selectedCustomType()).toBeNull();
    expect(component.getTemplateAriaLabel(MOCK_TEMPLATE)).toBe('Select template: Admissions');
  });

  it('selectCustomType should set custom mode and select type', () => {
    component.selectCustomType('HTTP');
    expect(component.selectedCustomType()).toBe('HTTP');
    expect(component.activeMode()).toBe('custom');
    expect(component.selectedTemplate()).toBeNull();
  });

  it('parseParams should reset params and set valid to true if mode is not predefined', () => {
    component.activeMode.set('custom');
    component.templateParams.set({ a: 1 });
    component.templateFormValid.set(false);
    component.parseParams();
    expect(component.templateParams()).toEqual({});
    expect(component.templateFormValid()).toBe(true);
  });

  it('parseParams should do nothing if mode is predefined', () => {
    component.activeMode.set('template');
    component.templateParams.set({ a: 1 });
    component.templateFormValid.set(false);
    component.parseParams();
    expect(component.templateParams()).toEqual({ a: 1 });
    expect(component.templateFormValid()).toBe(false);
  });

  it('renderPreview should do nothing if no template selected', () => {
    component.selectedTemplate.set(null);
    component.renderPreview();
    expect(component.finalSql()).toBe('');
  });

  it('renderPreview should replace params in sql template and call single-query preview execution', () => {
    component.selectedTemplate.set(MOCK_TEMPLATE);
    component.templateParams.set({ param: '123' });
    component.draftWidget.set(MOCK_DRAFT);
    component.renderPreview();
    expect(component.finalSql()).toBe('SELECT 123 FROM table');
    expect(mockAiApi.executeSqlPreviewApiV1AiExecutePost).toHaveBeenCalledWith({
      sql: 'SELECT 123 FROM table',
    });
  });

  it('executeDraft should handle execution error', () => {
    component.selectedTemplate.set(MOCK_TEMPLATE);
    component.templateParams.set({ param: '123' });
    component.draftWidget.set(MOCK_DRAFT);
    mockAiApi.executeSqlPreviewApiV1AiExecutePost.mockReturnValue(
      throwError(() => new Error('error')),
    );
    component.renderPreview();
    expect(component.isBusy()).toBe(false);
  });

  it('handleFormChange should update templateParams', () => {
    component.handleFormChange({ key: 'val' });
    expect(component.templateParams()).toEqual({ key: 'val' });
  });

  it('handleStatusChange should update templateFormValid', () => {
    component.handleStatusChange('VALID');
    expect(component.templateFormValid()).toBe(true);
    component.handleStatusChange('INVALID');
    expect(component.templateFormValid()).toBe(false);
  });

  it('initializeDraft should keep draft in client memory across template, SQL, HTTP, and TEXT modes', () => {
    const mockStepper: Pick<MatStepper, 'next'> = { next: vi.fn() };
    component.activeMode.set('template');
    component.selectedTemplate.set(MOCK_TEMPLATE);
    component.initializeDraft(mockStepper);
    expect(mockDashApi.createWidgetApiV1DashboardsDashboardIdWidgetsPost).not.toHaveBeenCalled();
    expect(component.draftWidget()).toEqual(
      expect.objectContaining({
        id: LOCAL_DRAFT_WIDGET_ID,
        title: 'Admissions',
        type: 'SQL',
        config: { query: 'SELECT {{param}} FROM table' },
      }),
    );
    expect(mockStepper.next).toHaveBeenCalled();

    component.activeMode.set('custom');
    component.selectedTemplate.set(null);
    component.selectedCustomType.set('SQL');
    component.initializeDraft();
    expect(component.draftWidget()?.config).toEqual({
      query: 'SELECT * FROM hospital_data LIMIT 5',
    });

    component.selectedCustomType.set('HTTP');
    component.initializeDraft();
    expect(component.draftWidget()?.visualization).toBe('metric');

    component.selectedCustomType.set('TEXT');
    component.initializeDraft();
    expect(component.draftWidget()?.visualization).toBe('markdown');
  });

  it('runTemplateQuery should do nothing if no draft or template', () => {
    const mockStepper: Pick<MatStepper, 'next'> = { next: vi.fn() };
    component.draftWidget.set(null);
    component.runTemplateQuery(mockStepper);
    expect(mockAiApi.executeSqlPreviewApiV1AiExecutePost).not.toHaveBeenCalled();
  });

  it('runTemplateQuery should compile sql, execute single-query preview and call stepper next', () => {
    const mockStepper: Pick<MatStepper, 'next'> = { next: vi.fn() };
    component.draftWidget.set(MOCK_DRAFT);
    component.selectedTemplate.set(MOCK_TEMPLATE);
    component.templateParams.set({ param: '123' });
    component.runTemplateQuery(mockStepper);
    expect(mockAiApi.executeSqlPreviewApiV1AiExecutePost).toHaveBeenCalledWith({
      sql: 'SELECT 123 FROM table',
    });
    expect(mockStepper.next).toHaveBeenCalled();
  });

  it('runTemplateQuery should handle error', () => {
    const mockStepper: Pick<MatStepper, 'next'> = { next: vi.fn() };
    component.draftWidget.set(MOCK_DRAFT);
    component.selectedTemplate.set(MOCK_TEMPLATE);
    component.templateParams.set({ param: '123' });
    mockAiApi.executeSqlPreviewApiV1AiExecutePost.mockReturnValue(
      throwError(() => new Error('err')),
    );
    component.runTemplateQuery(mockStepper);
    expect(component.isBusy()).toBe(false);
  });

  it('validateDataPresence should refresh widget and call next', () => {
    const mockStepper: Pick<MatStepper, 'next'> = { next: vi.fn() };
    component.draftWidget.set(MOCK_DRAFT);
    component.validateDataPresence(mockStepper);
    expect(mockStore.refreshWidget).toHaveBeenCalledWith('draft-1');
    expect(mockStepper.next).toHaveBeenCalled();
  });

  it('validateDataPresence should only call next if no draft', () => {
    const mockStepper: Pick<MatStepper, 'next'> = { next: vi.fn() };
    component.draftWidget.set(null);
    component.validateDataPresence(mockStepper);
    expect(mockStore.refreshWidget).not.toHaveBeenCalled();
    expect(mockStepper.next).toHaveBeenCalled();
  });

  it('onSqlChange, onConfigChange, onContentChange, and updateVizType update draftWidget', () => {
    component.draftWidget.set(MOCK_DRAFT);
    expect(component.draftSqlQuery()).toBe('SELECT 1');
    expect(component.draftTextContent()).toBe('');

    component.onSqlChange('SELECT 2');
    expect(readWidgetConfigString(component.draftWidget()?.config, 'query')).toBe('SELECT 2');
    expect(component.draftSqlQuery()).toBe('SELECT 2');

    component.onConfigChange({ url: 'http://test' });
    expect(readWidgetConfigString(component.draftWidget()?.config, 'url')).toBe('http://test');

    component.onContentChange('content');
    expect(readWidgetConfigString(component.draftWidget()?.config, 'content')).toBe('content');
    expect(component.draftTextContent()).toBe('content');

    component.updateVizType('bar_chart');
    expect(component.draftWidget()?.visualization).toBe('bar_chart');

    component.draftWidget.set(null);
    expect(component.draftSqlQuery()).toBe('');
    expect(component.draftTextContent()).toBe('');
    component.onSqlChange('SELECT 2');
    component.onConfigChange({ url: 'http://test' });
    component.onContentChange('content');
    component.updateVizType('bar_chart');
    expect(component.draftWidget()).toBeNull();
  });

  it('saveWidget creates new widget for local draft or updates existing server widget and closes dialog', () => {
    component.draftWidget.set(null);
    component.saveWidget();
    component.saveAndClose();
    expect(mockDashApi.updateWidgetApiV1DashboardsWidgetsWidgetIdPut).not.toHaveBeenCalled();

    // Persisting in-memory draft calls createWidget
    component.selectCustomType('SQL');
    component.initializeDraft();
    component.updateTitle('New Local Widget');
    component.saveWidget();
    expect(mockDashApi.createWidgetApiV1DashboardsDashboardIdWidgetsPost).toHaveBeenCalledWith(
      'd1',
      expect.objectContaining({
        title: 'New Local Widget',
        type: 'SQL',
      }),
    );

    // Persisting existing server widget calls updateWidget
    component.draftWidget.set(MOCK_DRAFT);
    component.updateTitle('New Title');
    fixture.detectChanges();
    component.saveWidget();
    expect(mockDashApi.updateWidgetApiV1DashboardsWidgetsWidgetIdPut).toHaveBeenCalledWith(
      'draft-1',
      {
        title: 'New Title',
        visualization: 'table',
        config: { query: 'SELECT 1', xKey: null, yKey: null },
      },
    );
    expect(component.draftWidget()).toBeNull();
    expect(mockDialogRef.close).toHaveBeenCalledWith(true);
  });

  it('saveWidget should handle error', () => {
    const consoleSpy = vi.spyOn(console, 'error').mockImplementation(() => undefined);
    const saveError = new Error('err');
    component.draftWidget.set(MOCK_DRAFT);
    mockDashApi.updateWidgetApiV1DashboardsWidgetsWidgetIdPut.mockReturnValue(
      throwError(() => saveError),
    );
    component.saveWidget();
    expect(consoleSpy).toHaveBeenCalledWith('Failed to save widget', saveError);
    consoleSpy.mockRestore();
  });

  it('cancel should close dialog without deleting local draft, and delete server draft if present', () => {
    component.selectCustomType('SQL');
    component.initializeDraft();
    component.cancel();
    expect(mockDashApi.deleteWidgetApiV1DashboardsWidgetsWidgetIdDelete).not.toHaveBeenCalled();
    expect(mockDialogRef.close).toHaveBeenCalledWith(false);

    component.draftWidget.set(MOCK_DRAFT);
    component.cancel();
    expect(mockDashApi.deleteWidgetApiV1DashboardsWidgetsWidgetIdDelete).toHaveBeenCalledWith(
      'draft-1',
    );

    Object.defineProperty(document, 'activeElement', { value: null, configurable: true });
    const f2 = TestBed.createComponent(WidgetBuilderComponent);
    f2.componentInstance.restoreTriggerFocus();
    Reflect.deleteProperty(document, 'activeElement');
  });

  it('asTableData should return normalized table data object or default', () => {
    expect(component.asTableData(null)).toEqual({ columns: [], data: [] });
    component.executionResult.set({ columns: ['c1'], data: [{ c1: 42 }] });
    expect(component.previewTableData()).toEqual({ columns: ['c1'], data: [{ c1: 42 }] });
    expect(component.asTableData({ columns: ['a'], data: [{ a: 1 }] })).toEqual({
      columns: ['a'],
      data: [{ a: 1 }],
    });
    expect(component.asTableData({})).toEqual({ columns: [], data: [] });
  });

  it('should compute showAxesConfig, isPie, availableColumns, and dataConfigured branches', () => {
    component.draftWidget.set(null);
    component.selectedTemplate.set(null);
    component.executionResult.set(null);
    expect(component.paramsSchema()).toEqual({});
    expect(component.currentType()).toBe('SQL');
    expect(component.showAxesConfig()).toBe(false);
    expect(component.availableColumns()).toEqual([]);

    component.selectedTemplate.set({
      ...MOCK_TEMPLATE,
      parameters_schema: { type: 'object' },
    });
    expect(component.paramsSchema()).toEqual({ type: 'object' });

    component.draftWidget.set({ ...MOCK_DRAFT, type: 'TEXT', visualization: 'markdown' });
    expect(component.currentType()).toBe('TEXT');
    expect(component.showAxesConfig()).toBe(false);

    component.draftWidget.set({ ...MOCK_DRAFT, type: 'SQL', visualization: 'pie_chart' });
    expect(component.showAxesConfig()).toBe(true);
    expect(component.isPie()).toBe(true);
    expect(component.availableColumns()).toEqual(['A', 'B']);

    mockStore.dataMap.set({});
    expect(component.availableColumns()).toEqual([]);

    component.activeMode.set('template');
    component.templateFormValid.set(false);
    expect(component.dataConfigured()).toBe(false);
    component.activeMode.set('custom');
    expect(component.dataConfigured()).toBe(true);
  });

  it('should update natural text and processor settings in previewWidget', () => {
    component.draftWidget.set({
      id: 'w-nl',
      dashboard_id: 'd1',
      title: 'Draft',
      type: 'SQL',
      visualization: 'table',
      config: { query: 'SELECT 1' },
    });
    component.updateAllowNaturalText(true);
    component.updateProcessor('ollama:llama3');
    component.updateNaturalTextPrompt('  Count patients  ');
    component.updatePlaceholderText('  Enter question  ');

    const preview = component.previewWidget();
    expect(readWidgetConfigBoolean(preview?.config, 'allow_natural_text')).toBe(true);
    expect(readWidgetConfigString(preview?.config, 'processor')).toBe('ollama:llama3');
    expect(readWidgetConfigString(preview?.config, 'natural_text_prompt')).toBe('Count patients');
    expect(readWidgetConfigString(preview?.config, 'placeholder_text')).toBe('Enter question');

    component.updateNaturalTextPrompt('   ');
    component.updatePlaceholderText('');
    const previewEmpty = component.previewWidget();
    expect(readWidgetConfigString(previewEmpty?.config, 'natural_text_prompt')).toBeUndefined();
    expect(readWidgetConfigString(previewEmpty?.config, 'placeholder_text')).toBeUndefined();

    component.onSearchQueryChange('icu');
    component.onSelectedCategoryChange('Operational');
    expect(component.selectedCategory()).toBe('Operational');

    component.onSelectedVisualizationChange(undefined);
    component.onSelectedVisualizationChange('bar_chart');
    expect(component.draftWidget()?.visualization).toBe('bar_chart');

    fixture.debugElement.triggerEventHandler(
      'keydown.escape',
      new KeyboardEvent('keydown', { key: 'Escape' }),
    );
    expect(mockDialogRef.close).toHaveBeenCalled();
  });

  it('should handle close, cancel, marketplace, and custom source tab events', async () => {
    const hostEl = getHostElement(fixture);

    const closeBtn = Array.from(hostEl.querySelectorAll('button')).find(
      (btn) => btn.getAttribute('aria-label') === 'Close widget builder dialog',
    );
    expect(closeBtn).toBeDefined();
    closeBtn?.click();
    expect(mockDialogRef.close).toHaveBeenCalledWith(false);

    mockDialogRef.close.mockClear();

    const cancelBtn = findButtonByText(hostEl, 'Cancel');
    cancelBtn.click();
    expect(mockDialogRef.close).toHaveBeenCalledWith(false);

    const marketplaceDe = fixture.debugElement.query(
      By.directive(WidgetBuilderMarketplaceStepComponent),
    );
    expect(marketplaceDe).not.toBeNull();
    marketplaceDe.triggerEventHandler('selectedCategoryChange', 'Ops');
    expect(component.selectedCategory()).toBe('Ops');
    marketplaceDe.triggerEventHandler('searchQueryChange', 'beds');
    expect(component.searchQuery()).toBe('beds');
    marketplaceDe.triggerEventHandler('templateSelect', MOCK_TEMPLATE);
    fixture.detectChanges();
    expect(component.selectedTemplate()).toEqual(MOCK_TEMPLATE);
    expect(component.selectedTemplateId()).toBe('t1');

    const tabGroupDe = fixture.debugElement.query(By.directive(MatTabGroup));
    expect(tabGroupDe).not.toBeNull();
    tabGroupDe.triggerEventHandler('selectedIndexChange', 1);
    fixture.detectChanges();
    await fixture.whenStable();
    fixture.detectChanges();
    expect(component.selectedTab()).toBe(1);

    const customSourceDe = fixture.debugElement.query(
      By.directive(WidgetBuilderCustomSourceStepComponent),
    );
    expect(customSourceDe).not.toBeNull();
    customSourceDe.triggerEventHandler('selectedCustomTypeChange', 'HTTP');
    fixture.detectChanges();
    expect(component.selectedCustomType()).toBe('HTTP');

    customSourceDe.triggerEventHandler('customTypeSelect', 'SQL');
    fixture.detectChanges();
    expect(component.selectedCustomType()).toBe('SQL');
    expect(component.activeMode()).toBe('custom');
  });

  it('should render busy spinners, SQL/HTTP/TEXT editors, and Step 2 footer actions', () => {
    const hostEl = getHostElement(fixture);
    const stepperDe = fixture.debugElement.query(By.directive(MatStepper));
    const stepper = stepperDe.injector.get(MatStepper);

    // Step 1 busy spinner
    component.selectTemplate(MOCK_TEMPLATE);
    component.isBusy.set(true);
    fixture.detectChanges();
    expect(
      hostEl.querySelector('mat-spinner[aria-label="Initializing widget draft"]'),
    ).not.toBeNull();

    component.isBusy.set(false);
    fixture.detectChanges();
    expect(hostEl.querySelector('mat-spinner[aria-label="Initializing widget draft"]')).toBeNull();

    // Step 1 Next: Configure -> advances to Step 2
    const nextConfigureBtn = findButtonByText(hostEl, 'Next: Configure');
    expect(nextConfigureBtn.disabled).toBe(false);
    nextConfigureBtn.click();
    fixture.detectChanges();
    expect(stepper.selectedIndex).toBe(1);

    // Step 2 SQL editor and sqlChange handler
    const sqlBuilderDe = fixture.debugElement.query(By.directive(SqlBuilderComponent));
    expect(sqlBuilderDe).not.toBeNull();
    sqlBuilderDe.triggerEventHandler('sqlChange', 'SELECT 99 AS total');
    fixture.detectChanges();
    expect(component.draftSqlQuery()).toBe('SELECT 99 AS total');

    // Step 2 Run & Preview disabled/busy spinner states
    component.templateFormValid.set(false);
    fixture.detectChanges();
    const runPreviewBtn = findButtonByText(hostEl, 'Run & Preview');
    expect(runPreviewBtn.disabled).toBe(true);

    component.templateFormValid.set(true);
    component.isBusy.set(true);
    fixture.detectChanges();
    expect(
      hostEl.querySelector('mat-spinner[aria-label="Running template preview query"]'),
    ).not.toBeNull();

    component.isBusy.set(false);
    component.templateParams.set({ param: '777' });
    fixture.detectChanges();
    expect(
      hostEl.querySelector('mat-spinner[aria-label="Running template preview query"]'),
    ).toBeNull();
    expect(runPreviewBtn.disabled).toBe(false);

    // Click Run & Preview -> advances to Step 3
    runPreviewBtn.click();
    fixture.detectChanges();
    expect(mockAiApi.executeSqlPreviewApiV1AiExecutePost).toHaveBeenCalledWith({
      sql: 'SELECT 777 FROM table',
    });
    expect(stepper.selectedIndex).toBe(2);

    // Step 3 busy spinner
    component.updateTitle('Busy Save Check');
    component.isBusy.set(true);
    fixture.detectChanges();
    expect(hostEl.querySelector('mat-spinner[aria-label="Saving widget"]')).not.toBeNull();

    component.isBusy.set(false);
    fixture.detectChanges();
    expect(hostEl.querySelector('mat-spinner[aria-label="Saving widget"]')).toBeNull();

    // Click Step 3 Back -> Step 2, then Step 2 Back -> Step 1
    const findStep3Back = (): HTMLButtonElement | undefined =>
      Array.from(hostEl.querySelectorAll('button')).find(
        (btn) => btn.textContent?.trim() === 'Back' && btn.closest('.fixed-bottom') !== null,
      );
    const findStep2Back = (): HTMLButtonElement | undefined =>
      Array.from(hostEl.querySelectorAll('button')).find(
        (btn) => btn.textContent?.trim() === 'Back' && btn.closest('.fixed-bottom') === null,
      );

    expect(findStep3Back()).toBeDefined();
    findStep3Back()?.click();
    fixture.detectChanges();
    expect(stepper.selectedIndex).toBe(1);

    expect(findStep2Back()).toBeDefined();
    findStep2Back()?.click();
    fixture.detectChanges();
    expect(stepper.selectedIndex).toBe(0);

    // Custom HTTP mode -> Step 2 HTTP editor + configChange + Next: Visualize
    component.selectCustomType('HTTP');
    fixture.detectChanges();
    nextConfigureBtn.click();
    fixture.detectChanges();
    expect(stepper.selectedIndex).toBe(1);

    const httpConfigDe = fixture.debugElement.query(By.directive(HttpConfigComponent));
    expect(httpConfigDe).not.toBeNull();
    httpConfigDe.injector.get(HttpConfigComponent).config.set({
      url: 'https://api.hospital.org/beds',
    });
    fixture.detectChanges();
    expect(readWidgetConfigString(component.draftWidget()?.config, 'url')).toBe(
      'https://api.hospital.org/beds',
    );

    const nextVisualizeBtn = findButtonByText(hostEl, 'Next: Visualize');
    nextVisualizeBtn.click();
    fixture.detectChanges();
    expect(stepper.selectedIndex).toBe(2);

    // Return to Step 1 -> Custom TEXT mode -> Step 2 TEXT editor + contentChange + Save & Finish
    findStep3Back()?.click();
    fixture.detectChanges();
    findStep2Back()?.click();
    fixture.detectChanges();
    expect(stepper.selectedIndex).toBe(0);

    component.selectCustomType('TEXT');
    fixture.detectChanges();
    nextConfigureBtn.click();
    fixture.detectChanges();
    expect(stepper.selectedIndex).toBe(1);

    const textEditorDe = fixture.debugElement.query(By.directive(TextEditorComponent));
    expect(textEditorDe).not.toBeNull();
    textEditorDe.injector.get(TextEditorComponent).content.set('### ICU Handoff');
    fixture.detectChanges();
    expect(component.draftTextContent()).toBe('### ICU Handoff');

    const saveFinishBtn = findButtonByText(hostEl, 'Save & Finish');
    saveFinishBtn.click();
    fixture.detectChanges();
    expect(mockDashApi.createWidgetApiV1DashboardsDashboardIdWidgetsPost).toHaveBeenCalledTimes(1);
    expect(mockDialogRef.close).toHaveBeenCalledWith(true);
  });

  it('should trigger visualize step handlers and click btn-save-widget', () => {
    const hostEl = getHostElement(fixture);
    const stepperDe = fixture.debugElement.query(By.directive(MatStepper));
    const stepper = stepperDe.injector.get(MatStepper);

    component.selectCustomType('SQL');
    fixture.detectChanges();
    findButtonByText(hostEl, 'Next: Configure').click();
    fixture.detectChanges();
    findButtonByText(hostEl, 'Next: Visualize').click();
    fixture.detectChanges();
    expect(stepper.selectedIndex).toBe(2);

    const saveBtn = Array.from(hostEl.querySelectorAll('button')).find(
      (btn) => btn.getAttribute('data-testid') === 'btn-save-widget',
    );
    expect(saveBtn).toBeDefined();

    const vizStepDe = fixture.debugElement.query(By.directive(WidgetBuilderVisualizeStepComponent));
    expect(vizStepDe).not.toBeNull();

    // Invalid form branch (empty title)
    vizStepDe.triggerEventHandler('titleChange', '');
    fixture.detectChanges();
    expect(saveBtn?.disabled).toBe(true);

    // Two-way Change handlers
    vizStepDe.triggerEventHandler('allowNaturalTextChange', true);
    expect(component.allowNaturalText()).toBe(true);

    vizStepDe.triggerEventHandler('selectedProcessorChange', 'ollama:medgemma');
    expect(component.selectedProcessor()).toBe('ollama:medgemma');

    vizStepDe.triggerEventHandler('naturalTextPromptChange', 'Count ICU transfers');
    expect(component.naturalTextPrompt()).toBe('Count ICU transfers');

    vizStepDe.triggerEventHandler('placeholderTextChange', 'Ask a clinical question');
    expect(component.placeholderText()).toBe('Ask a clinical question');

    // Output handlers
    vizStepDe.triggerEventHandler('titleChange', 'ICU Transfers');
    expect(component.vizFormModel().title).toBe('ICU Transfers');

    vizStepDe.triggerEventHandler('subtitleChange', 'Past 7 days');
    expect(component.vizFormModel().subtitle).toBe('Past 7 days');

    vizStepDe.triggerEventHandler('xKeyChange', 'A');
    expect(component.vizFormModel().xKey).toBe('A');

    vizStepDe.triggerEventHandler('yKeyChange', 'B');
    expect(component.vizFormModel().yKey).toBe('B');

    // Incompatible SQL-to-visualization branch on [disabled]
    vizStepDe.triggerEventHandler('selectedVisualizationChange', 'pie_chart');
    expect(component.draftWidget()?.visualization).toBe('pie_chart');
    component.onSqlChange('SELECT COUNT(*) FROM hospital_data');
    component.executionResult.set({ columns: ['count'], data: [{ count: 5 }] });
    fixture.detectChanges();

    // Compatible visualization and click [data-testid="btn-save-widget"]
    vizStepDe.triggerEventHandler('selectedVisualizationChange', 'table');
    component.onSqlChange('SELECT A, B FROM hospital_data');
    component.executionResult.set({ columns: ['A', 'B'], data: [{ A: 'ICU', B: 5 }] });
    fixture.detectChanges();

    expect(saveBtn?.disabled).toBe(false);
    saveBtn?.click();
    fixture.detectChanges();

    expect(mockDashApi.createWidgetApiV1DashboardsDashboardIdWidgetsPost).toHaveBeenCalledTimes(1);
    expect(mockDialogRef.close).toHaveBeenCalledWith(true);
  });
});
