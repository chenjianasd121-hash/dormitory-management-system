package com.university.dormitory.module.accommodation.dto;
import jakarta.validation.constraints.NotBlank;import jakarta.validation.constraints.Size;
public record WithdrawAccommodationApplicationRequest(@NotBlank @Size(max=500)String reason){}
