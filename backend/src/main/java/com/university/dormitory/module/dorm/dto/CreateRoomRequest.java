package com.university.dormitory.module.dorm.dto;
import jakarta.validation.constraints.Max; import jakarta.validation.constraints.Min; import jakarta.validation.constraints.NotBlank; import jakarta.validation.constraints.NotNull; import jakarta.validation.constraints.Positive; import jakarta.validation.constraints.Size;
public record CreateRoomRequest(@NotNull @Positive Long buildingId,@NotBlank @Size(max=32) String roomNo,@Min(1) @Max(100) int floorNo,@NotBlank @Size(max=40) String roomType,@Min(1) @Max(20) int capacity,@Size(max=500) String facilities){}
