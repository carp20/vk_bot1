package com.carp2.roles;

import java.util.Map;

/**
 * Роль внутри домена. weight — «сила» роли, чтобы проверять «не ниже».
 * NULL — отсутствие роли (вес 0). Используется как «гость».
 */
public enum Role {
    // Governance
    OWNER       (Domain.GOVERNANCE,     100),
    CO_OWNER    (Domain.GOVERNANCE,      80),
    MEMBER      (Domain.GOVERNANCE,      40),
    NULL        (null,                    0),

    // Authentication
    USER        (Domain.AUTHENTICATION,  50),
    GUEST       (Domain.AUTHENTICATION,  10),

    // Engineering
    LEAD_DEV    (Domain.ENGINEERING,    100),
    DEVELOPER   (Domain.ENGINEERING,     70),
    TECH_ADMIN  (Domain.ENGINEERING,     50),

    // Operations
    ADMIN       (Domain.OPERATIONS,     100),
    MODERATOR   (Domain.OPERATIONS,      60),

    // Support
    SENIOR_HELPER (Domain.SUPPORT,       80),
    HELPER        (Domain.SUPPORT,       40),

    // Audit
    AUDITOR     (Domain.AUDIT,          100);

    private final Domain domain;
    private final int weight;

    Role(Domain domain, int weight) {
        this.domain = domain;
        this.weight = weight;
    }

    public Domain domain() { return domain; }
    public int weight() { return weight; }

    public static Role fromString(String s) {
        try { return valueOf(s.toUpperCase()); }
        catch (Exception e) { return NULL; }
    }

    /** Иерархия по домену: какие роли «не ниже». */
    public static final Map<Domain, Role> TOP_BY_DOMAIN = Map.of(
            Domain.GOVERNANCE, OWNER,
            Domain.AUTHENTICATION, USER,
            Domain.ENGINEERING, LEAD_DEV,
            Domain.OPERATIONS, ADMIN,
            Domain.SUPPORT, SENIOR_HELPER,
            Domain.AUDIT, AUDITOR
    );
}