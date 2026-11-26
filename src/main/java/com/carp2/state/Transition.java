package com.carp2.state;

import api.longpoll.bots.model.objects.additional.Keyboard;

/**
 * Результат шага: куда идти, что ответить, какие кнопки показать, новый контекст.
 * Любое поле кроме next может быть null — это значит «ничего не менять».
 */
public record Transition(Step next, String reply, Keyboard keyboard, UserContext newContext) {

    /** Переход без ответа. */
    public static Transition to(Step next) {
        return new Transition(next, null, null, null);
    }

    /** Ответ + переход. */
    public static Transition to(Step next, String reply, Keyboard keyboard) {
        return new Transition(next, reply, keyboard, null);
    }

    /** Остаться в этом же шаге (например, ошибка валидации). */
    public static Transition stay(Step self, String reply, Keyboard keyboard) {
        return new Transition(self, reply, keyboard, null);
    }
}