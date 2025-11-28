package com.realestate.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.realestate.entity.Property;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.util.List;

@Mapper
public interface PropertyMapper extends BaseMapper<Property> {
    
    /**
     * 分页查询楼盘列表
     */
    IPage<Property> selectPropertyPage(Page<Property> page, 
                                       @Param("city") String city,
                                       @Param("district") String district,
                                       @Param("propertyType") String propertyType,
                                       @Param("minPrice") BigDecimal minPrice,
                                       @Param("maxPrice") BigDecimal maxPrice,
                                       @Param("keyword") String keyword);
    
    /**
     * 根据坐标范围查询楼盘
     */
    List<Property> selectPropertiesByLocation(@Param("minLat") BigDecimal minLat,
                                             @Param("maxLat") BigDecimal maxLat,
                                             @Param("minLng") BigDecimal minLng,
                                             @Param("maxLng") BigDecimal maxLng);
    
    /**
     * 查询热门楼盘
     */
    List<Property> selectHotProperties(@Param("limit") Integer limit);
    
    /**
     * 查询推荐楼盘
     */
    List<Property> selectRecommendedProperties(@Param("userId") Long userId, @Param("limit") Integer limit);
}