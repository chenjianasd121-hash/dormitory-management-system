package com.university.dormitory.module.audit.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.university.dormitory.common.api.PageResponse;
import com.university.dormitory.common.util.BusinessTime;
import com.university.dormitory.module.audit.dto.AuditLogQuery;
import com.university.dormitory.module.audit.mapper.AuditLogMapper;
import com.university.dormitory.module.audit.mapper.AuditLogRow;
import com.university.dormitory.module.audit.vo.AuditLogVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuditQueryService {
    private final AuditLogMapper mapper;
    private final BusinessTime time;

    public AuditQueryService(AuditLogMapper mapper, BusinessTime time) {
        this.mapper = mapper;
        this.time = time;
    }

    @Transactional(readOnly = true)
    public PageResponse<AuditLogVO> page(AuditLogQuery query) {
        Page<AuditLogRow> page = new Page<>(query.getPage(), query.getSize());
        IPage<AuditLogRow> result = mapper.pageView(page, clean(query.getActionCode()), query.getResult(),
                escape(query.getKeyword()));
        return PageResponse.from(result, result.getRecords().stream().map(this::toVO).toList());
    }

    private AuditLogVO toVO(AuditLogRow row) {
        return new AuditLogVO(String.valueOf(row.id()), value(row.operatorUserId()), row.operatorName(),
                row.operatorRoles(), row.actionCode(), row.resourceType(), row.resourceId(), row.result(),
                row.summary(), maskIp(row.clientIp()), row.traceId(), time.offset(row.createdAt()));
    }

    private String clean(String value) { return value == null || value.isBlank() ? null : value.trim(); }
    private String escape(String value) {
        String clean = clean(value);
        return clean == null ? null : clean.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
    }
    private String value(Long value) { return value == null ? null : String.valueOf(value); }
    static String maskIp(String ip) {
        if (ip == null) return null;
        int lastDot = ip.lastIndexOf('.');
        if (lastDot > 0) return ip.substring(0, lastDot + 1) + "*";
        int colon = ip.indexOf(':');
        return colon > 0 ? ip.substring(0, colon) + ":*" : "*";
    }
}
