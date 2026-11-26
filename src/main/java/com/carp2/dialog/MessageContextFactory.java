package com.carp2.dialog;

import com.carp2.maintenance.MaintenanceRepo;
import com.carp2.maintenance.RegulationRepo;
import com.carp2.roles.RoleService;
import com.carp2.state.MessageContext;
import com.carp2.state.UserState;
import com.carp2.user.UserRepo;
import com.carp2.vk.VKSender;

public class MessageContextFactory {
    private final VKSender sender;
    private final UserRepo userRepo;
    private final RoleService roleService;
    private final RegulationRepo regulationRepo;
    private final MaintenanceRepo maintenanceRepo;

    public MessageContextFactory(VKSender sender, UserRepo userRepo, RoleService roleService, RegulationRepo regulationRepo, MaintenanceRepo maintenanceRepo) {
        this.sender = sender;
        this.userRepo = userRepo;
        this.roleService = roleService;
        this.regulationRepo = regulationRepo;
        this.maintenanceRepo = maintenanceRepo;
    }

    public MessageContext create(long vkId, long peerId, String text, UserState state) {
        return new MessageContext(vkId, peerId, text, state, sender, userRepo,
                roleService, regulationRepo, maintenanceRepo);
    }
}