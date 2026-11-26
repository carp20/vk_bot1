package com.carp2.roles;

import com.carp2.state.MessageContext;
import com.carp2.state.Step;
import com.carp2.state.Transition;

/**
 * Декоратор: проверяет роль ПЕРЕД выполнением шага.
 * Если прав нет — переводит в шаг noAccess (обычно IDLE-меню).
 */
public class AccessGuard implements Step {

    private final Step delegate;
    private final Domain domain;
    private final Role minRole;
    private final Step noAccess;

    public AccessGuard(Step delegate, Domain domain, Role minRole, Step noAccess) {
        this.delegate = delegate;
        this.domain = domain;
        this.minRole = minRole;
        this.noAccess = noAccess;
    }

    @Override public String id() { return delegate.id(); }

    @Override
    public String prompt() {
        return delegate.prompt(); // pre-prompt не проверяем — проверка при вводе
    }

    @Override
    public api.longpoll.bots.model.objects.additional.Keyboard enterKeyboard() {
        return delegate.enterKeyboard();
    }

    @Override
    public Transition onEnter(MessageContext ctx) throws Exception {
        if (!ctx.roleService().hasAtLeast(ctx.vkId(), domain, minRole)) {
            return new Transition(noAccess, "Недостаточно прав.", null, null);
        }
        return delegate.onEnter(ctx);
    }

    @Override
    public Transition onMessage(MessageContext ctx) throws Exception {
        if (!ctx.roleService().hasAtLeast(ctx.vkId(), domain, minRole)) {
            return new Transition(noAccess, "Недостаточно прав.", null, null);
        }
        return delegate.onMessage(ctx);
    }
}