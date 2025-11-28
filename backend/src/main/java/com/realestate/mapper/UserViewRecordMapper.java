package com.realestate.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.realestate.entity.UserViewRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface UserViewRecordMapper extends BaseMapper<UserViewRecord> {
    
    /**
     * 查询用户浏览记录
     */
    List<UserViewRecord> selectByUserId(@Param("userId") Long userId, @Param("limit") Integer limit);
    
    /**
     * 查询楼盘浏览记录数
     */
    Integer selectViewCountByPropertyId(@Param("propertyId") Long propertyId);
}