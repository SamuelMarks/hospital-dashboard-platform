/**
 * @fileoverview Unit tests for DynamicFormComponent.
 */

import { ComponentFixture, TestBed } from '@angular/core/testing';
import { MatDatepickerInput, MatDatepickerInputEvent } from '@angular/material/datepicker';
import { MatSelect, MatSelectChange } from '@angular/material/select';
import { DynamicFormComponent, isJsonSchema } from './dynamic-form.component';
import { By } from '@angular/platform-browser';

describe('DynamicFormComponent', () => {
  let component: DynamicFormComponent;
  let fixture: ComponentFixture<DynamicFormComponent>;

  const mockSchema: Record<string, unknown> = {
    type: 'object',
    properties: {
      name: { type: 'string', title: 'Full Name' },
      age: { type: 'integer', minimum: 18 },
      role: { type: 'string', enum: ['Admin', 'User'] },
      active: { type: 'boolean', description: 'Active flag' },
    },
    required: ['name'],
  };

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [DynamicFormComponent],
    }).compileComponents();

    fixture = TestBed.createComponent(DynamicFormComponent);
    component = fixture.componentInstance;
    fixture.componentRef.setInput('jsonSchema', mockSchema);
    fixture.detectChanges();
  });

  it('validates JsonSchema objects with isJsonSchema type guard', () => {
    expect(isJsonSchema(null)).toBe(false);
    expect(isJsonSchema('str')).toBe(false);
    expect(isJsonSchema({ type: 'object' })).toBe(true);
    expect(isJsonSchema({ type: 'object', properties: null })).toBe(false);
    expect(isJsonSchema({ type: 'object', properties: { a: { type: 'string' } } })).toBe(true);
  });

  it('should create fields based on schema', () => {
    expect(component.fieldKeys()).toEqual(['name', 'age', 'role', 'active']);
    expect(component.getValue('active')).toBe(false);
    expect(component.getHelpAriaLabel('active')).toBe('Help info for Active');
    expect(component.getHelpAriaLabel('name')).toBe('Help info for Full Name');
  });

  it('should apply required and min validators', () => {
    component.setFieldValue('name', '');
    expect(component.isValid()).toBe(false);
    expect(component.hasError('name', 'required')).toBe(true);

    component.setFieldValue('name', 'Alice');
    component.setFieldValue('age', 10);
    expect(component.isValid()).toBe(false);
    expect(component.hasError('age', 'min')).toBe(true);
  });

  it('should apply max validator when defined', () => {
    const schemaWithMax: Record<string, unknown> = {
      ...mockSchema,
      properties: {
        ...(mockSchema['properties'] as Record<string, unknown>),
        age: { type: 'integer', minimum: 18, maximum: 65 },
      },
    };
    fixture.componentRef.setInput('jsonSchema', schemaWithMax);
    fixture.detectChanges();

    component.setFieldValue('name', 'Alice');
    component.setFieldValue('age', 70);
    expect(component.hasError('age', 'max')).toBe(true);
  });

  it('should handle text and number DOM input events', () => {
    const nameInput = document.createElement('input');
    nameInput.value = 'Dr. Smith';
    const nameEvent = new Event('input');
    Object.defineProperty(nameEvent, 'target', { value: nameInput });
    component.onTextOrNumberInput('name', nameEvent);
    expect(component.getValue('name')).toBe('Dr. Smith');

    const ageInput = document.createElement('input');
    ageInput.value = '42';
    const ageEvent = new Event('input');
    Object.defineProperty(ageEvent, 'target', { value: ageInput });
    component.onTextOrNumberInput('age', ageEvent);
    expect(component.getValue('age')).toBe(42);

    ageInput.value = '';
    const emptyAgeEvent = new Event('input');
    Object.defineProperty(emptyAgeEvent, 'target', { value: ageInput });
    component.onTextOrNumberInput('age', emptyAgeEvent);
    expect(component.getValue('age')).toBe('');
  });

  it('should render correct control types', () => {
    expect(fixture.debugElement.query(By.css('mat-select'))).toBeTruthy();
    expect(fixture.debugElement.query(By.css('mat-checkbox'))).toBeTruthy();
    expect(fixture.debugElement.query(By.css('.help-icon-btn'))).toBeTruthy();
  });

  it('should emit value changes when valid', () =>
    new Promise<void>((done) => {
      component.formValueChange.subscribe((val) => {
        expect(val['name']).toBe('Test User');
        done();
      });

      component.patchValues({ name: 'Test User' });
    }));

  it('should emit invalid status when required field missing', () =>
    new Promise<void>((done) => {
      component.statusChange.subscribe((status) => {
        expect(status).toBe('INVALID');
        done();
      });
      component.patchValues({ name: '' });
    }));

  it('should handle empty schema gracefully', () => {
    const emptySchema: Record<string, unknown> = { type: 'object' };
    fixture.componentRef.setInput('jsonSchema', emptySchema);
    fixture.detectChanges();
    expect(component.fieldKeys().length).toBe(0);
    expect(component.values()).toEqual({});
    expect(component.errorsMap()).toEqual({});
    expect(fixture.debugElement.query(By.css('.empty-state'))).toBeTruthy();
  });

  it('should handle null schema input', () => {
    fixture.componentRef.setInput('jsonSchema', null);
    fixture.detectChanges();
    expect(component.fieldKeys().length).toBe(0);
    expect(component.parsedSchema()).toBeNull();
  });

  it('should render date picker with hint and handle dateChange', () => {
    const dateSchema: Record<string, unknown> = {
      type: 'object',
      properties: {
        start_date: {
          type: 'string',
          title: 'Start Date',
          format: 'date',
          description: 'Pick a date',
        },
      },
      required: ['start_date'],
    };
    fixture.componentRef.setInput('jsonSchema', dateSchema);
    fixture.detectChanges();

    expect(fixture.debugElement.query(By.css('mat-datepicker'))).toBeTruthy();
    const hint = fixture.debugElement.query(By.css('mat-hint'));
    expect((hint.nativeElement as HTMLElement).textContent).toContain('Pick a date');
    expect(component.hasError('start_date', 'required')).toBe(true);

    const dateInput = fixture.debugElement.query(By.css('input[matInput]'));
    const nativeDateInput = dateInput.nativeElement as HTMLInputElement;
    const datepickerInput = dateInput.injector.get<MatDatepickerInput<Date>>(MatDatepickerInput);
    const testDate = new Date('2026-05-01T00:00:00Z');
    datepickerInput.value = testDate;
    datepickerInput.dateChange.emit(new MatDatepickerInputEvent(datepickerInput, nativeDateInput));
    fixture.detectChanges();

    expect(component.getValue('start_date')).toBe(testDate);
    expect(component.hasError('start_date', 'required')).toBe(false);
  });

  it('should trigger template control events and render all hint and validation branches', () => {
    const richSchema: Record<string, unknown> = {
      type: 'object',
      properties: {
        plainFlag: { type: 'boolean', title: 'Plain Flag' },
        department: {
          type: 'string',
          title: 'Department',
          enum: ['ICU', 'ED'],
          description: 'Target hospital unit',
        },
        unitCode: {
          type: 'string',
          description: 'Short unit code',
        },
        bedCount: {
          type: 'integer',
          description: 'Available beds',
          minimum: 5,
          maximum: 20,
        },
      },
      required: ['department'],
    };
    fixture.componentRef.setInput('jsonSchema', richSchema);
    fixture.detectChanges();

    expect(fixture.debugElement.query(By.css('.help-icon-btn'))).toBeNull();

    const checkbox = fixture.debugElement.query(By.css('mat-checkbox'));
    checkbox.triggerEventHandler('change', { checked: true });
    fixture.detectChanges();
    expect(component.getValue('plainFlag')).toBe(true);

    const hints = fixture.debugElement.queryAll(By.css('mat-hint'));
    expect(hints.map((h) => (h.nativeElement as HTMLElement).textContent?.trim())).toEqual([
      'Target hospital unit',
      'Short unit code',
      'Available beds',
    ]);
    expect(component.hasError('department', 'required')).toBe(true);

    const select = fixture.debugElement.query(By.css('mat-select'));
    const matSelect = select.injector.get(MatSelect);
    matSelect.selectionChange.emit(new MatSelectChange(matSelect, 'ICU'));
    fixture.detectChanges();
    expect(component.getValue('department')).toBe('ICU');
    expect(component.hasError('department', 'required')).toBe(false);

    const textInput = fixture.debugElement.query(By.css('input[type="text"]'));
    const nativeTextInput = textInput.nativeElement as HTMLInputElement;
    nativeTextInput.value = 'ICU-A';
    nativeTextInput.dispatchEvent(new Event('input'));
    fixture.detectChanges();
    expect(component.getValue('unitCode')).toBe('ICU-A');

    const numberInput = fixture.debugElement.query(By.css('input[type="number"]'));
    const nativeNumberInput = numberInput.nativeElement as HTMLInputElement;

    nativeNumberInput.value = '2';
    nativeNumberInput.dispatchEvent(new Event('input'));
    fixture.detectChanges();
    expect(component.getValue('bedCount')).toBe(2);
    expect(component.hasError('bedCount', 'min')).toBe(true);

    nativeNumberInput.value = '25';
    nativeNumberInput.dispatchEvent(new Event('input'));
    fixture.detectChanges();
    expect(component.getValue('bedCount')).toBe(25);
    expect(component.hasError('bedCount', 'max')).toBe(true);
  });

  it('should format labels and detect errors', () => {
    expect(component.formatLabel('patient_count')).toBe('Patient Count');
    component.setFieldValue('name', '');
    expect(component.hasError('name', 'required')).toBe(true);
  });

  it('should return null for missing property and false for missing errors', () => {
    expect(component.getProperty('missing')).toBeNull();
    expect(component.hasError('missing', 'required')).toBe(false);
  });

  it('should apply max validator and handle string number conversion in errorsMap', () => {
    const schema: Record<string, unknown> = {
      type: 'object',
      properties: {
        score: { type: 'number', maximum: 5, default: 2 },
      },
    };
    fixture.componentRef.setInput('jsonSchema', schema);
    fixture.detectChanges();

    expect(component.getValue('score')).toBe(2);
    component.setFieldValue('score', '10');
    expect(component.hasError('score', 'max')).toBe(true);

    component.setFieldValue('score', 'not-a-number');
    expect(component.hasError('score', 'max')).toBe(false);
  });

  it('should convert Date values to ISO strings on emission', () =>
    new Promise<void>((done) => {
      const schema: Record<string, unknown> = {
        type: 'object',
        properties: {
          start_date: { type: 'string', format: 'date' },
        },
        required: ['start_date'],
      };
      fixture.componentRef.setInput('jsonSchema', schema);
      fixture.detectChanges();

      component.formValueChange.subscribe((val) => {
        expect(val['start_date']).toBe('2023-01-01');
        done();
      });

      component.patchValues({ start_date: new Date('2023-01-01T00:00:00Z') });
    }));
});
