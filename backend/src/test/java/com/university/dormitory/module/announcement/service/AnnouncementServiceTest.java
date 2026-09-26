package com.university.dormitory.module.announcement.service;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.university.dormitory.common.error.BusinessException;
import com.university.dormitory.common.security.DormitoryPrincipal;
import com.university.dormitory.common.util.BusinessTime;
import com.university.dormitory.config.CoreConfig;
import com.university.dormitory.module.accommodation.service.AccommodationService;
import com.university.dormitory.module.announcement.dto.PublishAnnouncementRequest;
import com.university.dormitory.module.announcement.dto.WithdrawAnnouncementRequest;
import com.university.dormitory.module.announcement.entity.AnnouncementEntity;
import com.university.dormitory.module.announcement.mapper.AnnouncementMapper;
import com.university.dormitory.module.audit.service.AuditService;
import com.university.dormitory.module.dorm.service.DormService;
import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

class AnnouncementServiceTest {
    private final AnnouncementMapper mapper = mock(AnnouncementMapper.class);
    private final DormService dorm = mock(DormService.class);
    private final AuditService audit = mock(AuditService.class);
    private final AnnouncementService service = new AnnouncementService(mapper, mock(AccommodationService.class), dorm, audit,
            new BusinessTime(Clock.fixed(Instant.parse("2026-09-19T02:00:00Z"), CoreConfig.BUSINESS_ZONE)));

    @Test
    void draftCanBePublishedThenWithdrawn() {
        AnnouncementEntity entity = announcement("DRAFT", 11L);
        when(mapper.selectByIdForUpdate(6L)).thenReturn(entity);
        when(mapper.updateById(entity)).thenReturn(1);

        service.publish(6L, new PublishAnnouncementRequest("  visible now  "), manager(), null);

        assertThat(entity.getStatus()).isEqualTo("PUBLISHED");
        assertThat(entity.getPublisherUserId()).isEqualTo(22L);
        assertThat(entity.getActionNote()).isEqualTo("visible now");
        assertThat(entity.getPublishedAt()).isEqualTo(java.time.LocalDateTime.of(2026, 9, 19, 10, 0));

        service.withdraw(6L, new WithdrawAnnouncementRequest("  typo  "), manager(), null);

        assertThat(entity.getStatus()).isEqualTo("WITHDRAWN");
        assertThat(entity.getActionNote()).isEqualTo("typo");
        verify(dorm, times(2)).assertBuildingAccess(11L, manager());
        verify(audit).record(eq(manager()), eq("ANNOUNCEMENT_PUBLISHED"), anyString(), anyString(), eq("SUCCESS"), anyString(), isNull());
        verify(audit).record(eq(manager()), eq("ANNOUNCEMENT_WITHDRAWN"), anyString(), anyString(), eq("SUCCESS"), anyString(), isNull());
    }

    @Test
    void onlyDraftCanBePublished() {
        AnnouncementEntity entity = announcement("WITHDRAWN", null);
        when(mapper.selectByIdForUpdate(6L)).thenReturn(entity);

        assertThatThrownBy(() -> service.publish(6L, new PublishAnnouncementRequest(null), manager(), null))
                .isInstanceOf(BusinessException.class);
        verify(mapper, never()).updateById(any(AnnouncementEntity.class));
    }

    private static AnnouncementEntity announcement(String status, Long buildingId) {
        AnnouncementEntity entity = new AnnouncementEntity();
        entity.setId(6L);
        entity.setStatus(status);
        entity.setBuildingId(buildingId);
        return entity;
    }

    private static DormitoryPrincipal manager() {
        return new DormitoryPrincipal(22L, "manager", "宿管", List.of("DORM_MANAGER"), List.of(), null, false, 1, Set.of(11L));
    }
}
