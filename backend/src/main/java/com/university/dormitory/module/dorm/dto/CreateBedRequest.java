package com.university.dormitory.module.dorm.dto;
import jakarta.validation.constraints.NotBlank; import jakarta.validation.constraints.NotNull; import jakarta.validation.constraints.Positive; import jakarta.validation.constraints.Size;
public record CreateBedRequest(@NotNull @Positive Long roomId,@NotBlank @Size(max=32) String bedNo){}
