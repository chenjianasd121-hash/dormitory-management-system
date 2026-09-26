package com.university.dormitory.module.file.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.university.dormitory.module.file.entity.FileMetadataEntity;
import java.util.List;
import org.apache.ibatis.annotations.Param;

public interface FileMetadataMapper extends BaseMapper<FileMetadataEntity> {
    IPage<FileMetadataEntity> pageVisible(Page<FileMetadataEntity> page, @Param("ownerId") Long ownerId,
                                           @Param("all") boolean all);
    int attach(@Param("id") Long id, @Param("resourceType") String resourceType,
               @Param("resourceId") Long resourceId);
    boolean canManagerAccessRepair(@Param("fileId") Long fileId, @Param("buildingIds") List<Long> buildingIds);
}
