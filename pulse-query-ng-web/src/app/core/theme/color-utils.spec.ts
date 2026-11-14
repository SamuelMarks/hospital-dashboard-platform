/**
 * @fileoverview Unit tests for Material Design 3 Color Utilities (`color-utils.ts`).
 * Verifies real `@material/material-color-utilities` HCT/CAM16 palette generation
 * and WCAG AA (>= 4.5:1) foreground/background contrast ratios across Light and Dark modes.
 */

import { generateThemeVariables, isValidHex } from './color-utils';

/**
 * Computes the WCAG 2.1 relative luminance of a `#rrggbb` hex color string.
 *
 * @param hex - Six-digit hexadecimal color string (e.g. `'#1565c0'`).
 * @returns Relative luminance in `[0, 1]`.
 */
function relativeLuminance(hex: string): number {
  const clean = hex.replace(/^#/, '').slice(0, 6);
  const r = parseInt(clean.slice(0, 2), 16) / 255;
  const g = parseInt(clean.slice(2, 4), 16) / 255;
  const b = parseInt(clean.slice(4, 6), 16) / 255;
  const linearize = (c: number): number =>
    c <= 0.03928 ? c / 12.92 : Math.pow((c + 0.055) / 1.055, 2.4);
  return 0.2126 * linearize(r) + 0.7152 * linearize(g) + 0.0722 * linearize(b);
}

/**
 * Computes the WCAG 2.1 contrast ratio between two `#rrggbb` hex colors.
 *
 * @param fgHex - Foreground hexadecimal color string.
 * @param bgHex - Background hexadecimal color string.
 * @returns Contrast ratio in `[1, 21]`.
 */
function wcagContrastRatio(fgHex: string, bgHex: string): number {
  const l1 = relativeLuminance(fgHex);
  const l2 = relativeLuminance(bgHex);
  const lighter = Math.max(l1, l2);
  const darker = Math.min(l1, l2);
  return (lighter + 0.05) / (darker + 0.05);
}

describe('ColorUtils (real @material/material-color-utilities math)', () => {
  it('validates 3-digit and 6-digit hex strings accurately', () => {
    expect(isValidHex('#1565c0')).toBe(true);
    expect(isValidHex('#abc')).toBe(true);
    expect(isValidHex('1565c0')).toBe(false);
    expect(isValidHex('#12345')).toBe(false);
    expect(isValidHex('not-a-color')).toBe(false);
  });

  it('generates distinct non-white M3 tokens and meets WCAG AA 4.5:1 contrast across Light and Dark modes', () => {
    const seeds = ['#1565c0', '#00695c', '#c62828', '#6a1b9a'];
    const hexPattern = /^#[0-9a-fA-F]{6}$/;

    for (const seed of seeds) {
      const light = generateThemeVariables(seed, false);
      const dark = generateThemeVariables(seed, true);

      expect(light['--sys-primary']).toMatch(hexPattern);
      expect(dark['--sys-primary']).toMatch(hexPattern);
      expect(light['--sys-primary']).not.toBe('#ffffff');
      expect(light['--sys-primary']).not.toBe(dark['--sys-primary']);
      expect(light['--sys-surface']).not.toBe(dark['--sys-surface']);
      expect(light['--chart-color-1']).toBe(light['--sys-primary']);

      // WCAG AA >= 4.5:1 contrast pairs in Light mode
      expect(
        wcagContrastRatio(
          light['--sys-on-primary'] ?? '#000000',
          light['--sys-primary'] ?? '#000000',
        ),
      ).toBeGreaterThanOrEqual(4.5);
      expect(
        wcagContrastRatio(
          light['--sys-on-surface'] ?? '#000000',
          light['--sys-surface'] ?? '#000000',
        ),
      ).toBeGreaterThanOrEqual(4.5);
      expect(
        wcagContrastRatio(
          light['--sys-on-primary-container'] ?? '#000000',
          light['--sys-primary-container'] ?? '#000000',
        ),
      ).toBeGreaterThanOrEqual(4.5);
      expect(
        wcagContrastRatio(light['--sys-on-error'] ?? '#000000', light['--sys-error'] ?? '#000000'),
      ).toBeGreaterThanOrEqual(4.5);

      // WCAG AA >= 4.5:1 contrast pairs in Dark mode
      expect(
        wcagContrastRatio(
          dark['--sys-on-primary'] ?? '#000000',
          dark['--sys-primary'] ?? '#000000',
        ),
      ).toBeGreaterThanOrEqual(4.5);
      expect(
        wcagContrastRatio(
          dark['--sys-on-surface'] ?? '#000000',
          dark['--sys-surface'] ?? '#000000',
        ),
      ).toBeGreaterThanOrEqual(4.5);
      expect(
        wcagContrastRatio(
          dark['--sys-on-primary-container'] ?? '#000000',
          dark['--sys-primary-container'] ?? '#000000',
        ),
      ).toBeGreaterThanOrEqual(4.5);
      expect(
        wcagContrastRatio(dark['--sys-on-error'] ?? '#000000', dark['--sys-error'] ?? '#000000'),
      ).toBeGreaterThanOrEqual(4.5);
    }
  });

  it('handles invalid hex by falling back deterministically to default blue (#1976d2)', () => {
    const fallback = generateThemeVariables('not-a-color', false);
    const explicitBlue = generateThemeVariables('#1976d2', false);

    expect(fallback).toEqual(explicitBlue);
  });

  it('includes differentiated semantic success/warn tokens and surface-border alias', () => {
    const light = generateThemeVariables('#0000ff', false);
    const dark = generateThemeVariables('#0000ff', true);

    expect(light['--sys-success']).toBe('#2e7d32');
    expect(dark['--sys-success']).toBe('#81c784');
    expect(light['--sys-warn']).toBe('#b26a00');
    expect(dark['--sys-warn']).toBe('#ffb74d');
    expect(light['--sys-surface-border']).toBe(light['--sys-outline-variant']);
  });
});
