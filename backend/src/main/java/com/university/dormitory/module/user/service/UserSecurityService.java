package com.university.dormitory.module.user.service;

import com.university.dormitory.common.error.BusinessException;
import com.university.dormitory.common.error.ErrorCode;
import com.university.dormitory.common.security.DormitoryPrincipal;
import com.university.dormitory.module.user.mapper.SecurityUserRow;
import com.university.dormitory.module.user.mapper.UserMapper;
import java.util.LinkedHashSet;
import org.springframework.stereotype.Service;

@Service
public class UserSecurityService {
    private final UserMapper userMapper;

    public UserSecurityService(UserMapper userMapper) {
        this.userMapper = userMapper;
    }

    public SecurityUserRow findAuthenticationRow(String username) {
        return userMapper.findSecurityByUsername(username);
    }

    public DormitoryPrincipal loadActivePrincipal(Long userId) {
        SecurityUserRow row = userMapper.findSecurityById(userId);
        if (row == null || !Boolean.TRUE.equals(row.getEnabled()) || Boolean.TRUE.equals(row.getDeleted())) {
            throw new BusinessException(ErrorCode.AUTH_40102);
        }
        return assemble(row);
    }

    public DormitoryPrincipal assemble(SecurityUserRow row) {
        return new DormitoryPrincipal(
                row.getId(), row.getUsername(), row.getDisplayName(),
                userMapper.listRoleCodes(row.getId()), userMapper.listPermissionCodes(row.getId()),
                row.getAvatarFileId() == null ? null : "/api/v1/files/" + row.getAvatarFileId() + "/content",
                Boolean.TRUE.equals(row.getMustChangePassword()), row.getSecurityVersion(),
                new LinkedHashSet<>(userMapper.listBuildingIds(row.getId()))
        );
    }
}
