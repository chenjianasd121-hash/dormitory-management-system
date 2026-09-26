package com.university.dormitory.module.audit.service;

import com.university.dormitory.common.security.DormitoryPrincipal;
import com.university.dormitory.common.security.TraceContext;
import com.university.dormitory.common.util.BusinessTime;
import com.university.dormitory.module.audit.entity.AuditLogEntity;
import com.university.dormitory.module.audit.mapper.AuditLogMapper;
import jakarta.servlet.http.HttpServletRequest;
import java.util.regex.Pattern;
import org.springframework.stereotype.Service;

@Service
public class AuditService {
    private static final Pattern CONTROL = Pattern.compile("[\\r\\n\\t]");
    private final AuditLogMapper mapper;
    private final TraceContext traceContext;
    private final BusinessTime time;

    public AuditService(AuditLogMapper mapper, TraceContext traceContext, BusinessTime time) {
        this.mapper = mapper;
        this.traceContext = traceContext;
        this.time = time;
    }

    public void record(DormitoryPrincipal operator, String action, String resourceType,
                       String resourceId, String result, String summary, HttpServletRequest request) {
        AuditLogEntity entity = new AuditLogEntity();
        entity.setOperatorUserId(operator == null ? null : operator.userId());
        entity.setOperatorRoles(operator == null ? null : String.join(",", operator.roles()));
        entity.setActionCode(action);
        entity.setResourceType(resourceType);
        entity.setResourceId(resourceId);
        entity.setResult(result);
        entity.setSummary(sanitize(summary));
        entity.setClientIp(clientIp(request));
        entity.setTraceId(traceContext.traceId());
        entity.setCreatedAt(time.localNow());
        if (mapper.insert(entity) != 1) {
            throw new IllegalStateException("audit insert failed");
        }
    }

    private String sanitize(String value) {
        if (value == null) return null;
        String clean = CONTROL.matcher(value).replaceAll(" ");
        return clean.length() <= 500 ? clean : clean.substring(0, 500);
    }

    public static String clientIp(HttpServletRequest request) {
        String forwarded = request.getHeader("X-Forwarded-For");
        if (forwarded != null && !forwarded.isBlank()) {
            return forwarded.split(",", 2)[0].trim();
        }
        return request.getRemoteAddr();
    }
}
