/**
 * @fileoverview Unit tests for WidgetEditorDialog.
 */

import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideHttpClient, withXhr } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { signal, WritableSignal } from '@angular/core';
import { WidgetEditorDialog, WidgetEditorData } from './widget-editor.dialog';
import { WidgetResponse, DashboardsService, DashboardResponse } from '../api-client';
import { MAT_DIALOG_DATA, MatDialogRef } from '@angular/material/dialog';
import { By } from '@angular/platform-browser';
import { SqlBuilderComponent } from '../editors/sql-builder.component';
import { HttpConfigComponent } from '../editors/http-config.component';
import { DashboardStore } from './dashboard.store';
import {
  ProcessorCatalogService,
  SQL_NO_MODEL_OPTION,
} from '../shared/services/processor-catalog.service';
import { of, throwError } from 'rxjs';
import { vi } from 'vitest';

/**
 * Mock representation of a processor model option for catalog signal tests.
 */
interface MockProcessorOption {
  /** Unique processor identifier. */
  id: string;
  /** Display label shown in select options. */
  name: string;
  /** Backing model provider key. */
  provider: string;
  /** Whether the processor executes locally. */
  isLocal: boolean;
  /** Grouping category for optgroup rendering. */
  category: string;
}

/**
 * Mock representation of ProcessorCatalogService used in WidgetEditorDialog tests.
 */
interface MockProcessorCatalog {
  /** All available processors signal. */
  processors: WritableSignal<(typeof SQL_NO_MODEL_OPTION)[]>;
  /** Direct SQL processor options signal. */
  sqlProcessors: WritableSignal<(typeof SQL_NO_MODEL_OPTION)[]>;
  /** Local Ollama processor options signal. */
  ollamaProcessors: WritableSignal<MockProcessorOption[]>;
  /** Configured any-llm processor options signal. */
  anyLlmProcessors: WritableSignal<MockProcessorOption[]>;
  /** Spy for loading processors on dialog initialization. */
  loadProcessors: ReturnType<typeof vi.fn>;
}

