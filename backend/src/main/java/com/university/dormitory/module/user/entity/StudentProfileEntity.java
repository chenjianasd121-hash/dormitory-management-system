package com.university.dormitory.module.user.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.university.dormitory.common.persistence.SoftDeleteEntity;

@TableName("student_profile")
public class StudentProfileEntity extends SoftDeleteEntity {
    private Long userId;
    private String studentNo;
    private String college;
    private String majorClass;
    private String gender;
    public Long getUserId() { return userId; }
    public void setUserId(Long value) { userId = value; }
    public String getStudentNo() { return studentNo; }
    public void setStudentNo(String value) { studentNo = value; }
    public String getCollege() { return college; }
    public void setCollege(String value) { college = value; }
    public String getMajorClass() { return majorClass; }
    public void setMajorClass(String value) { majorClass = value; }
    public String getGender() { return gender; }
    public void setGender(String value) { gender = value; }
}
