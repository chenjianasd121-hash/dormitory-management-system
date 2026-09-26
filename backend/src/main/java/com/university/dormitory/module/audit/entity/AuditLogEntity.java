package com.university.dormitory.module.audit.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;

@TableName("operation_audit_log")
public class AuditLogEntity {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long operatorUserId;
    private String operatorRoles;
    private String actionCode;
    private String resourceType;
    private String resourceId;
    private String result;
    private String summary;
    private String clientIp;
    private String traceId;
    private LocalDateTime createdAt;

    public Long getId() { return id; }
    public void setOperatorUserId(Long value) { operatorUserId = value; }
    public void setOperatorRoles(String value) { operatorRoles = value; }
    public void setActionCode(String value) { actionCode = value; }
    public void setResourceType(String value) { resourceType = value; }
    public void setResourceId(String value) { resourceId = value; }
    public void setResult(String value) { result = value; }
    public void setSummary(String value) { summary = value; }
    public void setClientIp(String value) { clientIp = value; }
    public void setTraceId(String value) { traceId = value; }
    public void setCreatedAt(LocalDateTime value) { createdAt = value; }
    public Long getOperatorUserId() { return operatorUserId; }
    public String getOperatorRoles() { return operatorRoles; }
    public String getActionCode() { return actionCode; }
    public String getResourceType() { return resourceType; }
    public String getResourceId() { return resourceId; }
    public String getResult() { return result; }
    public String getSummary() { return summary; }
    public String getClientIp() { return clientIp; }
    public String getTraceId() { return traceId; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
