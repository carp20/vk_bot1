package com.carp2.flows;

import com.carp2.config.Config;
import com.carp2.maintenance.*;
import com.carp2.state.*;
import com.carp2.state.steps.*;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class MaintenanceFlow {

    public static final String CTX_REG_ID        = "to.reg_id";
    public static final String CTX_REG_TITLE     = "to.reg_title";
    public static final String CTX_REG_STD_HOURS = "to.reg_std_hours";
    public static final String CTX_DEPARTURE     = "to.departure";
    public static final String CTX_RETURN        = "to.return";
    public static final String CTX_TRAVEL_OUT    = "to.travel_out";
    public static final String CTX_TRAVEL_BACK   = "to.travel_back";

    /**
     * Шаг выбора конкретного регламента: при входе кладёт данные в контекст и уходит в departureStep.
     */
    private static class SelectRegulationStep implements Step {
        private final Regulation reg;
        private final Step departureStep;

        SelectRegulationStep(Regulation reg, Step departureStep) {
            this.reg = reg;
            this.departureStep = departureStep;
        }

        @Override public String id() { return "to_reg_" + reg.id(); }

        @Override
        public Transition onEnter(MessageContext ctx) {
            UserContext c = ctx.context()
                    .put(CTX_REG_ID, reg.id())
                    .put(CTX_REG_TITLE, reg.title())
                    .put(CTX_REG_STD_HOURS, reg.standardHours());
            return new Transition(departureStep, null, null, c);
        }

        @Override
        public Transition onMessage(MessageContext ctx) {
            return Transition.to(departureStep);
        }
    }

    public static Step build(StepRegistry registry,
                             RegulationRepo regulationRepo,
                             MaintenanceRepo maintenanceRepo,
                             MaintenanceReportWriter writer,
                             Step mainMenu) throws Exception {

        // --- Генерация отчёта (финальный шаг) ---
        Step done = new ActionStep(FlowIds.TO_DONE, mainMenu, ctx -> {
            String userName = ctx.userRepo().getName(ctx.vkId());
            if (userName == null || userName.isBlank()) userName = "Без имени";

            String regTitle  = ctx.context().getString(CTX_REG_TITLE);
            String departure = ctx.context().getString(CTX_DEPARTURE);
            String returnAt  = ctx.context().getString(CTX_RETURN);
            double travelOut  = ctx.context().getDouble(CTX_TRAVEL_OUT);
            double travelBack = ctx.context().getDouble(CTX_TRAVEL_BACK);
            double stdHours   = ctx.context().getDouble(CTX_REG_STD_HOURS);

            LocalTime dep = TimeUtil.parseHHmm(departure);
            LocalTime ret = TimeUtil.parseHHmm(returnAt);
            double totalTravel = travelOut + travelBack;
            double workHours = TimeUtil.hoursBetween(dep, ret) - totalTravel;

            long regId = ctx.context().getLong(CTX_REG_ID);
            maintenanceRepo.save(new MaintenanceRecord(
                    0, ctx.vkId(), regId, departure, returnAt,
                    travelOut, travelBack, totalTravel, workHours,
                    System.currentTimeMillis() / 1000
            ));

            MaintenanceReportWriter.Result res = writer.build(
                    userName, regTitle, departure, returnAt,
                    travelOut, travelBack, totalTravel, workHours, stdHours
            );

            ctx.sender().send((int) ctx.peerId(), "Готово! Отчёт:\n\n" + res.text());

            long target = Config.reportTargetVkId();
            if (target > 0 && target != ctx.vkId()) {
                try {
                    ctx.sender().send((int) target, "Новый отчёт по ТО:\n\n" + res.text());
                } catch (Exception e) {
                    System.err.println("Не удалось отправить отчёт наблюдателю: " + e.getMessage());
                }
            }

            return new Transition(mainMenu, "Возврат в главное меню.",
                    mainMenu.enterKeyboard(), UserContext.empty());
        });

        Step confirm = new ConfirmStep(FlowIds.TO_CONFIRM,
                "Подтвердить данные ТО?", done, mainMenu);

        // --- Ввод чисел: дорога ---
        FormStep.Validator positiveNumber = s -> {
            try {
                double v = Double.parseDouble(s.replace(',', '.'));
                if (v < 0 || v > 24) return "Число должно быть от 0 до 24.";
                return null;
            } catch (NumberFormatException e) { return "Введи число, например 0.5"; }
        };

        Step travelBack = new FormStep(FlowIds.TO_TRAVEL_BACK,
                "Введите время на дорогу обратно (в часах, например 0.5):",
                CTX_TRAVEL_BACK, confirm, positiveNumber,
                (ctx, value, after) -> after.put(CTX_TRAVEL_BACK,
                        Double.parseDouble(value.replace(',', '.'))),
                Keyboards.cancelOnly());

        Step travelOut = new FormStep(FlowIds.TO_TRAVEL_OUT,
                "Введите время на дорогу туда (в часах, например 0.5):",
                CTX_TRAVEL_OUT, travelBack, positiveNumber,
                (ctx, value, after) -> after.put(CTX_TRAVEL_OUT,
                        Double.parseDouble(value.replace(',', '.'))),
                Keyboards.cancelOnly());

        // --- Ввод времени HH:mm ---
        FormStep.Validator hhmm = s -> TimeUtil.parseHHmm(s) == null
                ? "Формат HH:mm, например 17:30" : null;

        Step ret = new FormStep(FlowIds.TO_RETURN,
                "Введите время возвращения на базу (HH:mm, например 17:30):",
                CTX_RETURN, travelOut, hhmm, null, Keyboards.cancelOnly());

        // Проверка «возврат позже выезда» — делаем в onSubmit, но так как выезд ещё не введён,
        // проверим позже — на шаге подтверждения. Либо проверим в departure.onSubmit.
        Step departure = new FormStep(FlowIds.TO_DEPARTURE,
                "Введите время выезда (HH:mm, например 09:00):",
                CTX_DEPARTURE, ret, hhmm, null, Keyboards.cancelOnly());

        // --- Выбор регламента: кнопки 1..N ---
        List<Regulation> regs = regulationRepo.findAll();
        List<List<MenuStep.MenuButton>> regRows = new ArrayList<>();
        List<MenuStep.MenuButton> row = new ArrayList<>();
        for (Regulation r : regs) {
            SelectRegulationStep sel = new SelectRegulationStep(r, departure);
            registry.register(sel);
            row.add(new MenuStep.MenuButton(r.code(), sel));
            if (row.size() == 3) { regRows.add(row); row = new ArrayList<>(); }
        }
        if (!row.isEmpty()) regRows.add(row);
        regRows.add(List.of(new MenuStep.MenuButton("/cancel", mainMenu)));

        Step chooseReg = new MenuStep(FlowIds.TO_CHOOSE_REG,
                "Выберите вид ТО (номер):", regRows);

        Step toMenu = new MenuStep(FlowIds.TO_MENU,
                "ТО: выберите действие:",
                List.of(
                        List.of(new MenuStep.MenuButton("Выбрать ТО", chooseReg)),
                        List.of(new MenuStep.MenuButton("/cancel", mainMenu))
                ));

        registry.register(done);
        registry.register(confirm);
        registry.register(travelBack);
        registry.register(travelOut);
        registry.register(ret);
        registry.register(departure);
        registry.register(chooseReg);
        registry.register(toMenu);

        return toMenu;
    }
}