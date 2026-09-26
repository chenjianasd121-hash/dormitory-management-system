package com.university.dormitory.module.dashboard.mapper;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import org.apache.ibatis.annotations.Param;

public interface DashboardMapper {
    OverviewRow overview(@Param("start") LocalDate start, @Param("buildingIds") List<Long> buildingIds,
                         @Param("restricted") boolean restricted);
    List<TrendRow> usageTrend(@Param("start") LocalDate start, @Param("buildingIds") List<Long> buildingIds,
                              @Param("restricted") boolean restricted);
    List<RankingRow> occupancyRanking(@Param("buildingIds") List<Long> buildingIds,
                                      @Param("restricted") boolean restricted);
    List<AlertRow> latestAlerts(@Param("buildingIds") List<Long> buildingIds,
                               @Param("restricted") boolean restricted);
    BillingRow billing(@Param("buildingIds") List<Long> buildingIds, @Param("restricted") boolean restricted);
    List<ActivityRow> latestActivities(@Param("operatorId") Long operatorId, @Param("restricted") boolean restricted);

    record OverviewRow(BigDecimal waterUsage, BigDecimal electricityUsage, BigDecimal billAmount, long openAlerts) {}
    record TrendRow(LocalDate date, BigDecimal water, BigDecimal electricity) {}
    record RankingRow(Long buildingId, String buildingName, BigDecimal electricityUsage,
                      BigDecimal waterUsage, BigDecimal feeAmount) {}
    record AlertRow(Long id, String eventNo, String buildingName, String severity, String title,
                    String description, String status, LocalDateTime createdAt) {}
    record BillingRow(long totalBills, long paidBills, BigDecimal totalAmount, BigDecimal paidAmount) {}
    record ActivityRow(Long id, String actionCode, String summary, String result, LocalDateTime createdAt) {}
}
