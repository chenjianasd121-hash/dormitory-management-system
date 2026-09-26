package com.university.dormitory.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.university.dormitory.common.api.ApiResponse;
import com.university.dormitory.common.error.ErrorCode;
import com.university.dormitory.common.security.TraceContext;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;

@Component
public class SecurityErrorWriter {
    private final ObjectMapper objectMapper;
    private final TraceContext traceContext;

    public SecurityErrorWriter(ObjectMapper objectMapper, TraceContext traceContext) {
        this.objectMapper = objectMapper;
        this.traceContext = traceContext;
    }

    public void write(HttpServletResponse response, ErrorCode errorCode) throws IOException {
        response.setStatus(errorCode.status().value());
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        objectMapper.writeValue(response.getOutputStream(),
                ApiResponse.error(errorCode.name(), errorCode.message(), traceContext.traceId()));
    }
}
