package com.carp2.state.steps;

import api.longpoll.bots.model.objects.additional.Keyboard;
import com.carp2.state.*;

public class FormStep implements Step {

    private final String id;
    private final String prompt;
    private final String contextKey;
    private final Step next;
    private final Validator validator;
    private final OnSubmit onSubmit;
    private final Keyboard enterKeyboard;

    public FormStep(String id, String prompt, String contextKey, Step next,
                    Validator validator, OnSubmit onSubmit, Keyboard enterKeyboard) {
        this.id = id;
        this.prompt = prompt;
        this.contextKey = contextKey;
        this.next = next;
        this.validator = validator;
        this.onSubmit = onSubmit;
        this.enterKeyboard = enterKeyboard != null ? enterKeyboard : Keyboards.cancelOnly();
    }

    @Override public String id() { return id; }
    @Override public String prompt() { return prompt; }
    @Override public Keyboard enterKeyboard() { return enterKeyboard; }

    @Override
    public Transition onMessage(MessageContext ctx) throws Exception {
        String value = ctx.text().trim();
        if (validator != null) {
            String err = validator.validate(value);
            if (err != null) return Transition.stay(this, err, enterKeyboard);
        }
        UserContext newCtx = ctx.context().put(contextKey, value);
        if (onSubmit != null) onSubmit.accept(ctx, value, newCtx);
        return new Transition(next, "Принято.", null, newCtx);
    }

    @FunctionalInterface public interface Validator { String validate(String input); }
    @FunctionalInterface public interface OnSubmit { void accept(MessageContext ctx, String value, UserContext after) throws Exception; }
}