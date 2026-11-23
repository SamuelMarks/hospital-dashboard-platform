/**
 * @fileoverview Unit tests for `dashboard-grid-layout.utils.ts`.
 */

import {
  buildHttpWidgetConfig,
  buildSqlWidgetConfig,
  buildTextWidgetConfig,
  findFirstAvailableSlot,
  hasGridCollision,
  interpolateSqlTemplate,
  offsetWidgetCoordinates,
  sortWidgetsByOrder,
} from './dashboard-grid-layout.utils';
import { WidgetResponse } from '../api-client';

/**
 * Creates a test `WidgetResponse` with the given ID and configuration dictionary.
 *
 * @param id - Widget identifier.
 * @param config - Widget configuration object.
 * @returns Test `WidgetResponse` fixture.
 */
function makeWidget(id: string, config: Record<string, unknown>): WidgetResponse {
  return {
    id,
    dashboard_id: 'd1',
    title: id,
    type: 'SQL',
    visualization: 'table',
    config,
  };
}

describe('dashboard-grid-layout.utils', () => {
  it('sorts widgets by config.order with fallback to 0', () => {
    const w1 = makeWidget('w1', { order: 3 });
    const w2 = makeWidget('w2', {});
    const w3 = makeWidget('w3', { order: 1 });

    const sorted = sortWidgetsByOrder([w1, w2, w3]);
    expect(sorted.map((w) => w.id)).toEqual(['w2', 'w3', 'w1']);
  });

  it('detects grid collisions accurately', () => {
    const existing = [
      makeWidget('w1', { x: 0, y: 0, w: 6, h: 4 }),
      makeWidget('w2', {}), // defaults to x=0, y=0, w=6, h=4
    ];

    expect(hasGridCollision(0, 0, 6, 4, existing)).toBe(true);
    expect(hasGridCollision(5, 3, 2, 2, existing)).toBe(true);
    expect(hasGridCollision(6, 0, 6, 4, existing)).toBe(false);
    expect(hasGridCollision(0, 4, 6, 4, existing)).toBe(false);
  });

  it('finds the first available slot on empty and partially occupied grids', () => {
    expect(findFirstAvailableSlot([])).toEqual({ x: 0, y: 0 });

    const firstHalf = [makeWidget('w1', { x: 0, y: 0, w: 6, h: 4 })];
    expect(findFirstAvailableSlot(firstHalf, 6, 4)).toEqual({ x: 6, y: 0 });

    const fullFirstRow = [
      makeWidget('w1', { x: 0, y: 0, w: 6, h: 4 }),
      makeWidget('w2', { x: 6, y: 0, w: 6, h: 4 }),
    ];
    expect(findFirstAvailableSlot(fullFirstRow, 6, 4)).toEqual({ x: 0, y: 4 });
  });

  it('returns fallback row 1000 when all 1000 rows are occupied', () => {
    const giantBlocker = [makeWidget('giant', { x: 0, y: 0, w: 12, h: 1005 })];
    expect(findFirstAvailableSlot(giantBlocker, 6, 4, 12)).toEqual({ x: 0, y: 1000 });
  });

  it('offsets widget coordinates and clamps x to maxColIndex', () => {
    expect(offsetWidgetCoordinates({ x: 2, y: 3, query: 'SELECT 1' })).toEqual({
      x: 3,
      y: 4,
      query: 'SELECT 1',
    });
    expect(offsetWidgetCoordinates({})).toEqual({ x: 1, y: 1 });
    expect(offsetWidgetCoordinates({ x: 11, y: 0 })).toEqual({ x: 11, y: 1 });
  });

  it('builds strongly typed HTTP, Text, and SQL widget configs', () => {
    expect(
      buildHttpWidgetConfig({
        url: 'https://example.com',
        method: 'POST',
        x: 1,
        y: 2,
        w: 8,
        h: 5,
        subtitle: 'Sub',
        description: 'Desc',
        xKey: 'unit',
        yKey: 'count',
      }),
    ).toEqual({
      url: 'https://example.com',
      method: 'POST',
      x: 1,
      y: 2,
      w: 8,
      h: 5,
      subtitle: 'Sub',
      description: 'Desc',
      xKey: 'unit',
      yKey: 'count',
    });
    expect(buildHttpWidgetConfig({ method: 'GET' })).toMatchObject({ method: 'GET' });
    expect(buildHttpWidgetConfig({ method: 'PUT' })).toMatchObject({ method: 'PUT' });
    expect(buildHttpWidgetConfig({ method: 'DELETE' })).toMatchObject({ method: 'DELETE' });
    expect(buildHttpWidgetConfig(null)).toEqual({ url: '', x: 0, y: 0, w: 6, h: 4 });

    expect(buildTextWidgetConfig({ content: 'hello', x: 2 })).toEqual({
      content: 'hello',
      x: 2,
      y: 0,
      w: 6,
      h: 4,
    });
    expect(buildTextWidgetConfig({ x: 2 })).toEqual({ content: '', x: 2, y: 0, w: 6, h: 4 });

    expect(
      buildSqlWidgetConfig({
        query: 'SELECT 1',
        x: 3,
        xKey: 'unit',
        yKey: null,
        allow_natural_text: true,
        processor: 'SQL',
        natural_text_prompt: 'Ask',
        placeholder_text: 'Type...',
      }),
    ).toEqual({
      query: 'SELECT 1',
      x: 3,
      y: 0,
      w: 6,
      h: 4,
      xKey: 'unit',
      yKey: null,
      allow_natural_text: true,
      processor: 'SQL',
      natural_text_prompt: 'Ask',
      placeholder_text: 'Type...',
    });
    expect(buildSqlWidgetConfig({ x: 3, xKey: null, yKey: 'cnt' })).toEqual({
      query: '',
      x: 3,
      y: 0,
      w: 6,
      h: 4,
      xKey: null,
      yKey: 'cnt',
    });
  });

  it('interpolates {{param}} placeholders in SQL templates', () => {
    expect(
      interpolateSqlTemplate('SELECT * FROM t WHERE dept = {{ dept }} AND limit = {{lim}}', {
        dept: "'ICU'",
        lim: 10,
      }),
    ).toBe("SELECT * FROM t WHERE dept = 'ICU' AND limit = 10");
  });
});
