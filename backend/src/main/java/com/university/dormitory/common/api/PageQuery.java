package com.university.dormitory.common.api;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.AssertTrue;
import io.swagger.v3.oas.annotations.media.Schema;

public class PageQuery {
    @Min(value = 1, message = "页码必须从1开始")
    private long page = 1;

    @Min(value = 10, message = "每页数量只能为10、20、50或100")
    @Max(value = 100, message = "每页数量不能超过100")
    private long size = 10;

    public long getPage() {
        return page;
    }

    public void setPage(long page) {
        this.page = page;
    }

    public long getSize() {
        return size;
    }

    public void setSize(long size) {
        this.size = size;
    }

    @AssertTrue(message = "每页数量只能为10、20、50或100")
    @Schema(hidden = true)
    public boolean isPageSizeAllowed() {
        return size == 10 || size == 20 || size == 50 || size == 100;
    }
}
