package com.realestate.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = false)
@TableName("user_view_records")
public class UserViewRecord {
    
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    
    @TableField("user_id")
    private Long userId;
    
    @TableField("property_id")
    private Long propertyId;
    
    @TableField("view_time")
    private LocalDateTime viewTime;
    
    @TableField("duration")
    private Integer duration;
    
    @TableField("source")
    private String source;
}