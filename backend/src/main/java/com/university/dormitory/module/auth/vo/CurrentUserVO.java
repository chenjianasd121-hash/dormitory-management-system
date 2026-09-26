package com.university.dormitory.module.auth.vo;

import com.university.dormitory.common.security.DormitoryPrincipal;
import java.util.List;

public record CurrentUserVO(
        String id,
        String displayName,
        List<String> roles,
        List<String> permissions,
        String avatarUrl,
        boolean mustChangePassword
) {
    public static CurrentUserVO from(DormitoryPrincipal principal) {
        return new CurrentUserVO(String.valueOf(principal.userId()), principal.displayName(),
                principal.roles(), principal.permissions(), principal.avatarUrl(), principal.mustChangePassword());
    }
}
