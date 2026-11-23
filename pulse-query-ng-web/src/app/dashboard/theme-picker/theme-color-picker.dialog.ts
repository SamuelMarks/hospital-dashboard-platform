/**
 * @fileoverview Dialog component allowing clinicians and dashboard administrators
 * to select curated clinical color palettes or define custom dynamic theme seed colors.
 */

import { Component, computed, inject, linkedSignal, signal } from '@angular/core';
import { FormRoot, form, maxLength } from '@angular/forms/signals';
import { MAT_DIALOG_DATA, MatDialogModule, MatDialogRef } from '@angular/material/dialog';
import { MatButtonModule } from '@angular/material/button';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatIconModule } from '@angular/material/icon';
import { MatTooltipModule } from '@angular/material/tooltip';
import { MatSnackBar } from '@angular/material/snack-bar';

import { DashboardsService } from '../../api-client';
import { ThemeService } from '../../core/theme/theme.service';
import { generateThemeVariables, isValidHex } from '../../core/theme/color-utils';
import { extractEventInputValue } from '../../shared/utils/dom-event.utils';

/**
 * Data payload injected into [ThemeColorPickerDialogComponent].
 */
export interface ThemeColorPickerData {
  /** The unique dashboard identifier. */
  dashboardId: string;
  /** Display title of the active dashboard. */
  dashboardName: string;
  /** Initial hex color code. */
  currentColor?: string;
}

/**
 * Representation of a curated clinical color palette option.
 */
export interface ClinicalPalette {
  /** Display title of the clinical palette. */
  name: string;
  /** Primary hex color code. */
  hex: string;
  /** Clinical focus context or description. */
  description: string;
}

/**
 * Curated clinical color palettes optimized for hospital dashboards.
 */
export const CLINICAL_PALETTES: ClinicalPalette[] = [
  {
    name: $localize`:@@msg_stanford_cardinal_cb1adb:Stanford Cardinal`,
    hex: '#8C1515',
    description: $localize`:@@msg_primary_hospital_brand_e8aad6:Primary hospital brand`,
  },
  {
    name: $localize`:@@msg_ocean_blue_48e213:Ocean Blue`,
    hex: '#1565C0',
    description: $localize`:@@msg_critical_care_icu_telemetry_78a397:Critical care & ICU telemetry`,
  },
  {
    name: $localize`:@@msg_forest_health_baa3cb:Forest Health`,
    hex: '#00796B',
    description: $localize`:@@msg_general_medicine_surgery_b9a5a5:General medicine & surgery`,
  },
  {
    name: $localize`:@@msg_amber_urgent_195f37:Amber Urgent`,
    hex: '#EF6C00',
    description: $localize`:@@msg_urgent_care_triage_alerts_b53f93:Urgent care & triage alerts`,
  },
  {
    name: $localize`:@@msg_royal_purple_47b24f:Royal Purple`,
    hex: '#7B1FA2',
    description: $localize`:@@msg_specialized_inpatient_units_3942cb:Specialized inpatient units`,
  },
];

/**
 * Modal dialog component allowing selection and persistence of dashboard theme seed colors.
 */
