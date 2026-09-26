package com.university.dormitory.module.auth.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.university.dormitory.module.auth.entity.RefreshTokenEntity;
import java.time.LocalDateTime;
import org.apache.ibatis.annotations.Param;

public interface RefreshTokenMapper extends BaseMapper<RefreshTokenEntity> {
    RefreshTokenEntity selectByHashForUpdate(@Param("hash") String hash);
    int revokeFamily(@Param("familyId") String familyId, @Param("now") LocalDateTime now);
    int revokeAllForUser(@Param("userId") Long userId, @Param("now") LocalDateTime now);
}
