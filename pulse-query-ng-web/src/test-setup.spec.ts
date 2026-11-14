/**
 * @fileoverview Unit tests for the Vitest + Angular v22 AOT global setup (`src/test-setup.ts`),
 * verifying real Material 3 color math, native AOT signal inputs/models/outputs/viewChild, and JSDOM shims.
 */

import { describe, it, expect } from 'vitest';
import { Component, ElementRef, input, model, output, viewChild } from '@angular/core';
import { TestBed } from '@angular/core/testing';
import * as mcu from '@material/material-color-utilities';
import { createInMemoryStorage } from './test-setup';

/**
 * Sample standalone component verifying genuine Angular v22 AOT compilation for signal APIs.
 */
@Component({
  selector: 'app-test-setup-sample',
  template: '<div #vcRef>{{ plainInput() }} - {{ twoWayValue() }}</div>',
})
class SampleAotSignalComponent {
  /** Signal input compiled by Angular AOT. */
  readonly plainInput = input('default');
  /** Two-way bound signal model compiled by Angular AOT. */
  readonly twoWayValue = model('initial');
  /** Signal output compiled by Angular AOT. */
  readonly plainOutput = output<number>();
  /** Signal viewChild query compiled by Angular AOT. */
  readonly vc = viewChild<ElementRef<HTMLDivElement>>('vcRef');
}

describe('test-setup.ts AOT environment and JSDOM shims', () => {
  it('resolves real @material/material-color-utilities palette math without stubs', () => {
    const seedArgb = mcu.argbFromHex('#1565c0');
    expect(mcu.hexFromArgb(seedArgb)).toBe('#1565c0');
    const theme = mcu.themeFromSourceColor(seedArgb);
    expect(theme.schemes.light.primary).not.toBe(theme.schemes.dark.primary);
    expect(theme.schemes.light.surface).not.toBe(theme.schemes.dark.surface);
  });

  it('supports native Angular v22 AOT ComponentRef.setInput, model(), output(), and viewChild()', () => {
    const fixture = TestBed.createComponent(SampleAotSignalComponent);
    fixture.componentRef.setInput('plainInput', 'updated-aot');
    fixture.componentRef.setInput('twoWayValue', 'synced-model');
    fixture.detectChanges();

    expect(fixture.componentInstance.plainInput()).toBe('updated-aot');
    expect(fixture.componentInstance.twoWayValue()).toBe('synced-model');
    expect(fixture.componentInstance.vc()?.nativeElement.textContent).toBe(
      'updated-aot - synced-model',
    );

    const emitted: number[] = [];
    fixture.componentInstance.plainOutput.subscribe((val) => emitted.push(val));
    fixture.componentInstance.plainOutput.emit(42);
    expect(emitted).toEqual([42]);
  });

  it('provides window.matchMedia and Range DOM rect mocks for JSDOM', () => {
    const mq = window.matchMedia('(max-width: 768px)');
    expect(mq.matches).toBe(false);
    expect(mq.media).toBe('(max-width: 768px)');

    const range = document.createRange();
    expect(range.getClientRects()).toBeDefined();
    const rect = range.getBoundingClientRect();
    expect(rect.width).toBe(0);
    expect(rect.height).toBe(0);
    expect(rect.toJSON()).toEqual({});
  });

  it('exercises global localStorage, sessionStorage, and createInMemoryStorage()', () => {
    window.localStorage.clear();
    window.sessionStorage.clear();
    expect(window.localStorage.length).toBe(0);
    expect(window.localStorage.getItem('missing')).toBeNull();
    expect(window.localStorage.key(0)).toBeNull();

    window.localStorage.setItem('k1', 'v1');
    window.sessionStorage.setItem('s1', 'sv1');
    expect(window.localStorage.length).toBe(1);
    expect(window.localStorage.getItem('k1')).toBe('v1');
    expect(window.sessionStorage.getItem('s1')).toBe('sv1');
    expect(window.localStorage.key(0)).toBe('k1');

    window.localStorage.removeItem('k1');
    expect(window.localStorage.getItem('k1')).toBeNull();

    const isolated = createInMemoryStorage();
    isolated.setItem('a', '1');
    expect(isolated.getItem('a')).toBe('1');
    isolated.clear();
    expect(isolated.length).toBe(0);
  });
});
