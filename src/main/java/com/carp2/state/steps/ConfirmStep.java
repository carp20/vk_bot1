package com.carp2.state.steps;

import com.carp2.state.*;

import java.util.List;

/**
 * Спрашивает подтверждение. Да -> yesStep, Нет -> noStep.
 * Сохраняет контекст как есть.
 */
public class ConfirmStep implements Step {

    private final String id;
    private final String prompt;
    private final Step yesStep;
    private final Step noStep;

    public ConfirmStep(String id, String prompt, Step yesStep, Step noStep) {
        this.id = id;
        this.prompt = prompt;
        this.yesStep = yesStep;
        this.noStep = noStep;
    }

    @Override public String id() { return id; }
    @Override public String prompt() { return prompt; }

    @Override
    public api.longpoll.bots.model.objects.additional.Keyboard enterKeyboard() {
        return Keyboards.inline(List.of(List.of("Да", "Нет"), List.of("/cancel")));
    }

    @Override
    public Transition onMessage(MessageContext ctx) {
        String t = ctx.text().trim().toLowerCase();
        if (t.equals("да") || t.equals("yes") || t.equals("+")) return Transition.to(yesStep);
        if (t.equals("нет") || t.equals("no") || t.equals("-")) return Transition.to(noStep);
        return Transition.stay(this, "Ответь «Да» или «Нет»", enterKeyboard());
    }
}