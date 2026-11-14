/**
 * @fileoverview Visualization configuration step subcomponent for `WidgetBuilderComponent`.
 *
 * Provides widget title, visualization type chips, X/Y axis column selectors,
 * SQL-to-visualization compatibility validation banners, and live `WidgetComponent` preview
 * using two-way `model()` signals and semantic Material 3 styles.
 */

import { Component, computed, input, model } from '@angular/core';
import { FormField, form } from '@angular/forms/signals';
import { MatButtonModule } from '@angular/material/button';
import { MatChipsModule } from '@angular/material/chips';
import { MatDividerModule } from '@angular/material/divider';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatIconModule } from '@angular/material/icon';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { MatSlideToggleModule } from '@angular/material/slide-toggle';

import { WidgetResponse } from '../../api-client';
import { WidgetExecutionPayload } from '../dashboard.models';
import { WidgetComponent } from '../../widget/widget.component';
import {
  ProcessorOption,
  SQL_NO_MODEL_OPTION,
} from '../../shared/services/processor-catalog.service';
import {
  CanonicalVisualizationType,
  formatVizLabel,
  VisualizationCompatibilityResult,
} from '../../shared/visualizations/viz-compatibility.utils';

/**
 * Metadata describing a selectable visualization type option.
 */
export interface VisualizationOption {
  /** Visualization identifier (e.g. `'table'`, `'bar_chart'`). */
  id: string;
  /** Material icon name. */
  icon: string;
  /** Localized display label. */
  label: string;
}

/**
 * Visualization configuration and preview step inside `WidgetBuilderComponent`.
 */
