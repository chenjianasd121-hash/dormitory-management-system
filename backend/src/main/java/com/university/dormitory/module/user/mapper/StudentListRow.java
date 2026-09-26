package com.university.dormitory.module.user.mapper;
public class StudentListRow {
    private Long id; private String studentNo; private String name; private String college;
    private String majorClass; private String room; private String phone; private String emergencyContact; private Boolean enabled; private Integer version;
    public Long getId(){return id;} public void setId(Long v){id=v;}
    public String getStudentNo(){return studentNo;} public void setStudentNo(String v){studentNo=v;}
    public String getName(){return name;} public void setName(String v){name=v;}
    public String getCollege(){return college;} public void setCollege(String v){college=v;}
    public String getMajorClass(){return majorClass;} public void setMajorClass(String v){majorClass=v;}
    public String getRoom(){return room;} public void setRoom(String v){room=v;}
    public String getPhone(){return phone;} public void setPhone(String v){phone=v;}
    public String getEmergencyContact(){return emergencyContact;} public void setEmergencyContact(String v){emergencyContact=v;}
    public Boolean getEnabled(){return enabled;} public void setEnabled(Boolean v){enabled=v;}
    public Integer getVersion(){return version;} public void setVersion(Integer v){version=v;}
}
