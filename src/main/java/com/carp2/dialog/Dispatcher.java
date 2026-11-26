package com.carp2.dialog;

import api.longpoll.bots.model.objects.basic.Message;
import com.carp2.state.*;
import com.carp2.flows.FlowIds;

public class Dispatcher {

    private final StepRegistry registry;
    private final UserStateRepo stateRepo;

    public Dispatcher(StepRegistry registry, UserStateRepo stateRepo) {
        this.registry = registry;
        this.stateRepo = stateRepo;
    }

    public void handle(Message msg, MessageContextFactory factory) throws Exception {
        int vkId = msg.getFromId();
        int peerId = msg.getPeerId();
        String text = msg.hasText() ? msg.getText().trim() : "";

        UserState cur = stateRepo.get(vkId);
        MessageContext ctx = factory.create(vkId, peerId, text, cur);

        // 1) Cancel доступен на любом шаге
        if (isCancel(text)) {
            stateRepo.clear(vkId);
            Step idle = registry.get(FlowIds.IDLE);
            ctx.sender().send(peerId, "Действие отменено.",
                    idle.enterKeyboard() != null ? idle.enterKeyboard() : Keyboards.cancelOnly());
            return;
        }

        // 2) Нет текста
        if (text.isEmpty()) {
            ctx.sender().send(peerId, "Пришли текст или нажми кнопку.");
            return;
        }

        Step step = registry.get(cur.stepId());
        Transition t = step.onMessage(ctx);

        // 3) Применяем переход
        applyTransition(vkId, peerId, t, ctx);
    }

    private void applyTransition(int vkId, int peerId, Transition t, MessageContext ctx) throws Exception {
        if (t == null) return;

        if (t.reply() != null) {
            ctx.sender().send(peerId, t.reply(), t.keyboard());
        }

        UserContext newCtx = t.newContext() != null ? t.newContext() : ctx.context();
        Step next = t.next();

        // Если пришли в новый шаг — вызываем onEnter (для шагов-действий)
        if (!next.id().equals(ctx.state().stepId())) {
            UserState entered = new UserState(next.id(), newCtx);
            stateRepo.set(vkId, entered);
            MessageContext newCtxObj = new MessageContext(vkId, peerId, ctx.text(), entered,
                    ctx.sender(), ctx.userRepo(), ctx.roleService(),
                    ctx.regulationRepo(), ctx.maintenanceRepo());

            Transition enter = next.onEnter(newCtxObj);
            if (enter != null) {
                applyTransition(vkId, peerId, enter, newCtxObj);
                return;
            }
            if (next.prompt() != null) {
                ctx.sender().send(peerId, next.prompt(), next.enterKeyboard());
            }
        } else {
            // Остаёмся в том же шаге — просто сохраняем контекст (без повторного prompt)
            stateRepo.set(vkId, new UserState(next.id(), newCtx));
        }
    }

    private boolean isCancel(String text) {
        return "/cancel".equalsIgnoreCase(text) || "отмена".equalsIgnoreCase(text);
    }
}