@Component({
  selector: 'app-widget-builder-visualize-step',
  imports: [
    FormField,
    MatButtonModule,
    MatFormFieldModule,
    MatInputModule,
    MatChipsModule,
    MatIconModule,
    MatDividerModule,
    MatSelectModule,
    MatSlideToggleModule,
    WidgetComponent,
  ],
  template: `
    <div class="visualize-step-layout">
      <div class="visualize-sidebar">
        <h4 i18n class="section-label">Settings</h4>

        <mat-form-field appearance="outline" subscriptSizing="dynamic" class="field-spaced">
          <mat-label i18n>Widget Title</mat-label>
          <input matInput [formField]="titleField" />
        </mat-form-field>

        <mat-form-field appearance="outline" subscriptSizing="dynamic" class="field-spaced-lg">
          <mat-label i18n>Subtitle / Caption</mat-label>
          <input
            matInput
            data-testid="input-widget-subtitle"
            i18n-placeholder
            placeholder="Describe what this widget displays..."
            [formField]="subtitleField"
          />
        </mat-form-field>

        @if (previewWidget()?.type !== 'HTTP' && previewWidget()?.type !== 'TEXT') {
          <mat-divider class="section-divider"></mat-divider>
          <div class="field-spaced">
            <mat-slide-toggle
              data-testid="toggle-allow-natural-text"
              [checked]="allowNaturalText()"
              (change)="allowNaturalText.set($event.checked)"
              i18n
            >
              Allow user natural text input
            </mat-slide-toggle>
          </div>

          <mat-form-field appearance="outline" subscriptSizing="dynamic" class="field-spaced">
            <mat-label i18n>Query Processor (Model or SQL)</mat-label>
            <mat-select
              data-testid="select-widget-processor"
              [value]="selectedProcessor()"
              (selectionChange)="selectedProcessor.set($event.value)"
              i18n-aria-label
              aria-label="Select query processor model or SQL"
            >
              <mat-optgroup i18n-label label="Direct SQL">
                @for (opt of sqlOptions(); track opt.id) {
                  <mat-option [value]="opt.id">{{ opt.name }}</mat-option>
                }
              </mat-optgroup>
              @if (ollamaOptions().length > 0) {
                <mat-optgroup i18n-label label="Ollama Models (Local)">
                  @for (opt of ollamaOptions(); track opt.id) {
                    <mat-option [value]="opt.id">{{ opt.name }}</mat-option>
                  }
                </mat-optgroup>
              }
              @if (anyLlmOptions().length > 0) {
                <mat-optgroup i18n-label label="Configured any-llm Models">
                  @for (opt of anyLlmOptions(); track opt.id) {
                    <mat-option [value]="opt.id">{{ opt.name }} ({{ opt.provider }})</mat-option>
                  }
                </mat-optgroup>
              }
            </mat-select>
          </mat-form-field>

          @if (allowNaturalText()) {
            <mat-form-field appearance="outline" subscriptSizing="dynamic" class="field-spaced">
              <mat-label i18n>Default Natural Text / SQL Prompt</mat-label>
              <input
                matInput
                data-testid="input-natural-text-prompt"
                [formField]="naturalTextPromptField"
              />
            </mat-form-field>
            <mat-form-field appearance="outline" subscriptSizing="dynamic" class="field-spaced-lg">
              <mat-label i18n>Input Placeholder</mat-label>
              <input
                matInput
                data-testid="input-placeholder-text"
                [formField]="placeholderTextField"
              />
            </mat-form-field>
          }
        }

        <div i18n class="section-label">Visualization Type</div>
        <mat-chip-listbox
          class="viz-chip-list"
          [selectable]="true"
          i18n-aria-label
          aria-label="Visualization Type"
        >
          @for (viz of visualizations(); track viz.id) {
            <mat-chip-option
              [selected]="selectedVisualization() === viz.id"
              (click)="selectVisualization(viz.id)"
              (keydown.enter)="selectVisualization(viz.id)"
              (keydown.space)="selectVisualization(viz.id); $event.preventDefault()"
              [attr.data-testid]="'viz-chip-' + viz.id"
              [attr.aria-selected]="selectedVisualization() === viz.id"
              class="viz-option"
            >
              <mat-icon aria-hidden="true">{{ viz.icon }}</mat-icon> {{ viz.label }}
            </mat-chip-option>
          }
        </mat-chip-listbox>

        @if (vizCompatibility(); as compat) {
          @if (!compat.compatible) {
            <div class="compat-error-box" role="alert" data-testid="builder-viz-validation-error">
              <div class="compat-error-title" i18n>Incompatible Visualization</div>
              <div class="compat-error-reason">{{ compat.reason }}</div>
              @if (compat.suggestedVisualizations.length > 0) {
                <div class="compat-suggest-row">
                  @for (sug of compat.suggestedVisualizations; track sug) {
                    <button
                      type="button"
                      mat-stroked-button
                      class="suggest-btn"
                      [attr.data-testid]="'builder-btn-suggest-viz-' + sug"
                      (click)="selectVisualization(sug)"
                    >
                      {{ formatSuggestedViz(sug) }}
                    </button>
                  }
                </div>
              }
            </div>
          } @else if (compat.warnings.length > 0) {
            <div
              class="compat-warning-box"
              role="status"
              data-testid="builder-viz-validation-warning"
            >
              @for (w of compat.warnings; track w.code) {
                <div>{{ w.message }}</div>
              }
            </div>
          }
        }

        @if (showAxesConfig()) {
          <mat-divider class="section-divider"></mat-divider>
          <mat-form-field appearance="outline" subscriptSizing="dynamic" class="field-spaced">
            @if (isPie()) {
              <mat-label i18n>Label Column</mat-label>
            } @else {
              <mat-label i18n>X-Axis / Category</mat-label>
            }
            <mat-select [value]="xKey()" (selectionChange)="xKey.set($event.value)">
              <mat-option i18n [value]="null">Auto</mat-option>
              @for (col of availableColumns(); track col) {
                <mat-option [value]="col">{{ col }}</mat-option>
              }
            </mat-select>
          </mat-form-field>

          <mat-form-field appearance="outline" subscriptSizing="dynamic">
            @if (isPie()) {
              <mat-label i18n>Size Column</mat-label>
            } @else {
              <mat-label i18n>Y-Axis / Value</mat-label>
            }
            <mat-select [value]="yKey()" (selectionChange)="yKey.set($event.value)">
              <mat-option i18n [value]="null">Auto</mat-option>
              @for (col of availableColumns(); track col) {
                <mat-option [value]="col">{{ col }}</mat-option>
              }
            </mat-select>
          </mat-form-field>
        }
      </div>

      <div class="preview-canvas">
        <div class="preview-card-shell" role="status" aria-live="polite">
          @if (previewWidget(); as w) {
            <app-widget
              [widget]="w"
              [dataOverride]="previewData()"
              class="preview-widget-fill"
            ></app-widget>
          }
        </div>
      </div>
    </div>
  `,
  styles: [
    `
      :host {
        display: block;
        height: 100%;
      }
      .visualize-step-layout {
        height: 100%;
        display: flex;
        flex-direction: row;
        overflow: hidden;
      }
      @media (max-width: 960px) {
        .visualize-step-layout {
          flex-direction: column;
        }
      }
      .visualize-sidebar {
        width: 320px;
        flex-shrink: 0;
        border-right: 1px solid var(--sys-surface-border);
        background: var(--sys-surface-variant);
        display: flex;
        flex-direction: column;
        overflow-y: auto;
        padding: 16px;
        box-sizing: border-box;
      }
      @media (max-width: 960px) {
        .visualize-sidebar {
          width: 100%;
          border-right: none;
          border-bottom: 1px solid var(--sys-surface-border);
        }
      }
      .section-label {
        font-size: 0.75rem;
        font-weight: 700;
        text-transform: uppercase;
        margin: 0 0 12px;
        color: var(--sys-text-secondary);
      }
      .field-spaced {
        margin-bottom: 12px;
      }
      .field-spaced-lg {
        margin-bottom: 16px;
      }
      .section-divider {
        margin-bottom: 16px;
      }
      .viz-chip-list {
        margin-bottom: 16px;
        display: flex;
        flex-direction: column;
      }
      .viz-option {
        width: 100%;
        border: 1px solid var(--sys-surface-border);
        border-radius: 4px;
        padding: 8px;
        text-align: center;
        cursor: pointer;
        color: var(--sys-text-secondary);
        background-color: var(--sys-surface);
      }
      .viz-option:hover {
        background-color: var(--sys-hover);
      }
      .viz-option.selected {
        background-color: var(--sys-selected);
        color: var(--sys-primary);
        border-color: var(--sys-primary);
      }
      .compat-error-box {
        padding: 12px;
        border-radius: 6px;
        border: 1px solid var(--sys-error);
        margin-bottom: 16px;
        font-size: 0.75rem;
        background-color: var(--sys-error-container);
        color: var(--sys-on-error-container);
      }
      .compat-error-title {
        font-weight: 600;
        margin-bottom: 4px;
      }
      .compat-error-reason {
        margin-bottom: 8px;
      }
      .compat-suggest-row {
        display: flex;
        flex-wrap: wrap;
        gap: 4px;
      }
      .suggest-btn {
        font-size: 0.75rem;
      }
      .compat-warning-box {
        padding: 12px;
        border-radius: 6px;
        border: 1px solid var(--sys-surface-border);
        margin-bottom: 16px;
        font-size: 0.75rem;
        background-color: var(--sys-surface);
        color: var(--sys-text-secondary);
      }
      .preview-canvas {
        flex-grow: 1;
        display: flex;
        flex-direction: column;
        padding: 32px;
        overflow: hidden;
        position: relative;
        background: var(--sys-background);
      }
      .preview-card-shell {
        border-radius: 8px;
        border: 1px solid var(--sys-surface-border);
        background-color: var(--sys-surface);
        height: 100%;
        width: 100%;
        overflow: hidden;
        display: flex;
        flex-direction: column;
        padding: 16px;
        box-sizing: border-box;
      }
      .preview-widget-fill {
        flex-grow: 1;
        height: 100%;
        width: 100%;
      }
    `,
  ],
})
export class WidgetBuilderVisualizeStepComponent {
  /** Current widget title (`[(title)]`). */
  readonly title = model<string>('');
  /** Current widget subtitle/caption (`[(subtitle)]`). */
  readonly subtitle = model<string>('');
  /** Signal Form field bound to `title`. */
  readonly titleField = form(this.title);
  /** Signal Form field bound to `subtitle`. */
  readonly subtitleField = form(this.subtitle);
  /** Two-way bound active visualization type ID (`[(selectedVisualization)]`). */
  readonly selectedVisualization = model<string | undefined>(undefined);
  /** Available visualization type options. */
  readonly visualizations = input<VisualizationOption[]>([]);
  /** Whether X/Y axis configuration fields should be shown. */
  readonly showAxesConfig = input<boolean>(false);
  /** Whether the selected visualization is a pie chart. */
  readonly isPie = input<boolean>(false);
  /** Column names discovered from preview query execution. */
  readonly availableColumns = input<string[]>([]);
  /** Selected X-axis / label column (`[(xKey)]`). */
  readonly xKey = model<string | null>(null);
  /** Selected Y-axis / value column (`[(yKey)]`). */
  readonly yKey = model<string | null>(null);
  /** Live preview widget response model. */
  readonly previewWidget = input<WidgetResponse | null>(null);
  /** Preview execution payload passed directly to `app-widget` for in-memory drafts. */
  readonly previewData = input<WidgetExecutionPayload>(undefined);
  /** SQL-to-visualization compatibility diagnostic for the active draft and preview dataset. */
  readonly vizCompatibility = input<VisualizationCompatibilityResult | null>(null);

