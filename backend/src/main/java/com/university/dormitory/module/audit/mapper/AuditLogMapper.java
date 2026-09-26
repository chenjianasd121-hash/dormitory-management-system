package com.university.dormitory.module.audit.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.university.dormitory.module.audit.entity.AuditLogEntity;
import org.apache.ibatis.annotations.Param;

public interface AuditLogMapper extends BaseMapper<AuditLogEntity> {
    IPage<AuditLogRow> pageView(Page<AuditLogRow> page, @Param("actionCode") String actionCode,
                                @Param("result") String result, @Param("keyword") String keyword);
}
