package com.carp2.roles;

public record UserRole(long vkId, Domain domain, Role role, Long grantedBy, long grantedAt) {}