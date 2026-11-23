/**
 * @fileoverview HTTP widget configuration editor component supporting custom methods,
 * URLs, query parameters, headers, JSON body validation, and live test execution.
 */
import { Component, input, model, inject, signal, linkedSignal } from '@angular/core';
import { JsonPipe } from '@angular/common';
import { HttpClient, HttpHeaders, HttpParams } from '@angular/common/http';
import {
  FormRoot,
  FormField,
  form,
  required,
  pattern,
  applyEach,
  schema,
  validate,
} from '@angular/forms/signals';
import { finalize } from 'rxjs/operators';

import { DashboardsService, ExecutionService, WidgetConfig, WidgetUpdate } from '../api-client';
import { narrowRecordPayload } from '../widget/widget-data.guards';
import {
  extractWidgetExecutionPayload,
  type WidgetExecutionPayload,
} from '../dashboard/dashboard.models';
import { LOCAL_DRAFT_WIDGET_ID } from '../dashboard/widget-builder/widget-builder.store';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { MatButtonModule } from '@angular/material/button';
import { MatSlideToggleModule } from '@angular/material/slide-toggle';
import { MatIconModule } from '@angular/material/icon';
import { MatExpansionModule } from '@angular/material/expansion';
import { MatDividerModule } from '@angular/material/divider';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';

/** Represents a generic key-value pair for HTTP headers or parameters. */
interface KeyValuePair {
  /** The key string. */
  key: string;
  /** The value string. */
  value: string;
}

/** Represents the form model for HTTP widget configuration. */
interface HttpConfigForm {
  /** HTTP method (e.g., GET, POST). */
  method: string;
  /** Target URL. */
  url: string;
  /** Whether to forward auth credentials. */
  forward_auth: boolean;
  /** Request body as a JSON string. */
  body: string;
  /** Array of HTTP query parameters. */
  params: KeyValuePair[];
  /** Array of HTTP headers. */
  headers: KeyValuePair[];
}

/** Strongly typed persisted HTTP widget configuration payload. */
export interface HttpWidgetConfigPayload {
  /** Horizontal grid X position. */
  x?: number;
  /** Vertical grid Y position. */
  y?: number;
  /** Widget width in grid columns. */
  w?: number;
  /** Widget height in grid rows. */
  h?: number;
  /** Optional subtitle or caption. */
  subtitle?: string | null;
  /** Optional description or guidance. */
  description?: string | null;
  /** HTTP request method (`'GET'`, `'POST'`, `'PUT'`, `'DELETE'`). */
  method?: 'GET' | 'POST' | 'PUT' | 'DELETE';
  /** Target HTTP endpoint URL. */
  url?: string | null;
  /** Query string parameter map. */
  params?: Record<string, string>;
  /** Custom HTTP request headers map. */
  headers?: Record<string, string>;
  /** Parsed JSON request body payload. */
  body?: Record<string, string> | null;
  /** Whether to forward the active session's Bearer JWT token. */
  meta_forward_auth?: boolean;
}

/** Alias for strongly typed HTTP widget configuration model. */
export type HttpWidgetConfig = WidgetConfig | HttpWidgetConfigPayload;

/** Result payload produced when testing or saving an HTTP widget configuration. */
export type HttpTestResultPayload =
  WidgetExecutionPayload | Record<string, unknown> | unknown[] | string | number | boolean | null;

/** Form schema for validating a key-value pair. */
const pairSchema = schema<KeyValuePair>((f) => {
  required(f.key);
  required(f.value);
});

/**
 * Component for editing HTTP configuration for widgets.
 */
