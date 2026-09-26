package com.university.dormitory.common.api;

public record IdVO(String id) {
    public static IdVO of(Long id) {
        return new IdVO(String.valueOf(id));
    }
}
