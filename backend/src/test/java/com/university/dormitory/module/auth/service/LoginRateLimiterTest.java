package com.university.dormitory.module.auth.service;

import static org.assertj.core.api.Assertions.*;

import com.university.dormitory.common.error.BusinessException;
import com.university.dormitory.common.error.ErrorCode;
import org.junit.jupiter.api.Test;

class LoginRateLimiterTest {
    @Test void limitsByNormalizedAccountAndResetsAfterSuccess() {
        LoginRateLimiter limiter = new LoginRateLimiter();
        for (int i = 0; i < LoginRateLimiter.MAX_FAILURES; i++) limiter.failure(" Student ", "10.0.0.1");
        assertThatThrownBy(() -> limiter.check("student", "10.0.0.2"))
                .isInstanceOfSatisfying(BusinessException.class,
                        exception -> assertThat(exception.getErrorCode()).isEqualTo(ErrorCode.AUTH_42901));
        limiter.success("student", "10.0.0.1");
        assertThatCode(() -> limiter.check("student", "10.0.0.2")).doesNotThrowAnyException();
    }

    @Test void limitsManyAccountsFromOneIp() {
        LoginRateLimiter limiter = new LoginRateLimiter();
        for (int i = 0; i < LoginRateLimiter.MAX_FAILURES; i++) limiter.failure("user" + i, "10.0.0.1");
        assertThatThrownBy(() -> limiter.check("new-user", "10.0.0.1")).isInstanceOf(BusinessException.class);
    }
}