@Component({
  selector: 'app-http-config',
  imports: [
    JsonPipe,
    FormRoot,
    FormField,
    MatFormFieldModule,
    MatInputModule,
    MatSelectModule,
    MatButtonModule,
    MatSlideToggleModule,
    MatIconModule,
    MatExpansionModule,
    MatDividerModule,
    MatProgressSpinnerModule,
  ],
  styles: [
    `
      :host {
        display: flex;
        flex-direction: column;
        height: 100%;
      }
      .main-layout {
        flex: 1;
        display: flex;
        overflow: hidden;
      }
      .config-panel {
        flex: 1;
        overflow-y: auto;
        padding: 16px;
        display: flex;
        flex-direction: column;
        gap: 16px;
        background-color: var(--sys-surface);
      }
      .preview-panel {
        flex: 1;
        background-color: var(--sys-background);
        border-left: 1px solid var(--sys-surface-border);
        display: flex;
        flex-direction: column;
      }
      .preview-header {
        padding: 8px 16px;
        background-color: var(--sys-background);
        font-size: 11px;
        font-weight: 700;
        text-transform: uppercase;
        color: var(--sys-text-secondary);
        border-bottom: 1px solid var(--sys-surface-border);
      }
      .json-code {
        flex: 1;
        padding: 16px;
        font-family: monospace;
        font-size: 12px;
        overflow: auto;
        white-space: pre-wrap;
        word-break: break-all;
        color: var(--sys-text-primary);
      }
      .array-row {
        display: flex;
        gap: 8px;
        align-items: center;
        margin-bottom: 8px;
      }
      .header-bar {
        padding: 8px 16px;
        background-color: var(--sys-surface);
        border-bottom: 1px solid var(--sys-surface-border);
        display: flex;
        justify-content: space-between;
        align-items: center;
      }
      .header-title {
        font-size: 0.875rem;
        font-weight: 500;
        color: var(--sys-text-primary);
      }
      .btn-spinner {
        margin-right: 8px;
      }
      .endpoint-row {
        display: flex;
        gap: 16px;
      }
      .method-field {
        width: 128px;
      }
      .url-field {
        flex-grow: 1;
      }
      .auth-toggle-group {
        margin-bottom: 16px;
      }
      .auth-toggle-hint {
        font-size: 0.75rem;
        margin: 4px 0 0 40px;
        color: var(--sys-text-secondary);
      }
      .kv-field {
        flex: 1;
      }
      .body-field {
        width: 100%;
      }
      .json-textarea {
        font-family: monospace;
      }
    `,
  ],
  templateUrl: './http-config.component.html',
})
export class HttpConfigComponent {
  /** Dashboards API. */
  private readonly dashboardsApi = inject(DashboardsService);
  /** Execution API. */
  private readonly executionApi = inject(ExecutionService);
  /** HTTP client for testing in-memory draft HTTP configurations. */
  private readonly httpClient = inject(HttpClient);

  /** ID of the dashboard. */
  readonly dashboardId = input<string>('');
  /** ID of the widget. */
  readonly widgetId = input<string>('');
  /** Two-way bound HTTP widget configuration (`[(config)]`). */
  readonly config = model<HttpWidgetConfig>({});

  /** Whether the test is running. */
  readonly isRunning = signal(false);
  /** The result of the test run. */
  readonly result = signal<HttpTestResultPayload>(null);

  /** The form model for HTTP configuration. */
  readonly formModel = linkedSignal<HttpConfigForm>(() => this.parseConfig(this.config()));

  /** The form control for HTTP configuration. */
  readonly form = form(this.formModel, (f) => {
    required(f.method);
    required(f.url);
    pattern(f.url, /^https?:\/\/.+/);
    applyEach(f.params, pairSchema);
    applyEach(f.headers, pairSchema);
    validate(f.body, (ctx) => {
      const value = ctx.value();
      if (!value || value.trim() === '') return null;
      try {
        JSON.parse(value);
        return null;
      } catch {
        return {
          kind: 'invalidJson',
          message: $localize`:@@msg_invalid_json_format_63480d:Invalid JSON format`,
        };
      }
    });
  });

  /**
   * Checks if a form field is invalid.
   * @param fieldTree The field tree function to check.
   * @returns True if invalid and touched/dirty.
   */
  isFieldInvalid(
    fieldTree: () => { invalid: () => boolean; dirty: () => boolean; touched: () => boolean },
  ): boolean {
    return !!(fieldTree().invalid() && (fieldTree().dirty() || fieldTree().touched()));
  }

  /**
   * Parses the initial configuration into a form model.
   *
   * @param config - The raw configuration object.
   * @returns The form model.
   */
  parseConfig(config: HttpWidgetConfig | Record<string, unknown> | null): HttpConfigForm {
    const rec = narrowRecordPayload(config);
    if (!rec)
      return { method: 'GET', url: '', forward_auth: false, body: '', params: [], headers: [] };
    let bodyText = '';
    if (rec['body']) {
      try {
        bodyText = JSON.stringify(rec['body'], null, 2);
      } catch {
        bodyText = String(rec['body']);
      }
    }

    const params: KeyValuePair[] = [];
    if (rec['params']) {
      Object.entries(rec['params']).forEach(([k, v]) => {
        params.push({ key: k, value: String(v) });
      });
    }

    const headers: KeyValuePair[] = [];
    if (rec['headers']) {
      Object.entries(rec['headers']).forEach(([k, v]) => {
        headers.push({ key: k, value: String(v) });
      });
    }

    return {
      method: typeof rec['method'] === 'string' && rec['method'] ? rec['method'] : 'GET',
      url: typeof rec['url'] === 'string' ? rec['url'] : '',
      forward_auth: !!rec['meta_forward_auth'],
      body: bodyText,
      params,
      headers,
    };
  }

