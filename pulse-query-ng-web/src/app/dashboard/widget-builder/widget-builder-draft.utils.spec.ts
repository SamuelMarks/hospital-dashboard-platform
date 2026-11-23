/**
 * @fileoverview Direct unit tests for `widget-builder-draft.utils` and `WidgetBuilderMarketplaceStore`.
 */

import { TestBed } from '@angular/core/testing';
import { of } from 'rxjs';
import { describe, expect, it, vi } from 'vitest';

import { TemplatesService, WidgetResponse } from '../../api-client';
import { readWidgetConfigBoolean, readWidgetConfigString } from '../../widget/widget-data.guards';
import {
  buildPreviewWidgetSnapshot,
  buildWidgetCreatePayload,
  createInitialDraftWidget,
  extractDraftStringField,
  LOCAL_DRAFT_WIDGET_ID,
  syncDraftAxisKeys,
} from './widget-builder-draft.utils';
import { WidgetBuilderMarketplaceStore } from './widget-builder-marketplace.store';

describe('widget-builder-draft.utils & WidgetBuilderMarketplaceStore', () => {
  it('creates initial drafts, merges preview configs, and builds WidgetIn payloads', () => {
    const { draft } = createInitialDraftWidget('dash-1', null, 'HTTP');
    expect(draft.id).toBe(LOCAL_DRAFT_WIDGET_ID);
    expect(draft.visualization).toBe('metric');

    const synced = syncDraftAxisKeys(draft, 'unit', 'census');
    expect(readWidgetConfigString(synced?.config, 'xKey')).toBe('unit');
    expect(extractDraftStringField(draft, 'url')).toBe('https://example.com');

    const sqlDraft: WidgetResponse = {
      id: LOCAL_DRAFT_WIDGET_ID,
      dashboard_id: 'dash-1',
      title: 'SQL Draft',
      type: 'SQL',
      visualization: 'bar_chart',
      config: { query: 'SELECT unit, count(*) AS cnt FROM census GROUP BY 1' },
    };
    const preview = buildPreviewWidgetSnapshot(
      sqlDraft,
      { title: 'Census by Unit', subtitle: 'Live', xKey: 'unit', yKey: 'cnt' },
      {
        allowNaturalText: true,
        selectedProcessor: 'SQL',
        naturalTextPrompt: 'Show census by unit',
        placeholderText: 'Ask census...',
      },
    );
    expect(preview?.title).toBe('Census by Unit');
    expect(readWidgetConfigBoolean(preview?.config, 'allow_natural_text')).toBe(true);

    if (!preview) {
      throw new Error('Expected preview snapshot');
    }
    const createPayload = buildWidgetCreatePayload(preview, preview.title, 'Live');
    expect(createPayload.type).toBe('SQL');
    expect(createPayload.subtitle).toBe('Live');
  });

  it('filters templates by category in WidgetBuilderMarketplaceStore', () => {
    const listMock = vi
      .fn()
      .mockReturnValue(
        of([{ id: 't1', title: 'Capacity', category: 'Capacity', sql_template: 'SELECT 1' }]),
      );
    TestBed.configureTestingModule({
      providers: [
        { provide: TemplatesService, useValue: { listTemplatesApiV1TemplatesGet: listMock } },
      ],
    });

    const store = TestBed.inject(WidgetBuilderMarketplaceStore);
    store.toggleCategory('Capacity');
    expect(store.selectedCategory()).toBe('Capacity');
    expect(store.templates().length).toBe(1);
  });
});
