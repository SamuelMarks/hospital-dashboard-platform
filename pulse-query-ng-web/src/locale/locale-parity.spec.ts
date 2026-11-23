/**
 * @fileoverview Verifies XLIFF 1.2 translation unit ID parity, `<x>` placeholder tag integrity,
 * `<mat-icon>` ligature preservation, and genuine non-English translations across
 * `messages.xlf`, `messages.es.xlf`, and `messages.fr.xlf`.
 */

import { describe, it, expect } from 'vitest';
import { readFileSync } from 'fs';
import { join } from 'path';

/**
 * Technical identifiers, protocol tokens, URIs, and genuine Spanish/French cognates
 * permitted to match their canonical source spelling verbatim.
 */
const TECHNICAL_AND_COGNATE_ALLOWLIST = new Set<string>([
  '#1565C0',
  '+ pts',
  '-- Auto --',
  'API HTTP',
  'Ad hoc',
  'Administration',
  'Analytics',
  'Assistant',
  'Auto',
  'Cardiologie',
  'Collaboration',
  'Conversation',
  'DELETE',
  'Description',
  'Diagnostics',
  'DuckDB OLAP',
  'DuckDB OLAP:',
  'EN',
  'Email',
  'Error',
  'Fin',
  'GET',
  'General',
  'GitHub',
  'HTTP API',
  'Headers',
  'ID:',
  'ID: ...',
  'LLM',
  'Local',
  'Markdown',
  'Message',
  'Mode',
  'Navigation',
  'No',
  'OK',
  'Ollama',
  'OpenAI',
  'Optimisation',
  'Option',
  'Options',
  'POST',
  'PUT',
  'Permission',
  'Permissions',
  'PostgreSQL',
  'PostgreSQL:',
  'Prompt',
  'Pulse Query',
  'Role',
  'SQL',
  'SQL:',
  'STANDARD',
  'SUPER_ADMIN',
  'Score',
  'Service',
  'Services',
  'Source',
  'Status',
  'Table',
  'Tables',
  'Terminal',
  'Test',
  'Text',
  'Total',
  'Type',
  'URL',
  'Variable',
  'Version',
  'Visible',
  'Widget',
  'Widgets',
  'build Diagnostics',
  'default',
  'doctor@hospital.com',
  'doctor@hospital.org',
  'http://localhost:11434',
  'https://api.example.com',
  'ms',
  'ms)',
  'pts',
  's',
  's...',
  'sk-...',
  'user@example.com',
  '{ "key": "value" }',
]);

/**
 * Parsed summary of a single `<trans-unit>` entry in an XLIFF 1.2 document.
 */
interface ParsedTransUnit {
  /** Translation unit `id` attribute. */
  readonly id: string;
  /** Normalized plain text of `<source>` excluding `<mat-icon>` ligatures. */
  readonly sourceNonIconText: string;
  /** Normalized plain text of `<target>` excluding `<mat-icon>` ligatures. */
  readonly targetNonIconText: string;
  /** Ordered list of `<x id="...">` placeholder IDs inside `<source>`. */
  readonly sourcePlaceholders: readonly string[];
  /** Ordered list of `<x id="...">` placeholder IDs inside `<target>`. */
  readonly targetPlaceholders: readonly string[];
  /** Material icon ligature strings inside `<source>`. */
  readonly sourceIcons: readonly string[];
  /** Material icon ligature strings inside `<target>`. */
  readonly targetIcons: readonly string[];
}

/**
 * Extracts non-icon plain text, `<x id>` placeholder IDs, and `<mat-icon>` ligature names from an XLIFF element.
 *
 * @param el - `<source>` or `<target>` DOM element.
 * @returns Tuple of `[normalizedNonIconText, placeholderIds, iconLigatures]`.
 */
