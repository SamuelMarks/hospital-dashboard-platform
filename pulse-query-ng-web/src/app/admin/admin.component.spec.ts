/**
 * @fileoverview Unit tests for AdminComponent verifying Signal Forms bindings,
 * custom `any-llm` provider keys, keyed visible model tracking, and diagnostics actions.
 */

import { ComponentFixture, TestBed } from '@angular/core/testing';
import { AdminComponent } from './admin.component';
import { AdminService, AiService } from '../api-client';
import { ConnectionStatusService } from '../core/health/connection-status.service';
import { of, throwError, delay } from 'rxjs';
import { FormRoot, FormField } from '@angular/forms/signals';
import { vi, describe, beforeEach, it, expect, afterEach } from 'vitest';
import { signal, WritableSignal } from '@angular/core';

describe('AdminComponent', () => {
  let component: AdminComponent;
  let fixture: ComponentFixture<AdminComponent>;
  let adminServiceMock: {
    readAdminSettingsApiV1AdminSettingsGet: ReturnType<typeof vi.fn>;
    writeAdminSettingsApiV1AdminSettingsPut: ReturnType<typeof vi.fn>;
    testLlmConnectionApiV1AdminLlmTestConnectionPost?: ReturnType<typeof vi.fn>;
  };
  let aiServiceMock: {
    listAvailableModelsApiV1AiModelsGet: ReturnType<typeof vi.fn>;
  };
  let mockConnectionService: {
    healthData: WritableSignal<Record<string, unknown> | null>;
    openDiagnosticsDialog: ReturnType<typeof vi.fn>;
    triggerReingest: ReturnType<typeof vi.fn>;
  };

  beforeEach(async () => {
    adminServiceMock = {
      readAdminSettingsApiV1AdminSettingsGet: vi
        .fn()
        .mockReturnValue(of({ api_keys: { openai: 'test-key' }, visible_models: ['model-1'] })),
      writeAdminSettingsApiV1AdminSettingsPut: vi
        .fn()
        .mockReturnValue(
          of({ api_keys: { openai: 'test-key' }, visible_models: ['model-1', 'model-2'] }),
        ),
      testLlmConnectionApiV1AdminLlmTestConnectionPost: vi.fn().mockReturnValue(
        of({
          provider: 'ollama',
          model_id: 'ollama:llama3',
          display_name: 'Ollama Llama 3',
          status: 'connected',
          message: 'Healthy',
        }),
      ),
    };

    aiServiceMock = {
      listAvailableModelsApiV1AiModelsGet: vi.fn().mockReturnValue(
        of([
          { id: 'model-1', name: 'Model 1' },
          { id: 'model-2', name: 'Model 2' },
        ]),
      ),
    };

    mockConnectionService = {
      healthData: signal({
        postgres: { status: 'healthy' },
        duckdb: { status: 'healthy' },
        data: { has_default_data: true },
      }),
      openDiagnosticsDialog: vi.fn(),
      triggerReingest: vi.fn().mockReturnValue(of({ message: 'Re-ingested' })),
    };

    await TestBed.configureTestingModule({
      imports: [AdminComponent, FormRoot, FormField],
      providers: [
        { provide: AdminService, useValue: adminServiceMock },
        { provide: AiService, useValue: aiServiceMock },
        { provide: ConnectionStatusService, useValue: mockConnectionService },
      ],
    }).compileComponents();
  });

  afterEach(() => {
    vi.restoreAllMocks();
  });

  it('should construct component and signals', () => {
    fixture = TestBed.createComponent(AdminComponent);
    component = fixture.componentInstance;

    expect(component.settingsLoaded()).toBe(false);
    expect(component.availableModels()).toEqual([]);
    expect(component.message()).toBe('');
    expect(component.isSaving()).toBe(false);

    component.settingsLoaded.set(true);
    expect(component.settingsLoaded()).toBe(true);
    component.availableModels.set([]);
    expect(component.availableModels()).toEqual([]);
    component.message.set('foo');
    expect(component.message()).toBe('foo');
    component.isSaving.set(true);
    expect(component.isSaving()).toBe(true);
  });

  it('should render loading template before settings load', () => {
    adminServiceMock.readAdminSettingsApiV1AdminSettingsGet.mockReturnValue(
      of({ api_keys: { openai: 'test-key' }, visible_models: ['model-1'] }).pipe(delay(100)),
    );
    fixture = TestBed.createComponent(AdminComponent);
    component = fixture.componentInstance;

    fixture.detectChanges();

    const loadingElement = (fixture.nativeElement as HTMLElement).querySelector('.loading');
    expect(loadingElement).toBeTruthy();
    expect(loadingElement?.textContent).toContain('Loading settings...');
  });

  describe('when settings are loaded', () => {
    beforeEach(async () => {
      fixture = TestBed.createComponent(AdminComponent);
      component = fixture.componentInstance;
      fixture.detectChanges();
      await fixture.whenStable();
    });

    it('should create and load keyed model choices in Signal Form', () => {
      expect(component).toBeTruthy();
      expect(adminServiceMock.readAdminSettingsApiV1AdminSettingsGet).toHaveBeenCalled();
      expect(aiServiceMock.listAvailableModelsApiV1AiModelsGet).toHaveBeenCalledWith(true);

      const val = component.formModel();
      expect(val.openai).toBe('test-key');
      expect(val.anthropic).toBe('');

      expect(val.models[0]).toMatchObject({ id: 'model-1', name: 'Model 1', enabled: true });
      expect(val.models[1]).toMatchObject({ id: 'model-2', name: 'Model 2', enabled: false });

      expect(component.settingsLoaded()).toBe(true);
      expect(component.availableModels().length).toBe(2);
    });

    it('should save settings and set message', () => {
      vi.useFakeTimers();

      component.formModel.update((m) => ({
        ...m,
        anthropic: ' test-anthropic-key ',
        models: m.models.map((choice, idx) => (idx === 1 ? { ...choice, enabled: true } : choice)),
      }));

      component.saveSettings();

      expect(adminServiceMock.writeAdminSettingsApiV1AdminSettingsPut).toHaveBeenCalledWith({
        api_keys: { openai: 'test-key', anthropic: 'test-anthropic-key' },
        visible_models: ['model-1', 'model-2'],
      });

      expect(component.message()).toBe('Settings saved successfully!');

      vi.advanceTimersByTime(3000);
      expect(component.message()).toBe('');
      vi.useRealTimers();
    });

    it('should call clear timeout on destroy when saving settings', () => {
      vi.useFakeTimers();
      const clearTimeoutSpy = vi.spyOn(globalThis, 'clearTimeout');

      component.saveSettings();

      fixture.destroy();

      expect(clearTimeoutSpy).toHaveBeenCalled();
      vi.useRealTimers();
    });

    it('should handle errors during save', () => {
      adminServiceMock.writeAdminSettingsApiV1AdminSettingsPut.mockReturnValueOnce(
        throwError(() => new Error('Error saving settings')),
      );

      component.saveSettings();

      expect(component.isSaving()).toBe(false);
      expect(component.message()).toBe('Error saving settings.');
    });

    it('should ignore empty or whitespace values correctly', () => {
      component.formModel.update((m) => ({
        ...m,
        openai: '   ',
        anthropic: '   ',
      }));

      component.saveSettings();

      expect(adminServiceMock.writeAdminSettingsApiV1AdminSettingsPut).toHaveBeenCalledWith({
        api_keys: {},
        visible_models: ['model-1'],
      });
    });

    it('should safely map missing API keys to empty strings', () => {
      adminServiceMock.readAdminSettingsApiV1AdminSettingsGet.mockReturnValue(
        of({ api_keys: undefined, visible_models: undefined }),
      );

      component.ngOnInit();

      const val = component.formModel();
      expect(val.openai).toBe('');
      expect(val.anthropic).toBe('');
      expect(val.models.every((m) => !m.enabled)).toBe(true);
    });

    it('should render model items correctly', () => {
      fixture.detectChanges();
      const div = (fixture.nativeElement as HTMLElement).querySelector('.model-item');
      expect(div).toBeTruthy();
    });

    it('should cover oninit subscribe methods', () => {
      adminServiceMock.writeAdminSettingsApiV1AdminSettingsPut.mockReturnValue(of({}));
      component.saveSettings();
      expect(component.isSaving()).toBe(false);
    });

    it('should cover subscribe error', () => {
      adminServiceMock.writeAdminSettingsApiV1AdminSettingsPut.mockReturnValue(
        throwError(() => new Error('Error')),
      );
      component.saveSettings();
      expect(component.isSaving()).toBe(false);
    });

    it('should test diagnostics and health status helpers', () => {
      expect(component.pgStatus()).toBe('healthy');
      expect(component.duckStatus()).toBe('healthy');
      expect(component.dataStatusText()).toBe('Default CSV Present');

      mockConnectionService.healthData.set({
        data: { has_default_data: false },
      });
      expect(component.dataStatusText()).toBe('Synthetic Fallback Active');

      mockConnectionService.healthData.set(null);
      expect(component.pgStatus()).toBe('Unknown');
      expect(component.duckStatus()).toBe('Unknown');
      expect(component.dataStatusText()).toBe('Checking...');

      component.openDiagnostics();
      expect(mockConnectionService.openDiagnosticsDialog).toHaveBeenCalled();
    });

    it('should test reingestData success and error paths', () => {
      vi.useFakeTimers();
      mockConnectionService.triggerReingest.mockReturnValue(of({ message: '' }));
      component.reingestData();
      expect(component.message()).toBe('Data re-ingested successfully!');
      vi.advanceTimersByTime(3000);
      expect(component.message()).toBe('');

      mockConnectionService.triggerReingest.mockReturnValue(
        throwError(() => new Error('Reingest error')),
      );
      component.reingestData();
      expect(component.message()).toBe('Failed to re-ingest CSV data.');
      vi.advanceTimersByTime(3000);
      expect(component.message()).toBe('');
      vi.useRealTimers();
    });

    it('should manage custom any-llm provider keys, configured models, and ollamaApiBase via Signal Form', () => {
      adminServiceMock.readAdminSettingsApiV1AdminSettingsGet.mockReturnValue(
        of({
          api_keys: { openai: 'sk-1', groq: 'g-123' },
          visible_models: ['model-1'],
          configured_models: ['ollama:llama3'],
          ollama_api_base: 'http://localhost:11434',
          gemma4_sql_backend: 'jax',
          gemma4_sql_model_name: 'google/gemma-4-sql-2b',
        }),
      );
      component.ngOnInit();
      expect(component.customProviderKeys()).toEqual({ groq: 'g-123' });
      expect(component.configuredModels()).toEqual(['ollama:llama3']);
      expect(component.formModel().ollamaApiBase).toBe('http://localhost:11434');
      expect(component.gemma4SqlBackend()).toBe('jax');
      expect(component.gemma4SqlModelName()).toBe('google/gemma-4-sql-2b');

      // Test testProviderConnection for ollama, gemma4sql, fallback fields, error, and undefined service method
      component.testProviderConnection('ollama');
      expect(component.lastConnectionTestResult()?.status).toBe('connected');
      expect(component.message()).toContain('Ollama Llama 3: connected');

      component.formModel.update((m) => ({ ...m, ollamaApiBase: '   ' }));
      adminServiceMock.testLlmConnectionApiV1AdminLlmTestConnectionPost?.mockReturnValueOnce(
        of({
          provider: 'gemma4sql',
          model_id: 'gemma4sql:google/gemma-4-sql-2b',
          display_name: 'Gemma-4-SQL',
        }),
      );
      component.testProviderConnection('gemma4sql', 'google/gemma-4-sql-2b');
      expect(component.message()).toContain('Gemma-4-SQL: connected');

      adminServiceMock.testLlmConnectionApiV1AdminLlmTestConnectionPost?.mockReturnValueOnce(
        throwError(() => new Error('Failed')),
      );
      component.testProviderConnection('ollama');
      expect(component.message()).toBe('Connection test failed.');

      delete adminServiceMock.testLlmConnectionApiV1AdminLlmTestConnectionPost;
      component.testProviderConnection('ollama');

      // Add and remove custom provider key via Signal Form model
      component.formModel.update((m) => ({ ...m, newProviderSlug: '  ', newProviderKey: 'k' }));
      component.addCustomProviderKey();
      expect(component.customProviderEntries().length).toBe(1);

      component.formModel.update((m) => ({
        ...m,
        newProviderSlug: 'Mistral',
        newProviderKey: 'm-key',
      }));
      component.addCustomProviderKey();
      expect(component.customProviderKeys()['mistral']).toBe('m-key');
      expect(component.formModel().newProviderSlug).toBe('');
      expect(component.formModel().newProviderKey).toBe('');

      component.removeCustomProviderKey('groq');
      expect(component.customProviderKeys()['groq']).toBeUndefined();

      // Add and remove configured models via Signal Form model
      component.formModel.update((m) => ({ ...m, newModelSpec: 'invalid_spec' }));
      component.addConfiguredModel();
      expect(component.configuredModels().length).toBe(1);

      component.formModel.update((m) => ({ ...m, newModelSpec: 'ollama:llama3' })); // duplicate
      component.addConfiguredModel();
      expect(component.configuredModels().length).toBe(1);

      component.formModel.update((m) => ({ ...m, newModelSpec: 'groq:mixtral-8x7b' }));
      component.addConfiguredModel();
      expect(component.configuredModels()).toContain('groq:mixtral-8x7b');
      expect(component.formModel().newModelSpec).toBe('');

      component.removeConfiguredModel('ollama:llama3');
      expect(component.configuredModels()).toEqual(['groq:mixtral-8x7b']);

      component.formModel.update((m) => ({ ...m, ollamaApiBase: 'http://ollama:11434' }));

      component.saveSettings();
      expect(adminServiceMock.writeAdminSettingsApiV1AdminSettingsPut).toHaveBeenCalledWith({
        api_keys: { openai: 'sk-1', mistral: 'm-key' },
        visible_models: ['model-1'],
        configured_models: ['groq:mixtral-8x7b'],
        ollama_api_base: 'http://ollama:11434',
      });
    });

    it('should trigger all DOM form, provider, model, and diagnostics template bindings', () => {
      const hostEl = fixture.nativeElement as HTMLElement;

      // Seed custom provider keys and configured models and render @for blocks
      component.customProviderKeys.set({ groq: 'g-123', mistral: 'm-456' });
      component.configuredModels.set(['ollama:llama3']);
      fixture.detectChanges();

      expect(hostEl.querySelectorAll('[data-testid="btn-remove-provider-key"]').length).toBe(2);
      expect(hostEl.querySelectorAll('[data-testid="btn-remove-configured-model"]').length).toBe(1);

      // Click Test Ollama Connection and Test gemma-4-sql Engine buttons
      const testOllamaBtn = hostEl.querySelector<HTMLButtonElement>(
        '[data-testid="btn-test-ollama"]',
      );
      const testGemmaBtn = hostEl.querySelector<HTMLButtonElement>(
        '[data-testid="btn-test-gemma4sql"]',
      );
      expect(testOllamaBtn).toBeTruthy();
      expect(testGemmaBtn).toBeTruthy();
      testOllamaBtn?.click();
      fixture.detectChanges();
      expect(
        adminServiceMock.testLlmConnectionApiV1AdminLlmTestConnectionPost,
      ).toHaveBeenCalledWith({
        provider: 'ollama',
        model_id: null,
        api_base: null,
        gemma4_sql_backend: null,
        run_inference_smoke_test: true,
      });
      expect(hostEl.querySelector('.message')?.textContent).toContain('Ollama Llama 3');

      testGemmaBtn?.click();
      fixture.detectChanges();
      expect(
        adminServiceMock.testLlmConnectionApiV1AdminLlmTestConnectionPost,
      ).toHaveBeenCalledWith({
        provider: 'gemma4sql',
        model_id: component.gemma4SqlModelName(),
        api_base: null,
        gemma4_sql_backend: component.gemma4SqlBackend(),
        run_inference_smoke_test: true,
      });

      // Click Add Key and Remove Provider Key buttons
      component.formModel.update((m) => ({
        ...m,
        newProviderSlug: 'gemini',
        newProviderKey: 'gem-789',
      }));
      fixture.detectChanges();

      const addProviderBtn = hostEl.querySelector<HTMLButtonElement>(
        '[data-testid="btn-add-provider-key"]',
      );
      expect(addProviderBtn).toBeTruthy();
      addProviderBtn?.click();
      fixture.detectChanges();
      expect(component.customProviderKeys()['gemini']).toBe('gem-789');
      expect(hostEl.querySelectorAll('[data-testid="btn-remove-provider-key"]').length).toBe(3);

      const removeProviderBtn = hostEl.querySelector<HTMLButtonElement>(
        '[data-testid="btn-remove-provider-key"]',
      );
      expect(removeProviderBtn).toBeTruthy();
      removeProviderBtn?.click();
      fixture.detectChanges();
      expect(hostEl.querySelectorAll('[data-testid="btn-remove-provider-key"]').length).toBe(2);

      // Click Add Model and Remove Configured Model buttons
      component.formModel.update((m) => ({
        ...m,
        newModelSpec: 'groq:mixtral-8x7b',
      }));
      fixture.detectChanges();

      const addModelBtn = hostEl.querySelector<HTMLButtonElement>(
        '[data-testid="btn-add-configured-model"]',
      );
      expect(addModelBtn).toBeTruthy();
      addModelBtn?.click();
      fixture.detectChanges();
      expect(component.configuredModels()).toContain('groq:mixtral-8x7b');
      expect(hostEl.querySelectorAll('[data-testid="btn-remove-configured-model"]').length).toBe(2);

      const removeModelBtn = hostEl.querySelector<HTMLButtonElement>(
        '[data-testid="btn-remove-configured-model"]',
      );
      expect(removeModelBtn).toBeTruthy();
      removeModelBtn?.click();
      fixture.detectChanges();
      expect(hostEl.querySelectorAll('[data-testid="btn-remove-configured-model"]').length).toBe(1);

      // Click Open Diagnostics and Re-ingest CSVs buttons
      const allButtons = Array.from(hostEl.querySelectorAll<HTMLButtonElement>('button'));
      const openDiagBtn = allButtons.find((btn) => btn.textContent?.includes('Open Diagnostics'));
      const reingestBtn = allButtons.find((btn) => btn.textContent?.includes('Re-ingest CSVs'));
      expect(openDiagBtn).toBeTruthy();
      expect(reingestBtn).toBeTruthy();

      openDiagBtn?.click();
      expect(mockConnectionService.openDiagnosticsDialog).toHaveBeenCalledTimes(1);

      reingestBtn?.click();
      fixture.detectChanges();
      expect(mockConnectionService.triggerReingest).toHaveBeenCalledTimes(1);

      // Cover disabled binding with isSaving true/false and trigger <form> (submit)
      component.isSaving.set(true);
      fixture.detectChanges();
      const submitBtn = hostEl.querySelector<HTMLButtonElement>('button[type="submit"]');
      expect(submitBtn?.disabled).toBe(true);

      component.isSaving.set(false);
      fixture.detectChanges();
      expect(submitBtn?.disabled).toBe(false);

      adminServiceMock.writeAdminSettingsApiV1AdminSettingsPut.mockClear();
      const formEl = hostEl.querySelector<HTMLFormElement>('form');
      expect(formEl).toBeTruthy();
      formEl?.dispatchEvent(new Event('submit'));
      fixture.detectChanges();
      expect(adminServiceMock.writeAdminSettingsApiV1AdminSettingsPut).toHaveBeenCalledTimes(1);
    });
  });

  describe('when load returns missing API keys', () => {
    beforeEach(async () => {
      adminServiceMock.readAdminSettingsApiV1AdminSettingsGet.mockReturnValue(
        of({ api_keys: undefined, visible_models: ['model-1'] }),
      );

      fixture = TestBed.createComponent(AdminComponent);
      component = fixture.componentInstance;
      fixture.detectChanges();
      await fixture.whenStable();
    });

    it('should handle missing settings on initial load gracefully', () => {
      const val = component.formModel();
      expect(val.openai).toBe('');
      expect(val.anthropic).toBe('');
    });
  });
});
