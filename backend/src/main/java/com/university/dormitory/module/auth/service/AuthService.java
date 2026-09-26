package com.university.dormitory.module.auth.service;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.util.UUID;

import org.springframework.dao.DuplicateKeyException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.university.dormitory.common.error.BusinessException;
import com.university.dormitory.common.error.ErrorCode;
import com.university.dormitory.common.security.DormitoryPrincipal;
import com.university.dormitory.common.util.BusinessTime;
import com.university.dormitory.config.AppProperties;
import com.university.dormitory.config.CoreConfig;
import com.university.dormitory.module.audit.service.AuditService;
import com.university.dormitory.module.auth.dto.ChangePasswordRequest;
import com.university.dormitory.module.auth.dto.LoginRequest;
import com.university.dormitory.module.auth.entity.RefreshTokenEntity;
import com.university.dormitory.module.auth.mapper.RefreshTokenMapper;
import com.university.dormitory.module.auth.service.JwtTokenService.AccessToken;
import com.university.dormitory.module.auth.vo.AuthSessionVO;
import com.university.dormitory.module.auth.vo.CurrentUserVO;
import com.university.dormitory.module.user.entity.UserEntity;
import com.university.dormitory.module.user.mapper.SecurityUserRow;
import com.university.dormitory.module.user.mapper.UserMapper;
import com.university.dormitory.module.user.service.UserSecurityService;

import jakarta.servlet.http.HttpServletRequest;

@Service
public class AuthService {
    private final UserSecurityService userSecurityService;
    private final UserMapper userMapper;
    private final RefreshTokenMapper refreshTokenMapper;
    private final RefreshTokenCodec refreshTokenCodec;
    private final JwtTokenService jwtTokenService;
    private final PasswordEncoder passwordEncoder;
    private final AuditService auditService;
    private final BusinessTime time;
    private final AppProperties properties;

    public AuthService(UserSecurityService userSecurityService, UserMapper userMapper,
                       RefreshTokenMapper refreshTokenMapper, RefreshTokenCodec refreshTokenCodec,
                       JwtTokenService jwtTokenService, PasswordEncoder passwordEncoder,
                       AuditService auditService,
                       BusinessTime time, AppProperties properties) {
        this.userSecurityService = userSecurityService;
        this.userMapper = userMapper;
        this.refreshTokenMapper = refreshTokenMapper;
        this.refreshTokenCodec = refreshTokenCodec;
        this.jwtTokenService = jwtTokenService;
        this.passwordEncoder = passwordEncoder;
        this.auditService = auditService;
        this.time = time;
        this.properties = properties;
    }

    @Transactional(rollbackFor = Exception.class)
    public AuthResult login(LoginRequest request, HttpServletRequest servletRequest) {
        String username = request.username().trim();
        SecurityUserRow row = userSecurityService.findAuthenticationRow(username);
        if (row == null || !Boolean.TRUE.equals(row.getEnabled()) || Boolean.TRUE.equals(row.getDeleted())
                || !passwordEncoder.matches(request.password(), row.getPasswordHash())) {
            auditService.record(null, "AUTH_LOGIN_FAILURE", "AUTH", null, "FAILURE",
                    "账号或密码校验失败", servletRequest);
            throw new BusinessException(ErrorCode.AUTH_40101);
        }
        DormitoryPrincipal principal = userSecurityService.assemble(row);
        AuthResult result = issueSession(principal, UUID.randomUUID().toString(), servletRequest);
        auditService.record(principal, "AUTH_LOGIN_SUCCESS", "AUTH", String.valueOf(principal.userId()),
                "SUCCESS", "登录成功", servletRequest);
        return result;
    }

