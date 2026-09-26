package com.university.dormitory.module.dorm.dto;
import jakarta.validation.constraints.Max; import jakarta.validation.constraints.Min; import jakarta.validation.constraints.NotBlank; import jakarta.validation.constraints.Size;
public record CreateBuildingRequest(@NotBlank @Size(max=32) String code,@NotBlank @Size(max=80) String name,@NotBlank @Size(max=80) String campus,@Min(1) @Max(100) int floorCount,@Size(max=32) String managerPhone){}
