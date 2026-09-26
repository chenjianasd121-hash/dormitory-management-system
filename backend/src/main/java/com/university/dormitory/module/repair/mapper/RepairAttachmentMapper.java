package com.university.dormitory.module.repair.mapper;

import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Param;

public interface RepairAttachmentMapper {
    @Insert("INSERT INTO repair_attachment(repair_order_id,file_id,created_at) VALUES(#{repairId},#{fileId},CURRENT_TIMESTAMP(3))")
    int insertLink(@Param("repairId") Long repairId, @Param("fileId") Long fileId);
}
