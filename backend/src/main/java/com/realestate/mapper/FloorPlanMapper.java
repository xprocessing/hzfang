package com.realestate.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.realestate.entity.FloorPlan;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface FloorPlanMapper extends BaseMapper<FloorPlan> {
    
    /**
     * 根据楼盘ID查询户型列表
     */
    List<FloorPlan> selectByPropertyId(@Param("propertyId") Long propertyId);
}