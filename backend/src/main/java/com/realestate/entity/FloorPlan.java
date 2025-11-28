package com.realestate.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = false)
@TableName("floor_plans")
public class FloorPlan {
    
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    
    @TableField("property_id")
    private Long propertyId;
    
    @TableField("name")
    private String name;
    
    @TableField("rooms")
    private Integer rooms;
    
    @TableField("halls")
    private Integer halls;
    
    @TableField("bathrooms")
    private Integer bathrooms;
    
    @TableField("area")
    private BigDecimal area;
    
    @TableField("price_total")
    private BigDecimal priceTotal;
    
    @TableField("price_unit")
    private BigDecimal priceUnit;
    
    @TableField("orientation")
    private String orientation;
    
    @TableField("image_url")
    private String imageUrl;
    
    @TableField("description")
    private String description;
    
    @TableField("status")
    private Integer status;
    
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}