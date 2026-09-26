package com.university.dormitory.module.dorm.entity;
import com.baomidou.mybatisplus.annotation.TableName;
import com.university.dormitory.common.persistence.SoftDeleteEntity;
@TableName("dorm_building")
public class BuildingEntity extends SoftDeleteEntity {
 private String code; private String name; private String campus; private Integer floorCount; private String managerPhone; private Boolean enabled;
 public String getCode(){return code;} public void setCode(String v){code=v;}
 public String getName(){return name;} public void setName(String v){name=v;}
 public String getCampus(){return campus;} public void setCampus(String v){campus=v;}
 public Integer getFloorCount(){return floorCount;} public void setFloorCount(Integer v){floorCount=v;}
 public String getManagerPhone(){return managerPhone;} public void setManagerPhone(String v){managerPhone=v;}
 public Boolean getEnabled(){return enabled;} public void setEnabled(Boolean v){enabled=v;}
}
