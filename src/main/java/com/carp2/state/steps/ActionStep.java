package com.carp2.state.steps;

import com.carp2.state.*;

/**
 * Действие по лямбде: onEnter выполняется сразу при входе, возвращает Transition.
 * onMessage обычно не нужен (шаг транзитный).
 */
public class ActionStep implements Step {

    private final String id;
    private final EnterAction action;
    private final Step fallback; // куда идти, если пришло сообщение

    @FunctionalInterface
    public interface EnterAction { Transition run(MessageContext ctx) throws Exception; }

    public ActionStep(String id, Step fallback, EnterAction action) {
        this.id = id;
        this.fallback = fallback;
        this.action = action;
    }

    @Override public String id() { return id; }

    @Override
    public Transition onEnter(MessageContext ctx) throws Exception {
        return action.run(ctx);
    }

    @Override
    public Transition onMessage(MessageContext ctx) {
        return Transition.to(fallback);
    }
}