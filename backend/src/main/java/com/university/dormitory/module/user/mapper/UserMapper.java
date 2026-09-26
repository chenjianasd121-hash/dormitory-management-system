package com.university.dormitory.module.user.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.university.dormitory.module.user.entity.UserEntity;
import java.util.List;
import org.apache.ibatis.annotations.Param;

public interface UserMapper extends BaseMapper<UserEntity> {
    SecurityUserRow findSecurityByUsername(@Param("username") String username);
    SecurityUserRow findSecurityById(@Param("id") Long id);
    List<String> listRoleCodes(@Param("userId") Long userId);
    List<String> listPermissionCodes(@Param("userId") Long userId);
    List<Long> listBuildingIds(@Param("userId") Long userId);
}
