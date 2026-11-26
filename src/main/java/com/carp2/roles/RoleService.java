package com.carp2.roles;

import java.sql.SQLException;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public class RoleService {

    private final RoleRepo repo;

    public RoleService(RoleRepo repo) {
        this.repo = repo;
    }

    /** Есть ли у пользователя роль с весом не ниже minRole в домене? */
    public boolean hasAtLeast(long vkId, Domain domain, Role minRole) throws SQLException {
        List<UserRole> roles = repo.getRoles(vkId);
        for (UserRole ur : roles) {
            if (ur.domain() == domain && ur.role().weight() >= minRole.weight()) return true;
        }
        return false;
    }

    public boolean has(long vkId, Domain domain, Role role) throws SQLException {
        for (UserRole ur : repo.getRoles(vkId)) {
            if (ur.domain() == domain && ur.role() == role) return true;
        }
        return false;
    }

    /** Максимальная роль пользователя по домену (для отображения). */
    public Map<Domain, Role> effectiveRoles(long vkId) throws SQLException {
        Map<Domain, Role> res = new EnumMap<>(Domain.class);
        for (UserRole ur : repo.getRoles(vkId)) {
            Role cur = res.get(ur.domain());
            if (cur == null || ur.role().weight() > cur.weight()) {
                res.put(ur.domain(), ur.role());
            }
        }
        return res;
    }
}