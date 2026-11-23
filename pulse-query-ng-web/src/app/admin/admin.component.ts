/**
 * @fileoverview Administrative configuration component for managing LLM API keys,
 * `gemma-4-sql` backend settings, model visibility, live connection testing, and database diagnostics.
 */
import { Component, OnInit, inject, signal, computed, DestroyRef } from '@angular/core';
import { form, FormRoot, FormField } from '@angular/forms/signals';
import { MatCardModule } from '@angular/material/card';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatCheckboxModule } from '@angular/material/checkbox';
import { MatButtonModule } from '@angular/material/button';
import {
  AdminService,
  AdminSettingsUpdateRequest,
  AiService,
  LlmProviderHealthResponse,
  ModelInfo,
} from '../api-client';
import { ConnectionStatusService } from '../core/health/connection-status.service';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { forkJoin, Subject, timer } from 'rxjs';
import { switchMap } from 'rxjs/operators';

/**
 * Keyed model visibility selection entry bound inside the Signal Form.
 */
export interface VisibleModelChoice {
  /** Stable model identifier. */
  id: string;
  /** Human-readable display name. */
  name: string;
  /** Whether the model is visible to clinical users. */
  enabled: boolean;
}

/**
 * Strongly typed Signal Form state model for `AdminComponent`.
 */
export interface AdminFormModel {
  /** OpenAI API key value. */
  openai: string;
  /** Anthropic API key value. */
  anthropic: string;
  /** Custom Ollama base URL override. */
  ollamaApiBase: string;
  /** Draft `any-llm` provider slug input. */
  newProviderSlug: string;
  /** Draft `any-llm` provider API key input. */
  newProviderKey: string;
  /** Draft `provider:model` specification input. */
  newModelSpec: string;
  /** Keyed list of model visibility choices. */
  models: VisibleModelChoice[];
}

/**
 * Component providing the administration interface for API keys, `gemma-4-sql`, model selection, and system diagnostics.
 */
@Component({
  selector: 'app-admin',
  imports: [
    FormRoot,
    FormField,
    MatCardModule,
    MatFormFieldModule,
    MatInputModule,
    MatCheckboxModule,
    MatButtonModule,
  ],
  templateUrl: './admin.component.html',
  styles: [
    `
      .admin-container {
        padding: 20px;
        max-width: 680px;
        margin: 0 auto;
        color: var(--sys-on-surface);
      }
      .section {
        margin-bottom: 1.5rem;
        padding: 1.25rem;
        border: 1px solid var(--sys-surface-border);
        background-color: var(--sys-surface);
        border-radius: 8px;
        display: block;
      }
      .key-item {
        margin-bottom: 0.75rem;
        display: flex;
        flex-direction: column;
      }
      .full-width-field {
        width: 100%;
      }
      .subsection-heading {
        font-size: 0.875rem;
        font-weight: 600;
        margin: 1rem 0 0.5rem;
        color: var(--sys-on-surface);
      }
      .inline-form-row {
        display: flex;
        align-items: center;
        gap: 0.5rem;
        margin-bottom: 0.5rem;
        flex-wrap: wrap;
      }
      .inline-field {
        flex: 1 1 180px;
      }
      .configured-entry-row {
        display: flex;
        align-items: center;
        justify-content: space-between;
        font-size: 0.75rem;
        padding: 0.25rem 0;
      }
      .mono-spec {
        font-family: monospace;
      }
      .model-item {
        margin-bottom: 0.5rem;
      }
      .diag-actions {
        margin-top: 1rem;
        display: flex;
        gap: 0.5rem;
        flex-wrap: wrap;
      }
      .message {
        margin-top: 1rem;
        color: var(--sys-on-primary-container);
        background-color: var(--sys-primary-container);
        border: 1px solid var(--sys-primary);
        padding: 1rem;
        border-radius: 4px;
        font-weight: 600;
      }
      .loading {
        padding: 20px;
        text-align: center;
        color: var(--sys-text-secondary);
      }
      h2,
      h3 {
        color: var(--sys-on-surface);
        margin-top: 0;
      }
      p {
        color: var(--sys-text-secondary);
      }
    `,
  ],
})
export class AdminComponent implements OnInit {
  /** Backend administration API service. */
  private readonly adminService = inject(AdminService);
  /** AI model management API service. */
  private readonly aiService = inject(AiService);
  /** Destroy reference for cleaning up subscriptions and timers. */
  private readonly destroyRef = inject(DestroyRef);
  /** Service monitoring backend and database health statuses. */
  private readonly connectionService = inject(ConnectionStatusService);
  /** Reactive trigger stream that schedules automatic status message clearing after 3000ms. */
  private readonly statusMessageTrigger$ = new Subject<string>();

