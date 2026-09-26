package com.university.dormitory.common.security;

import com.university.dormitory.common.persistence.AuditMetaObjectHandler.UserIdPrincipal;
import java.io.Serializable;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

public record DormitoryPrincipal(
        Long userId,
        String username,
        String displayName,
        List<String> roles,
        List<String> permissions,
        String avatarUrl,
        boolean mustChangePassword,
        int securityVersion,
        Set<Long> buildingIds
) implements UserIdPrincipal, Serializable {
    public DormitoryPrincipal {
        roles = List.copyOf(roles);
        permissions = List.copyOf(permissions);
        buildingIds = Set.copyOf(buildingIds);
    }

    public Collection<? extends GrantedAuthority> authorities() {
        Set<GrantedAuthority> result = new LinkedHashSet<>();
        roles.forEach(role -> result.add(new SimpleGrantedAuthority("ROLE_" + role)));
        permissions.forEach(permission -> result.add(new SimpleGrantedAuthority(permission)));
        return result;
    }

    public boolean hasRole(String role) {
        return roles.contains(role);
    }
}
