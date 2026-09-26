package com.university.dormitory.config;

import com.university.dormitory.common.error.BusinessException;
import com.university.dormitory.common.security.DormitoryPrincipal;
import com.university.dormitory.module.auth.service.JwtTokenService;
import com.university.dormitory.module.user.service.UserSecurityService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {
    private static final String PREFIX = "Bearer ";
    private final JwtTokenService jwtTokenService;
    private final UserSecurityService userSecurityService;

    public JwtAuthenticationFilter(JwtTokenService jwtTokenService, UserSecurityService userSecurityService) {
        this.jwtTokenService = jwtTokenService;
        this.userSecurityService = userSecurityService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        String authorization = request.getHeader("Authorization");
        if (authorization != null && authorization.startsWith(PREFIX)
                && SecurityContextHolder.getContext().getAuthentication() == null) {
            try {
                Jwt jwt = jwtTokenService.decode(authorization.substring(PREFIX.length()));
                Long userId = Long.valueOf(jwt.getSubject());
                Number version = jwt.getClaim("sv");
                DormitoryPrincipal principal = userSecurityService.loadActivePrincipal(userId);
                if (version != null && version.intValue() == principal.securityVersion()) {
                    SecurityContextHolder.getContext().setAuthentication(
                            new UsernamePasswordAuthenticationToken(principal, null, principal.authorities()));
                }
            } catch (JwtException | BusinessException | IllegalArgumentException exception) {
                SecurityContextHolder.clearContext();
            }
        }
        filterChain.doFilter(request, response);
    }
}