function inspectXliffElement(el: Element | null): [string, string[], string[]] {
  if (!el) {
    return ['', [], []];
  }
  const textParts: string[] = [];
  const placeholders: string[] = [];
  const icons: string[] = [];
  let insideIcon = false;

  el.childNodes.forEach((node) => {
    if (node.nodeType === Node.ELEMENT_NODE) {
      const childEl = node as Element;
      const xId = childEl.getAttribute('id') ?? '';
      placeholders.push(xId);
      if (xId.includes('START_TAG_MAT_ICON')) {
        insideIcon = true;
      } else if (xId.includes('CLOSE_TAG_MAT_ICON')) {
        insideIcon = false;
      }
    } else if (node.nodeType === Node.TEXT_NODE) {
      const val = node.nodeValue ?? '';
      if (insideIcon) {
        icons.push(val.trim());
      } else {
        textParts.push(val);
      }
    }
  });

  const normalized = textParts.join(' ').replace(/\s+/g, ' ').trim();
  return [normalized, placeholders, icons];
}

/**
 * Parses all `<trans-unit>` nodes from an XLIFF 1.2 XML string.
 *
 * @param xmlContent - Raw XLIFF 1.2 file content.
 * @returns Ordered array of `ParsedTransUnit` objects.
 */
function parseXliffUnits(xmlContent: string): ParsedTransUnit[] {
  const doc = new DOMParser().parseFromString(xmlContent, 'application/xml');
  const units = Array.from(doc.getElementsByTagName('trans-unit'));
  return units.map((tu) => {
    const id = tu.getAttribute('id') ?? '';
    const sourceEl = tu.getElementsByTagName('source').item(0);
    const targetEl = tu.getElementsByTagName('target').item(0);
    const [sourceNonIconText, sourcePlaceholders, sourceIcons] = inspectXliffElement(sourceEl);
    const [targetNonIconText, targetPlaceholders, targetIcons] = inspectXliffElement(targetEl);
    return {
      id,
      sourceNonIconText,
      targetNonIconText,
      sourcePlaceholders,
      targetPlaceholders,
      sourceIcons,
      targetIcons,
    };
  });
}

describe('XLIFF locale parity & translation completeness (en, es, fr)', () => {
  it('enforces ID parity, <x> placeholder parity, mat-icon preservation, and genuine ES/FR translations', () => {
    const localeDir = join(process.cwd(), 'src', 'locale');
    const enUnits = parseXliffUnits(readFileSync(join(localeDir, 'messages.xlf'), 'utf-8'));
    const esUnits = parseXliffUnits(readFileSync(join(localeDir, 'messages.es.xlf'), 'utf-8'));
    const frUnits = parseXliffUnits(readFileSync(join(localeDir, 'messages.fr.xlf'), 'utf-8'));

    expect(enUnits.length).toBeGreaterThan(900);
    const enIds = enUnits.map((u) => u.id);
    expect(esUnits.map((u) => u.id)).toEqual(enIds);
    expect(frUnits.map((u) => u.id)).toEqual(enIds);

    for (const [localeLabel, units] of [
      ['es', esUnits],
      ['fr', frUnits],
    ] as const) {
      const untranslated: string[] = [];
      for (const u of units) {
        expect(
          u.targetPlaceholders,
          `[${localeLabel}] unit ${u.id} <x> placeholders must match <source>`,
        ).toEqual(u.sourcePlaceholders);
        expect(
          u.targetIcons,
          `[${localeLabel}] unit ${u.id} <mat-icon> ligatures must not be translated`,
        ).toEqual(u.sourceIcons);

        const hasAlpha = /[A-Za-z]/.test(u.sourceNonIconText);
        if (
          hasAlpha &&
          !TECHNICAL_AND_COGNATE_ALLOWLIST.has(u.sourceNonIconText) &&
          u.targetNonIconText === u.sourceNonIconText
        ) {
          untranslated.push(`${u.id}: "${u.sourceNonIconText}"`);
        }
      }
      expect(
        untranslated,
        `[${localeLabel}] found untranslated English copy-paste units: ${untranslated.slice(0, 10).join(', ')}`,
      ).toEqual([]);
    }
  });
});
