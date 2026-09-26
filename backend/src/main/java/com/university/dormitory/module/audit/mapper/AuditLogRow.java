package com.university.dormitory.module.audit.mapper;

import java.time.LocalDateTime;

public record AuditLogRow(Long id, Long operatorUserId, String operatorName, String operatorRoles,
                          String actionCode, String resourceType, String resourceId, String result,
                          String summary, String clientIp, String traceId, LocalDateTime createdAt) {}
