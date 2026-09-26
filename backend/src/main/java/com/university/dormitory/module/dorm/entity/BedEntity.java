package com.university.dormitory.module.dorm.entity;
import com.baomidou.mybatisplus.annotation.TableName;
import com.university.dormitory.common.persistence.SoftDeleteEntity;
@TableName("dorm_bed")
public class BedEntity extends SoftDeleteEntity {
 private Long roomId; private String bedNo; private String status;
 public Long getRoomId(){return roomId;} public void setRoomId(Long v){roomId=v;}
 public String getBedNo(){return bedNo;} public void setBedNo(String v){bedNo=v;}
 public String getStatus(){return status;} public void setStatus(String v){status=v;}
}
