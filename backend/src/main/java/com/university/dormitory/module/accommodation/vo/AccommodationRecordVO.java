package com.university.dormitory.module.accommodation.vo;
import java.time.LocalDate;import java.util.List;
public record AccommodationRecordVO(String id,String studentId,String studentNo,String studentName,String bedId,String buildingId,String campus,String buildingName,String roomNo,String bedNo,String roomType,String status,LocalDate checkInDate,LocalDate checkOutDate,String managerName,String managerPhone,List<String> roommates,int version){}
