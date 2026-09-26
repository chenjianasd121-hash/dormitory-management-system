package com.university.dormitory.module.audit.vo;

import java.time.OffsetDateTime;

public record AuditLogVO(String id, String operatorUserId, String operatorName, String operatorRoles,
                         String actionCode, String resourceType, String resourceId, String result,
                         String summary, String clientIp, String traceId, OffsetDateTime createdAt) {}
