package com.university.dormitory.module.auth.service;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.university.dormitory.common.error.BusinessException;
import com.university.dormitory.common.error.ErrorCode;
import java.time.Duration;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicInteger;
import org.springframework.stereotype.Component;

@Component
public class LoginRateLimiter {
    static final int MAX_FAILURES = 5;
    private final Cache<String, AtomicInteger> attempts = Caffeine.newBuilder()
            .maximumSize(10_000)
            .expireAfterWrite(Duration.ofMinutes(15))
            .build();

    public void check(String username, String ip) {
        if (count(accountKey(username)) >= MAX_FAILURES || count(ipKey(ip)) >= MAX_FAILURES) {
            throw new BusinessException(ErrorCode.AUTH_42901);
        }
    }

    public void failure(String username, String ip) {
        increment(accountKey(username));
        increment(ipKey(ip));
    }

    public void success(String username, String ip) {
        attempts.invalidate(accountKey(username));
        attempts.invalidate(ipKey(ip));
    }

    private int count(String key) {
        AtomicInteger value = attempts.getIfPresent(key);
        return value == null ? 0 : value.get();
    }

    private void increment(String key) {
        attempts.asMap().compute(key, (ignored, current) -> {
            AtomicInteger value = current == null ? new AtomicInteger() : current;
            value.incrementAndGet();
            return value;
        });
    }

    private String accountKey(String username) {
        return "account:" + username.trim().toLowerCase(Locale.ROOT);
    }

    private String ipKey(String ip) {
        return "ip:" + ip;
    }
}
