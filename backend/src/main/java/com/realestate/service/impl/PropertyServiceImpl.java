package com.realestate.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.realestate.entity.FloorPlan;
import com.realestate.entity.Property;
import com.realestate.mapper.FloorPlanMapper;
import com.realestate.mapper.PropertyMapper;
import com.realestate.service.PropertyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.List;

@Service
public class PropertyServiceImpl implements PropertyService {
    
    @Autowired
    private PropertyMapper propertyMapper;
    
    @Autowired
    private FloorPlanMapper floorPlanMapper;
    
    @Override
    public IPage<Property> getPropertyPage(Page<Property> page, String city, String district, 
                                          String propertyType, BigDecimal minPrice, BigDecimal maxPrice, String keyword) {
        return propertyMapper.selectPropertyPage(page, city, district, propertyType, minPrice, maxPrice, keyword);
    }
    
    @Override
    public Property getPropertyById(Long id) {
        Property property = propertyMapper.selectById(id);
        if (property != null) {
            // 查询户型信息
            List<FloorPlan> floorPlans = floorPlanMapper.selectByPropertyId(id);
            property.setFloorPlans(floorPlans);
        }
        return property;
    }
    
    @Override
    public List<Property> getPropertiesByLocation(BigDecimal minLat, BigDecimal maxLat, BigDecimal minLng, BigDecimal maxLng) {
        return propertyMapper.selectPropertiesByLocation(minLat, maxLat, minLng, maxLng);
    }
    
    @Override
    public List<Property> getHotProperties(Integer limit) {
        return propertyMapper.selectHotProperties(limit);
    }
    
    @Override
    public List<Property> getRecommendedProperties(Long userId, Integer limit) {
        return propertyMapper.selectRecommendedProperties(userId, limit);
    }
    
    @Override
    @Transactional
    public boolean saveProperty(Property property) {
        return propertyMapper.insert(property) > 0;
    }
    
    @Override
    @Transactional
    public boolean updateProperty(Property property) {
        return propertyMapper.updateById(property) > 0;
    }
    
    @Override
    @Transactional
    public boolean deleteProperty(Long id) {
        // 先删除相关户型
        floorPlanMapper.delete(new LambdaQueryWrapper<FloorPlan>()
                .eq(FloorPlan::getPropertyId, id));
        // 再删除楼盘
        return propertyMapper.deleteById(id) > 0;
    }
}