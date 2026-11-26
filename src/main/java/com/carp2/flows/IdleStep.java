package com.carp2.flows;

import com.carp2.state.*;
import com.carp2.state.steps.MenuStep;

import java.util.List;

/**
 * Шаг IDLE: при вводе /start или "начать" -> START_MENU.
 * Иначе — подсказка + кнопка Начать.
 */
public class IdleStep implements Step {

    private final Step startMenu;

    public IdleStep(Step startMenu) { this.startMenu = startMenu; }

    @Override public String id() { return FlowIds.IDLE; }

    @Override
    public Transition onMessage(MessageContext ctx) {
        String t = ctx.text().trim().toLowerCase();
        if (t.equals("/start") || t.equals("начать") || t.equals("start")) {
            return Transition.to(startMenu);
        }
        return Transition.stay(this,
                "Нажми «Начать» или введи /start.",
                Keyboards.single("Начать"));
    }

    @Override public String prompt() { return "Привет! Нажми «Начать», чтобы открыть меню."; }
    @Override public api.longpoll.bots.model.objects.additional.Keyboard enterKeyboard() {
        return Keyboards.single("Начать");
    }
}