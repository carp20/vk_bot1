package com.carp2.roles;

import java.sql.SQLException;

public class RoleBootstrapper {
    private final RoleRepo repo;

    public RoleBootstrapper(RoleRepo repo) { this.repo = repo; }

    public void ensureOwner(long ownerVkId) throws SQLException {
        if (!repo.getRoles(ownerVkId).stream()
                .anyMatch(r -> r.domain() == Domain.GOVERNANCE && r.role() == Role.OWNER)) {
            repo.grant(ownerVkId, Domain.GOVERNANCE, Role.OWNER, null);
        }
    }

    public void ensureUser(long vkId) throws SQLException {
        boolean has = repo.getRoles(vkId).stream()
                .anyMatch(r -> r.domain() == Domain.AUTHENTICATION);
        if (!has) repo.grant(vkId, Domain.AUTHENTICATION, Role.USER, null);
    }
}