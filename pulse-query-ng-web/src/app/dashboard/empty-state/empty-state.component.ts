/**
 * @fileoverview Empty State & Onboarding Component.
 *
 * **Updates**:
 * - Standardization: Uses `MatCard` for option containers.
 * - Interactivity: Adds `MatRipple` for tactile feedback.
 * - Accessibility: Added `aria-label` and `role="button"` to cards to support E2E tests and Screen Readers.
 */

import { Component, inject } from '@angular/core';
import { MatCardModule } from '@angular/material/card';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatDialog } from '@angular/material/dialog';
import { MatRippleModule } from '@angular/material/core';

import { DashboardStore } from '../dashboard.store';
import { AskDataService } from '../../global/ask-data.service';
import { WidgetBuilderComponent } from '../widget-builder/widget-builder.component';

/** Onboarding empty-state component displayed when a dashboard has no configured widgets. */
@Component({
  selector: 'app-empty-state',
  imports: [MatCardModule, MatButtonModule, MatIconModule, MatRippleModule],

  styles: [
    `
      :host {
        display: flex;
        flex-direction: column;
        align-items: center;
        justify-content: center;
        height: 100%;
        min-height: 400px;
        padding: 48px;
        background-color: var(--sys-background);
      }

      .hero-text {
        text-align: center;
        margin-bottom: 48px;
      }
      .hero-title {
        font-size: 2rem;
        font-weight: 300;
        color: var(--sys-text-primary);
        margin-bottom: 8px;
      }
      .hero-subtitle {
        font-size: 1rem;
        color: var(--sys-text-secondary);
        max-width: 600px;
        margin: 0 auto;
      }

      .cards-grid {
        display: grid;
        grid-template-columns: repeat(auto-fit, minmax(280px, 1fr));
        gap: 24px;
        width: 100%;
        max-width: 1000px;
      }

      /* Standard M3 Card styling with Ripple capability */
      mat-card {
        cursor: pointer;
        position: relative;
        overflow: hidden;
        height: 100%;
        transition:
          transform 0.2s,
          border-color 0.2s;
        background-color: var(--sys-surface);
      }
      mat-card:hover {
        transform: translateY(-4px);
        border-color: var(--sys-primary);
      }

      .card-content-wrapper {
        padding: 24px;
        display: flex;
        flex-direction: column;
        height: 100%;
      }

      .card-icon-bg {
        width: 48px;
        height: 48px;
        border-radius: 12px;
        display: flex;
        align-items: center;
        justify-content: center;
        margin-bottom: 16px;
      }
      .icon-wizard {
        background-color: var(--sys-primary-container);
        color: var(--sys-on-primary-container);
      }
      .icon-ai {
        background-color: var(--sys-tertiary-container);
        color: var(--sys-on-tertiary-container);
      }
      .icon-seed {
        background-color: var(--sys-secondary-container);
        color: var(--sys-on-secondary-container);
      }
      .icon-gallery {
        background-color: var(--sys-primary-container);
        color: var(--sys-on-primary-container);
      }
      .hero-actions {
        margin-top: 20px;
        display: flex;
        justify-content: center;
        gap: 12px;
        flex-wrap: wrap;
      }

      .card-title {
        font-size: 1.1rem;
        font-weight: 500;
        color: var(--sys-text-primary);
        margin-bottom: 8px;
      }
      .card-desc {
        font-size: 0.875rem;
        color: var(--sys-text-secondary);
        line-height: 1.5;
        margin-bottom: 24px;
        flex-grow: 1;
      }
      .card-action {
        margin-top: auto;
        width: 100%;
        text-align: right;
      }

      /* Stretched native button preserves <h3> heading semantics while keeping full card clickable */
      .card-action-btn {
        background: transparent;
        border: none;
        padding: 0;
        cursor: pointer;
        font-weight: 500;
        font-size: 14px;
        text-transform: uppercase;
        color: var(--sys-primary);
      }
      .card-action-btn::after {
        content: '';
        position: absolute;
        inset: 0;
      }
      .card-action-btn:focus-visible {
        outline: 2px solid var(--sys-primary);
        outline-offset: 2px;
      }
      .card-action-btn:disabled {
        cursor: default;
        opacity: 0.6;
      }
    `,
  ],
  templateUrl: './empty-state.component.html',
})
export class EmptyStateComponent {
  /** Centralized reactive state store for the active dashboard. */
  readonly store = inject(DashboardStore);
  /** Material dialog service used to launch the widget builder wizard. */
  private readonly dialog = inject(MatDialog);
  /** Service controlling the conversational Ask Data drawer. */
  private readonly askDataService = inject(AskDataService);

  /** Open Wizard. */
  openWizard(): void {
    const dashboard = this.store.dashboard();
    if (!dashboard) return;

    if (!this.store.isEditMode()) {
      this.store.toggleEditMode();
    }

    const ref = this.dialog.open(WidgetBuilderComponent, {
      data: { dashboardId: dashboard.id },
      width: '1200px',
      maxWidth: '95vw',
      height: '90vh',
      panelClass: 'no-padding-dialog',
    });

    ref.afterClosed().subscribe((res: boolean) => {
      if (res) this.store.loadDashboard(dashboard.id);
    });
  }

  /** Open Ai. */
  openAi(): void {
    this.askDataService.open();
  }

  /** Enables edit mode so the user can drag and drop widgets from the Widget Gallery sidebar. */
  enableDragAndDropGallery(): void {
    if (!this.store.isEditMode()) {
      this.store.toggleEditMode();
    }
  }

  /** Loads samples. */
  loadSamples(): void {
    if (this.store.isLoading()) return;
    this.store.createDefaultDashboard();
  }
}
