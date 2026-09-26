package com.university.dormitory.module.visitor.service;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.university.dormitory.common.error.BusinessException;
import com.university.dormitory.common.security.DormitoryPrincipal;
import com.university.dormitory.common.util.BusinessTime;
import com.university.dormitory.config.CoreConfig;
import com.university.dormitory.module.accommodation.service.AccommodationService;
import com.university.dormitory.module.audit.service.AuditService;
import com.university.dormitory.module.dorm.service.DormService;
import com.university.dormitory.module.visitor.dto.ApproveVisitorApplicationRequest;
import com.university.dormitory.module.visitor.dto.CancelVisitorApplicationRequest;
import com.university.dormitory.module.visitor.entity.VisitorApplicationEntity;
import com.university.dormitory.module.visitor.mapper.VisitorApplicationMapper;
import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

class VisitorApplicationServiceTest {
    private final VisitorApplicationMapper mapper = mock(VisitorApplicationMapper.class);
    private final DormService dorm = mock(DormService.class);
    private final AuditService audit = mock(AuditService.class);
    private final VisitorApplicationService service = new VisitorApplicationService(
            mapper, mock(AccommodationService.class), dorm, audit,
            new BusinessTime(Clock.fixed(Instant.parse("2026-09-19T02:00:00Z"), CoreConfig.BUSINESS_ZONE)));

    @Test
    void managerCanApproveOnlyPendingApplicationInAssignedBuilding() {
        VisitorApplicationEntity application = pending(7L, 11L, 22L);
        when(mapper.selectByIdForUpdate(7L)).thenReturn(application);
        when(mapper.updateById(application)).thenReturn(1);

        service.approve(7L, new ApproveVisitorApplicationRequest("  confirmed  "), manager(22L), null);

        assertThat(application.getStatus()).isEqualTo("APPROVED");
        assertThat(application.getApproverUserId()).isEqualTo(22L);
        assertThat(application.getDecisionReason()).isEqualTo("confirmed");
        assertThat(application.getDecidedAt()).isEqualTo(java.time.LocalDateTime.of(2026, 9, 19, 10, 0));
        verify(dorm).assertBuildingAccess(11L, manager(22L));
        verify(audit).record(eq(manager(22L)), eq("VISITOR_APPLICATION_APPROVED"), anyString(), anyString(), eq("SUCCESS"), anyString(), isNull());
    }

    @Test
    void studentCannotCancelAnotherStudentsApplicationOrNonPendingOne() {
        VisitorApplicationEntity otherStudent = pending(8L, 11L, 99L);
        when(mapper.selectByIdForUpdate(8L)).thenReturn(otherStudent);

        assertThatThrownBy(() -> service.cancel(8L, new CancelVisitorApplicationRequest("change"), student(88L), null))
                .isInstanceOf(BusinessException.class);

        VisitorApplicationEntity approved = pending(9L, 11L, 88L);
        approved.setStatus("APPROVED");
        when(mapper.selectByIdForUpdate(9L)).thenReturn(approved);
        assertThatThrownBy(() -> service.cancel(9L, new CancelVisitorApplicationRequest("change"), student(88L), null))
                .isInstanceOf(BusinessException.class);
        verify(mapper, never()).updateById(any(VisitorApplicationEntity.class));
    }

    private static VisitorApplicationEntity pending(Long id, Long buildingId, Long studentId) {
        VisitorApplicationEntity entity = new VisitorApplicationEntity();
        entity.setId(id);
        entity.setBuildingId(buildingId);
        entity.setStudentUserId(studentId);
        entity.setStatus("PENDING");
        return entity;
    }

    private static DormitoryPrincipal manager(Long id) {
        return new DormitoryPrincipal(id, "manager", "宿管", List.of("DORM_MANAGER"), List.of(), null, false, 1, Set.of(11L));
    }

    private static DormitoryPrincipal student(Long id) {
        return new DormitoryPrincipal(id, "student", "学生", List.of("STUDENT"), List.of(), null, false, 1, Set.of());
    }
}