    @Transactional(rollbackFor = Exception.class)
    public AuthResult refresh(String rawToken, HttpServletRequest request) {
        if (rawToken == null || rawToken.isBlank()) {
            auditService.record(null, "AUTH_REFRESH_FAILURE", "AUTH", null, "FAILURE",
                    "刷新Cookie缺失", request);
            throw new BusinessException(ErrorCode.AUTH_40103);
        }
        RefreshTokenEntity existing = refreshTokenMapper.selectByHashForUpdate(refreshTokenCodec.hash(rawToken));
        if (existing == null) {
            auditService.record(null, "AUTH_REFRESH_FAILURE", "AUTH", null, "FAILURE",
                    "刷新令牌摘要不存在", request);
            throw new BusinessException(ErrorCode.AUTH_40103);
        }
        LocalDateTime now = time.localNow();
        if (existing.getRevokedAt() != null) {
            if (existing.getReplacedByTokenId() != null) {
                existing.setReplayedAt(now);
                refreshTokenMapper.updateById(existing);
                refreshTokenMapper.revokeFamily(existing.getFamilyId(), now);
                auditService.record(null, "AUTH_REFRESH_REPLAY", "REFRESH_TOKEN",
                        String.valueOf(existing.getId()), "DENIED", "检测到刷新令牌重放并撤销令牌族", request);
            }
            throw new BusinessException(ErrorCode.AUTH_40103);
        }
        if (!existing.getExpiresAt().isAfter(now)) {
            existing.setRevokedAt(now);
            refreshTokenMapper.updateById(existing);
            throw new BusinessException(ErrorCode.AUTH_40103);
        }
        DormitoryPrincipal principal;
        try {
            principal = userSecurityService.loadActivePrincipal(existing.getUserId());
        } catch (BusinessException exception) {
            refreshTokenMapper.revokeFamily(existing.getFamilyId(), now);
            throw new BusinessException(ErrorCode.AUTH_40103);
        }
        if (existing.getSecurityVersion() != principal.securityVersion()) {
            refreshTokenMapper.revokeFamily(existing.getFamilyId(), now);
            auditService.record(principal, "AUTH_REFRESH_VERSION_MISMATCH", "REFRESH_TOKEN",
                    String.valueOf(existing.getId()), "DENIED", "用户安全版本变化，令牌族已撤销", request);
            throw new BusinessException(ErrorCode.AUTH_40103);
        }
        AuthResult result = issueSession(principal, existing.getFamilyId(), request);
        existing.setRevokedAt(now);
        existing.setReplacedByTokenId(result.refreshTokenId());
        if (refreshTokenMapper.updateById(existing) != 1) {
            throw new BusinessException(ErrorCode.COMMON_40901);
        }
        auditService.record(principal, "AUTH_REFRESH_SUCCESS", "REFRESH_TOKEN",
                String.valueOf(existing.getId()), "SUCCESS", "刷新令牌已轮换", request);
        return result;
    }

    @Transactional(rollbackFor = Exception.class)
    public void logout(String rawToken, DormitoryPrincipal principal, HttpServletRequest request) {
        if (rawToken != null && !rawToken.isBlank()) {
            RefreshTokenEntity token = refreshTokenMapper.selectByHashForUpdate(refreshTokenCodec.hash(rawToken));
            if (token != null && token.getRevokedAt() == null) {
                token.setRevokedAt(time.localNow());
                refreshTokenMapper.updateById(token);
            }
        }
        auditService.record(principal, "AUTH_LOGOUT", "AUTH",
                principal == null ? null : String.valueOf(principal.userId()), "SUCCESS", "退出登录", request);
    }

    @Transactional(rollbackFor = Exception.class)
    public void changePassword(DormitoryPrincipal principal, ChangePasswordRequest request,
                               HttpServletRequest servletRequest) {
        UserEntity user = userMapper.selectById(principal.userId());
        if (user == null || !passwordEncoder.matches(request.currentPassword(), user.getPasswordHash())) {
            throw new BusinessException(ErrorCode.AUTH_40101);
        }
        if (passwordEncoder.matches(request.newPassword(), user.getPasswordHash())) {
            throw new BusinessException(ErrorCode.COMMON_40001, "新密码不能与当前密码相同");
        }
        user.setPasswordHash(passwordEncoder.encode(request.newPassword()));
        user.setMustChangePassword(false);
        user.setSecurityVersion(user.getSecurityVersion() + 1);
        if (userMapper.updateById(user) != 1) {
            throw new BusinessException(ErrorCode.COMMON_40901);
        }
        refreshTokenMapper.revokeAllForUser(principal.userId(), time.localNow());
        auditService.record(principal, "AUTH_PASSWORD_CHANGED", "USER", String.valueOf(principal.userId()),
                "SUCCESS", "用户修改密码并撤销全部刷新令牌", servletRequest);
    }

    private AuthResult issueSession(DormitoryPrincipal principal, String familyId, HttpServletRequest request) {
        AccessToken access = jwtTokenService.issue(principal);
        String rawRefreshToken = refreshTokenCodec.generate();
        RefreshTokenEntity token = new RefreshTokenEntity();
        token.setUserId(principal.userId());
        token.setTokenHash(refreshTokenCodec.hash(rawRefreshToken));
        token.setFamilyId(familyId);
        token.setSecurityVersion(principal.securityVersion());
        token.setExpiresAt(time.localNow().plusDays(properties.jwt().refreshTokenDays()));
        token.setCreatedAt(time.localNow());
        token.setCreatedIp(AuditService.clientIp(request));
        token.setUserAgent(truncate(request.getHeader("User-Agent"), 300));
        try {
            refreshTokenMapper.insert(token);
        } catch (DuplicateKeyException exception) {
            throw new IllegalStateException("refresh token collision", exception);
        }
        OffsetDateTime expiresAt = OffsetDateTime.ofInstant(access.expiresAt(), CoreConfig.BUSINESS_ZONE);
        AuthSessionVO session = new AuthSessionVO(access.value(), expiresAt, CurrentUserVO.from(principal));
        return new AuthResult(session, rawRefreshToken, token.getId());
    }

    private String truncate(String value, int max) {
        if (value == null) return null;
        return value.length() <= max ? value : value.substring(0, max);
    }

    public record AuthResult(AuthSessionVO session, String refreshToken, Long refreshTokenId) {}
}
