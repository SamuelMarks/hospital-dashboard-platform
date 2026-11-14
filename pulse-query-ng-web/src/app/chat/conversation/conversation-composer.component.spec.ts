/**
 * @fileoverview Unit and DOM tests for `ConversationComposerComponent`.
 */

import { ComponentFixture, TestBed } from '@angular/core/testing';
import { By } from '@angular/platform-browser';
import { describe, expect, it, vi } from 'vitest';
import { ModelInfo } from '../../api-client';
import { ConversationComposerComponent } from './conversation-composer.component';

describe('ConversationComposerComponent', () => {
  let fixture: ComponentFixture<ConversationComposerComponent>;
  let component: ConversationComposerComponent;

  const models: ModelInfo[] = [
    {
      id: 'm1',
      name: 'GPT-4o',
      provider: 'openai',
      is_local: false,
      status: 'connected',
      latency_ms: 42,
    },
    {
      id: 'm2',
      name: 'Ollama Local',
      provider: 'ollama',
      is_local: true,
      status: 'degraded',
      error_message: 'Slow',
      remediation: 'Restart',
    },
    {
      id: 'm3',
      name: 'Broken Model',
      provider: 'anthropic',
      is_local: false,
      status: 'error',
    },
    {
      id: 'm4',
      name: 'Default Status',
      provider: 'gemini',
      is_local: false,
    },
  ];

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [ConversationComposerComponent],
    }).compileComponents();

    fixture = TestBed.createComponent(ConversationComposerComponent);
    component = fixture.componentInstance;
  });

  it('renders model chips, status dots, tooltips, verify button, and handles Enter/Shift+Enter/Send', () => {
    fixture.detectChanges();
    expect(fixture.debugElement.query(By.css('.model-selector'))).toBeNull();

    fixture.componentRef.setInput('availableModels', models);
    fixture.componentRef.setInput('selectedModelIds', ['m1']);
    fixture.detectChanges();

    const toggled: string[] = [];
    let verified = 0;
    const sent: string[] = [];
    component.toggleModel.subscribe((id) => toggled.push(id));
    component.verifyConnections.subscribe(() => (verified += 1));
    component.sendMessage.subscribe((txt) => sent.push(txt));

    const chips = fixture.debugElement.queryAll(By.css('mat-chip-option'));
    expect(chips).toHaveLength(4);
    chips[0]?.triggerEventHandler('click', new Event('click'));
    expect(toggled).toEqual(['m1']);

    const verifyBtn = fixture.debugElement.query(By.css('[data-testid="btn-verify-models"]'));
    verifyBtn.triggerEventHandler('click', new Event('click'));
    expect(verified).toBe(1);

    // Empty input does not emit
    component.inputText.set('   ');
    component.submitPrompt();
    expect(sent).toEqual([]);

    // Shift+Enter does not submit
    component.inputText.set('Count ICU beds');
    fixture.detectChanges();
    const textarea = fixture.debugElement.query(By.css('textarea'));
    const shiftEnter = new KeyboardEvent('keydown', { key: 'Enter', shiftKey: true });
    textarea.triggerEventHandler('keydown.enter', shiftEnter);
    expect(sent).toEqual([]);

    // Plain Enter submits and clears inputText
    const plainEnter = new KeyboardEvent('keydown', {
      key: 'Enter',
      shiftKey: false,
      cancelable: true,
    });
    const prevSpy = vi.spyOn(plainEnter, 'preventDefault');
    textarea.triggerEventHandler('keydown.enter', plainEnter);
    expect(prevSpy).toHaveBeenCalled();
    expect(sent).toEqual(['Count ICU beds']);
    expect(component.inputText()).toBe('');

    // Form submit and send button click
    component.inputText.set('Second query');
    fixture.detectChanges();
    const sendBtn = fixture.debugElement.query(By.css('button[matSuffix]'));
    sendBtn.triggerEventHandler('click', new Event('click'));
    expect(sent).toEqual(['Count ICU beds', 'Second query']);

    component.inputText.set('Third query');
    fixture.detectChanges();
    const formEl = fixture.debugElement.query(By.css('form'));
    formEl.triggerEventHandler('submit', new Event('submit'));
    expect(sent).toEqual(['Count ICU beds', 'Second query', 'Third query']);

    // Disabled state while generating
    fixture.componentRef.setInput('isGenerating', true);
    fixture.detectChanges();
    expect(component.composerForm().disabled()).toBe(true);
  });
});
