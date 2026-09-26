package com.university.dormitory.module.dorm.dto;
import com.university.dormitory.common.api.PageQuery;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
public class DormQuery extends PageQuery {
 @Size(max=80) private String keyword; @Positive private Long buildingId; @Positive private Long roomId;
 @Pattern(regexp="AVAILABLE|OCCUPIED|DISABLED|ACTIVE|INACTIVE") private String status;
 public String getKeyword(){return keyword;} public void setKeyword(String v){keyword=v;}
 public Long getBuildingId(){return buildingId;} public void setBuildingId(Long v){buildingId=v;}
 public Long getRoomId(){return roomId;} public void setRoomId(Long v){roomId=v;}
 public String getStatus(){return status;} public void setStatus(String v){status=v;}
}
