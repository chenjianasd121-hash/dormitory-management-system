package com.university.dormitory.common.api;

import java.time.OffsetDateTime;
import java.time.ZoneId;

public record ApiResponse<T>(
        String code,
        String message,
        T data,
        OffsetDateTime timestamp,
        String traceId
) {
    private static final ZoneId BUSINESS_ZONE = ZoneId.of("Asia/Shanghai");

    public static <T> ApiResponse<T> success(T data, String traceId) {
        return new ApiResponse<>("SUCCESS", "操作成功", data, OffsetDateTime.now(BUSINESS_ZONE), traceId);
    }

    public static <T> ApiResponse<T> error(String code, String message, String traceId) {
        return new ApiResponse<>(code, message, null, OffsetDateTime.now(BUSINESS_ZONE), traceId);
    }
}
