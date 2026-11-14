/**
 * @fileoverview Unit and DOM tests for `ChatEmptyPromptsComponent`.
 */

import { ComponentFixture, TestBed } from '@angular/core/testing';
import { By } from '@angular/platform-browser';
import { describe, expect, it } from 'vitest';
import { ChatEmptyPromptsComponent } from './chat-empty-prompts.component';

describe('ChatEmptyPromptsComponent', () => {
  let fixture: ComponentFixture<ChatEmptyPromptsComponent>;
  let component: ChatEmptyPromptsComponent;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [ChatEmptyPromptsComponent],
    }).compileComponents();

    fixture = TestBed.createComponent(ChatEmptyPromptsComponent);
    component = fixture.componentInstance;
  });

  it('renders empty state without starter prompts by default and emits promptSelect on button click', () => {
    fixture.detectChanges();
    expect(fixture.debugElement.queryAll(By.css('.prompt-btn'))).toHaveLength(0);

    const emitted: string[] = [];
    component.promptSelect.subscribe((val) => emitted.push(val));

    fixture.componentRef.setInput('prompts', ['Prompt Alpha', 'Prompt Beta']);
    fixture.detectChanges();

    const buttons = fixture.debugElement.queryAll(By.css('.prompt-btn'));
    expect(buttons).toHaveLength(2);
    buttons[0]?.triggerEventHandler('click', new Event('click'));
    expect(emitted).toEqual(['Prompt Alpha']);
  });
});
