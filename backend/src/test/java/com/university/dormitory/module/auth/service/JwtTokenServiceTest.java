package com.university.dormitory.module.auth.service;

import static org.assertj.core.api.Assertions.*;

import com.university.dormitory.common.security.DormitoryPrincipal;
import com.university.dormitory.config.AppProperties;
import java.time.*;
import java.util.*;
import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jwt.JwtException;

class JwtTokenServiceTest {
    private static final String SECRET = "0123456789abcdef0123456789abcdef";
    private static final Instant NOW = Instant.parse("2026-09-15T01:00:00Z");

    @Test void emitsOnlyRequiredClaimsAndHonorsFixedClock() {
        JwtTokenService service = service(SECRET, Clock.fixed(NOW, ZoneOffset.UTC));
        DormitoryPrincipal principal = new DormitoryPrincipal(7L, "student", "Student",
                List.of("STUDENT"), List.of("repair:order:view"), null, false, 3, Set.of());
        JwtTokenService.AccessToken token = service.issue(principal);
        var jwt = service.decode(token.value());
        assertThat(jwt.getSubject()).isEqualTo("7");
        assertThat(jwt.getClaimAsString("sv")).isEqualTo("3");
        assertThat(jwt.getClaims().keySet()).containsExactlyInAnyOrder("sub", "jti", "iat", "exp", "sv");
        assertThat(token.expiresAt()).isEqualTo(NOW.plus(Duration.ofMinutes(15)));
    }

    @Test void rejectsExpiredAndWrongSignature() {
        JwtTokenService issuer = service(SECRET, Clock.fixed(NOW, ZoneOffset.UTC));
        DormitoryPrincipal principal = new DormitoryPrincipal(7L, "u", "U", List.of(), List.of(), null, false, 1, Set.of());
        String token = issuer.issue(principal).value();
        JwtTokenService expired = service(SECRET, Clock.fixed(NOW.plus(Duration.ofMinutes(16)), ZoneOffset.UTC));
        JwtTokenService wrongKey = service("abcdef0123456789abcdef0123456789", Clock.fixed(NOW, ZoneOffset.UTC));
        assertThatThrownBy(() -> expired.decode(token)).isInstanceOf(JwtException.class);
        assertThatThrownBy(() -> wrongKey.decode(token)).isInstanceOf(JwtException.class);
    }

    private JwtTokenService service(String secret, Clock clock) {
        AppProperties properties = new AppProperties(new AppProperties.Jwt(secret, 15, 7),
                new AppProperties.FileStorage("target/files", 5_242_880),
                new AppProperties.Security(List.of("http://localhost:5173")),
                new AppProperties.Demo(false, "", "", ""));
        return new JwtTokenService(properties, clock);
    }
}
