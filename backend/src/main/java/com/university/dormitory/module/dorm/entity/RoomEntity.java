package com.university.dormitory.module.dorm.entity;
import com.baomidou.mybatisplus.annotation.TableName;
import com.university.dormitory.common.persistence.SoftDeleteEntity;
@TableName("dorm_room")
public class RoomEntity extends SoftDeleteEntity {
 private Long buildingId; private String roomNo; private Integer floorNo; private String roomType; private Integer capacity; private String facilities; private Boolean enabled;
 public Long getBuildingId(){return buildingId;} public void setBuildingId(Long v){buildingId=v;}
 public String getRoomNo(){return roomNo;} public void setRoomNo(String v){roomNo=v;}
 public Integer getFloorNo(){return floorNo;} public void setFloorNo(Integer v){floorNo=v;}
 public String getRoomType(){return roomType;} public void setRoomType(String v){roomType=v;}
 public Integer getCapacity(){return capacity;} public void setCapacity(Integer v){capacity=v;}
 public String getFacilities(){return facilities;} public void setFacilities(String v){facilities=v;}
 public Boolean getEnabled(){return enabled;} public void setEnabled(Boolean v){enabled=v;}
}
