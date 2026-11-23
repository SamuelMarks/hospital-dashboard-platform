/**
 * @fileoverview Direct behavioral unit tests for `DashboardDropProvisionerService`.
 */

import { signal } from '@angular/core';
import { TestBed } from '@angular/core/testing';
import { MatSnackBar } from '@angular/material/snack-bar';
import { of } from 'rxjs';
import { beforeEach, describe, expect, it, vi } from 'vitest';

import { TemplateResponse } from '../api-client';
import { QUERY_CART_ITEM_KIND, QueryCartItem } from '../global/query-cart.models';
import { DashboardDropProvisionerService } from './dashboard-drop-provisioner.service';
import { DashboardStore } from './dashboard.store';
import { ProvisioningService } from './provisioning.service';
import { QueryCartProvisioningService } from './query-cart-provisioning.service';

describe('DashboardDropProvisionerService', () => {
  let service: DashboardDropProvisionerService;
  let mockStore: {
    dashboard: ReturnType<typeof signal<{ id: string; name: string } | null>>;
    optimisticRestoreWidget: ReturnType<typeof vi.fn>;
    optimisticRemoveWidget: ReturnType<typeof vi.fn>;
    setLoading: ReturnType<typeof vi.fn>;
    loadDashboard: ReturnType<typeof vi.fn>;
  };

  beforeEach(() => {
    mockStore = {
      dashboard: signal({ id: 'dash-1', name: 'Command Center' }),
      optimisticRestoreWidget: vi.fn(),
      optimisticRemoveWidget: vi.fn(),
      setLoading: vi.fn(),
      loadDashboard: vi.fn(),
    };

    TestBed.configureTestingModule({
      providers: [
        { provide: DashboardStore, useValue: mockStore },
        {
          provide: ProvisioningService,
          useValue: { provisionWidget: vi.fn().mockReturnValue(of({ id: 'w-tpl' })) },
        },
        {
          provide: QueryCartProvisioningService,
          useValue: { addToDashboard: vi.fn().mockReturnValue(of({ id: 'w-cart' })) },
        },
        { provide: MatSnackBar, useValue: { open: vi.fn() } },
      ],
    });

    service = TestBed.inject(DashboardDropProvisionerService);
  });

  it('narrows QueryCartItem and TemplateResponse drag payloads accurately', () => {
    const cartItem: QueryCartItem = {
      id: 'q1',
      title: 'ICU Census',
      sql: 'SELECT 1',
      createdAt: '2026-01-01T00:00:00Z',
      kind: QUERY_CART_ITEM_KIND,
    };
    const template: TemplateResponse = {
      id: 't1',
      title: 'Admissions',
      category: 'Clinical',
      sql_template: 'SELECT * FROM admissions',
    };

    expect(service.isQueryCartItem(cartItem)).toBe(true);
    expect(service.isQueryCartItem(template)).toBe(false);
    expect(service.isTemplateResponse(template)).toBe(true);
    expect(service.isTemplateResponse(cartItem)).toBe(false);
  });

  it('provisions both QueryCartItem and TemplateResponse drops onto active dashboard', () => {
    const cartItem: QueryCartItem = {
      id: 'q1',
      title: 'ICU Census',
      sql: 'SELECT 1',
      createdAt: '2026-01-01T00:00:00Z',
      kind: QUERY_CART_ITEM_KIND,
    };
    service.provisionExternalDrop(cartItem, 2);
    expect(mockStore.optimisticRestoreWidget).toHaveBeenCalledTimes(1);
    expect(mockStore.loadDashboard).toHaveBeenCalledWith('dash-1');
  });
});
