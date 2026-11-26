package com.carp2.state;

import api.longpoll.bots.model.objects.additional.Keyboard;

/** Ленивая ссылка на шаг по id, чтобы избежать циклических зависимостей при сборке. */
public class StepRef implements Step {
    private final String targetId;
    private final StepRegistry registry;

    public StepRef(String targetId, StepRegistry registry) {
        this.targetId = targetId;
        this.registry = registry;
    }

    @Override public String id() { return targetId; }

    @Override
    public Transition onMessage(MessageContext ctx) throws Exception {
        return registry.get(targetId).onMessage(ctx);
    }

    @Override public String prompt() { return registry.get(targetId).prompt(); }
    @Override public Keyboard enterKeyboard() { return registry.get(targetId).enterKeyboard(); }
}