/**
 * @fileoverview Marketplace template selection step subcomponent for `WidgetBuilderComponent`
 * and `TemplateWizardComponent`.
 *
 * Renders a Signal Forms search box, two-way `model()` category filter chips, loading spinner,
 * and accessible marketplace template card grid using semantic Material 3 styles.
 */

import { Component, input, model, output } from '@angular/core';
import { FormField, form } from '@angular/forms/signals';
import { MatChipsModule } from '@angular/material/chips';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatIconModule } from '@angular/material/icon';
import { MatInputModule } from '@angular/material/input';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';

import { TemplateResponse } from '../../api-client';

/**
 * Marketplace template browser step inside `WidgetBuilderComponent` and `TemplateWizardComponent`.
 */
@Component({
  selector: 'app-widget-builder-marketplace-step',
  imports: [
    FormField,
    MatFormFieldModule,
    MatInputModule,
    MatIconModule,
    MatChipsModule,
    MatProgressSpinnerModule,
  ],
  template: `
    <div class="marketplace-step-container">
      <div class="marketplace-toolbar">
        <mat-form-field
          appearance="outline"
          density="compact"
          subscriptSizing="dynamic"
          class="search-field"
        >
          <mat-icon aria-hidden="true" matPrefix>search</mat-icon>
          <input
            matInput
            [formField]="searchField"
            i18n-aria-label
            aria-label="Search templates"
            i18n-placeholder
            placeholder="Search templates..."
          />
        </mat-form-field>
        <mat-chip-listbox i18n-aria-label aria-label="Template categories">
          @for (cat of categories(); track cat) {
            <mat-chip-option
              [selected]="selectedCategory() === cat"
              (click)="toggleCategory(cat)"
              >{{ cat }}</mat-chip-option
            >
          }
        </mat-chip-listbox>
      </div>

      @if (loadingTemplates()) {
        <div class="loading-spinner-box">
          <mat-spinner
            diameter="40"
            i18n-aria-label
            aria-label="Loading marketplace templates"
          ></mat-spinner>
        </div>
      }

      <div class="marketplace-grid" role="list">
        @for (t of templates(); track t.id) {
          <div role="listitem">
            <div
              class="template-card"
              [class.selected]="selectedTemplateId() === t.id"
              (click)="templateSelect.emit(t)"
              (keydown.enter)="templateSelect.emit(t)"
              (keydown.space)="templateSelect.emit(t); $event.preventDefault()"
              tabindex="0"
              role="button"
              [attr.aria-pressed]="selectedTemplateId() === t.id"
            >
              <div class="template-title">{{ t.title }}</div>
              <div class="template-category">{{ t.category }}</div>
              <div class="template-description">{{ t.description }}</div>
            </div>
          </div>
        }
      </div>
    </div>
  `,
  styles: [
    `
      :host {
        display: block;
        height: 100%;
      }
      .marketplace-step-container {
        padding: 24px;
        height: 100%;
        overflow-y: auto;
        box-sizing: border-box;
      }
      .marketplace-toolbar {
        display: flex;
        gap: 16px;
        margin-bottom: 16px;
        align-items: center;
        flex-wrap: wrap;
      }
      .search-field {
        width: 256px;
      }
      .loading-spinner-box {
        display: flex;
        justify-content: center;
        padding: 48px;
      }
      .marketplace-grid {
        display: grid;
        grid-template-columns: repeat(auto-fill, minmax(260px, 1fr));
        gap: 16px;
      }
      .template-card {
        height: 100%;
        box-sizing: border-box;
        border: 1px solid var(--sys-surface-border);
        background-color: var(--sys-surface);
        border-radius: 8px;
        padding: 16px;
        cursor: pointer;
        transition: all 0.2s;
        outline: none;
        color: var(--sys-text-primary);
      }
      .template-card:hover {
        background-color: var(--sys-hover);
        border-color: var(--sys-primary);
        transform: translateY(-2px);
      }
      .template-card:focus-visible {
        outline: 2px solid var(--sys-primary);
        outline-offset: 2px;
      }
      .template-card.selected {
        background-color: var(--sys-selected);
        border-color: var(--sys-primary);
        box-shadow: 0 0 0 1px var(--sys-primary);
      }
      .template-title {
        font-weight: 500;
        color: var(--sys-primary);
        margin-bottom: 4px;
      }
      .template-category {
        font-size: 0.75rem;
        text-transform: uppercase;
        letter-spacing: 0.05em;
        margin-bottom: 8px;
        color: var(--sys-text-secondary);
      }
      .template-description {
        font-size: 0.875rem;
        color: var(--sys-on-surface-variant);
        display: -webkit-box;
        -webkit-line-clamp: 3;
        -webkit-box-orient: vertical;
        overflow: hidden;
      }
    `,
  ],
})
export class WidgetBuilderMarketplaceStepComponent {
  /** Available category filter labels. */
  readonly categories = input<string[]>([]);
  /** Two-way bound active category filter, or `null` when unfiltered (`[(selectedCategory)]`). */
  readonly selectedCategory = model<string | null>(null);
  /** Two-way bound search query string (`[(searchQuery)]`). */
  readonly searchQuery = model<string>('');
  /** Signal Form field bound to `searchQuery`. */
  readonly searchField = form(this.searchQuery);
  /** Whether templates are currently loading. */
  readonly loadingTemplates = input<boolean>(false);
  /** Loaded marketplace template records. */
  readonly templates = input<TemplateResponse[]>([]);
  /** Currently selected template ID. */
  readonly selectedTemplateId = input<string | undefined>(undefined);

  /** Emits the chosen `TemplateResponse` when a template card is clicked or activated via keyboard. */
  readonly templateSelect = output<TemplateResponse>();

  /**
   * Toggles the active category filter in `selectedCategory`.
   *
   * @param cat - Category label clicked by the user.
   */
  toggleCategory(cat: string): void {
    this.selectedCategory.set(this.selectedCategory() === cat ? null : cat);
  }

  /**
   * Builds a localized accessible ARIA label for a marketplace template card.
   *
   * @param t - The template response object.
   * @returns Localized ARIA label string.
   */
  getTemplateAriaLabel(t: TemplateResponse): string {
    return $localize`:@@msg_select_template_d7f14f:Select template: ${t.title} ${t.category || ''} ${t.description || ''}`.trim();
  }
}
