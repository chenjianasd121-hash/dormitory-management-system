package com.university.dormitory.module.file.service;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.university.dormitory.common.error.BusinessException;
import com.university.dormitory.common.error.ErrorCode;
import com.university.dormitory.common.security.DormitoryPrincipal;
import com.university.dormitory.common.util.BusinessTime;
import com.university.dormitory.config.AppProperties;
import com.university.dormitory.module.audit.service.AuditService;
import com.university.dormitory.module.file.entity.FileMetadataEntity;
import com.university.dormitory.module.file.mapper.FileMetadataMapper;
import java.nio.file.Path;
import java.time.*;
import java.util.*;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockMultipartFile;

class FileServiceTest {
    // Keep test paths under the build output so the test suite does not depend on
    // permission to delete the host-wide temporary directory.
    private final Path directory = Path.of("target", "test-file-storage");

    @Test void detectsAllowedHeadersAndRejectsForgedMime() {
        assertThat(FileService.detectMime(new byte[]{(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, 1})).isEqualTo("image/jpeg");
        FileService service = service(mock(FileMetadataMapper.class));
        MockMultipartFile forged = new MockMultipartFile("file", "fake.png", "image/png", "not an image".getBytes());
        assertThatThrownBy(() -> service.upload(forged, principal(), new MockHttpServletRequest()))
                .isInstanceOfSatisfying(BusinessException.class,
                        error -> assertThat(error.getErrorCode()).isEqualTo(ErrorCode.FILE_41501));
    }

    @Test void rejectsDeclaredSizeAboveConfiguredLimit() {
        FileService service = service(mock(FileMetadataMapper.class), 4);
        MockMultipartFile file = new MockMultipartFile("file", "a.png", "image/png", new byte[8]);
        assertThatThrownBy(() -> service.upload(file, principal(), new MockHttpServletRequest()))
                .isInstanceOfSatisfying(BusinessException.class,
                        error -> assertThat(error.getErrorCode()).isEqualTo(ErrorCode.FILE_41301));
    }

    @Test void rejectsMetadataPathEscapeBeforeReadingDisk() {
        FileMetadataMapper mapper = mock(FileMetadataMapper.class);
        FileMetadataEntity entity = new FileMetadataEntity();
        entity.setId(9L);
        entity.setOwnerUserId(7L);
        entity.setStatus("ACTIVE");
        entity.setRelativePath("../../outside.pdf");
        when(mapper.selectById(9L)).thenReturn(entity);
        FileService service = service(mapper);
        assertThatThrownBy(() -> service.content(9L, false, principal(), new MockHttpServletRequest()))
                .isInstanceOfSatisfying(BusinessException.class,
                        error -> assertThat(error.getErrorCode()).isEqualTo(ErrorCode.FILE_40301));
    }

    private FileService service(FileMetadataMapper mapper) { return service(mapper, 5_242_880); }
    private FileService service(FileMetadataMapper mapper, long max) {
        Clock clock = Clock.fixed(Instant.parse("2026-09-15T01:00:00Z"), ZoneId.of("Asia/Shanghai"));
        AppProperties properties = new AppProperties(
                new AppProperties.Jwt("0123456789abcdef0123456789abcdef", 15, 7),
                new AppProperties.FileStorage(directory.toString(), max),
                new AppProperties.Security(List.of("http://localhost:5173")),
                new AppProperties.Demo(false, "", "", ""));
        return new FileService(mapper, mock(AuditService.class), new BusinessTime(clock), properties);
    }
    private DormitoryPrincipal principal() {
        return new DormitoryPrincipal(7L, "student", "Student", List.of("STUDENT"), List.of(), null, false, 1, Set.of());
    }
}