  /** Whether interactive natural-text / SQL execution is enabled on the widget (`[(allowNaturalText)]`). */
  readonly allowNaturalText = model<boolean>(false);
  /** Two-way bound query processor (`'SQL'`, `'ollama:<model>'`, or `'<provider>:<model>'`). */
  readonly selectedProcessor = model<string>('SQL');
  /** Default natural-text prompt saved on the widget (`[(naturalTextPrompt)]`). */
  readonly naturalTextPrompt = model<string>('');
  /** Signal Form field bound to `naturalTextPrompt`. */
  readonly naturalTextPromptField = form(this.naturalTextPrompt);
  /** Placeholder text shown in the widget's natural-text input (`[(placeholderText)]`). */
  readonly placeholderText = model<string>('');
  /** Signal Form field bound to `placeholderText`. */
  readonly placeholderTextField = form(this.placeholderText);
  /** Available processor options loaded from `ProcessorCatalogService`. */
  readonly processors = input<ProcessorOption[]>([SQL_NO_MODEL_OPTION]);

  /** Direct SQL processor options. */
  readonly sqlOptions = computed(() => {
    const sqlOpts = this.processors().filter((p) => p.category === 'SQL');
    return sqlOpts.length > 0 ? sqlOpts : [SQL_NO_MODEL_OPTION];
  });
  /** Local Ollama processor options. */
  readonly ollamaOptions = computed(() => this.processors().filter((p) => p.category === 'OLLAMA'));
  /** Configured `any-llm` processor options. */
  readonly anyLlmOptions = computed(() =>
    this.processors().filter((p) => p.category === 'ANY_LLM'),
  );

  /**
   * Updates `selectedVisualization` when a visualization chip or suggested fallback is clicked.
   *
   * @param vizId - Selected visualization identifier.
   */
  selectVisualization(vizId: string): void {
    this.selectedVisualization.set(vizId);
  }

  /**
   * Formats a canonical visualization identifier into a localized label.
   *
   * @param viz - Canonical visualization identifier.
   * @returns Localized display label.
   */
  formatSuggestedViz(viz: CanonicalVisualizationType): string {
    return formatVizLabel(viz);
  }
}
