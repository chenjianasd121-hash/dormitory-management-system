package com.university.dormitory.common.api;

import com.baomidou.mybatisplus.core.metadata.IPage;
import java.util.List;

public record PageResponse<T>(List<T> records, long page, long size, long total, long pages) {

    public static <S, T> PageResponse<T> from(IPage<S> source, List<T> records) {
        return new PageResponse<>(records, source.getCurrent(), source.getSize(), source.getTotal(), source.getPages());
    }
}
