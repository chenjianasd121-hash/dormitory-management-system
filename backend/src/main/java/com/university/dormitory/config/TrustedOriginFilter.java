package com.university.dormitory.config;

import com.university.dormitory.common.error.ErrorCode;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
@Order(Ordered.HIGHEST_PRECEDENCE + 10)
public class TrustedOriginFilter extends OncePerRequestFilter {
    private final List<String> allowedOrigins;
    private final SecurityErrorWriter errorWriter;

    public TrustedOriginFilter(AppProperties properties, SecurityErrorWriter errorWriter) {
        this.allowedOrigins = List.copyOf(properties.security().allowedOrigins());
        this.errorWriter = errorWriter;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        if (!"POST".equals(request.getMethod())) return true;
        String uri = request.getRequestURI();
        return !(uri.equals("/api/v1/auth/refresh") || uri.equals("/api/v1/auth/logout"));
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        String origin = request.getHeader("Origin");
        String referer = request.getHeader("Referer");
        boolean trusted = allowedOrigins.stream().anyMatch(allowed -> allowed.equals(origin)
                || (referer != null && (referer.equals(allowed) || referer.startsWith(allowed + "/"))));
        if (!trusted) {
            errorWriter.write(response, ErrorCode.AUTH_40301);
            return;
        }
        filterChain.doFilter(request, response);
    }
}
