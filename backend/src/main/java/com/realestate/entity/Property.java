package com.realestate.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
@EqualsAndHashCode(callSuper = false)
@TableName("properties")
public class Property {
    
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    
    @TableField("name")
    private String name;
    
    @TableField("developer")
    private String developer;
    
    @TableField("address")
    private String address;
    
    @TableField("city")
    private String city;
    
    @TableField("district")
    private String district;
    
    @TableField("price")
    private BigDecimal price;
    
    @TableField("area_min")
    private Integer areaMin;
    
    @TableField("area_max")
    private Integer areaMax;
    
    @TableField("property_type")
    private String propertyType;
    
    @TableField("sale_status")
    private String saleStatus;
    
    @TableField("description")
    private String description;
    
    @TableField("features")
    private String features; // JSON字符串
    
    @TableField("latitude")
    private BigDecimal latitude;
    
    @TableField("longitude")
    private BigDecimal longitude;
    
    @TableField("main_image")
    private String mainImage;
    
    @TableField("image_urls")
    private String imageUrls; // JSON字符串
    
    @TableField("total_units")
    private Integer totalUnits;
    
    @TableField("sold_units")
    private Integer soldUnits;
    
    @TableField("completion_date")
    private LocalDate completionDate;
    
    @TableField("green_rate")
    private BigDecimal greenRate;
    
    @TableField("plot_ratio")
    private BigDecimal plotRatio;
    
    @TableField("property_fee")
    private BigDecimal propertyFee;
    
    @TableField("parking_ratio")
    private String parkingRatio;
    
    @TableField("status")
    private Integer status;
    
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
    
    @TableField(exist = false)
    private List<FloorPlan> floorPlans;
    
    @TableField(exist = false)
    private Boolean isFavorite;
}