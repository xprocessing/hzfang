package com.realestate.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.realestate.common.PageResult;
import com.realestate.common.Result;
import com.realestate.entity.Property;
import com.realestate.service.PropertyService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@Api(tags = "楼盘接口")
@RestController
@RequestMapping("/properties")
public class PropertyController {
    
    @Autowired
    private PropertyService propertyService;
    
    @ApiOperation("分页查询楼盘列表")
    @GetMapping("/list")
    public Result<PageResult<Property>> getPropertyList(
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long size,
            @RequestParam(required = false) String city,
            @RequestParam(required = false) String district,
            @RequestParam(required = false) String propertyType,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(required = false) String keyword) {
        
        Page<Property> page = new Page<>(current, size);
        IPage<Property> result = propertyService.getPropertyPage(page, city, district, propertyType, minPrice, maxPrice, keyword);
        
        PageResult<Property> pageResult = PageResult.of(result.getTotal(), result.getRecords(), result.getCurrent(), result.getSize());
        return Result.success(pageResult);
    }
    
    @ApiOperation("获取楼盘详情")
    @GetMapping("/detail/{id}")
    public Result<Property> getPropertyDetail(@PathVariable Long id) {
        Property property = propertyService.getPropertyById(id);
        if (property != null) {
            return Result.success(property);
        }
        return Result.error("楼盘不存在");
    }
    
    @ApiOperation("地图找房")
    @GetMapping("/map")
    public Result<List<Property>> getPropertiesByMap(
            @RequestParam BigDecimal minLat,
            @RequestParam BigDecimal maxLat,
            @RequestParam BigDecimal minLng,
            @RequestParam BigDecimal maxLng) {
        
        List<Property> properties = propertyService.getPropertiesByLocation(minLat, maxLat, minLng, maxLng);
        return Result.success(properties);
    }
    
    @ApiOperation("获取热门楼盘")
    @GetMapping("/hot")
    public Result<List<Property>> getHotProperties(@RequestParam(defaultValue = "10") Integer limit) {
        List<Property> properties = propertyService.getHotProperties(limit);
        return Result.success(properties);
    }
    
    @ApiOperation("获取推荐楼盘")
    @GetMapping("/recommended")
    public Result<List<Property>> getRecommendedProperties(
            @RequestAttribute(value = "userId", required = false) Long userId,
            @RequestParam(defaultValue = "10") Integer limit) {
        List<Property> properties = propertyService.getRecommendedProperties(userId, limit);
        return Result.success(properties);
    }
}