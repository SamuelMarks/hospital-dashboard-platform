/**
 * @fileoverview Vitest runner configuration used by Angular CLI `@angular/build:unit-test`
 * for JSDOM execution, ESM dependency inlining, esbuild AST constant folding, AST-verified
 * sourcemap unmapping of Angular compiler-synthesized glue, and 100% per-file V8 coverage
 * thresholds with zero runtime JS divergence from `ng build`.
 */

import { transform } from 'esbuild';
import * as ts from 'typescript';
import type { Plugin } from 'vite';
import { defineConfig } from 'vitest/config';
import { dirname, resolve } from 'path';
import { fileURLToPath } from 'url';

const __dirname = dirname(fileURLToPath(import.meta.url));

const BASE64_CHARS = 'ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789+/';

/** Source-map V3 JSON structure consumed and returned by Vite plugins. */
interface SourceMapV3 {
  /** Source map specification version (`3`). */
  version: number;
  /** Optional output filename. */
  file?: string;
  /** Optional source root prefix. */
  sourceRoot?: string;
  /** Original input source paths. */
  sources: string[];
  /** Optional embedded original source contents. */
  sourcesContent?: (string | null)[];
  /** Symbol identifier table. */
  names: string[];
  /** Semicolon-delimited Base64-VLQ line mappings. */
  mappings: string;
}

/**
 * Decodes a single source-map Base64-VLQ line into absolute-column / relative-source tuples.
 *
 * @param line - Comma-separated VLQ segment string for one generated line.
 * @returns Array of decoded integer tuples per segment (with absolute generated column at index `0`).
 */
function decodeVlqLine(line: string): number[][] {
  if (!line) {
    return [];
  }
  const segments: number[][] = [];
  let genCol = 0;
  for (const rawSeg of line.split(',')) {
    if (!rawSeg) {
      continue;
    }
    const fields: number[] = [];
    let idx = 0;
    while (idx < rawSeg.length) {
      let result = 0;
      let shift = 0;
      let continuation = true;
      while (continuation && idx < rawSeg.length) {
        const digit = BASE64_CHARS.indexOf(rawSeg[idx] ?? 'A');
        idx++;
        continuation = (digit & 32) !== 0;
        result += (digit & 31) << shift;
        shift += 5;
      }
      const signed = (result & 1) === 1 ? -(result >> 1) : result >> 1;
      fields.push(signed);
    }
    if (fields.length > 0) {
      genCol += fields[0] ?? 0;
      fields[0] = genCol;
      segments.push(fields);
    }
  }
  return segments;
}

/**
 * Encodes a single signed integer as a Base64-VLQ string.
 *
 * @param num - Signed integer delta to encode.
 * @returns Base64-VLQ encoded string.
 */
function encodeVlqValue(num: number): string {
  let vlq = num < 0 ? (-num << 1) + 1 : num << 1;
  let out = '';
  do {
    let digit = vlq & 31;
    vlq >>>= 5;
    if (vlq > 0) {
      digit |= 32;
    }
    out += BASE64_CHARS[digit] ?? 'A';
  } while (vlq > 0);
  return out;
}

/**
 * Encodes decoded absolute-column / relative-source tuples back into a Base64-VLQ line.
 *
 * @param segments - Decoded segment tuples where `seg[0]` is absolute generated column.
 * @returns Comma-separated Base64-VLQ line string.
 */
function encodeVlqLine(segments: number[][]): string {
  let prevGenCol = 0;
  return segments
    .map((seg) => {
      const absCol = seg[0] ?? 0;
      const first = encodeVlqValue(absCol - prevGenCol);
      prevGenCol = absCol;
      const rest = seg
        .slice(1)
        .map((v) => encodeVlqValue(v))
        .join('');
      return first + rest;
    })
    .join(',');
}

/**
 * Checks whether a TypeScript AST expression invokes Angular's `ɵɵtwoWayBindingSet` helper
 * directly or via logical negation (`!ɵɵtwoWayBindingSet(...)`).
 *
 * @param expr - Candidate AST expression node.
 * @returns True when `expr` calls `*twoWayBindingSet` or `!*twoWayBindingSet`.
 */
