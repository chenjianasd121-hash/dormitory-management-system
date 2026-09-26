package com.university.dormitory.module.dashboard.service;

import com.university.dormitory.common.security.DormitoryPrincipal;
import com.university.dormitory.common.util.BusinessTime;
import com.university.dormitory.module.dashboard.mapper.DashboardMapper;
import com.university.dormitory.module.dashboard.vo.DashboardOverviewVO;
import com.university.dormitory.module.dashboard.vo.DashboardOverviewVO.*;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DashboardService {
    private final DashboardMapper mapper;
    private final BusinessTime time;

    public DashboardService(DashboardMapper mapper, BusinessTime time) {
        this.mapper = mapper;
        this.time = time;
    }

    @Transactional(readOnly = true)
    public DashboardOverviewVO overview(DormitoryPrincipal principal) {
        boolean restricted = principal.hasRole("DORM_MANAGER") && !principal.hasRole("ADMIN");
        List<Long> buildingIds = List.copyOf(principal.buildingIds());
        LocalDate end = time.localNow().toLocalDate();
        LocalDate start = end.minusDays(29);
        if (restricted && buildingIds.isEmpty()) {
            return empty(start, end);
        }
        DashboardMapper.OverviewRow overview = mapper.overview(start, buildingIds, restricted);
        DashboardMapper.BillingRow billing = mapper.billing(buildingIds, restricted);
        List<MetricVO> metrics = List.of(
                new MetricVO("WATER", "近30日用水", quantity(overview.waterUsage()), "m³"),
                new MetricVO("ELECTRICITY", "近30日用电", quantity(overview.electricityUsage()), "kWh"),
                new MetricVO("FEE", "应缴费用", money(overview.billAmount()), "元"),
                new MetricVO("ALERT", "异常事件", String.valueOf(overview.openAlerts()), "项")
        );
        return new DashboardOverviewVO(
                new DashboardScopeVO(restricted ? "ASSIGNED_BUILDINGS" : "ALL",
                        buildingIds.stream().map(String::valueOf).toList()),
                start, end, time.offset(time.localNow()), metrics,
                mapper.usageTrend(start, buildingIds, restricted).stream()
                        .map(row -> new UsagePointVO(row.date(), quantity(row.water()), quantity(row.electricity()))).toList(),
                mapper.latestAlerts(buildingIds, restricted).stream()
                        .map(row -> new AlertSummaryVO(String.valueOf(row.id()), row.eventNo(), row.buildingName(),
                                row.severity(), row.title(), row.description(), row.status(), time.offset(row.createdAt()))).toList(),
                mapper.occupancyRanking(buildingIds, restricted).stream()
                        .map(row -> new BuildingRankingVO(String.valueOf(row.buildingId()), row.buildingName(),
                                quantity(row.electricityUsage()), quantity(row.waterUsage()), money(row.feeAmount()))).toList(),
                new BillingProgressVO(billing.totalBills(), billing.paidBills(), money(billing.totalAmount()),
                        money(billing.paidAmount()), rate(billing.paidBills(), billing.totalBills())),
                mapper.latestActivities(principal.userId(), restricted).stream()
                        .map(row -> new ActivityVO(String.valueOf(row.id()), row.actionCode(), row.summary(),
                                row.result(), time.offset(row.createdAt()))).toList()
        );
    }

    private DashboardOverviewVO empty(LocalDate start, LocalDate end) {
        return new DashboardOverviewVO(new DashboardScopeVO("ASSIGNED_BUILDINGS", List.of()), start, end,
                time.offset(time.localNow()), List.of(), List.of(), List.of(), List.of(),
                new BillingProgressVO(0, 0, "0.00", "0.00", "0.00"), List.of());
    }

    private static String money(BigDecimal value) {
        return value == null ? "0.00" : value.setScale(2, RoundingMode.HALF_UP).toPlainString();
    }

    private static String quantity(BigDecimal value) {
        return value == null ? "0.000" : value.setScale(3, RoundingMode.HALF_UP).toPlainString();
    }

    private static String rate(long numerator, long denominator) {
        if (denominator == 0) return "0.00";
        return BigDecimal.valueOf(numerator).multiply(BigDecimal.valueOf(100))
                .divide(BigDecimal.valueOf(denominator), 2, RoundingMode.HALF_UP).toPlainString();
    }
}
