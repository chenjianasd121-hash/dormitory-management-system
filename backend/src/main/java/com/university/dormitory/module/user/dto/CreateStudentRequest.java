package com.university.dormitory.module.user.dto;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
public record CreateStudentRequest(
 @NotBlank @Size(max=32) String studentNo,
 @NotBlank @Size(max=80) String displayName,
 @NotBlank @Size(max=120) String college,
 @NotBlank @Size(max=120) String majorClass,
 @Pattern(regexp="^1\\d{10}$") String phone,
 @NotBlank @Size(min=10,max=72) String initialPassword) {}
