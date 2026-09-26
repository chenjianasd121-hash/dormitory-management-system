package com.university.dormitory.module.accommodation.entity;
import com.baomidou.mybatisplus.annotation.TableName; import com.university.dormitory.common.persistence.BaseEntity; import java.time.LocalDate;
@TableName("accommodation_record") public class AccommodationRecordEntity extends BaseEntity {
 private Long studentUserId;private Long bedId;private String status;private Integer activeFlag;private LocalDate checkInDate;private LocalDate checkOutDate;private String endReason;
 public Long getStudentUserId(){return studentUserId;}public void setStudentUserId(Long v){studentUserId=v;}public Long getBedId(){return bedId;}public void setBedId(Long v){bedId=v;}public String getStatus(){return status;}public void setStatus(String v){status=v;}public Integer getActiveFlag(){return activeFlag;}public void setActiveFlag(Integer v){activeFlag=v;}public LocalDate getCheckInDate(){return checkInDate;}public void setCheckInDate(LocalDate v){checkInDate=v;}public LocalDate getCheckOutDate(){return checkOutDate;}public void setCheckOutDate(LocalDate v){checkOutDate=v;}public String getEndReason(){return endReason;}public void setEndReason(String v){endReason=v;}
}
