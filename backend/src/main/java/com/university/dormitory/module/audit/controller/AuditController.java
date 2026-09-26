package com.university.dormitory.module.audit.controller;

import com.university.dormitory.common.api.ApiResponse;
import com.university.dormitory.common.api.PageResponse;
import com.university.dormitory.common.security.TraceContext;
import com.university.dormitory.module.audit.dto.AuditLogQuery;
import com.university.dormitory.module.audit.service.AuditQueryService;
import com.university.dormitory.module.audit.vo.AuditLogVO;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/audit-logs")
@Validated
@Tag(name = "审计日志")
public class AuditController {
    private final AuditQueryService service;
    private final TraceContext trace;

    public AuditController(AuditQueryService service, TraceContext trace) {
        this.service = service;
        this.trace = trace;
    }

    @GetMapping
    @PreAuthorize("@permissionChecker.has('audit:log:view')")
    public ApiResponse<PageResponse<AuditLogVO>> page(@Valid AuditLogQuery query) {
        return ApiResponse.success(service.page(query), trace.traceId());
    }
}
