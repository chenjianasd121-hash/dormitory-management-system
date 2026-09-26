package com.university.dormitory.module.user.dto;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
public record UpdateOwnProfileRequest(@NotBlank @Pattern(regexp="^1\\d{10}$") String phone,
 @NotBlank @Size(max=100) String emergencyContact) {}
