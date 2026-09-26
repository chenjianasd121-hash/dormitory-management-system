package com.university.dormitory.common.security;

import org.slf4j.MDC;
import org.springframework.stereotype.Component;

@Component
public class TraceContext {
    public static final String MDC_KEY = "traceId";

    public String traceId() {
        String value = MDC.get(MDC_KEY);
        return value == null ? "unavailable" : value;
    }
}
