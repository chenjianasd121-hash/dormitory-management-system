package com.university.dormitory.module.dashboard.vo;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;

public record DashboardOverviewVO(
        DashboardScopeVO scope,
        LocalDate rangeStart,
        LocalDate rangeEnd,
        OffsetDateTime generatedAt,
        List<MetricVO> metrics,
        List<UsagePointVO> trend,
        List<AlertSummaryVO> alerts,
        List<BuildingRankingVO> rankings,
        BillingProgressVO billingProgress,
        List<ActivityVO> activities
) {
    public record DashboardScopeVO(String type, List<String> buildingIds) {}
    public record MetricVO(String code, String label, String value, String unit) {}
    public record UsagePointVO(LocalDate date, String water, String electricity) {}
    public record AlertSummaryVO(String id, String eventNo, String buildingName, String severity,
                                 String title, String description, String status, OffsetDateTime createdAt) {}
    public record BuildingRankingVO(String buildingId, String buildingName, String electricityUsage,
                                    String waterUsage, String feeAmount) {}
    public record BillingProgressVO(long totalBills, long paidBills, String totalAmount,
                                    String paidAmount, String completionRate) {}
    public record ActivityVO(String id, String actionCode, String summary, String result,
                             OffsetDateTime createdAt) {}
}
