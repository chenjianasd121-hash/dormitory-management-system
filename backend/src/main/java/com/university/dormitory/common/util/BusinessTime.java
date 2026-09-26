package com.university.dormitory.common.util;

import com.university.dormitory.config.CoreConfig;
import java.time.Clock;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import org.springframework.stereotype.Component;

@Component
public class BusinessTime {
    private final Clock clock;

    public BusinessTime(Clock clock) {
        this.clock = clock;
    }

    public LocalDateTime localNow() {
        return LocalDateTime.now(clock);
    }

    public OffsetDateTime offset(LocalDateTime value) {
        return value == null ? null : value.atZone(CoreConfig.BUSINESS_ZONE).toOffsetDateTime();
    }

    public OffsetDateTime offsetNow() {
        return OffsetDateTime.now(clock);
    }
}
