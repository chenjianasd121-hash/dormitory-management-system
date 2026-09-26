package com.university.dormitory.module.accommodation.dto;
import jakarta.validation.constraints.Positive;import jakarta.validation.constraints.Size;
public record ApproveAccommodationApplicationRequest(@Positive Long bedId,@Size(max=500)String remark){}
