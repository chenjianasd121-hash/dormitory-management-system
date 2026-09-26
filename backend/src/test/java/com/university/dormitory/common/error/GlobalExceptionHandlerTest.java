package com.university.dormitory.common.error;

import static org.assertj.core.api.Assertions.assertThat;

import com.university.dormitory.common.security.TraceContext;
import org.junit.jupiter.api.Test;
import org.slf4j.MDC;

class GlobalExceptionHandlerTest {
    @Test void preservesHttpStatusBusinessCodeAndTraceId() {
        MDC.put(TraceContext.MDC_KEY, "trace-test-01");
        try {
            var response = new GlobalExceptionHandler(new TraceContext())
                    .handleBusiness(new BusinessException(ErrorCode.FILE_41301));
            assertThat(response.getStatusCode().value()).isEqualTo(413);
            assertThat(response.getBody()).isNotNull();
            assertThat(response.getBody().code()).isEqualTo("FILE_41301");
            assertThat(response.getBody().traceId()).isEqualTo("trace-test-01");
        } finally {
            MDC.clear();
        }
    }
}
