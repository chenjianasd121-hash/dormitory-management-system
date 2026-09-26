package com.university.dormitory.module.dorm.mapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.university.dormitory.module.dorm.entity.BuildingEntity;
import com.university.dormitory.module.dorm.vo.BuildingVO;
import java.util.List;
import org.apache.ibatis.annotations.Param;
public interface BuildingMapper extends BaseMapper<BuildingEntity>{
 IPage<BuildingVO> pageView(Page<BuildingVO> page,@Param("keyword") String keyword,@Param("buildingIds") List<Long> ids,@Param("restricted") boolean restricted);
}
