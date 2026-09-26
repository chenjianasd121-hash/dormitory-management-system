package com.university.dormitory.module.user.dto;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
public record CreateManagerRequest(
 @NotBlank @Size(max=32) String jobNo,
 @NotBlank @Size(max=64) String username,
 @NotBlank @Size(max=80) String displayName,
 @NotBlank @Size(max=40) String shiftName,
 @Pattern(regexp="^1\\d{10}$") String phone,
 @NotBlank @Size(min=10,max=72) String initialPassword) {}
