package com.university.dormitory.common.error;

import org.springframework.http.HttpStatus;

public enum ErrorCode {
    COMMON_40001(HttpStatus.BAD_REQUEST, "请求参数不合法"),
    AUTH_40101(HttpStatus.UNAUTHORIZED, "用户名或密码错误"),
    AUTH_40102(HttpStatus.UNAUTHORIZED, "访问令牌无效或过期"),
    AUTH_40103(HttpStatus.UNAUTHORIZED, "刷新令牌无效或过期"),
    AUTH_40104(HttpStatus.UNAUTHORIZED, "请先修改初始密码"),
    AUTH_40301(HttpStatus.FORBIDDEN, "权限不足"),
    AUTH_40302(HttpStatus.FORBIDDEN, "请先修改初始密码"),
    USER_40401(HttpStatus.NOT_FOUND, "用户不存在"),
    USER_40901(HttpStatus.CONFLICT, "用户账号或业务编号已存在"),
    DORM_40401(HttpStatus.NOT_FOUND, "宿舍资源不存在"),
    DORM_40901(HttpStatus.CONFLICT, "床位已被占用或数据已变化"),
    ACCOMMODATION_40401(HttpStatus.NOT_FOUND, "住宿申请不存在"),
    ACCOMMODATION_40901(HttpStatus.CONFLICT, "申请状态不允许当前操作"),
    REPAIR_40401(HttpStatus.NOT_FOUND, "报修单不存在"),
    REPAIR_40901(HttpStatus.CONFLICT, "报修单状态不允许当前操作"),
    VISITOR_40401(HttpStatus.NOT_FOUND, "访客申请不存在"),
    VISITOR_40901(HttpStatus.CONFLICT, "访客申请状态不允许当前操作"),
    ANNOUNCEMENT_40401(HttpStatus.NOT_FOUND, "公告不存在"),
    ANNOUNCEMENT_40901(HttpStatus.CONFLICT, "公告状态不允许当前操作"),
    FEE_40401(HttpStatus.NOT_FOUND, "账单不存在"),
    FEE_40402(HttpStatus.NOT_FOUND, "水电记录或告警不存在"),
    FEE_40901(HttpStatus.CONFLICT, "账单状态不允许当前操作"),
    FEE_40902(HttpStatus.CONFLICT, "水电告警状态不允许当前操作"),
    FILE_40401(HttpStatus.NOT_FOUND, "文件不存在"),
    FILE_40301(HttpStatus.FORBIDDEN, "无权访问该文件"),
    FILE_41301(HttpStatus.PAYLOAD_TOO_LARGE, "文件大小超过限制"),
    FILE_41501(HttpStatus.UNSUPPORTED_MEDIA_TYPE, "文件类型不受支持"),
    AUTH_42901(HttpStatus.TOO_MANY_REQUESTS, "登录尝试过于频繁，请稍后再试"),
    COMMON_40901(HttpStatus.CONFLICT, "数据状态已变化，请刷新后重试"),
    COMMON_50001(HttpStatus.INTERNAL_SERVER_ERROR, "系统内部错误");

    private final HttpStatus status;
    private final String message;

    ErrorCode(HttpStatus status, String message) {
        this.status = status;
        this.message = message;
    }

    public HttpStatus status() {
        return status;
    }

    public String message() {
        return message;
    }
}