  /** Whether the initial admin settings have finished loading. */
  readonly settingsLoaded = signal<boolean>(false);
  /** List of all available LLM models from the backend. */
  readonly availableModels = signal<ModelInfo[]>([]);
  /** Status or feedback message displayed to the administrator. */
  readonly message = signal<string>('');
  /** Whether a settings save operation is currently in progress. */
  readonly isSaving = signal<boolean>(false);
  /** Additional `any-llm` provider API keys (e.g. `groq`, `mistral`, `gemini`, `cohere`). */
  readonly customProviderKeys = signal<Record<string, string>>({});
  /** Configured `any-llm` model identifiers (`provider:model`). */
  readonly configuredModels = signal<string[]>([]);
  /** Selected `gemma-4-sql` backend engine (`mlx`, `jax`, `pytorch`, `keras`, `maxtext`, `api`). */
  readonly gemma4SqlBackend = signal<string>('mlx');
  /** Target `gemma-4-sql` model identifier. */
  readonly gemma4SqlModelName = signal<string>('google/gemma-4-sql-9b');
  /** Live LLM connection test result from `/api/v1/admin/llm/test-connection`. */
  readonly lastConnectionTestResult = signal<LlmProviderHealthResponse | null>(null);

  /** Reactive signal model backing all form inputs via Angular Signal Forms. */
  readonly formModel = signal<AdminFormModel>({
    openai: '',
    anthropic: '',
    ollamaApiBase: '',
    newProviderSlug: '',
    newProviderKey: '',
    newModelSpec: '',
    models: [],
  });

  /** Signal-based form instance bound to `formModel`. */
  readonly adminForm = form(this.formModel);

  /** Computed list of custom `any-llm` provider key entries. */
  readonly customProviderEntries = computed(() => Object.entries(this.customProviderKeys()));

  /**
   * Adds or updates a custom Mozilla `any-llm` provider API key entry from the Signal Form draft fields.
   */
  addCustomProviderKey(): void {
    const current = this.formModel();
    const slug = current.newProviderSlug.trim().toLowerCase();
    const key = current.newProviderKey.trim();
    if (!slug || !key) return;
    this.customProviderKeys.update((curr) => ({ ...curr, [slug]: key }));
    this.formModel.update((m) => ({ ...m, newProviderSlug: '', newProviderKey: '' }));
  }

  /**
   * Removes a custom `any-llm` provider API key entry.
   *
   * @param provider - Provider slug to remove.
   */
  removeCustomProviderKey(provider: string): void {
    this.customProviderKeys.update((curr) => {
      const next = { ...curr };
      delete next[provider];
      return next;
    });
  }

  /**
   * Adds a new `provider:model` specification to `configuredModels` from the Signal Form draft field.
   */
  addConfiguredModel(): void {
    const spec = this.formModel().newModelSpec.trim();
    if (!spec || (!spec.includes(':') && !spec.includes('/'))) return;
    if (!this.configuredModels().includes(spec)) {
      this.configuredModels.update((curr) => [...curr, spec]);
    }
    this.formModel.update((m) => ({ ...m, newModelSpec: '' }));
  }

  /**
   * Removes a configured `any-llm` model specification.
   *
   * @param spec - Model specification string to remove.
   */
  removeConfiguredModel(spec: string): void {
    this.configuredModels.update((curr) => curr.filter((m) => m !== spec));
  }

