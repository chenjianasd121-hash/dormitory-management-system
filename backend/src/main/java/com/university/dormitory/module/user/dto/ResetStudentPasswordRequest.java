package com.university.dormitory.module.user.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ResetStudentPasswordRequest(
    @NotBlank @Size(min = 10, max = 72) String initialPassword
) {}
