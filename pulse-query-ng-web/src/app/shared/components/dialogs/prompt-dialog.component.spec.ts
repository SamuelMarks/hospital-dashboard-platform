/**
 * @fileoverview Unit tests for PromptDialogComponent.
 */

import { ComponentFixture, TestBed } from '@angular/core/testing';
import { PromptDialogComponent } from './prompt-dialog.component';
import { MAT_DIALOG_DATA, MatDialogRef } from '@angular/material/dialog';
import { vi } from 'vitest';

describe('PromptDialogComponent', () => {
  let fixture: ComponentFixture<PromptDialogComponent>;
  let component: PromptDialogComponent;
  let mockRef: { close: ReturnType<typeof vi.fn> };

  beforeEach(async () => {
    mockRef = { close: vi.fn() };
    await TestBed.configureTestingModule({
      imports: [PromptDialogComponent],
      providers: [
        { provide: MAT_DIALOG_DATA, useValue: { title: 'Input', value: 'Init' } },
        { provide: MatDialogRef, useValue: mockRef },
      ],
    }).compileComponents();

    fixture = TestBed.createComponent(PromptDialogComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should initialize with value and bind Signal Form input', () => {
    expect(component.value()).toBe('Init');
    const inputEl = (fixture.nativeElement as HTMLElement).querySelector(
      'input',
    ) as HTMLInputElement;
    inputEl.value = 'typed';
    inputEl.dispatchEvent(new Event('input'));
    expect(component.value()).toBe('typed');
  });

  it('should close with value on form submit, Enter keydown, and Save button click', () => {
    component.setValue('New Value');
    fixture.detectChanges();

    const formEl = (fixture.nativeElement as HTMLElement).querySelector('form') as HTMLFormElement;
    formEl.dispatchEvent(new Event('submit'));
    expect(mockRef.close).toHaveBeenCalledWith('New Value');

    const inputEl = (fixture.nativeElement as HTMLElement).querySelector(
      'input',
    ) as HTMLInputElement;
    inputEl.dispatchEvent(new KeyboardEvent('keydown', { key: 'Enter', cancelable: true }));
    expect(mockRef.close).toHaveBeenCalledTimes(2);

    const saveBtn = (fixture.nativeElement as HTMLElement).querySelector(
      'mat-dialog-actions button[mat-flat-button]',
    ) as HTMLButtonElement;
    saveBtn.click();
    expect(mockRef.close).toHaveBeenCalledTimes(3);
  });

  it('should not close on invalid empty save', () => {
    component.setValue('   ');
    component.save();
    expect(mockRef.close).not.toHaveBeenCalled();
  });

  it('should handle missing optional data', async () => {
    TestBed.resetTestingModule();
    await TestBed.configureTestingModule({
      imports: [PromptDialogComponent],
      providers: [
        { provide: MAT_DIALOG_DATA, useValue: { title: 'Input', value: null } },
        { provide: MatDialogRef, useValue: mockRef },
      ],
    }).compileComponents();

    const newFixture = TestBed.createComponent(PromptDialogComponent);
    const newComponent = newFixture.componentInstance;
    newFixture.detectChanges();
    expect(newComponent.value()).toBe('');
  });

  it('should handle optional data like message', async () => {
    TestBed.resetTestingModule();
    await TestBed.configureTestingModule({
      imports: [PromptDialogComponent],
      providers: [
        {
          provide: MAT_DIALOG_DATA,
          useValue: { title: 'Input', value: null, message: 'Hint msg' },
        },
        { provide: MatDialogRef, useValue: mockRef },
      ],
    }).compileComponents();

    const newFixture = TestBed.createComponent(PromptDialogComponent);
    const newComponent = newFixture.componentInstance;
    newFixture.detectChanges();
    expect(newComponent.data.message).toBe('Hint msg');
  });
});
