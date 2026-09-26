package com.university.dormitory.module.user.dto;
import com.university.dormitory.common.api.PageQuery;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
public class UserQuery extends PageQuery {
 @Size(max=80) private String keyword;
 @Pattern(regexp="ACTIVE|INACTIVE") private String status;
 public String getKeyword(){return keyword;}
 public void setKeyword(String value){keyword=value;}
 public String getStatus(){return status;}
 public void setStatus(String value){status=value;}
}