  /**
   * Adds a new parameter or header item.
   * @param type The type of item to add.
   */
  addItem(type: 'params' | 'headers'): void {
    this.formModel.update((m) => {
      const target = type === 'params' ? m.params : m.headers;
      return {
        ...m,
        [type]: [...target, { key: '', value: '' }],
      };
    });
  }

  /**
   * Removes a parameter or header item.
   * @param type The type of item to remove.
   * @param index The index to remove.
   */
  removeItem(type: 'params' | 'headers', index: number): void {
    this.formModel.update((m) => {
      const target = type === 'params' ? m.params : m.headers;
      return {
        ...m,
        [type]: target.filter((_, i) => i !== index),
      };
    });
  }

  /**
   * Saves the configuration and runs a test.
   */
  saveAndTest(): void {
    if (this.form().invalid()) return;
    this.isRunning.set(true);
    this.result.set(null);

    const f = this.formModel();
    const bodyObj: unknown = f.body ? JSON.parse(f.body) : null;
    const stringBodyMap: Record<string, string> | null =
      bodyObj !== null && typeof bodyObj === 'object' && !Array.isArray(bodyObj)
        ? Object.fromEntries(
            Object.entries(bodyObj).map(([k, v]) => [
              k,
              typeof v === 'string' ? v : JSON.stringify(v),
            ]),
          )
        : null;

    const normalizedMethod: 'GET' | 'POST' | 'PUT' | 'DELETE' =
      f.method === 'POST' || f.method === 'PUT' || f.method === 'DELETE' ? f.method : 'GET';

    const paramsObj = this.arrToObj(f.params);
    const headersObj = this.arrToObj(f.headers);
    const newConfig: HttpWidgetConfigPayload = {
      method: normalizedMethod,
      url: f.url,
      params: paramsObj,
      headers: headersObj,
      body: stringBodyMap,
      meta_forward_auth: f.forward_auth,
    };

    if (this.widgetId() === LOCAL_DRAFT_WIDGET_ID) {
      this.config.set(newConfig);
      this.httpClient
        .request<HttpTestResultPayload>(f.method, f.url, {
          params: new HttpParams({ fromObject: paramsObj }),
          headers: new HttpHeaders(headersObj),
          body: bodyObj,
        })
        .pipe(finalize(() => this.isRunning.set(false)))
        .subscribe({
          next: (res: HttpTestResultPayload) => this.result.set(res),
          error: (err: unknown) => this.result.set({ error: 'Run failed', detail: err }),
        });
      return;
    }

    const update: WidgetUpdate = { config: newConfig };
    this.dashboardsApi
      .updateWidgetApiV1DashboardsWidgetsWidgetIdPut(this.widgetId(), update)
      .subscribe({
        next: () => {
          this.executeTestRun();
          this.config.set(newConfig);
        },
        error: (err: unknown) => {
          this.isRunning.set(false);
          this.result.set({ error: 'Save failed', detail: err });
        },
      });
  }

  /** Executes the test run. */
  private executeTestRun(): void {
    this.executionApi
      .refreshDashboardApiV1DashboardsDashboardIdRefreshPost(this.dashboardId())
      .pipe(finalize(() => this.isRunning.set(false)))
      .subscribe({
        next: (map: Record<string, unknown>) =>
          this.result.set(
            extractWidgetExecutionPayload(map, this.widgetId()) || {
              info: 'No Data returned for this widget ID',
            },
          ),
        error: (err: unknown) => this.result.set({ error: 'Run failed', detail: err }),
      });
  }

  /**
   * Converts an array of KeyValuePairs to a Record object.
   *
   * @param arr - The array of pairs.
   * @returns The resulting object.
   */
  arrToObj(arr: { key: string; value: string }[]): Record<string, string> {
    const obj: Record<string, string> = {};
    arr.forEach((i) => {
      if (i.key) obj[i.key] = i.value;
    });
    return obj;
  }
}
