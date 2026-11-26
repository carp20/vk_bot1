package com.carp2.vk;

import api.longpoll.bots.LongPollBot;
import api.longpoll.bots.exceptions.VkApiException;
import api.longpoll.bots.methods.VkBotsMethods;
import api.longpoll.bots.model.objects.additional.Keyboard;
import com.carp2.HelloBot;

/**
 * Тонкая обёртка над vk.messages.send(), чтобы шаги не зависели от LongPollBot напрямую.
 */
public class VKSender {

    private final LongPollBot bot;
    private final VkBotsMethods vk;

    public VKSender(HelloBot bot) {
        this.bot = bot.vkAccessor();
        this.vk = bot.vkBAccessor();
    }

    public void send(int peerId, String text) throws VkApiException {
        send(peerId, text, null);
    }

    public void send(int peerId, String text, Keyboard keyboard) throws VkApiException {
        var req = vk.messages.send().setPeerId(peerId).setMessage(text);
        if (keyboard != null) req.setKeyboard(keyboard);
        req.execute();
    }
}