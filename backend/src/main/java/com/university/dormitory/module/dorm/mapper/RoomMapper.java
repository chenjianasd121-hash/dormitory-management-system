package com.university.dormitory.module.dorm.mapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.university.dormitory.module.dorm.entity.RoomEntity;
import com.university.dormitory.module.dorm.vo.RoomVO;
import java.util.List;
import org.apache.ibatis.annotations.Param;
public interface RoomMapper extends BaseMapper<RoomEntity>{
 IPage<RoomVO> pageView(Page<RoomVO> page,@Param("keyword") String keyword,@Param("buildingId") Long buildingId,@Param("buildingIds") List<Long> ids,@Param("restricted") boolean restricted);
}