describe('WidgetEditorDialog', () => {
  let component: WidgetEditorDialog;
  let fixture: ComponentFixture<WidgetEditorDialog>;
  let mockDialogRef: { close: ReturnType<typeof vi.fn> };
  let mockDashApi: {
    getDashboardApiV1DashboardsDashboardIdGet: ReturnType<typeof vi.fn>;
    updateWidgetApiV1DashboardsWidgetsWidgetIdPut: ReturnType<typeof vi.fn>;
  };
  let mockStore: {
    loadDashboard: ReturnType<typeof vi.fn>;
    dataMap: ReturnType<
      typeof signal<Record<string, { columns?: string[]; data?: Record<string, unknown>[] }>>
    >;
  };
  let mockProcessorCatalog: MockProcessorCatalog;

  const makeSqlWidget = (): WidgetResponse => ({
    id: 'w1',
    dashboard_id: 'd1',
    title: 'SQL',
    type: 'SQL',
    visualization: 'bar_chart',
    config: { query: 'SELECT 1', xKey: 'x', yKey: 'y' },
  });
  let sqlWidget: WidgetResponse;
  let mockData: WidgetEditorData;

  beforeEach(async () => {
    sqlWidget = makeSqlWidget();
    mockData = { dashboardId: 'd1', widget: sqlWidget };
    mockDialogRef = { close: vi.fn() };
    mockDashApi = {
      getDashboardApiV1DashboardsDashboardIdGet: vi.fn(),
      updateWidgetApiV1DashboardsWidgetsWidgetIdPut: vi.fn().mockReturnValue(of({})),
    };
    mockStore = {
      loadDashboard: vi.fn(),
      dataMap: signal<Record<string, { columns?: string[]; data?: Record<string, unknown>[] }>>({
        w1: { columns: ['x', 'y'] },
      }),
    };
    mockProcessorCatalog = {
      processors: signal([SQL_NO_MODEL_OPTION]),
      sqlProcessors: signal([SQL_NO_MODEL_OPTION]),
      ollamaProcessors: signal([
        {
          id: 'ollama:llama3',
          name: 'Llama 3',
          provider: 'ollama',
          isLocal: true,
          category: 'OLLAMA',
        },
      ]),
      anyLlmProcessors: signal([
        {
          id: 'openai:gpt-4o',
          name: 'GPT-4o',
          provider: 'openai',
          isLocal: false,
          category: 'ANY_LLM',
        },
      ]),
      loadProcessors: vi.fn(),
    };

    await TestBed.configureTestingModule({
      imports: [WidgetEditorDialog],
      providers: [
        { provide: MAT_DIALOG_DATA, useValue: mockData },
        { provide: MatDialogRef, useValue: mockDialogRef },
        { provide: DashboardsService, useValue: mockDashApi },
        { provide: DashboardStore, useValue: mockStore },
        {
          provide: ProcessorCatalogService,
          useValue: mockProcessorCatalog,
        },
        provideHttpClient(withXhr()),
        provideHttpClientTesting(),
      ],
    })
      .overrideComponent(SqlBuilderComponent, {
        set: { template: '<div data-testid="mock-sql-builder"></div>', imports: [] },
      })
      .overrideComponent(HttpConfigComponent, {
        set: { template: '<div data-testid="mock-http-config"></div>', imports: [] },
      })
      .compileComponents();

    fixture = TestBed.createComponent(WidgetEditorDialog);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create and render SQL editor', () => {
    const sqlBuilder = fixture.debugElement.query(By.css('[data-testid="mock-sql-builder"]'));
    expect(sqlBuilder).toBeTruthy();
    expect(component.initialSql()).toBe('SELECT 1');
  });

  it('should render HTTP editor for HTTP widgets', () => {
    component.data.widget = { ...sqlWidget, type: 'HTTP' };
    fixture.detectChanges();

    const httpBuilder = fixture.debugElement.query(By.css('[data-testid="mock-http-config"]'));
    expect(httpBuilder).toBeTruthy();
  });

  it('should hide visualization selector and body editors for TEXT widgets', () => {
    component.data.widget = { ...sqlWidget, type: 'TEXT', visualization: 'markdown' };
    fixture.detectChanges();

    expect(fixture.debugElement.query(By.css('[data-testid="editor-viz-type-select"]'))).toBeNull();
    expect(fixture.debugElement.query(By.css('[data-testid="mock-sql-builder"]'))).toBeNull();
    expect(fixture.debugElement.query(By.css('[data-testid="mock-http-config"]'))).toBeNull();
    expect(
      fixture.debugElement.query(By.css('[data-testid="natural-text-settings-panel"]')),
    ).toBeNull();
  });

  it('should render SQL processor select when Ollama and any-llm processor lists are empty', () => {
    mockProcessorCatalog.ollamaProcessors.set([]);
    mockProcessorCatalog.anyLlmProcessors.set([]);
    fixture.detectChanges();

    expect(component.processorCatalog.ollamaProcessors()).toEqual([]);
    expect(component.processorCatalog.anyLlmProcessors()).toEqual([]);
    expect(
      fixture.debugElement.query(By.css('[data-testid="editor-select-processor"]')),
    ).toBeTruthy();
  });

  it('should handle visualization, processor, natural text, close, and save button template events', () => {
    const saveSpy = vi.spyOn(component, 'saveSettings').mockImplementation(() => undefined);

    const closeBtn = fixture.debugElement.query(By.css('button[mat-dialog-close]'));
    expect(closeBtn).toBeTruthy();
    closeBtn.triggerEventHandler('click', new MouseEvent('click'));
    expect(mockDialogRef.close).toHaveBeenCalled();

    const vizSelect = fixture.debugElement.query(By.css('[data-testid="editor-viz-type-select"]'));
    vizSelect.triggerEventHandler('selectionChange', { value: 'table' });
    fixture.detectChanges();
    expect(component.effectiveVisualization()).toBe('table');
    expect(component.supportsMapping()).toBe(false);

    const nlToggle = fixture.debugElement.query(
      By.css('[data-testid="editor-toggle-natural-text"]'),
    );
    nlToggle.triggerEventHandler('change', { checked: true });
    fixture.detectChanges();
    expect(component.allowNaturalText()).toBe(true);
    expect(
      fixture.debugElement.query(By.css('[data-testid="editor-input-natural-prompt"]')),
    ).toBeTruthy();

    const procSelect = fixture.debugElement.query(
      By.css('[data-testid="editor-select-processor"]'),
    );
    procSelect.triggerEventHandler('selectionChange', { value: 'ollama:llama3' });
    fixture.detectChanges();
    expect(component.processor()).toBe('ollama:llama3');

    component.isSaving.set(true);
    fixture.detectChanges();
    const saveMetadataBtn = fixture.debugElement.query(By.css('[data-testid="btn-save-metadata"]'));
    expect((saveMetadataBtn.nativeElement as HTMLButtonElement).disabled).toBe(true);
    component.isSaving.set(false);
    fixture.detectChanges();

    saveMetadataBtn.triggerEventHandler('click', null);
    expect(saveSpy).toHaveBeenCalledTimes(1);

    const saveProcessorBtn = fixture.debugElement.query(
      By.css('[data-testid="btn-save-processor-settings"]'),
    );
    expect(saveProcessorBtn).toBeTruthy();
    saveProcessorBtn.triggerEventHandler('click', null);
    expect(saveSpy).toHaveBeenCalledTimes(2);
  });

  it('should initialize xKey/yKey from config', () => {
    expect(component.xKey()).toBe('x');
    expect(component.yKey()).toBe('y');
  });

  it('should default xKey/yKey to null when config keys are absent', () => {
    const emptyConfigWidget: WidgetResponse = { ...sqlWidget, config: {} };
    TestBed.resetTestingModule();
    TestBed.configureTestingModule({
      providers: [
        { provide: MAT_DIALOG_DATA, useValue: { dashboardId: 'd1', widget: emptyConfigWidget } },
        { provide: MatDialogRef, useValue: mockDialogRef },
        { provide: DashboardsService, useValue: mockDashApi },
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
      ],
    });

    const inst = TestBed.runInInjectionContext(() => new WidgetEditorDialog());

    expect(inst.xKey()).toBeNull();
    expect(inst.yKey()).toBeNull();
    expect(inst.allowNaturalText()).toBe(false);
    expect(inst.processor()).toBe('SQL');
    expect(inst.naturalTextPrompt()).toBe('');
    expect(inst.placeholderText()).toBe('');
  });

  it('should compute mapping helpers and columns', () => {
    expect(component.supportsMapping()).toBe(true);
    expect(component.isPie()).toBe(false);
    expect(component.columns()).toEqual(['x', 'y']);

    mockStore.dataMap.set({});
    fixture.detectChanges();
    expect(component.columns()).toEqual([]);
  });

  it('should detect pie visualization and allow updating visualization type', () => {
    component.data.widget.visualization = 'pie';
    fixture.detectChanges();
    expect(component.isPie()).toBe(true);

    component.updateVisualization('   ');
    expect(component.selectedVisualization()).toBeNull();

    component.updateVisualization('heatmap');
    component.xKey.set(null);
    component.yKey.set(null);
    mockStore.dataMap.set({ w1: { columns: ['only_one_col'], data: [{ only_one_col: 1 }] } });
    fixture.detectChanges();
    expect(component.effectiveVisualization()).toBe('heatmap');
    expect(component.supportsMapping()).toBe(true);
    expect(component.isPie()).toBe(false);
    expect(component.vizCompatibility().compatible).toBe(false);
    expect(
      fixture.debugElement.query(By.css('[data-testid="editor-viz-validation-error"]')),
    ).toBeTruthy();

    // Persist chosen visualization in saveSettings
    mockStore.dataMap.set({
      w1: { columns: ['svc', 'hr', 'load'], data: [{ svc: 'ICU', hr: 1, load: 10 }] },
    });
    const freshDash: DashboardResponse = {
      id: 'd1',
      name: 'Dash',
      owner_id: 'u1',
      widgets: [{ ...sqlWidget, config: { query: 'SELECT 1' } }],
    };
    mockDashApi.getDashboardApiV1DashboardsDashboardIdGet.mockReturnValue(of(freshDash));
    component.saveSettings();
    expect(mockDashApi.updateWidgetApiV1DashboardsWidgetsWidgetIdPut).toHaveBeenCalledWith(
      'w1',
      expect.objectContaining({ visualization: 'heatmap' }),
    );
  });

  it('should fallback initialSql when query missing', () => {
    const noQueryWidget: WidgetResponse = { ...sqlWidget, config: {} };
    TestBed.resetTestingModule();
    TestBed.configureTestingModule({
      providers: [
        { provide: MAT_DIALOG_DATA, useValue: { dashboardId: 'd1', widget: noQueryWidget } },
        { provide: MatDialogRef, useValue: mockDialogRef },
        { provide: DashboardsService, useValue: mockDashApi },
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
      ],
    });

    const inst = TestBed.runInInjectionContext(() => new WidgetEditorDialog());

    expect(inst.initialSql()).toBe('');
  });

  it('should report mapping unsupported for table', () => {
    component.data.widget.visualization = 'table';
    fixture.detectChanges();
    expect(component.supportsMapping()).toBe(false);
  });

  it('should report mapping unsupported when visualization is empty string', () => {
    component.data.widget.visualization = '';
    fixture.detectChanges();
    expect(component.supportsMapping()).toBe(false);
  });

  it('should reload dashboard on editor save', () => {
    component.handleEditorSave();
    expect(mockStore.loadDashboard).toHaveBeenCalledWith('d1');
  });

  it('should save settings and close dialog', () => {
    const freshDash: DashboardResponse = {
      id: 'd1',
      name: 'Dash',
      owner_id: 'u1',
      widgets: [{ ...sqlWidget, config: { query: 'SELECT 2' } }],
    };
    mockDashApi.getDashboardApiV1DashboardsDashboardIdGet.mockReturnValue(of(freshDash));

    component.xKey.set('x');
    component.yKey.set('y');
    component.saveSettings();

    expect(mockDashApi.updateWidgetApiV1DashboardsWidgetsWidgetIdPut).toHaveBeenCalledWith('w1', {
      title: 'SQL',
      subtitle: null,
      config: { query: 'SELECT 2', xKey: 'x', yKey: 'y' },
    });
    expect(mockDialogRef.close).toHaveBeenCalledWith(true);
  });

  it('should set errorMessage when getDashboard or updateWidget fails during saveSettings', () => {
    mockDashApi.getDashboardApiV1DashboardsDashboardIdGet.mockReturnValue(
      throwError(() => new Error('Dashboard fetch failed')),
    );
    component.saveSettings();
    expect(component.isSaving()).toBe(false);
    expect(component.errorMessage()).toBe('Dashboard fetch failed');

    const freshDash: DashboardResponse = {
      id: 'd1',
      name: 'Dash',
      owner_id: 'u1',
      widgets: [{ ...sqlWidget, config: { query: 'SELECT 2' } }],
    };
    mockDashApi.getDashboardApiV1DashboardsDashboardIdGet.mockReturnValue(of(freshDash));
    mockDashApi.updateWidgetApiV1DashboardsWidgetsWidgetIdPut.mockReturnValue(
      throwError(() => new Error('Widget update failed')),
    );
    component.saveSettings();
    fixture.detectChanges();
    expect(component.isSaving()).toBe(false);
    expect(component.errorMessage()).toBe('Widget update failed');
    const errEl = fixture.debugElement.query(By.css('[data-testid="widget-editor-error"]'));
    expect(errEl).toBeTruthy();
  });

  it('should trigger editor save handlers from template outputs', () => {
    const spy = vi.spyOn(component, 'handleEditorSave');
    const sqlBuilder = fixture.debugElement.query(By.directive(SqlBuilderComponent));
    expect(sqlBuilder).toBeTruthy();
    sqlBuilder.triggerEventHandler('sqlChange', 'SELECT 2');
    expect(spy).toHaveBeenCalled();

    component.data.widget = { ...sqlWidget, type: 'HTTP' };
    fixture.detectChanges();
    const httpConfig = fixture.debugElement.query(By.directive(HttpConfigComponent));
    expect(httpConfig).toBeTruthy();
    httpConfig.triggerEventHandler('configChange', { url: 'http://x' });
    expect(spy).toHaveBeenCalledTimes(2);
  });

  it('should allow mapping selection and save from template', () => {
    const saveSpy = vi.spyOn(component, 'saveSettings').mockImplementation(() => {});
    component.data.widget.visualization = 'bar_chart';
    mockStore.dataMap.set({ w1: { columns: ['x', 'y'] } });
    fixture.detectChanges();
    const xSelect = fixture.debugElement.query(By.css('[data-testid="editor-select-xkey"]'));
    const ySelect = fixture.debugElement.query(By.css('[data-testid="editor-select-ykey"]'));
    expect(xSelect).toBeTruthy();
    expect(ySelect).toBeTruthy();
    xSelect.triggerEventHandler('selectionChange', { value: 'x' });
    ySelect.triggerEventHandler('selectionChange', { value: 'y' });
    expect(component.xKey()).toBe('x');
    expect(component.yKey()).toBe('y');

    const updateBtn = fixture.debugElement.query(By.css('button[mat-flat-button]'));
    updateBtn.triggerEventHandler('click', null);
    expect(saveSpy).toHaveBeenCalled();
  });

  it('should render empty-columns message when no columns', () => {
    component.data.widget.visualization = 'bar_chart';
    mockStore.dataMap.set({ w1: { columns: [] } });
    fixture.detectChanges();
    const message = fixture.debugElement.query(By.css('.columns-empty-hint'));
    expect(message).toBeTruthy();
  });

  it('should save settings when config is empty', () => {
    const widgetWithoutConfig: WidgetResponse = { ...sqlWidget, config: {} };
    const freshDash: DashboardResponse = {
      id: 'd1',
      name: 'Dash',
      owner_id: 'u1',
      widgets: [widgetWithoutConfig],
    };
    mockDashApi.getDashboardApiV1DashboardsDashboardIdGet.mockReturnValue(of(freshDash));

    component.xKey.set('x');
    component.yKey.set('y');
    component.saveSettings();

    expect(mockDashApi.updateWidgetApiV1DashboardsWidgetsWidgetIdPut).toHaveBeenCalledWith(
      'w1',
      expect.objectContaining({ config: { xKey: 'x', yKey: 'y' } }),
    );
  });

  it('should skip save when widget missing', () => {
    mockDashApi.getDashboardApiV1DashboardsDashboardIdGet.mockReturnValue(
      of({ id: 'd1', name: 'Dash', owner_id: 'u1', widgets: [] } satisfies DashboardResponse),
    );

    component.saveSettings();

    expect(mockDashApi.updateWidgetApiV1DashboardsWidgetsWidgetIdPut).not.toHaveBeenCalled();
    expect(mockDialogRef.close).not.toHaveBeenCalled();

    mockDashApi.getDashboardApiV1DashboardsDashboardIdGet.mockReturnValue(
      of({ id: 'd1', name: 'Dash', owner_id: 'u1' } satisfies DashboardResponse),
    );
    component.saveSettings();
    expect(mockDashApi.updateWidgetApiV1DashboardsWidgetsWidgetIdPut).not.toHaveBeenCalled();

    component.data.widget = {
      ...sqlWidget,
      type: 'TEXT',
      visualization: 'markdown',
      config: { content: '# Header' },
    };
    mockDashApi.getDashboardApiV1DashboardsDashboardIdGet.mockReturnValue(
      of({
        id: 'd1',
        name: 'Dash',
        owner_id: 'u1',
        widgets: [component.data.widget],
      } satisfies DashboardResponse),
    );
    component.subtitle.set('Note');
    component.saveSettings();
    expect(mockDashApi.updateWidgetApiV1DashboardsWidgetsWidgetIdPut).toHaveBeenCalledWith(
      'w1',
      expect.objectContaining({
        subtitle: 'Note',
        config: { content: '# Header', subtitle: 'Note' },
      }),
    );
  });

  it('should merge settings when fresh widget has no config', () => {
    const freshDash: DashboardResponse = {
      id: 'd1',
      name: 'Dash',
      owner_id: 'u1',
      widgets: [
        {
          id: 'w1',
          dashboard_id: 'd1',
          title: 'SQL',
          type: 'SQL',
          visualization: 'bar_chart',
          config: {},
        },
      ],
    };
    mockDashApi.getDashboardApiV1DashboardsDashboardIdGet.mockReturnValue(of(freshDash));

    component.xKey.set('x');
    component.yKey.set('y');
    component.saveSettings();

    expect(mockDashApi.updateWidgetApiV1DashboardsWidgetsWidgetIdPut).toHaveBeenCalledWith('w1', {
      title: 'SQL',
      subtitle: null,
      config: { xKey: 'x', yKey: 'y' },
    });

    // Test host keydown.escape closes dialog
    fixture.debugElement.triggerEventHandler(
      'keydown.escape',
      new KeyboardEvent('keydown', { key: 'Escape' }),
    );
    expect(mockDialogRef.close).toHaveBeenCalledWith(false);
  });

  it('should initialize and persist natural text and processor settings', () => {
    const nlWidget: WidgetResponse = {
      ...sqlWidget,
      config: {
        query: 'SELECT 1',
        allow_natural_text: true,
        processor: 'ollama:llama3',
        natural_text_prompt: 'Initial prompt',
        placeholder_text: 'Custom placeholder',
      },
    };
    TestBed.resetTestingModule();
    TestBed.configureTestingModule({
      providers: [
        { provide: MAT_DIALOG_DATA, useValue: { dashboardId: 'd1', widget: nlWidget } },
        { provide: MatDialogRef, useValue: mockDialogRef },
        { provide: DashboardsService, useValue: mockDashApi },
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
      ],
    });

    const nlInst = TestBed.runInInjectionContext(() => new WidgetEditorDialog());
    nlInst.ngOnInit();

    expect(nlInst.allowNaturalText()).toBe(true);
    expect(nlInst.processor()).toBe('ollama:llama3');
    expect(nlInst.naturalTextPrompt()).toBe('Initial prompt');
    expect(nlInst.placeholderText()).toBe('Custom placeholder');

    nlInst.naturalTextPrompt.set('Updated prompt');
    nlInst.placeholderText.set('Updated placeholder');

    const freshDash: DashboardResponse = {
      id: 'd1',
      name: 'Dash',
      owner_id: 'u1',
      widgets: [nlWidget],
    };
    mockDashApi.getDashboardApiV1DashboardsDashboardIdGet.mockReturnValue(of(freshDash));
    nlInst.saveSettings();

    expect(mockDashApi.updateWidgetApiV1DashboardsWidgetsWidgetIdPut).toHaveBeenCalledWith('w1', {
      title: 'SQL',
      subtitle: null,
      config: {
        query: 'SELECT 1',
        xKey: null,
        yKey: null,
        allow_natural_text: true,
        processor: 'ollama:llama3',
        natural_text_prompt: 'Updated prompt',
        placeholder_text: 'Updated placeholder',
      },
    });

    // Also test when prompt and placeholder are blank
    nlInst.naturalTextPrompt.set('  ');
    nlInst.placeholderText.set('');
    nlInst.title.set('   ');
    nlInst.subtitle.set('  Custom caption  ');
    nlInst.saveSettings();

    // Test subtitle initialization from top-level subtitle and config.subtitle
    const topSubWidget: WidgetResponse = {
      ...sqlWidget,
      title: '',
      subtitle: '  Top Sub  ',
      config: {},
    };
    TestBed.resetTestingModule();
    TestBed.configureTestingModule({
      providers: [
        { provide: MAT_DIALOG_DATA, useValue: { dashboardId: 'd1', widget: topSubWidget } },
        { provide: MatDialogRef, useValue: mockDialogRef },
        { provide: DashboardsService, useValue: mockDashApi },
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
      ],
    });
    const topSubInst = TestBed.runInInjectionContext(() => new WidgetEditorDialog());
    expect(topSubInst.title()).toBe('');
    expect(topSubInst.subtitle()).toBe('Top Sub');

    const cfgSubWidget: WidgetResponse = {
      ...sqlWidget,
      subtitle: null,
      config: { subtitle: '  Cfg Sub  ' },
    };
    TestBed.resetTestingModule();
    TestBed.configureTestingModule({
      providers: [
        { provide: MAT_DIALOG_DATA, useValue: { dashboardId: 'd1', widget: cfgSubWidget } },
        { provide: MatDialogRef, useValue: mockDialogRef },
        { provide: DashboardsService, useValue: mockDashApi },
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
      ],
    });
    const cfgSubInst = TestBed.runInInjectionContext(() => new WidgetEditorDialog());
    expect(cfgSubInst.subtitle()).toBe('Cfg Sub');

    const cfgDescWidget: WidgetResponse = {
      ...sqlWidget,
      subtitle: null,
      config: { description: '  Desc Sub  ' },
    };
    TestBed.resetTestingModule();
    TestBed.configureTestingModule({
      providers: [
        { provide: MAT_DIALOG_DATA, useValue: { dashboardId: 'd1', widget: cfgDescWidget } },
        { provide: MatDialogRef, useValue: mockDialogRef },
        { provide: DashboardsService, useValue: mockDashApi },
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
      ],
    });
    const cfgDescInst = TestBed.runInInjectionContext(() => new WidgetEditorDialog());
    expect(cfgDescInst.subtitle()).toBe('Desc Sub');
  });
});
