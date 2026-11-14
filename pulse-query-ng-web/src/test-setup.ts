/**
 * @fileoverview Global Vitest + Angular v22 AOT test setup providing JSDOM browser API shims
 * (`matchMedia`, CodeMirror 6 `Range` geometry, and deterministic `Storage` implementations).
 */

import { vi } from 'vitest';

/**
 * Global mock for `window.matchMedia` supporting Angular Material / CDK breakpoint observers in JSDOM.
 */
Object.defineProperty(globalThis, 'matchMedia', {
  configurable: true,
  writable: true,
  value: vi.fn().mockImplementation((query: string) => ({
    matches: false,
    media: query,
    onchange: null,
    addListener: vi.fn(),
    removeListener: vi.fn(),
    addEventListener: vi.fn(),
    removeEventListener: vi.fn(),
    dispatchEvent: vi.fn(),
  })),
});

/**
 * Builds a zero-sized `DOMRect` compatible with CodeMirror 6 layout measurement in JSDOM.
 *
 * @returns Zero-geometry `DOMRect` object.
 */
function createZeroDomRect(): DOMRect {
  return {
    x: 0,
    y: 0,
    width: 0,
    height: 0,
    top: 0,
    right: 0,
    bottom: 0,
    left: 0,
    toJSON: (): Record<string, never> => ({}),
  };
}

if (typeof Range !== 'undefined') {
  Range.prototype.getClientRects = (): DOMRectList =>
    document.createElement('div').getClientRects();
  Range.prototype.getBoundingClientRect = createZeroDomRect;
}

/**
 * Creates an in-memory Web `Storage` implementation for deterministic JSDOM unit tests.
 *
 * @returns Isolated `Storage`-compatible key-value store.
 */
export function createInMemoryStorage(): Storage {
  let store: Record<string, string> = {};
  return {
    getItem: (key: string): string | null => store[key] ?? null,
    setItem: (key: string, value: string): void => {
      store[key] = String(value);
    },
    removeItem: (key: string): void => {
      delete store[key];
    },
    clear: (): void => {
      store = {};
    },
    get length(): number {
      return Object.keys(store).length;
    },
    key: (idx: number): string | null => Object.keys(store)[idx] ?? null,
  };
}

const localStorageMock = createInMemoryStorage();
const sessionStorageMock = createInMemoryStorage();

Object.defineProperty(globalThis, 'localStorage', {
  value: localStorageMock,
  writable: true,
  configurable: true,
});
Object.defineProperty(globalThis, 'sessionStorage', {
  value: sessionStorageMock,
  writable: true,
  configurable: true,
});
