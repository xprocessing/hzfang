package com.realestate.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.realestate.entity.Property;

import java.math.BigDecimal;
import java.util.List;

public interface PropertyService {
    
    /**
     * 分页查询楼盘列表
     */
    IPage<Property> getPropertyPage(Page<Property> page, String city, String district, 
                                   String propertyType, BigDecimal minPrice, BigDecimal maxPrice, String keyword);
    
    /**
     * 根据ID查询楼盘详情
     */
    Property getPropertyById(Long id);
    
    /**
     * 根据坐标范围查询楼盘
     */
    List<Property> getPropertiesByLocation(BigDecimal minLat, BigDecimal maxLat, BigDecimal minLng, BigDecimal maxLng);
    
    /**
     * 查询热门楼盘
     */
    List<Property> getHotProperties(Integer limit);
    
    /**
     * 查询推荐楼盘
     */
    List<Property> getRecommendedProperties(Long userId, Integer limit);
    
    /**
     * 新增楼盘
     */
    boolean saveProperty(Property property);
    
    /**
     * 更新楼盘
     */
    boolean updateProperty(Property property);
    
    /**
     * 删除楼盘
     */
    boolean deleteProperty(Long id);
}