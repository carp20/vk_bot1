package com.carp2.state;

import com.carp2.maintenance.MaintenanceRepo;
import com.carp2.maintenance.RegulationRepo;
import com.carp2.roles.RoleService;
import com.carp2.user.UserRepo;
import com.carp2.vk.VKSender;

/**
 * Контекст одного входящего сообщения. Передаётся в Step.onMessage.
 * Содержит всё, что шагу может понадобиться, чтобы не тянуть зависимости через конструкторы шагов.
 */
public record MessageContext(
        long vkId,
        long peerId,
        String text,
        UserState state,
        VKSender sender,
        UserRepo userRepo,
        RoleService roleService,
        RegulationRepo regulationRepo,
        MaintenanceRepo maintenanceRepo
) {
    /** Удобный доступ к контексту текущего шага. */
    public UserContext context() { return state.context(); }
}