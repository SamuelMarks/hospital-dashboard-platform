/**
 * @fileoverview Verifies XLIFF 1.2 translation unit ID parity across canonical English,
 * Spanish, and French localization files in `src/locale/`.
 */

import { describe, it, expect } from 'vitest';
import { readFileSync } from 'fs';
import { join } from 'path';

/**
 * Extracts sorted `<trans-unit id="...">` identifiers from an XLIFF 1.2 XML document.
 *
 * @param xmlContent - Raw XLIFF XML string.
 * @returns Sorted list of translation unit IDs.
 */
function extractTransUnitIds(xmlContent: string): string[] {
  const matches = [...xmlContent.matchAll(/<trans-unit\s+id="([^"]+)"/g)];
  return matches.map((m) => m[1] ?? '').sort();
}

describe('XLIFF locale parity (en, es, fr)', () => {
  it('maintains identical translation unit IDs across messages.xlf, messages.es.xlf, and messages.fr.xlf', () => {
    const localeDir = join(process.cwd(), 'src', 'locale');
    const enContent = readFileSync(join(localeDir, 'messages.xlf'), 'utf-8');
    const esContent = readFileSync(join(localeDir, 'messages.es.xlf'), 'utf-8');
    const frContent = readFileSync(join(localeDir, 'messages.fr.xlf'), 'utf-8');

    expect(enContent).toContain('<xliff version="1.2"');
    const enIds = extractTransUnitIds(enContent);
    expect(enIds.length).toBeGreaterThan(800);
    expect(extractTransUnitIds(esContent)).toEqual(enIds);
    expect(extractTransUnitIds(frContent)).toEqual(enIds);
  });
});
