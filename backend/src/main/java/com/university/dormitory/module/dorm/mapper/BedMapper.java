package com.university.dormitory.module.dorm.mapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.university.dormitory.module.dorm.entity.BedEntity;
import com.university.dormitory.module.dorm.vo.BedVO;
import java.util.List;
import org.apache.ibatis.annotations.Param;
public interface BedMapper extends BaseMapper<BedEntity>{
 IPage<BedVO> pageView(Page<BedVO> page,@Param("roomId") Long roomId,@Param("buildingId") Long buildingId,@Param("status") String status,@Param("buildingIds") List<Long> ids,@Param("restricted") boolean restricted);
 BedEntity selectByIdForUpdate(@Param("id") Long id);
 BedContext findContext(@Param("id") Long id);
 record BedContext(Long bedId,Long roomId,Long buildingId,String bedNo,String roomNo,String buildingName,String roomType){}
}
