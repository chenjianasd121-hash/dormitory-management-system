package com.university.dormitory.module.accommodation.dto;
import com.university.dormitory.module.accommodation.enums.AccommodationApplicationType;import jakarta.validation.constraints.*;import java.time.LocalDate;
public record CreateAccommodationApplicationRequest(@NotBlank @Size(max=64)String clientRequestId,@NotNull AccommodationApplicationType applicationType,@Size(max=80)String desiredCampus,@Positive Long desiredBuildingId,@Size(max=40)String desiredRoomType,@NotNull @FutureOrPresent LocalDate plannedDate,@Size(max=1000)String reason){}
