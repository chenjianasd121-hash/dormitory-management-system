package com.university.dormitory.module.accommodation.vo;
import java.time.LocalDate;import java.time.OffsetDateTime;
public record AccommodationApplicationVO(String id,String requestNo,String studentId,String studentNo,String studentName,String applicationType,String desiredCampus,String desiredBuildingId,String desiredBuildingName,String desiredRoomType,LocalDate plannedDate,String reason,String status,String assignedBedId,String assignedLocation,String decisionReason,OffsetDateTime submittedAt,OffsetDateTime decidedAt,int version){}
