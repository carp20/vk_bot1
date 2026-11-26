package com.carp2.state.steps;

import api.longpoll.bots.model.objects.additional.Keyboard;
import com.carp2.state.*;

/** Показывает текст при входе и сразу переходит дальше. */
public class TextOnlyStep implements Step {
    private final String id;
    private final String text;
    private final Step next;

    public TextOnlyStep(String id, String text, Step next) {
        this.id = id;
        this.text = text;
        this.next = next;
    }

    @Override public String id() { return id; }
    @Override public String prompt() { return null; } // нечего ждать

    @Override
    public Transition onEnter(MessageContext ctx) {
        return new Transition(next, text, null, ctx.context());
    }

    @Override
    public Transition onMessage(MessageContext ctx) {
        // сюда не попадём, но на всякий случай — уходим дальше
        return Transition.to(next);
    }
}