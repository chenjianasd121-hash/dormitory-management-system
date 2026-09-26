package com.university.dormitory.module.fee.service;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.university.dormitory.common.error.BusinessException;
import com.university.dormitory.common.security.DormitoryPrincipal;
import com.university.dormitory.common.util.BusinessTime;
import com.university.dormitory.config.CoreConfig;
import com.university.dormitory.module.accommodation.service.AccommodationService;
import com.university.dormitory.module.audit.service.AuditService;
import com.university.dormitory.module.dorm.service.DormService;
import com.university.dormitory.module.fee.dto.RegisterPaymentRequest;
import com.university.dormitory.module.fee.dto.ResolveUtilityAlertRequest;
import com.university.dormitory.module.fee.entity.FeeBillEntity;
import com.university.dormitory.module.fee.entity.UtilityAlertEntity;
import com.university.dormitory.module.fee.mapper.FeeBillMapper;
import com.university.dormitory.module.fee.mapper.UtilityAlertMapper;
import com.university.dormitory.module.fee.mapper.UtilityReadingMapper;
import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

class FeeServiceTest {
    private final FeeBillMapper bills = mock(FeeBillMapper.class);
    private final UtilityAlertMapper alerts = mock(UtilityAlertMapper.class);
    private final DormService dorm = mock(DormService.class);
    private final AuditService audit = mock(AuditService.class);
    private final FeeService service = new FeeService(bills, mock(UtilityReadingMapper.class), alerts,
            mock(AccommodationService.class), dorm, audit,
            new BusinessTime(Clock.fixed(Instant.parse("2026-09-19T02:00:00Z"), CoreConfig.BUSINESS_ZONE)));

    @Test
    void onlyUnpaidBillCanBePaid() {
        FeeBillEntity bill = new FeeBillEntity();
        bill.setId(5L);
        bill.setBuildingId(11L);
        bill.setStatus("UNPAID");
        when(bills.selectByIdForUpdate(5L)).thenReturn(bill);
        when(bills.updateById(bill)).thenReturn(1);

        service.registerPayment(5L, new RegisterPaymentRequest("  OFFLINE-001  ", "  cash  "), manager(), null);

        assertThat(bill.getStatus()).isEqualTo("PAID");
        assertThat(bill.getPaymentReference()).isEqualTo("OFFLINE-001");
        assertThat(bill.getActionNote()).isEqualTo("cash");
        assertThat(bill.getPaidAt()).isEqualTo(java.time.LocalDateTime.of(2026, 9, 19, 10, 0));

        bill.setStatus("PAID");
        assertThatThrownBy(() -> service.registerPayment(5L, new RegisterPaymentRequest("again", null), manager(), null))
                .isInstanceOf(BusinessException.class);
        verify(bills, times(1)).updateById(bill);
    }

    @Test
    void alertCanOnlyBeResolvedByItsAssigneeUnlessAdministrator() {
        UtilityAlertEntity alert = new UtilityAlertEntity();
        alert.setId(8L);
        alert.setBuildingId(11L);
        alert.setStatus("PROCESSING");
        alert.setAssigneeUserId(44L);
        when(alerts.selectByIdForUpdate(8L)).thenReturn(alert);

        assertThatThrownBy(() -> service.resolveAlert(8L, new ResolveUtilityAlertRequest("fixed"), manager(), null))
                .isInstanceOf(BusinessException.class);
        verify(alerts, never()).updateById(any(UtilityAlertEntity.class));

        when(alerts.updateById(alert)).thenReturn(1);
        service.resolveAlert(8L, new ResolveUtilityAlertRequest("  fixed  "), admin(), null);
        assertThat(alert.getStatus()).isEqualTo("RESOLVED");
        assertThat(alert.getResolution()).isEqualTo("fixed");
        assertThat(alert.getResolvedAt()).isEqualTo(java.time.LocalDateTime.of(2026, 9, 19, 10, 0));
    }

    private static DormitoryPrincipal manager() {
        return new DormitoryPrincipal(22L, "manager", "宿管", List.of("DORM_MANAGER"), List.of(), null, false, 1, Set.of(11L));
    }

    private static DormitoryPrincipal admin() {
        return new DormitoryPrincipal(1L, "admin", "管理员", List.of("ADMIN"), List.of(), null, false, 1, Set.of());
    }
}
