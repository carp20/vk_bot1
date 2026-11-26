package com.carp2.state;

import api.longpoll.bots.model.objects.additional.Keyboard;

public interface Step {

    /** Уникальный строковый id для БД. */
    String id();

    /** Обработка сообщения в этом шаге. */
    Transition onMessage(MessageContext ctx) throws Exception;

    /**
     * Текст приглашения при входе в шаг (может быть null — тогда шаг молчит).
     * Используется Dispatcher'ом при переходе в шаг, чтобы отправить prompt.
     */
    default String prompt() { return null; }

    /** Кнопки при входе (по умолчанию только Cancel). */
    default Keyboard enterKeyboard() { return Keyboards.cancelOnly(); }

    /**
     * Вызывается при входе в шаг. Может вернуть готовый Transition
     * (например, шаг-действие сразу переходит дальше).
     */
    default Transition onEnter(MessageContext ctx) throws Exception { return null; }
}