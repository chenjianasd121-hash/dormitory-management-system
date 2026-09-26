package com.university.dormitory.module.user.dto;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
public record UpdateUserRequest(@NotBlank @Size(max=80) String displayName,
 @Pattern(regexp="^1\\d{10}$") String phone, boolean enabled, int version) {}
