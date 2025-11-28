package com.realestate.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.realestate.entity.UserFavorite;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface UserFavoriteMapper extends BaseMapper<UserFavorite> {
    
    /**
     * 查询用户收藏列表
     */
    List<UserFavorite> selectByUserId(@Param("userId") Long userId, @Param("limit") Integer limit);
    
    /**
     * 检查是否已收藏
     */
    Boolean selectIsFavorite(@Param("userId") Long userId, @Param("propertyId") Long propertyId);
}