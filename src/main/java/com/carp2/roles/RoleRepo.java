package com.carp2.roles;

import com.carp2.db.WorkWithDB;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class RoleRepo {
    private final WorkWithDB db;

    public RoleRepo(WorkWithDB db) {
        this.db = db;
    }

    public void grant(long vkId, Domain domain, Role role, Long grantedBy) throws SQLException {
        db.execute(
                "INSERT INTO user_roles (vkID, domain, role, granted_by, granted_at) VALUES (?, ?, ?, ?, ?) " +
                        "ON CONFLICT(vkID, domain, role) DO UPDATE SET granted_by = excluded.granted_by, granted_at = excluded.granted_at",
                vkId, domain.name(), role.name(), grantedBy, System.currentTimeMillis() / 1000
        );
    }

    public void revoke(long vkId, Domain domain, Role role) throws SQLException {
        db.execute(
                "DELETE FROM user_roles WHERE vkID = ? AND domain = ? AND role = ?",
                vkId, domain.name(), role.name()
        );
    }

    public List<UserRole> getRoles(long vkId) throws SQLException {
        List<Map<String, Object>> rows = db.queryAll(
                "SELECT domain, role, granted_by, granted_at FROM user_roles WHERE vkID = ?", vkId);

        List<UserRole> out = new ArrayList<>();
        for (Map<String, Object> r : rows) {
            out.add(new UserRole(
                    vkId,
                    Domain.valueOf((String) r.get("domain")),
                    Role.fromString((String) r.get("role")),
                    r.get("granted_by") == null ? null : ((Number) r.get("granted_by")).longValue(),
                    ((Number) r.get("granted_at")).longValue()
            ));
        }
        return out;
    }
}