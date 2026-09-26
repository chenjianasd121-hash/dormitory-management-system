package com.university.dormitory.module.auth.controller;

import com.university.dormitory.common.api.ApiResponse;
import com.university.dormitory.common.security.DormitoryPrincipal;
import com.university.dormitory.common.security.TraceContext;
import com.university.dormitory.config.AppProperties;
import com.university.dormitory.module.auth.dto.ChangePasswordRequest;
import com.university.dormitory.module.auth.dto.LoginRequest;
import com.university.dormitory.module.auth.service.AuthService;
import com.university.dormitory.module.auth.service.AuthService.AuthResult;
import com.university.dormitory.module.auth.vo.AuthSessionVO;
import com.university.dormitory.module.auth.vo.CurrentUserVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import java.time.Duration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
@Tag(name = "认证")
public class AuthController {
    public static final String REFRESH_COOKIE = "dms_refresh_token";
    private final AuthService authService;
    private final TraceContext traceContext;
    private final AppProperties properties;

    public AuthController(AuthService authService, TraceContext traceContext, AppProperties properties) {
        this.authService = authService;
        this.traceContext = traceContext;
        this.properties = properties;
    }

    @PostMapping("/login")
    @Operation(summary = "账号密码登录")
    public ApiResponse<AuthSessionVO> login(@Valid @RequestBody LoginRequest body,
                                            HttpServletRequest request, HttpServletResponse response) {
        AuthResult result = authService.login(body, request);
        writeRefreshCookie(response, request, result.refreshToken());
        return ApiResponse.success(result.session(), traceContext.traceId());
    }

    @PostMapping("/refresh")
    @Operation(summary = "轮换刷新令牌并恢复会话")
    public ApiResponse<AuthSessionVO> refresh(HttpServletRequest request, HttpServletResponse response) {
        AuthResult result = authService.refresh(cookie(request, REFRESH_COOKIE), request);
        writeRefreshCookie(response, request, result.refreshToken());
        return ApiResponse.success(result.session(), traceContext.traceId());
    }

    @PostMapping("/logout")
    @Operation(summary = "撤销刷新令牌并退出")
    public ApiResponse<Void> logout(@AuthenticationPrincipal DormitoryPrincipal principal,
                                    HttpServletRequest request, HttpServletResponse response) {
        authService.logout(cookie(request, REFRESH_COOKIE), principal, request);
        clearRefreshCookie(response, request);
        return ApiResponse.success(null, traceContext.traceId());
    }

    @GetMapping("/me")
    @Operation(summary = "获取当前用户")
    public ApiResponse<CurrentUserVO> me(@AuthenticationPrincipal DormitoryPrincipal principal) {
        return ApiResponse.success(CurrentUserVO.from(principal), traceContext.traceId());
    }

    @PostMapping("/change-password")
    @Operation(summary = "修改密码并撤销已有刷新令牌")
    public ApiResponse<Void> changePassword(@AuthenticationPrincipal DormitoryPrincipal principal,
                                            @Valid @RequestBody ChangePasswordRequest body,
                                            HttpServletRequest request, HttpServletResponse response) {
        authService.changePassword(principal, body, request);
        clearRefreshCookie(response, request);
        return ApiResponse.success(null, traceContext.traceId());
    }

    private void writeRefreshCookie(HttpServletResponse response, HttpServletRequest request, String value) {
        response.addHeader(HttpHeaders.SET_COOKIE, cookieBuilder(value, request)
                .maxAge(Duration.ofDays(properties.jwt().refreshTokenDays())).build().toString());
    }

    private void clearRefreshCookie(HttpServletResponse response, HttpServletRequest request) {
        response.addHeader(HttpHeaders.SET_COOKIE, cookieBuilder("", request).maxAge(Duration.ZERO).build().toString());
    }

    private ResponseCookie.ResponseCookieBuilder cookieBuilder(String value, HttpServletRequest request) {
        return ResponseCookie.from(REFRESH_COOKIE, value).httpOnly(true).secure(request.isSecure())
                .sameSite("Lax").path("/api/v1/auth");
    }

    private String cookie(HttpServletRequest request, String name) {
        Cookie[] cookies = request.getCookies();
        if (cookies == null) return null;
        for (Cookie candidate : cookies) {
            if (name.equals(candidate.getName())) return candidate.getValue();
        }
        return null;
    }
}
