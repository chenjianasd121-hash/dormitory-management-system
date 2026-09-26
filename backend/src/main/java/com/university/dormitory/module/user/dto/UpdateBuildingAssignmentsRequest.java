package com.university.dormitory.module.user.dto;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.util.List;
public record UpdateBuildingAssignmentsRequest(@NotEmpty @Size(max=50) List<@Positive Long> buildingIds) {}
