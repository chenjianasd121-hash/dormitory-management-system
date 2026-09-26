package com.university.dormitory.module.auth.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record LoginRequest(
        @NotBlank @Size(max = 64) @Schema(example = "admin") String username,
        @NotBlank @Size(max = 100) @Schema(format = "password") String password
) {}
