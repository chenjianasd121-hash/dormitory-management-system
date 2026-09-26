package com.university.dormitory.module.user.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.university.dormitory.common.persistence.SoftDeleteEntity;

@TableName("dorm_manager_profile")
public class ManagerProfileEntity extends SoftDeleteEntity {
    private Long userId;
    private String jobNo;
    private String shiftName;
    public Long getUserId() { return userId; }
    public void setUserId(Long value) { userId = value; }
    public String getJobNo() { return jobNo; }
    public void setJobNo(String value) { jobNo = value; }
    public String getShiftName() { return shiftName; }
    public void setShiftName(String value) { shiftName = value; }
}