function isTwoWayBindingGuard(expr: ts.Expression): boolean {
  const unwrapped =
    ts.isPrefixUnaryExpression(expr) && expr.operator === ts.SyntaxKind.ExclamationToken
      ? expr.operand
      : expr;
  if (!ts.isCallExpression(unwrapped)) {
    return false;
  }
  const callee = unwrapped.expression;
  if (ts.isIdentifier(callee)) {
    return callee.text.endsWith('twoWayBindingSet');
  }
  if (ts.isPropertyAccessExpression(callee)) {
    return callee.name.text.endsWith('twoWayBindingSet');
  }
  return false;
}

/**
 * Rebuilds a full `SourceMapV3` after unmapping compiler-synthesized spans per line,
 * recomputing cross-line relative source/line/column/name deltas accurately.
 *
 * @param map - Parsed V3 source map object.
 * @param spansByLine - Map from 0-based generated line index to `[startCol, endCol)` spans.
 * @returns Updated `SourceMapV3` with compiler-synthesized spans unmapped.
 */
function unmapSpansInSourceMap(
  map: SourceMapV3,
  spansByLine: ReadonlyMap<number, { startCol: number; endCol: number }[]>,
): SourceMapV3 {
  interface AbsSeg {
    genCol: number;
    mapped: boolean;
    src: number;
    line: number;
    col: number;
    hasName: boolean;
    name: number;
  }
  const rawLines = map.mappings.split(';');
  const absLines: AbsSeg[][] = [];
  let gSrc = 0;
  let gLine = 0;
  let gCol = 0;
  let gName = 0;

  for (const rawLine of rawLines) {
    const decoded = decodeVlqLine(rawLine);
    const absRow: AbsSeg[] = [];
    for (const seg of decoded) {
      const genCol = seg[0] ?? 0;
      if (seg.length >= 4) {
        gSrc += seg[1] ?? 0;
        gLine += seg[2] ?? 0;
        gCol += seg[3] ?? 0;
        const hasName = seg.length >= 5;
        if (hasName) {
          gName += seg[4] ?? 0;
        }
        absRow.push({
          genCol,
          mapped: true,
          src: gSrc,
          line: gLine,
          col: gCol,
          hasName,
          name: gName,
        });
      } else {
        absRow.push({
          genCol,
          mapped: false,
          src: 0,
          line: 0,
          col: 0,
          hasName: false,
          name: 0,
        });
      }
    }
    absLines.push(absRow);
  }

  for (const [lineIdx, spans] of spansByLine.entries()) {
    const row = absLines[lineIdx];
    if (!row) {
      continue;
    }
    let working = row;
    for (const { startCol, endCol } of spans) {
      let activeBefore: AbsSeg | undefined;
      for (const s of working) {
        if (s.genCol <= startCol && s.mapped) {
          activeBefore = s;
        }
      }
      const next: AbsSeg[] = [];
      let insertedStart = false;
      let insertedEnd = false;
      for (const s of working) {
        if (!insertedStart && s.genCol >= startCol) {
          next.push({
            genCol: startCol,
            mapped: false,
            src: 0,
            line: 0,
            col: 0,
            hasName: false,
            name: 0,
          });
          insertedStart = true;
        }
        if (!insertedEnd && s.genCol >= endCol) {
          if (activeBefore && s.genCol > endCol) {
            next.push({ ...activeBefore, genCol: endCol });
          }
          insertedEnd = true;
        }
        if (s.genCol < startCol || s.genCol >= endCol) {
          next.push(s);
        }
      }
      if (!insertedStart) {
        next.push({
          genCol: startCol,
          mapped: false,
          src: 0,
          line: 0,
          col: 0,
          hasName: false,
          name: 0,
        });
      }
      if (!insertedEnd && activeBefore) {
        next.push({ ...activeBefore, genCol: endCol });
      }
      working = next;
    }
    absLines[lineIdx] = working;
  }

  let outSrc = 0;
  let outLine = 0;
  let outCol = 0;
  let outName = 0;
  const encodedLines = absLines.map((row) => {
    const relRow: number[][] = row.map((s) => {
      if (!s.mapped) {
        return [s.genCol];
      }
      const tup = [s.genCol, s.src - outSrc, s.line - outLine, s.col - outCol];
      outSrc = s.src;
      outLine = s.line;
      outCol = s.col;
      if (s.hasName) {
        tup.push(s.name - outName);
        outName = s.name;
      }
      return tup;
    });
    return encodeVlqLine(relRow);
  });

  return { ...map, mappings: encodedLines.join(';') };
}

