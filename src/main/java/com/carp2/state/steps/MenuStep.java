package com.carp2.state.steps;

import api.longpoll.bots.model.objects.additional.Keyboard;
import com.carp2.state.*;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Меню: показывает prompt + кнопки. По нажатию кнопки (или вводу её текста) переходит
 * в соответствующий Step. Если текст не совпал ни с одной кнопкой — повторяет меню.
 */
public class MenuStep implements Step {

    private final String id;
    private final String prompt;
    private final List<List<MenuButton>> rows;   // сохраняем раскладку
    private final Map<String, Step> byText;      // текст -> шаг
    private final Keyboard keyboard;

    public record MenuButton(String text, Step next) {}

    public MenuStep(String id, String prompt, List<List<MenuButton>> rows) {
        this.id = id;
        this.prompt = prompt;
        this.rows = rows;
        this.byText = new LinkedHashMap<>();

        List<List<String>> texts = new ArrayList<>();
        for (List<MenuButton> row : rows) {
            List<String> rowTexts = new ArrayList<>();
            for (MenuButton b : row) {
                if (byText.put(b.text(), b.next()) != null) {
                    throw new IllegalArgumentException("Duplicate button text: " + b.text());
                }
                rowTexts.add(b.text());
            }
            texts.add(rowTexts);
        }
        this.keyboard = Keyboards.inline(texts);
    }

    @Override public String id() { return id; }
    @Override public String prompt() { return prompt; }
    @Override public Keyboard enterKeyboard() { return keyboard; }

    @Override
    public Transition onMessage(MessageContext ctx) {
        Step next = byText.get(ctx.text().trim());
        if (next == null) {
            return Transition.stay(this, "Выбери кнопку из списка:", keyboard);
        }
        return Transition.to(next);
    }
}