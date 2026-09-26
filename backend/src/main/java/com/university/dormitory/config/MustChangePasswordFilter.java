package com.university.dormitory.config;

import com.university.dormitory.common.error.ErrorCode;
import com.university.dormitory.common.security.DormitoryPrincipal;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Set;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
public class MustChangePasswordFilter extends OncePerRequestFilter {
    private static final Set<String> ALLOWED = Set.of(
            "/api/v1/auth/me", "/api/v1/auth/change-password", "/api/v1/auth/logout"
    );
    private final SecurityErrorWriter errorWriter;

    public MustChangePasswordFilter(SecurityErrorWriter errorWriter) {
        this.errorWriter = errorWriter;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof DormitoryPrincipal principal
                && principal.mustChangePassword() && !ALLOWED.contains(request.getRequestURI())) {
            errorWriter.write(response, ErrorCode.AUTH_40302);
            return;
        }
        filterChain.doFilter(request, response);
    }
}
