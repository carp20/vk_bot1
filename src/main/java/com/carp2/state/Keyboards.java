package com.carp2.state;

import api.longpoll.bots.model.objects.additional.Keyboard;
import api.longpoll.bots.model.objects.additional.buttons.Button;
import api.longpoll.bots.model.objects.additional.buttons.TextButton;

import java.util.ArrayList;
import java.util.List;

public final class Keyboards {

    private Keyboards() {}

    /** Кнопка Cancel на любом шаге. */
    public static Keyboard cancelOnly() {
        return inline(List.of(List.of("/cancel")));
    }

    /**
     * Собирает inline-клавиатуру из строк кнопок.
     * Пример: inline(List.of(List.of("Да", "Нет"), List.of("/cancel")))
     */
    public static Keyboard inline(List<List<String>> rows) {
        Keyboard keyboard = new Keyboard(new ArrayList<>());
        keyboard.setInline(true);

        List<List<Button>> all = new ArrayList<>();
        for (List<String> rowTexts : rows) {
            List<Button> row = new ArrayList<>();
            for (String text : rowTexts) {
                row.add(new TextButton(
                        Button.Color.PRIMARY,
                        new TextButton.Action(text)
                ));
            }
            all.add(row);
        }
        keyboard.setButtons(all);
        return keyboard;
    }

    /** Не-inline клавиатура (нижняя панель). */
    public static Keyboard bottom(List<List<String>> rows) {
        Keyboard keyboard = inline(rows);
        keyboard.setInline(false);
        return keyboard;
    }

    /** Одна строка с одной кнопкой. */
    public static Keyboard single(String text) {
        return inline(List.of(List.of(text)));
    }
}