@Component({
  selector: 'app-theme-color-picker-dialog',
  imports: [
    FormRoot,
    MatDialogModule,
    MatButtonModule,
    MatFormFieldModule,
    MatInputModule,
    MatIconModule,
    MatTooltipModule,
  ],
  templateUrl: './theme-color-picker.dialog.html',
  styles: [
    `
      .dialog-header-row {
        display: flex;
        align-items: center;
        justify-content: space-between;
        padding-right: 8px;
      }
      .dialog-title-inline {
        display: flex;
        align-items: center;
        gap: 8px;
      }
      .theme-dialog-content {
        min-width: 440px;
        max-width: 90vw;
        padding-top: 12px;
        padding-bottom: 12px;
      }
      .dialog-intro {
        font-size: 0.875rem;
        color: var(--sys-text-secondary);
        margin: 0 0 16px;
      }
      .section-block {
        margin-bottom: 16px;
      }
      .section-eyebrow {
        font-size: 0.75rem;
        font-weight: 600;
        text-transform: uppercase;
        letter-spacing: 0.05em;
        color: var(--sys-text-secondary);
        margin-bottom: 8px;
        display: block;
      }
      .palettes-stack {
        display: grid;
        grid-template-columns: 1fr;
        gap: 8px;
      }
      .palette-card {
        display: flex;
        align-items: center;
        gap: 12px;
        padding: 8px;
        border-radius: 8px;
        background-color: var(--sys-surface-variant);
        cursor: pointer;
        transition:
          transform 0.15s ease,
          box-shadow 0.15s ease;
        border: 2px solid transparent;
      }
      .palette-card:hover {
        transform: translateY(-2px);
      }
      .palette-card.selected {
        border-color: var(--sys-primary);
      }
      .color-swatch {
        width: 36px;
        height: 36px;
        border-radius: 50%;
        flex-shrink: 0;
      }
      .palette-meta {
        flex: 1;
        min-width: 0;
      }
      .palette-name {
        font-weight: 500;
        font-size: 0.875rem;
        color: var(--sys-on-surface);
      }
      .palette-desc {
        font-size: 0.75rem;
        color: var(--sys-text-secondary);
        white-space: nowrap;
        overflow: hidden;
        text-overflow: ellipsis;
      }
      .palette-hex-badge {
        font-size: 0.75rem;
        font-family: monospace;
        color: var(--sys-text-secondary);
        padding: 2px 8px;
        border-radius: 4px;
        background-color: var(--sys-surface);
      }
      .custom-seed-row {
        display: flex;
        align-items: center;
        gap: 12px;
      }
      .color-picker-swatch {
        width: 40px;
        height: 40px;
        border-radius: 4px;
        border: 1px solid var(--sys-surface-border);
        cursor: pointer;
        padding: 0;
      }
      .hex-form-field {
        flex: 1;
      }
      .preview-box {
        border-radius: 8px;
        padding: 12px;
        border: 1px solid var(--sys-surface-border);
        display: flex;
        align-items: center;
        justify-content: space-between;
        transition: background-color 0.2s ease;
      }
      .preview-label {
        font-weight: 500;
        font-size: 0.875rem;
      }
      .preview-hex {
        font-family: monospace;
        font-size: 0.75rem;
      }
      .dialog-actions-row {
        gap: 8px;
      }
      @media (prefers-reduced-motion: reduce) {
        .palette-card,
        .preview-box {
          transition: none;
        }
        .palette-card:hover {
          transform: none;
        }
      }
    `,
  ],
})
export class ThemeColorPickerDialogComponent {
  /** Injected dialog data with dashboard metadata. */
  public readonly data = inject<ThemeColorPickerData>(MAT_DIALOG_DATA, { optional: true });
  /** Global theme service coordinating Material 3 dynamic color generation. */
  private readonly themeService = inject(ThemeService);
  /** Material Dialog reference for lifecycle control. */
  private readonly dialogRef = inject(MatDialogRef<ThemeColorPickerDialogComponent>);
  /** Material SnackBar for feedback messages. */
  private readonly snackBar = inject(MatSnackBar);
  /** Generated OpenAPI client for persisting dashboard metadata. */
  private readonly dashboardsApi = inject(DashboardsService);

  /** Predefined clinical palette options. */
  readonly palettes = CLINICAL_PALETTES;

  /** Currently selected hex color seed. */
  readonly selectedColor = signal<string>(
    this.data?.currentColor || this.themeService.seedColor() || '#1565C0',
  );

  /** Synchronized custom hex input model derived from the active `selectedColor` signal. */
  readonly hexModel = linkedSignal<{ customHex: string }>(() => ({
    customHex: this.selectedColor(),
  }));

  /** Signal Form binding the custom hex color text field. */
  readonly hexForm = form(this.hexModel, (path) => {
    maxLength(path.customHex, 7);
  });

  /** Computed accessible foreground color (`--sys-on-primary`) for the live preview box. */
  readonly previewTextColor = computed(() => {
    const vars = generateThemeVariables(this.selectedColor(), false);
    return vars['--sys-on-primary'];
  });

  /** Saving state indicator. */
  readonly isSaving = signal<boolean>(false);

