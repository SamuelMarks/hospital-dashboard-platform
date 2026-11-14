/**
 * @fileoverview Unit tests for `WidgetBuilderVisualizeStepComponent`.
 */

import { signal } from '@angular/core';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { MatDialog } from '@angular/material/dialog';
import { By } from '@angular/platform-browser';
import { provideRouter } from '@angular/router';
import { vi } from 'vitest';
import { DashboardsService } from '../../api-client';
import { DashboardStore } from '../dashboard.store';
import {
  ProcessorCatalogService,
  SQL_NO_MODEL_OPTION,
} from '../../shared/services/processor-catalog.service';
import { WidgetBuilderVisualizeStepComponent } from './widget-builder-visualize-step.component';

describe('WidgetBuilderVisualizeStepComponent', () => {
  let component: WidgetBuilderVisualizeStepComponent;
  let fixture: ComponentFixture<WidgetBuilderVisualizeStepComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [WidgetBuilderVisualizeStepComponent],
      providers: [
        provideRouter([]),
        {
          provide: DashboardStore,
          useValue: {
            dataMap: signal({}),
            isWidgetLoading: signal(() => false),
            focusedWidgetId: signal(null),
            isEditMode: signal(false),
          },
        },
        {
          provide: DashboardsService,
          useValue: { updateWidgetApiV1DashboardsWidgetsWidgetIdPut: vi.fn() },
        },
        {
          provide: ProcessorCatalogService,
          useValue: { processors: signal([SQL_NO_MODEL_OPTION]) },
        },
        { provide: MatDialog, useValue: { open: vi.fn() } },
      ],
    }).compileComponents();

    fixture = TestBed.createComponent(WidgetBuilderVisualizeStepComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create, render visualization options and axis controls, and emit changes', () => {
    expect(component).toBeTruthy();

    component.title.set('Initial Title');
    component.selectedVisualization.set('bar_chart');
    fixture.componentRef.setInput('visualizations', [
      { id: 'table', icon: 'table_chart', label: 'Table' },
      { id: 'bar_chart', icon: 'bar_chart', label: 'Bar Chart' },
    ]);
    fixture.componentRef.setInput('showAxesConfig', true);
    fixture.componentRef.setInput('isPie', false);
    fixture.componentRef.setInput('availableColumns', ['col_a', 'col_b']);
    fixture.componentRef.setInput('previewWidget', {
      id: 'w1',
      dashboard_id: 'd1',
      title: 'Initial Title',
      type: 'SQL',
      visualization: 'bar_chart',
      config: {},
    });
    fixture.detectChanges();

    const emittedViz: (string | undefined)[] = [];
    component.selectedVisualization.subscribe((v) => emittedViz.push(v));

    const inputEl = (fixture.nativeElement as HTMLElement).querySelector(
      'input',
    ) as HTMLInputElement;
    inputEl.value = 'New Title';
    inputEl.dispatchEvent(new Event('input'));
    expect(component.title()).toBe('New Title');

    const vizOption = (fixture.nativeElement as HTMLElement).querySelector(
      '.viz-option',
    ) as HTMLElement;
    vizOption.click();
    vizOption.dispatchEvent(new KeyboardEvent('keydown', { key: 'Enter' }));
    vizOption.dispatchEvent(new KeyboardEvent('keydown', { key: ' ' }));
    expect(emittedViz).toContain('table');
    expect(component.selectedVisualization()).toBe('table');

    // Trigger slide-toggle, processor select, and axis selects
    const slideToggle = fixture.debugElement.query(
      By.css('[data-testid="toggle-allow-natural-text"]'),
    );
    slideToggle.triggerEventHandler('change', { checked: true });
    expect(component.allowNaturalText()).toBe(true);

    const procSelect = fixture.debugElement.query(
      By.css('[data-testid="select-widget-processor"]'),
    );
    procSelect.triggerEventHandler('selectionChange', { value: 'ollama:llama3' });
    expect(component.selectedProcessor()).toBe('ollama:llama3');

    const allSelects = fixture.debugElement.queryAll(By.css('mat-select'));
    allSelects[1]?.triggerEventHandler('selectionChange', { value: 'col_a' });
    allSelects[2]?.triggerEventHandler('selectionChange', { value: 'col_b' });
    expect(component.xKey()).toBe('col_a');
    expect(component.yKey()).toBe('col_b');

    fixture.componentRef.setInput('isPie', true);
    fixture.detectChanges();
    expect((fixture.nativeElement as HTMLElement).textContent).toContain('Label Column');
    expect((fixture.nativeElement as HTMLElement).textContent).toContain('Size Column');

    // Test natural-text toggle, processor options, and prompt inputs
    fixture.componentRef.setInput('processors', [
      {
        id: 'ollama:llama3',
        name: 'Llama 3',
        provider: 'ollama',
        isLocal: true,
        category: 'OLLAMA',
      },
      {
        id: 'openai:gpt-4o',
        name: 'GPT-4o',
        provider: 'openai',
        isLocal: false,
        category: 'ANY_LLM',
      },
    ]);
    fixture.detectChanges();

    expect(component.sqlOptions().length).toBe(1);
    expect(component.ollamaOptions().length).toBe(1);
    expect(component.anyLlmOptions().length).toBe(1);

    const promptInput = (fixture.nativeElement as HTMLElement).querySelector(
      '[data-testid="input-natural-text-prompt"]',
    ) as HTMLInputElement;
    promptInput.value = 'Count admissions';
    promptInput.dispatchEvent(new Event('input'));
    expect(component.naturalTextPrompt()).toBe('Count admissions');

    const placeholderInput = (fixture.nativeElement as HTMLElement).querySelector(
      '[data-testid="input-placeholder-text"]',
    ) as HTMLInputElement;
    placeholderInput.value = 'Ask here...';
    placeholderInput.dispatchEvent(new Event('input'));
    expect(component.placeholderText()).toBe('Ask here...');

    // Test vizCompatibility error with suggestions and with empty suggestions
    fixture.componentRef.setInput('vizCompatibility', {
      compatible: false,
      normalizedViz: 'pie_chart',
      code: 'INCOMPATIBLE_TOO_FEW_COLUMNS',
      reason: 'Pie Chart requires at least 2 columns.',
      suggestedVisualizations: ['metric', 'table'],
      warnings: [],
    });
    fixture.detectChanges();
    const suggestBtn = (fixture.nativeElement as HTMLElement).querySelector(
      '[data-testid="builder-btn-suggest-viz-metric"]',
    ) as HTMLButtonElement;
    suggestBtn.click();
    expect(emittedViz).toContain('metric');

    fixture.componentRef.setInput('vizCompatibility', {
      compatible: false,
      normalizedViz: 'pie_chart',
      code: 'INCOMPATIBLE_TOO_FEW_COLUMNS',
      reason: 'Empty suggestions branch.',
      suggestedVisualizations: [],
      warnings: [],
    });
    fixture.detectChanges();

    // Test vizCompatibility warning banner and compatible without warnings
    fixture.componentRef.setInput('vizCompatibility', {
      compatible: true,
      normalizedViz: 'pie_chart',
      suggestedVisualizations: ['pie_chart'],
      warnings: [{ code: 'WARNING_HIGH_CARDINALITY_PIE', message: 'High slice count warning' }],
    });
    fixture.detectChanges();
    expect(
      (fixture.nativeElement as HTMLElement).querySelector(
        '[data-testid="builder-viz-validation-warning"]',
      )?.textContent,
    ).toContain('High slice count warning');

    fixture.componentRef.setInput('vizCompatibility', {
      compatible: true,
      normalizedViz: 'pie_chart',
      suggestedVisualizations: ['pie_chart'],
      warnings: [],
    });
    fixture.componentRef.setInput('previewWidget', {
      id: 'w-http',
      dashboard_id: 'd1',
      title: 'HTTP Widget',
      type: 'HTTP',
      visualization: 'table',
      config: {},
    });
    fixture.detectChanges();
  });
});
