package com.university.dormitory.module.auth.vo;

import java.time.OffsetDateTime;

public record AuthSessionVO(String accessToken, OffsetDateTime expiresAt, CurrentUserVO currentUser) {}
