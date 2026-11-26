package com.carp2.flows;

import com.carp2.state.*;
import com.carp2.state.steps.*;

import java.util.List;

public class StartFlow {

    /** Строит главное меню. Зависит от других flow — передаются готовыми Step. */
    public static Step build(StepRegistry registry,
                             Step nameMenu,
                             Step toMenu) {
        Step start = new MenuStep(FlowIds.START_MENU,
                "Главное меню:",
                List.of(
                        List.of(new MenuStep.MenuButton("Имя", nameMenu),
                                new MenuStep.MenuButton("ТО", toMenu)),
                        List.of(new MenuStep.MenuButton("/cancel", nameMenu))
                ));
        registry.register(start);
        return start;
    }
}