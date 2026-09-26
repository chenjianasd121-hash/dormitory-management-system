package com.university.dormitory.module.auth.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ChangePasswordRequest(
        @NotBlank @Size(max = 100) @Schema(format = "password") String currentPassword,
        @NotBlank @Size(min = 10, max = 72) @Schema(format = "password") String newPassword
) {}
