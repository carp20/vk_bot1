package com.carp2.flows;

import com.carp2.state.*;
import com.carp2.state.steps.*;

import java.util.List;

public class NameFlows {

    public static Step build(StepRegistry registry, Step mainMenu) {

        // Ввод нового имени
        Step input = new FormStep(FlowIds.NAME_INPUT,
                "Введите имя одним сообщением:",
                "name.draft",
                new StepRef(FlowIds.NAME_MENU, registry),
                s -> s.length() < 1 || s.length() > 64 ? "Длина от 1 до 64 символов" : null,
                (ctx, value, after) -> ctx.userRepo().upsert(ctx.vkId(), value),
                Keyboards.cancelOnly());

        // Показ имени
        Step show = new ActionStep(FlowIds.NAME_SHOW, mainMenu, ctx -> {
            String name = ctx.userRepo().getName(ctx.vkId());
            String text = name == null ? "Имя не задано." : "Твоё имя в боте: " + name;
            return new Transition(new StepRef(FlowIds.NAME_MENU, registry),
                    text, null, ctx.context());
        });

        // Меню имени
        Step menu = new MenuStep(FlowIds.NAME_MENU,
                "Управление именем:",
                List.of(
                        List.of(new MenuStep.MenuButton("Показать", show),
                                new MenuStep.MenuButton("Изменить", input)),
                        List.of(new MenuStep.MenuButton("/cancel", mainMenu))
                ));

        registry.register(input);
        registry.register(show);
        registry.register(menu);
        return menu;
    }
}