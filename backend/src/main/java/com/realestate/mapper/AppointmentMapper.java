package com.realestate.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.realestate.entity.Appointment;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface AppointmentMapper extends BaseMapper<Appointment> {
    
    /**
     * 分页查询预约列表
     */
    IPage<Appointment> selectAppointmentPage(Page<Appointment> page, 
                                            @Param("status") String status,
                                            @Param("userId") Long userId,
                                            @Param("propertyId") Long propertyId);
    
    /**
     * 查询用户预约列表
     */
    List<Appointment> selectByUserId(@Param("userId") Long userId, @Param("limit") Integer limit);
    
    /**
     * 查询今日预约数量
     */
    Integer selectTodayCount(@Param("propertyId") Long propertyId);
}