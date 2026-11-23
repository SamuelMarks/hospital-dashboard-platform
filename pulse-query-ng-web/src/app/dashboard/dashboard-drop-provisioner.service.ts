/**
 * @fileoverview Service (`DashboardDropProvisionerService`) handling external drag-and-drop
 * provisioning of Query Cart SQL items and Widget Gallery templates onto a dashboard grid.
 */

import { inject, Service } from '@angular/core';
import { MatSnackBar } from '@angular/material/snack-bar';

import { TemplateResponse, WidgetResponse } from '../api-client';
import { DATE_NOW } from '../core/time.token';
import { QUERY_CART_ITEM_KIND, type QueryCartItem } from '../global/query-cart.models';
import { DashboardStore } from './dashboard.store';
import { ProvisioningService } from './provisioning.service';
import { QueryCartProvisioningService } from './query-cart-provisioning.service';

/**
 * Service encapsulating type-guarded drag-drop payload inspection, optimistic placeholder
 * insertion, backend provisioning, and error rollback for external dashboard drops.
 */
@Service()
export class DashboardDropProvisionerService {
  /** Centralized reactive state store for the active hospital dashboard. */
  private readonly store = inject(DashboardStore);
  /** Provisioning service instantiating widget templates onto the dashboard. */
  private readonly provisioning = inject(ProvisioningService);
  /** Service converting staged Query Cart SQL items into persisted dashboard widgets. */
  private readonly cartProvisioning = inject(QueryCartProvisioningService);
  /** Material snackbar service displaying status notifications. */
  private readonly snackBar = inject(MatSnackBar);
  /** Injected clock function returning the current `Date` instance. */
  private readonly dateNow = inject(DATE_NOW);

  /**
   * Type guard verifying whether drag-drop data conforms to `QueryCartItem`.
   *
   * @param value - Candidate drag item payload.
   * @returns True if `value` is a `QueryCartItem`.
   */
  isQueryCartItem(value: unknown): value is QueryCartItem {
    return (
      !!value && typeof value === 'object' && 'kind' in value && value.kind === QUERY_CART_ITEM_KIND
    );
  }

  /**
   * Type guard verifying whether drag-drop data conforms to `TemplateResponse`.
   *
   * @param value - Candidate drag item payload.
   * @returns True if `value` is a `TemplateResponse`.
   */
  isTemplateResponse(value: unknown): value is TemplateResponse {
    return (
      !!value &&
      typeof value === 'object' &&
      'id' in value &&
      typeof value.id === 'string' &&
      'title' in value &&
      typeof value.title === 'string' &&
      'sql_template' in value &&
      typeof value.sql_template === 'string'
    );
  }

  /**
   * Provisions an externally dropped Query Cart item or Marketplace Template onto the active dashboard.
   *
   * @param data - Raw drag item data payload.
   * @param dropIndex - Zero-based grid insertion index.
   */
  provisionExternalDrop(data: unknown, dropIndex: number): void {
    const dashboard = this.store.dashboard();
    if (!dashboard || !data) return;

    if (this.isQueryCartItem(data)) {
      this.provisionQueryCartDrop(data, dashboard.id, dropIndex);
      return;
    }

    if (this.isTemplateResponse(data)) {
      this.provisionTemplateDrop(data, dashboard.id, dropIndex);
    }
  }

  /**
   * Optimistically inserts and persists a dropped Query Cart item.
   *
   * @param item - Staged `QueryCartItem` dropped onto the grid.
   * @param dashboardId - Target dashboard UUID.
   * @param dropIndex - Target zero-based grid insertion index.
   */
  private provisionQueryCartDrop(
    item: QueryCartItem,
    dashboardId: string,
    dropIndex: number,
  ): void {
    const tempId = `optimistic-drop-${this.dateNow().getTime()}`;
    const optimisticWidget: WidgetResponse = {
      id: tempId,
      dashboard_id: dashboardId,
      title: item.title,
      type: 'SQL',
      visualization: 'table',
      config: { query: item.sql, w: 6, h: 6, order: dropIndex },
    };
    this.store.optimisticRestoreWidget(optimisticWidget);
    this.store.setLoading(true);

    this.cartProvisioning.addToDashboard(item, dashboardId).subscribe({
      next: () => {
        this.snackBar.open(
          $localize`:@@msg_added_query_d68e36:Added query: ${item.title}`,
          $localize`:@@msg_ok_66e67d:OK`,
          { duration: 3000 },
        );
        this.store.loadDashboard(dashboardId);
      },
      error: (err: unknown) => {
        console.error(err);
        this.store.optimisticRemoveWidget(tempId);
        this.snackBar.open(
          $localize`:@@msg_failed_to_add_query_to_7a2432:Failed to add query to dashboard`,
          $localize`:@@msg_close_e8a138:Close`,
        );
        this.store.setLoading(false);
      },
    });
  }

  /**
   * Optimistically inserts and persists a dropped Marketplace `TemplateResponse`.
   *
   * @param template - Marketplace template dropped onto the grid.
   * @param dashboardId - Target dashboard UUID.
   * @param dropIndex - Target zero-based grid insertion index.
   */
  private provisionTemplateDrop(
    template: TemplateResponse,
    dashboardId: string,
    dropIndex: number,
  ): void {
    const tempId = `optimistic-drop-${this.dateNow().getTime()}`;
    const optimisticWidget: WidgetResponse = {
      id: tempId,
      dashboard_id: dashboardId,
      title: template.title,
      subtitle: template.description || null,
      type: 'SQL',
      visualization: 'table',
      config: {
        query: template.sql_template,
        subtitle: template.description || null,
        w: 6,
        h: 6,
        order: dropIndex,
      },
    };
    this.store.optimisticRestoreWidget(optimisticWidget);
    this.store.setLoading(true);

    this.provisioning.provisionWidget(template, dashboardId).subscribe({
      next: () => {
        this.snackBar.open(
          $localize`:@@msg_added_widget_33bf52:Added widget: ${template.title}`,
          $localize`:@@msg_ok_66e67d:OK`,
          { duration: 3000 },
        );
        this.store.loadDashboard(dashboardId);
      },
      error: (err: unknown) => {
        console.error(err);
        this.store.optimisticRemoveWidget(tempId);
        this.snackBar.open(
          $localize`:@@msg_failed_to_create_widget_from_7486c1:Failed to create widget from template`,
          $localize`:@@msg_close_e8a138:Close`,
        );
        this.store.setLoading(false);
      },
    });
  }
}