  /**
   * Tests live connectivity and 1-token smoke inference for an LLM provider via `/api/v1/admin/llm/test-connection`.
   *
   * @param provider - Provider slug (`'ollama'`, `'gemma4sql'`, `'gemini'`, `'openai'`, etc.).
   * @param modelId - Optional target model identifier.
   */
  testProviderConnection(provider: string, modelId?: string): void {
    if (!this.adminService.testLlmConnectionApiV1AdminLlmTestConnectionPost) return;
    const ollamaBase = this.formModel().ollamaApiBase.trim();
    this.adminService
      .testLlmConnectionApiV1AdminLlmTestConnectionPost({
        provider,
        model_id: modelId || null,
        api_base: provider === 'ollama' ? ollamaBase || null : null,
        gemma4_sql_backend: provider === 'gemma4sql' ? this.gemma4SqlBackend().trim() : null,
        run_inference_smoke_test: true,
      })
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (res: LlmProviderHealthResponse) => {
          this.lastConnectionTestResult.set(res);
          this.showTransientMessage(
            `${res.display_name}: ${res.status || 'connected'} — ${res.message || ''}`,
          );
        },
        error: () => {
          this.showTransientMessage(
            $localize`:@@msg_connection_test_failed_021f84:Connection test failed.`,
          );
        },
      });
  }

  /** Computed signal returning the current PostgreSQL connection status label. */
  readonly pgStatus = computed(
    () =>
      this.connectionService.healthData()?.postgres?.status ||
      $localize`:@@msg_unknown_34cf9b:Unknown`,
  );

  /** Computed signal returning the current DuckDB OLAP engine status label. */
  readonly duckStatus = computed(
    () =>
      this.connectionService.healthData()?.duckdb?.status ||
      $localize`:@@msg_unknown_34cf9b:Unknown`,
  );

  /** Computed signal returning a human-readable description of the hospital dataset status. */
  readonly dataStatusText = computed(() => {
    const data = this.connectionService.healthData()?.data;
    if (!data) return $localize`:@@msg_checking_f53bf6:Checking...`;
    return data.has_default_data
      ? $localize`:@@msg_default_csv_present_9f9088:Default CSV Present`
      : $localize`:@@msg_synthetic_fallback_active_4d10b8:Synthetic Fallback Active`;
  });

  /**
   * Displays a status message and resets the 3000ms auto-dismiss RxJS timer stream.
   *
   * @param text - Localized status message to display.
   */
  private showTransientMessage(text: string): void {
    this.message.set(text);
    this.statusMessageTrigger$.next(text);
  }

  /** Opens the system connection diagnostics modal dialog. */
  openDiagnostics(): void {
    this.connectionService.openDiagnosticsDialog();
  }

  /** Triggers a re-ingestion of the hospital CSV datasets on the backend. */
  reingestData(): void {
    this.connectionService.triggerReingest().subscribe({
      next: (res) => {
        this.showTransientMessage(
          res.message ||
            $localize`:@@msg_data_re_ingested_successfully_c69938:Data re-ingested successfully!`,
        );
      },
      error: () => {
        this.showTransientMessage(
          $localize`:@@msg_failed_to_re_ingest_csv_09f470:Failed to re-ingest CSV data.`,
        );
      },
    });
  }

  /** Loads current admin settings and available models on component initialization. */
  ngOnInit(): void {
    this.statusMessageTrigger$
      .pipe(
        switchMap(() => timer(3000)),
        takeUntilDestroyed(this.destroyRef),
      )
      .subscribe(() => this.message.set(''));

    forkJoin({
      settings: this.adminService.readAdminSettingsApiV1AdminSettingsGet(),
      models: this.aiService.listAvailableModelsApiV1AiModelsGet(true),
    })
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe(({ settings, models }) => {
        this.availableModels.set(models);

        const rawKeys = settings.api_keys || {};
        const extraKeys: Record<string, string> = {};
        for (const [k, v] of Object.entries(rawKeys)) {
          if (k !== 'openai' && k !== 'anthropic') {
            extraKeys[k] = v;
          }
        }
        this.customProviderKeys.set(extraKeys);
        this.configuredModels.set(settings.configured_models || []);
        if (settings.gemma4_sql_backend) {
          this.gemma4SqlBackend.set(settings.gemma4_sql_backend);
        }
        if (settings.gemma4_sql_model_name) {
          this.gemma4SqlModelName.set(settings.gemma4_sql_model_name);
        }

        this.formModel.set({
          openai: rawKeys['openai'] || '',
          anthropic: rawKeys['anthropic'] || '',
          ollamaApiBase: settings.ollama_api_base || '',
          newProviderSlug: '',
          newProviderKey: '',
          newModelSpec: '',
          models: models.map((model) => ({
            id: model.id,
            name: model.name,
            enabled: (settings.visible_models ?? []).includes(model.id),
          })),
        });

        this.settingsLoaded.set(true);
      });
  }

  /** Persists the updated API keys and visible model selections. */
  saveSettings(): void {
    this.isSaving.set(true);

    const formValue = this.formModel();
    const finalKeys: Record<string, string> = { ...this.customProviderKeys() };

    if (formValue.openai.trim()) {
      finalKeys['openai'] = formValue.openai.trim();
    }
    if (formValue.anthropic.trim()) {
      finalKeys['anthropic'] = formValue.anthropic.trim();
    }

    const selectedModels = formValue.models
      .filter((choice) => choice.enabled)
      .map((choice) => choice.id);

    const payload: AdminSettingsUpdateRequest = {
      api_keys: finalKeys,
      visible_models: selectedModels,
    };
    if (this.configuredModels().length > 0) {
      payload.configured_models = this.configuredModels();
    }
    if (formValue.ollamaApiBase.trim()) {
      payload.ollama_api_base = formValue.ollamaApiBase.trim();
    }

    this.adminService
      .writeAdminSettingsApiV1AdminSettingsPut(payload)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: () => {
          this.isSaving.set(false);
          this.showTransientMessage(
            $localize`:@@msg_settings_saved_successfully_1573b2:Settings saved successfully!`,
          );
        },
        error: () => {
          this.isSaving.set(false);
          this.message.set($localize`:@@msg_error_saving_settings_633755:Error saving settings.`);
        },
      });
  }
}
