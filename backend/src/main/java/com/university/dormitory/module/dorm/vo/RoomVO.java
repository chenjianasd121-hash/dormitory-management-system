package com.university.dormitory.module.dorm.vo;
public record RoomVO(String id,String buildingId,String buildingName,String roomNo,int floorNo,String roomType,int capacity,long availableBeds,String facilities,String status,int version){}
