package com.carp2;

import api.longpoll.bots.LongPollBot;
import api.longpoll.bots.exceptions.VkApiException;
import api.longpoll.bots.methods.VkBotsMethods;
import api.longpoll.bots.model.events.messages.MessageNew;
import com.carp2.config.Config;
import com.carp2.dialog.Dispatcher;
import com.carp2.dialog.MessageContextFactory;
import com.carp2.maintenance.MaintenanceReportWriter;
import com.carp2.maintenance.MaintenanceRepo;
import com.carp2.maintenance.RegulationRepo;
import com.carp2.roles.*;
import com.carp2.state.*;
import com.carp2.user.UserRepo;
import com.carp2.vk.VKSender;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

public class HelloBot extends LongPollBot {

    private final Dispatcher dispatcher;
    private final RoleBootstrapper roleBootstrapper;

    public HelloBot(Dispatcher dispatcher, RoleBootstrapper roleBootstrapper) {
        this.dispatcher = dispatcher;
        this.roleBootstrapper = roleBootstrapper;
    }

    @Override
    public void onMessageNew(MessageNew messageNew) {
        try {
            var msg = messageNew.getMessage();
            if (msg.getFromId() == null) return;

            // Автоматически выдаём AUTHENTICATION:USER при первом сообщении
            roleBootstrapper.ensureUser(msg.getFromId());

            dispatcher.handle(msg, ctxFactory);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ctxFactory заполняется в Main через сеттер (перед startPolling)
    private MessageContextFactory ctxFactory;
    public void setCtxFactory(MessageContextFactory f) { this.ctxFactory = f; }

    @Override
    public String getAccessToken() {
        return Config.accessToken();
    }

//    @Override
//    public String getAccessToken() {
//        Properties props = new Properties();
//        try {
//            props.load(new FileInputStream(".private/config.properties"));
//        } catch (IOException e) {
//            throw new RuntimeException(e);
//        }
//        return props.getProperty("access_token");
//    }

    public LongPollBot vkAccessor() {
        return this;
    }

    public VkBotsMethods vkBAccessor(){
        return this.vk;
    }
}