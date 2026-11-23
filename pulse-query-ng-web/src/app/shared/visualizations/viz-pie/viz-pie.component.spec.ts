/**
 * @fileoverview Unit tests for VizPieComponent.
 * Includes manual mocking of @material/material-color-utilities to resolve import errors in JSDOM.
 */

import { ComponentFixture, TestBed } from '@angular/core/testing';
import { PLATFORM_ID } from '@angular/core';
import { By } from '@angular/platform-browser';
import { vi } from 'vitest';
import { VizPieComponent } from './viz-pie.component';

describe('VizPieComponent', () => {
  let component: VizPieComponent;
  let fixture: ComponentFixture<VizPieComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [VizPieComponent],
    }).compileComponents();

    fixture = TestBed.createComponent(VizPieComponent);
    component = fixture.componentInstance;
    fixture.componentRef.setInput('dataSet', { columns: [], data: [] });
    fixture.componentRef.setInput('config', undefined);

    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should calculate paths correctly', () => {
    const data = {
      columns: ['L', 'V'],
      data: [
        { L: 'A', V: 50 },
        { L: 'B', V: 50 },
      ],
    };
    fixture.componentRef.setInput('dataSet', data);
    fixture.detectChanges();

    const slices = component.slices();
    expect(slices.length).toBe(2);
    expect(slices[0]?.percentage).toBe(50);

    const paths = fixture.debugElement.queryAll(By.css('path'));
    expect(paths.length).toBe(2);
  });

  it('should render keyboard accessible legend', () => {
    const data = {
      columns: ['L', 'V'],
      data: [{ L: 'A', V: 50 }],
    };
    fixture.componentRef.setInput('dataSet', data);
    fixture.detectChanges();

    const legendItem = fixture.debugElement.query(By.css('.legend-item'));
    expect(legendItem).toBeTruthy();
    expect(legendItem.attributes['tabindex']).toBe('0');

    legendItem.triggerEventHandler('focus', null);
    fixture.detectChanges();
    expect(component.activeSlice()).toBe('A');
  });

  it('should clear active slice on mouseleave and blur', () => {
    const data = {
      columns: ['L', 'V'],
      data: [{ L: 'A', V: 50 }],
    };
    fixture.componentRef.setInput('dataSet', data);
    fixture.detectChanges();

    const path = fixture.debugElement.query(By.css('path'));
    path.triggerEventHandler('mouseenter', null);
    expect(component.activeSlice()).toBe('A');
    path.triggerEventHandler('mouseleave', null);
    expect(component.activeSlice()).toBeNull();

    const legendItem = fixture.debugElement.query(By.css('.legend-item'));
    legendItem.triggerEventHandler('focus', null);
    expect(component.activeSlice()).toBe('A');
    legendItem.triggerEventHandler('blur', null);
    expect(component.activeSlice()).toBeNull();
  });

  it('should update activeSlice and legend item opacity on legend mouseenter and mouseleave', () => {
    const data = {
      columns: ['L', 'V'],
      data: [
        { L: 'A', V: 60 },
        { L: 'B', V: 40 },
      ],
    };
    fixture.componentRef.setInput('dataSet', data);
    fixture.detectChanges();

    const legendItems = fixture.debugElement.queryAll(By.css('.legend-item'));
    const domLegendItems = (fixture.nativeElement as HTMLElement).querySelectorAll<HTMLElement>(
      '.legend-item',
    );
    expect(legendItems.length).toBe(2);

    legendItems[0]?.triggerEventHandler('mouseenter', null);
    fixture.detectChanges();

    expect(component.activeSlice()).toBe('A');
    expect(domLegendItems.item(0)?.style.opacity).toBe('1');
    expect(domLegendItems.item(1)?.style.opacity).toBe('0.3');

    legendItems[0]?.triggerEventHandler('mouseleave', null);
    fixture.detectChanges();

    expect(component.activeSlice()).toBeNull();
    expect(domLegendItems.item(0)?.style.opacity).toBe('1');
    expect(domLegendItems.item(1)?.style.opacity).toBe('1');
  });

  it('should map labels and values using config', () => {
    const data = {
      columns: ['name', 'amount'],
      data: [{ name: 'X', amount: 100 }],
    };
    fixture.componentRef.setInput('dataSet', data);
    fixture.componentRef.setInput('config', { xKey: 'name', yKey: 'amount' });
    fixture.detectChanges();

    const slices = component.slices();
    expect(slices[0]?.label).toBe('X');
    expect(slices[0]?.percentage).toBe(100);
  });

  it('should render full circle for single slice', () => {
    const data = {
      columns: ['L', 'V'],
      data: [{ L: 'Only', V: 100 }],
    };
    fixture.componentRef.setInput('dataSet', data);
    fixture.detectChanges();

    const slice = component.slices()[0];
    expect(slice?.path).toContain('A 1 1 0 1 1');
  });

  it('should mark slices active/inactive', () => {
    component.activeSlice.set('A');
    expect(component.isActive('A')).toBe(true);
    expect(component.isActive('B')).toBe(false);
  });

  it('should provide accessibility label', () => {
    const data = {
      columns: ['L', 'V'],
      data: [{ L: 'A', V: 50 }],
    };
    fixture.componentRef.setInput('dataSet', data);
    fixture.detectChanges();
    expect(component.accessibilityLabel()).toContain('slices');
  });

  it('should treat all slices active when none selected', () => {
    component.activeSlice.set(null);
    expect(component.isActive('Any')).toBe(true);
  });

  it('should fallback to single column for values', () => {
    const data = {
      columns: ['Only'],
      data: [{ Only: 10 }],
    };
    fixture.componentRef.setInput('dataSet', data);
    fixture.detectChanges();

    const slice = component.slices()[0];
    expect(slice?.label).toBe('10');
    expect(slice?.percentage).toBe(100);
  });

  it('should return empty slices when all values are zero or negative', () => {
    const data = {
      columns: ['L', 'V'],
      data: [
        { L: 'A', V: -5 },
        { L: 'B', V: 0 },
      ],
    };
    fixture.componentRef.setInput('dataSet', data);
    fixture.detectChanges();

    const slices = component.slices();
    expect(slices.length).toBe(0);
    expect(fixture.debugElement.query(By.css('[data-testid="pie-empty-state"]'))).toBeTruthy();
  });

  it('should coerce numeric string values and handle non-numeric values as zero when positive slice exists', () => {
    const data = {
      columns: ['L', 'V'],
      data: [
        { L: 'A', V: '75' },
        { L: 'A', V: '25' },
        { L: 'C', V: 'not-a-number' },
      ],
    };
    fixture.componentRef.setInput('dataSet', data);
    fixture.detectChanges();

    const slices = component.slices();
    expect(slices.length).toBe(3);
    expect(slices[0]?.percentage).toBe(75);
    expect(slices[1]?.percentage).toBe(25);
    expect(slices[2]?.percentage).toBe(0);
  });

  it('should automatically select the first numeric column when column 1 is a string', () => {
    const data = {
      columns: ['dt', 'Clinical_Service', 'cnt'],
      data: [
        { dt: '2077-01-01', Clinical_Service: 'Cardiology', cnt: 60 },
        { dt: '2077-01-02', Clinical_Service: 'Neurology', cnt: 40 },
      ],
    };
    fixture.componentRef.setInput('dataSet', data);
    fixture.detectChanges();

    const slices = component.slices();
    expect(slices.length).toBe(2);
    expect(slices[0]?.percentage).toBe(60);
    expect(slices[1]?.percentage).toBe(40);

    expect(component.showDataTable()).toBe(false);
    const toggleBtn = (fixture.nativeElement as HTMLElement).querySelector(
      '[data-testid="btn-toggle-data-table"]',
    ) as HTMLButtonElement;
    expect(toggleBtn.getAttribute('aria-expanded')).toBe('false');
    toggleBtn.click();
    fixture.detectChanges();
    expect(component.showDataTable()).toBe(true);
    expect(toggleBtn.getAttribute('aria-expanded')).toBe('true');
  });

  it('should update palette from DOM with custom CSS variables and fallback colors', () => {
    const customStyle = document.createElement('div').style;
    customStyle.setProperty('--chart-color-1', '#112233');
    customStyle.setProperty('--chart-color-2', '#445566');
    customStyle.setProperty('--chart-color-3', '#778899');
    const styleSpy = vi.spyOn(window, 'getComputedStyle').mockReturnValue(customStyle);
    component.updatePaletteFomDom();
    expect(component.palette().slice(0, 3)).toEqual(['#112233', '#445566', '#778899']);

    const emptyStyle = document.createElement('div').style;
    styleSpy.mockReturnValue(emptyStyle);
    component.updatePaletteFomDom();
    expect(component.palette().slice(0, 3)).toEqual(['#1976d2', '#00796b', '#fbc02d']);
    styleSpy.mockRestore();
  });

  it('should skip palette update when platform is not browser', async () => {
    TestBed.resetTestingModule();
    await TestBed.configureTestingModule({
      imports: [VizPieComponent],
      providers: [{ provide: PLATFORM_ID, useValue: 'server' }],
    }).compileComponents();

    const serverFixture = TestBed.createComponent(VizPieComponent);
    const serverComponent = serverFixture.componentInstance;
    serverFixture.componentRef.setInput('dataSet', { columns: [], data: [] });
    serverFixture.componentRef.setInput('config', undefined);
    const updateSpy = vi.spyOn(serverComponent, 'updatePaletteFomDom');
    serverFixture.detectChanges();

    expect(updateSpy).not.toHaveBeenCalled();
  });
});