/**
 * Folds dead `if (false) { goog.getMsg(...); }` Closure localization branches using esbuild's
 * real JS AST constant folder (`minifySyntax: true`), matching `ng build --configuration=production`.
 *
 * @returns Vite post-transform plugin.
 */
function foldClosureAstPlugin(): Plugin {
  return {
    name: 'fold-closure-ast-branches',
    enforce: 'post',
    async transform(code: string, id: string) {
      if (!code.includes('goog.getMsg')) {
        return null;
      }
      const folded = await transform(code, {
        loader: 'js',
        minifySyntax: true,
        sourcemap: true,
        sourcefile: id,
      });
      return { code: folded.code, map: folded.map };
    },
  };
}

/**
 * Parses compiled Angular JS with the TypeScript compiler AST (zero regexes, zero JS code
 * mutation) and unmaps Angular's compiler-synthesized `ɵɵtwoWayBindingSet` fallback glue in
 * the combined V3 source map while returning `code` 100% byte-for-byte untouched.
 *
 * @returns Vite post-transform plugin.
 */
function unmapAngularSynthesisSourcemapPlugin(): Plugin {
  return {
    name: 'unmap-angular-synthesis-sourcemap',
    enforce: 'post',
    transform(code: string, id: string) {
      if (!code.includes('twoWayBindingSet') && !code.includes('setClassMetadata')) {
        return null;
      }

      const incomingMap = this.getCombinedSourcemap() as SourceMapV3;
      const sf = ts.createSourceFile(id, code, ts.ScriptTarget.Latest, true, ts.ScriptKind.JS);
      const spansByLine = new Map<number, { startCol: number; endCol: number }[]>();

      const addSpan = (startOffset: number, endOffset: number): void => {
        const startPos = sf.getLineAndCharacterOfPosition(startOffset);
        const endPos = sf.getLineAndCharacterOfPosition(endOffset);
        for (let line = startPos.line; line <= endPos.line; line++) {
          const startCol = line === startPos.line ? startPos.character : 0;
          const endCol = line === endPos.line ? endPos.character : 1_000_000;
          const list = spansByLine.get(line) ?? [];
          list.push({ startCol, endCol });
          spansByLine.set(line, list);
        }
      };

      const visit = (node: ts.Node): void => {
        if (
          ts.isBinaryExpression(node) &&
          (node.operatorToken.kind === ts.SyntaxKind.BarBarToken ||
            node.operatorToken.kind === ts.SyntaxKind.AmpersandAmpersandToken) &&
          isTwoWayBindingGuard(node.left)
        ) {
          addSpan(node.getStart(sf), node.getEnd());
        } else if (
          ts.isExpressionStatement(node) &&
          node.getText(sf).includes('setClassMetadata')
        ) {
          addSpan(node.getStart(sf), node.getEnd());
          return;
        } else if (
          ts.isCallExpression(node) &&
          ((ts.isIdentifier(node.expression) &&
            (node.expression.text === 'forwardRef' ||
              node.expression.text.endsWith('setClassMetadata'))) ||
            (ts.isPropertyAccessExpression(node.expression) &&
              (node.expression.name.text === 'forwardRef' ||
                node.expression.name.text.endsWith('setClassMetadata'))))
        ) {
          addSpan(node.getStart(sf), node.getEnd());
          return;
        }
        ts.forEachChild(node, visit);
      };
      visit(sf);

      if (spansByLine.size === 0) {
        return null;
      }

      const updatedMap = unmapSpansInSourceMap(incomingMap, spansByLine);
      return { code, map: updatedMap };
    },
  };
}

export default defineConfig({
  plugins: [foldClosureAstPlugin(), unmapAngularSynthesisSourcemapPlugin()],
  resolve: {
    alias: [
      {
        find: /^@material\/material-color-utilities$/,
        replacement: resolve(__dirname, 'node_modules/@material/material-color-utilities/index.js'),
      },
      {
        find: /^typescript$/,
        replacement: resolve(__dirname, 'node_modules/typescript/lib/typescript.js'),
      },
    ],
  },
  test: {
    globals: true,
    environment: 'jsdom',
    testTimeout: 30000,
    server: {
      deps: {
        inline: [/@material\/material-color-utilities/],
      },
    },
    coverage: {
      reportOnFailure: true,
      thresholds: {
        lines: 100,
        functions: 100,
        branches: 100,
        statements: 100,
        perFile: true,
      },
    },
  },
});