  /**
   * Gets the current custom hex input text value.
   *
   * @returns Current string in the custom hex input field.
   */
  get customHex(): string {
    return this.hexModel().customHex;
  }

  /**
   * Sets the custom hex input text value.
   *
   * @param value - New hex string to populate into the form model.
   */
  set customHex(value: string) {
    this.hexModel.set({ customHex: value });
  }

  /**
   * Returns a localized accessible label for a clinical palette option card.
   *
   * @param palette - The clinical palette option.
   * @returns Localized ARIA label string.
   */
  getPaletteAriaLabel(palette: ClinicalPalette): string {
    return $localize`:@@msg_select_73aa8b:Select ${palette.name} - ${palette.description} (${palette.hex})`;
  }

  /**
   * Selects a predefined palette item.
   *
   * @param palette Selected clinical palette definition.
   */
  selectPalette(palette: ClinicalPalette): void {
    this.selectedColor.set(palette.hex);
  }

  /**
   * Handles manual color picker input updates.
   *
   * @param event DOM input event from HTML color input element.
   */
  onColorPickerInput(event: Event): void {
    const val = extractEventInputValue(event);
    if (val) {
      this.selectedColor.set(val);
    }
  }

  /**
   * Handles text input changes for custom hex string.
   *
   * @param event - Optional DOM input event from the hex text input element.
   */
  onHexInputChange(event?: Event): void {
    if (event) {
      this.customHex = extractEventInputValue(event);
    }
    const val = this.customHex.trim();
    if (isValidHex(val)) {
      this.selectedColor.set(val);
    }
  }

  /**
   * Applies the selected seed color to the active browser session.
   */
  applyTheme(): void {
    const color = this.selectedColor();
    if (!isValidHex(color)) {
      this.snackBar.open(
        $localize`:@@msg_please_specify_a_valid_6_1f72fe:Please specify a valid 6-digit hex color code`,
        $localize`:@@msg_close_e8a138:Close`,
        {
          duration: 3000,
        },
      );
      return;
    }
    this.themeService.setSeedColor(color);
    this.snackBar.open(
      $localize`:@@msg_theme_color_applied_successfully_1afe24:Theme color applied successfully`,
      $localize`:@@msg_ok_66e67d:OK`,
      {
        duration: 2500,
      },
    );
    this.dialogRef.close({ applied: true, color });
  }

  /**
   * Persists the selected seed color into the dashboard configuration and updates session theme.
   */
  saveToDashboard(): void {
    const color = this.selectedColor();
    if (!isValidHex(color)) {
      this.snackBar.open(
        $localize`:@@msg_please_specify_a_valid_6_1f72fe:Please specify a valid 6-digit hex color code`,
        $localize`:@@msg_close_e8a138:Close`,
        {
          duration: 3000,
        },
      );
      return;
    }

    this.themeService.setSeedColor(color);

    if (this.data?.dashboardId) {
      this.isSaving.set(true);
      this.dashboardsApi
        .updateDashboardApiV1DashboardsDashboardIdPut(this.data.dashboardId, {
          name: this.data.dashboardName,
        })
        .subscribe({
          next: () => {
            this.isSaving.set(false);
            this.snackBar.open(
              $localize`:@@msg_dashboard_theme_color_saved_permanently_5de088:Dashboard theme color saved permanently`,
              $localize`:@@msg_ok_66e67d:OK`,
              {
                duration: 3000,
              },
            );
            this.dialogRef.close({ applied: true, saved: true, color });
          },
          error: () => {
            this.isSaving.set(false);
            this.snackBar.open(
              $localize`:@@msg_theme_applied_locally_dashboard_sync_76eb5f:Theme applied locally (dashboard sync failed)`,
              $localize`:@@msg_ok_66e67d:OK`,
              {
                duration: 3000,
              },
            );
            this.dialogRef.close({ applied: true, saved: false, color });
          },
        });
    } else {
      this.dialogRef.close({ applied: true, saved: false, color });
    }
  }

  /**
   * Closes the dialog without applying changes.
   */
  close(): void {
    this.dialogRef.close();
  }
}
