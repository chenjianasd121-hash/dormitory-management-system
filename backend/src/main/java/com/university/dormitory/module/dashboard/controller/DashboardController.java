package com.university.dormitory.module.dashboard.controller;

import com.university.dormitory.common.api.ApiResponse;
import com.university.dormitory.common.security.DormitoryPrincipal;
import com.university.dormitory.common.security.TraceContext;
import com.university.dormitory.module.dashboard.service.DashboardService;
import com.university.dormitory.module.dashboard.vo.DashboardOverviewVO;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/dashboard")
@Tag(name = "运营看板")
public class DashboardController {
    private final DashboardService service;
    private final TraceContext trace;

    public DashboardController(DashboardService service, TraceContext trace) {
        this.service = service;
        this.trace = trace;
    }

    @GetMapping("/overview")
    @PreAuthorize("@permissionChecker.has('dashboard:overview:view')")
    public ApiResponse<DashboardOverviewVO> overview(@AuthenticationPrincipal DormitoryPrincipal principal) {
        return ApiResponse.success(service.overview(principal), trace.traceId());
    }
}
