package com.university.dormitory.config;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.List;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties(prefix = "app")
public record AppProperties(
        @Valid Jwt jwt,
        @Valid FileStorage file,
        @Valid Security security,
        Demo demo
) {
    public record Jwt(
            @NotBlank @Size(min = 32, message = "DMS_JWT_SECRET至少需要32个字符") String secret,
            @Min(1) long accessTokenMinutes,
            @Min(1) long refreshTokenDays
    ) {}

    public record FileStorage(
            @NotBlank String storagePath,
            @Min(1) long maxFileBytes
    ) {}

    public record Security(List<String> allowedOrigins) {}

    public record Demo(boolean enabled, String adminPassword, String managerPassword, String studentPassword) {}
}
