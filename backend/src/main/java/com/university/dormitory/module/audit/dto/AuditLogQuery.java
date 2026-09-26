package com.university.dormitory.module.audit.dto;

import com.university.dormitory.common.api.PageQuery;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class AuditLogQuery extends PageQuery {
    @Size(max = 100)
    private String actionCode;
    @Pattern(regexp = "SUCCESS|FAILURE|DENIED")
    private String result;
    @Size(max = 100)
    private String keyword;

    public String getActionCode() { return actionCode; }
    public void setActionCode(String actionCode) { this.actionCode = actionCode; }
    public String getResult() { return result; }
    public void setResult(String result) { this.result = result; }
    public String getKeyword() { return keyword; }
    public void setKeyword(String keyword) { this.keyword = keyword; }
}
