package com.carp2;

import com.carp2.config.Config;
import com.carp2.db.WorkWithDB;
import com.carp2.dialog.Dispatcher;
import com.carp2.dialog.MessageContextFactory;
import com.carp2.flows.*;
import com.carp2.maintenance.*;
import com.carp2.roles.*;
import com.carp2.state.*;
import com.carp2.user.UserRepo;
import com.carp2.vk.VKSender;

public class Main {
    public static void main(String[] args) throws Exception {

        // 1) БД
        WorkWithDB db = new WorkWithDB(Config.dbUrl());
        db.applySchema();
        System.out.println("DB ready: " + Config.dbUrl());

        // 2) Репозитории
        UserRepo userRepo = new UserRepo(db);
        UserStateRepo stateRepo = new UserStateRepo(db);
        RoleRepo roleRepo = new RoleRepo(db);
        RoleService roleService = new RoleService(roleRepo);
        RoleBootstrapper bootstrapper = new RoleBootstrapper(roleRepo);
        RegulationRepo regulationRepo = new RegulationRepo(db);
        MaintenanceRepo maintenanceRepo = new MaintenanceRepo(db);
        MaintenanceReportWriter reportWriter = new MaintenanceReportWriter();

        // 3) Диспетчер
        StepRegistry registry = new StepRegistry();
        Dispatcher dispatcher = new Dispatcher(registry, stateRepo);

        // 4) Сборка flows (порядок важен: сначала листья)
        //    Создаём бота заранее, чтобы отдать VkSender
        VKSender[] senderHolder = new VKSender[1]; // заполним после new HelloBot

        // IDLE и NAME зависят от START_MENU, START_MENU — от NAME и TO_MENU.
        // Разрываем цикл через StepRef: сначала создаём заглушки.
        StepRef nameMenuRef = new StepRef(FlowIds.NAME_MENU, registry);
        StepRef toMenuRef   = new StepRef(FlowIds.TO_MENU,   registry);

        // START_MENU создаём с ref-ами
        Step startMenu = StartFlow.build(registry, nameMenuRef, toMenuRef);

        // IDLE
        IdleStep idle = new IdleStep(startMenu);
        registry.register(idle);

        // NAME
        NameFlows.build(registry, startMenu);

        // TO
        MaintenanceFlow.build(registry, regulationRepo, maintenanceRepo, reportWriter, startMenu);

        // Проверка, что все ожидаемые id есть
        for (String id : new String[]{
                FlowIds.IDLE, FlowIds.START_MENU, FlowIds.NAME_MENU,
                FlowIds.NAME_SHOW, FlowIds.NAME_INPUT,
                FlowIds.TO_MENU, FlowIds.TO_CHOOSE_REG, FlowIds.TO_DEPARTURE,
                FlowIds.TO_RETURN, FlowIds.TO_TRAVEL_OUT, FlowIds.TO_TRAVEL_BACK,
                FlowIds.TO_CONFIRM, FlowIds.TO_DONE
        }) {
            if (!registry.contains(id)) throw new IllegalStateException("Step not registered: " + id);
        }

        // 5) Фабрика контекста и бот
        MessageContextFactory[] factoryHolder = new MessageContextFactory[1];
        // sender создаётся ПОСЛЕ бота — разрыв цикла: сделаем сеттер
        HelloBot bot = new HelloBot(dispatcher, bootstrapper);
        VKSender sender = new VKSender(bot);
        MessageContextFactory factory = new MessageContextFactory(
                sender, userRepo, roleService, regulationRepo, maintenanceRepo);
        bot.setCtxFactory(factory);

        // 6) Bootstrap owner
        String ownerStr = System.getProperty("owner_vk_id",
                System.getenv().getOrDefault("OWNER_VK_ID", ""));
        if (!ownerStr.isBlank()) {
            bootstrapper.ensureOwner(Long.parseLong(ownerStr));
            System.out.println("Owner ensured: " + ownerStr);
        } else {
            System.out.println("owner_vk_id не задан (нет system property / env) — пропуск");
        }

        long ownerId = Config.ownerVkId();
        if (ownerId > 0) bootstrapper.ensureOwner(ownerId);

        // 7) Поехали
        bot.startPolling();
    }
}