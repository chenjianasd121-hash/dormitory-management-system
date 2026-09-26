package com.university.dormitory.module.user.mapper;
public class ManagerListRow {
    private Long id; private String jobNo; private String name; private String buildings;
    private String shiftName; private String phone; private Boolean enabled; private Integer version;
    public Long getId(){return id;} public void setId(Long v){id=v;}
    public String getJobNo(){return jobNo;} public void setJobNo(String v){jobNo=v;}
    public String getName(){return name;} public void setName(String v){name=v;}
    public String getBuildings(){return buildings;} public void setBuildings(String v){buildings=v;}
    public String getShiftName(){return shiftName;} public void setShiftName(String v){shiftName=v;}
    public String getPhone(){return phone;} public void setPhone(String v){phone=v;}
    public Boolean getEnabled(){return enabled;} public void setEnabled(Boolean v){enabled=v;}
    public Integer getVersion(){return version;} public void setVersion(Integer v){version=v;}
}
