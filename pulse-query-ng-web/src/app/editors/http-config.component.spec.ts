/**
 * @fileoverview Unit tests for HttpConfigComponent.
 */

import { ComponentFixture, TestBed } from '@angular/core/testing';
import { HttpClient } from '@angular/common/http';
import { HttpConfigComponent } from './http-config.component';
import { DashboardsService, ExecutionService } from '../api-client';
import { LOCAL_DRAFT_WIDGET_ID } from '../dashboard/widget-builder/widget-builder.store';
import { of, throwError } from 'rxjs';
import { By } from '@angular/platform-browser';
import { vi } from 'vitest';

describe('HttpConfigComponent', () => {
  let component: HttpConfigComponent;
  let fixture: ComponentFixture<HttpConfigComponent>;

  let mockDashboardsApi: {
    updateWidgetApiV1DashboardsWidgetsWidgetIdPut: ReturnType<typeof vi.fn>;
  };
  let mockExecutionApi: {
    refreshDashboardApiV1DashboardsDashboardIdRefreshPost: ReturnType<typeof vi.fn>;
  };
  let mockHttpClient: {
    request: ReturnType<typeof vi.fn>;
  };

  beforeEach(async () => {
    mockDashboardsApi = {
      updateWidgetApiV1DashboardsWidgetsWidgetIdPut: vi.fn(),
    };
    mockExecutionApi = {
      refreshDashboardApiV1DashboardsDashboardIdRefreshPost: vi.fn(),
    };
    mockHttpClient = {
      request: vi.fn(),
    };

    await TestBed.configureTestingModule({
      imports: [HttpConfigComponent],
      providers: [
        { provide: DashboardsService, useValue: mockDashboardsApi },
        { provide: ExecutionService, useValue: mockExecutionApi },
        { provide: HttpClient, useValue: mockHttpClient },
      ],
    }).compileComponents();

    fixture = TestBed.createComponent(HttpConfigComponent);
    component = fixture.componentInstance;

    fixture.componentRef.setInput('dashboardId', 'd1');
    fixture.componentRef.setInput('widgetId', 'w1');
    fixture.componentRef.setInput('config', {
      method: 'POST',
      url: 'https://api.test.com',
      params: { q: 'search' },
      headers: { 'X-Custom': '123' },
      body: { someProperty: 123 },
      meta_forward_auth: true,
    });

    fixture.detectChanges();
  });

  it('should create and hydrate form', () => {
    expect(component).toBeTruthy();
    const val = component.formModel();
    expect(val.method).toBe('POST');
    expect(val.url).toBe('https://api.test.com');
    expect(val.forward_auth).toBe(true);

    expect(val.body).toContain('"someProperty": 123');

    expect(val.params.length).toBe(1);
    expect(val.params[0]?.key).toBe('q');
    expect(val.params[0]?.value).toBe('search');

    expect(val.headers.length).toBe(1);
    expect(val.headers[0]?.key).toBe('X-Custom');
    expect(val.headers[0]?.value).toBe('123');
  });

  it('should validate URL format', () => {
    const urlControl = component.form.url;

    component.formModel.update((m) => ({ ...m, url: 'invalid-url' }));
    fixture.detectChanges();
    expect(urlControl().valid()).toBe(false);

    component.formModel.update((m) => ({ ...m, url: 'http://valid.com' }));
    fixture.detectChanges();
    expect(urlControl().valid()).toBe(true);
  });

  it('should validate JSON body', () => {
    const bodyControl = component.form.body;

    component.formModel.update((m) => ({ ...m, body: '{ invalid: json }' }));
    fixture.detectChanges();
    expect(bodyControl().valid()).toBe(false);
    expect(
      bodyControl()
        .errors()
        .some((e) => e.kind === 'invalidJson'),
    ).toBe(true);

    component.formModel.update((m) => ({ ...m, body: '{ "valid": "json" }' }));
    fixture.detectChanges();
    expect(bodyControl().valid()).toBe(true);

    component.formModel.update((m) => ({ ...m, body: '' }));
    fixture.detectChanges();
    expect(bodyControl().valid()).toBe(true);
  });

  it('should add and remove parameters dynamically', () => {
    component.addItem('params');
    fixture.detectChanges();
    expect(component.formModel().params.length).toBe(2);

    component.formModel.update((m) => {
      const newParams = [...m.params];
      newParams[1] = { key: 'page', value: '2' };
      return { ...m, params: newParams };
    });
    fixture.detectChanges();

    component.removeItem('params', 0);
    fixture.detectChanges();
    expect(component.formModel().params.length).toBe(1);
    expect(component.formModel().params[0]?.key).toBe('page');
    expect(component.formModel().params[0]?.value).toBe('2');
  });

  it('should add and remove headers dynamically', () => {
    component.addItem('headers');
    fixture.detectChanges();
    expect(component.formModel().headers.length).toBe(2);

    component.removeItem('headers', 0);
    fixture.detectChanges();
    expect(component.formModel().headers.length).toBe(1);
  });

  describe('saveAndTest', () => {
    it('should update widget and refresh dashboard on success', () => {
      mockDashboardsApi.updateWidgetApiV1DashboardsWidgetsWidgetIdPut.mockReturnValue(of({}));
      mockExecutionApi.refreshDashboardApiV1DashboardsDashboardIdRefreshPost.mockReturnValue(
        of({
          w1: { status: 200, data: { success: true } },
        }),
      );

      const emittedConfigs: unknown[] = [];
      component.config.subscribe((c) => emittedConfigs.push(c));

      const validBody = '{ "test": true, "label": "ok" }';
      component.formModel.update((m) => ({ ...m, body: validBody }));
      fixture.detectChanges();

      component.saveAndTest();

      expect(component.isRunning()).toBe(false);

      const expectedConfig = {
        method: 'POST',
        url: 'https://api.test.com',
        params: { q: 'search' },
        headers: { 'X-Custom': '123' },
        body: { test: 'true', label: 'ok' },
        meta_forward_auth: true,
      };

      expect(mockDashboardsApi.updateWidgetApiV1DashboardsWidgetsWidgetIdPut).toHaveBeenCalledWith(
        'w1',
        expect.objectContaining({ config: expectedConfig }),
      );
      expect(
        mockExecutionApi.refreshDashboardApiV1DashboardsDashboardIdRefreshPost,
      ).toHaveBeenCalledWith('d1');

      expect(component.result()).toEqual({ status: 200, data: { success: true } });
      expect(emittedConfigs).toEqual([expectedConfig]);

      for (const verb of ['PUT', 'DELETE', 'GET'] as const) {
        component.formModel.update((m) => ({ ...m, method: verb, body: '["array-body"]' }));
        fixture.detectChanges();
        component.saveAndTest();
      }
      expect(emittedConfigs.length).toBe(4);
    });

    it('should block execution if form is invalid', () => {
      component.formModel.update((m) => ({ ...m, url: '' }));
      fixture.detectChanges();
      component.saveAndTest();

      expect(
        mockDashboardsApi.updateWidgetApiV1DashboardsWidgetsWidgetIdPut,
      ).not.toHaveBeenCalled();
    });

    it('should handle save errors', () => {
      mockDashboardsApi.updateWidgetApiV1DashboardsWidgetsWidgetIdPut.mockReturnValue(
        throwError(() => new Error('save fail')),
      );
      component.saveAndTest();
      expect(component.isRunning()).toBe(false);
      expect((component.result() as Record<string, unknown>)?.['error']).toBe('Save failed');
    });

    it('should handle execution errors', () => {
      mockDashboardsApi.updateWidgetApiV1DashboardsWidgetsWidgetIdPut.mockReturnValue(of({}));
      mockExecutionApi.refreshDashboardApiV1DashboardsDashboardIdRefreshPost.mockReturnValue(
        throwError(() => new Error('exec fail')),
      );
      component.saveAndTest();
      expect((component.result() as Record<string, unknown>)?.['error']).toBe('Run failed');
    });

    it('should return fallback when no data for widget', () => {
      mockDashboardsApi.updateWidgetApiV1DashboardsWidgetsWidgetIdPut.mockReturnValue(of({}));
      mockExecutionApi.refreshDashboardApiV1DashboardsDashboardIdRefreshPost.mockReturnValue(
        of({}),
      );
      component.saveAndTest();
      expect((component.result() as Record<string, unknown>)?.['info']).toContain('No Data');
    });

    it('should execute direct HTTP preview when widgetId is LOCAL_DRAFT_WIDGET_ID', () => {
      fixture.componentRef.setInput('widgetId', LOCAL_DRAFT_WIDGET_ID);
      fixture.detectChanges();

      mockHttpClient.request.mockReturnValue(of({ userId: 1, title: 'Test' }));
      component.saveAndTest();

      expect(
        mockDashboardsApi.updateWidgetApiV1DashboardsWidgetsWidgetIdPut,
      ).not.toHaveBeenCalled();
      expect(mockHttpClient.request).toHaveBeenCalled();
      expect(component.result()).toEqual({ userId: 1, title: 'Test' });

      // Error branch for in-memory draft HTTP preview
      mockHttpClient.request.mockReturnValue(throwError(() => new Error('http fail')));
      component.saveAndTest();
      expect((component.result() as Record<string, unknown>)?.['error']).toBe('Run failed');
    });

    it('should send null body when body field is empty', () => {
      mockDashboardsApi.updateWidgetApiV1DashboardsWidgetsWidgetIdPut.mockReturnValue(of({}));
      mockExecutionApi.refreshDashboardApiV1DashboardsDashboardIdRefreshPost.mockReturnValue(
        of({}),
      );
      component.formModel.update((m) => ({ ...m, body: '' }));
      component.saveAndTest();
      expect(mockDashboardsApi.updateWidgetApiV1DashboardsWidgetsWidgetIdPut).toHaveBeenCalledWith(
        'w1',
        expect.objectContaining({ config: expect.objectContaining({ body: null }) as unknown }),
      );
    });
  });

  it('should mark field invalid after touch', () => {
    const urlControl = component.form.url;
    urlControl().markAsTouched();
    component.formModel.update((m) => ({ ...m, url: 'bad' }));
    fixture.detectChanges();
    expect(component.isFieldInvalid(urlControl)).toBe(true);
  });

  it('should handle hydrate when config body is non-serializable', () => {
    fixture.componentRef.setInput('config', {
      body: {
        toJSON: () => {
          throw new Error('fail');
        },
      },
    });
    fixture.detectChanges();
    expect(component.formModel().body).toContain('[object Object]');
  });

  it('should no-op hydrate when config is null', () => {
    expect(component.parseConfig(null).method).toBe('GET');
  });

  it('should leave body empty when config has no body', () => {
    fixture.componentRef.setInput('config', {
      method: 'GET',
      url: 'https://example.com',
      params: {},
      headers: {},
    });
    fixture.detectChanges();
    expect(component.formModel().body).toBe('');
  });

  it('should omit empty keys when building object', () => {
    const obj = component.arrToObj([
      { key: '', value: 'x' },
      { key: 'a', value: '1' },
    ]);
    expect(obj).toEqual({ a: '1' });
  });

  it('should render preview fallback when no result', () => {
    const preview = fixture.debugElement.query(By.css('.preview-panel'))
      .nativeElement as HTMLElement;
    expect(preview.textContent).toContain('Save and Test to see response');
  });

  it('should render preview json when result is present', () => {
    component.result.set({ ok: true });
    fixture.detectChanges();
    const preview = fixture.debugElement.query(By.css('.preview-panel'))
      .nativeElement as HTMLElement;
    expect(preview.textContent).toContain('"ok": true');
  });

  it('should trigger save via template button', () => {
    const saveSpy = vi.spyOn(component, 'saveAndTest').mockImplementation(() => {});
    component.formModel.update((m) => ({ ...m, url: 'https://api.test.com' }));
    fixture.detectChanges();
    const saveBtn = fixture.debugElement
      .queryAll(By.css('button'))
      .find((btn) => (btn.nativeElement as HTMLElement).textContent?.includes('Save & Test'));
    saveBtn?.triggerEventHandler('click', null);
    expect(saveSpy).toHaveBeenCalled();
  });

  it('should add and remove items via template buttons', () => {
    fixture.detectChanges();
    const addParamBtn = fixture.debugElement
      .queryAll(By.css('button'))
      .find((btn) => (btn.nativeElement as HTMLElement).textContent?.includes('Add Parameter'));
    addParamBtn?.triggerEventHandler('click', null);
    fixture.detectChanges();
    expect(component.formModel().params.length).toBeGreaterThan(1);

    const removeParamBtn = fixture.debugElement.queryAll(By.css('button[mat-icon-button]'))[0];
    removeParamBtn?.triggerEventHandler('click', null);
    fixture.detectChanges();

    const addHeaderBtn = fixture.debugElement
      .queryAll(By.css('button'))
      .find((btn) => (btn.nativeElement as HTMLElement).textContent?.includes('Add Header'));
    addHeaderBtn?.triggerEventHandler('click', null);
    fixture.detectChanges();
    expect(component.formModel().headers.length).toBeGreaterThan(1);

    const removeHeaderBtn = fixture.debugElement
      .queryAll(By.css('button[mat-icon-button]'))
      .find(
        (btn) => (btn.nativeElement as HTMLElement).getAttribute('aria-label') === 'Remove Header',
      );
    removeHeaderBtn?.triggerEventHandler('click', null);
    fixture.detectChanges();
  });

  it('should show spinner when running', () => {
    component.isRunning.set(true);
    fixture.detectChanges();
    expect(fixture.debugElement.query(By.css('mat-spinner'))).toBeTruthy();
  });
});
