package com.traveler.service.merchant.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.traveler.service.merchant.entity.Restaurant;
import com.traveler.service.merchant.dto.RestaurantQueryDTO;
import com.traveler.service.merchant.vo.RestaurantVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 餐饮Mapper接口
 */
@Mapper
public interface RestaurantMapper extends BaseMapper<Restaurant> {

    /**
     * 分页查询餐饮
     */
    IPage<RestaurantVO> selectPageVo(Page<Restaurant> page, @Param("query") RestaurantQueryDTO query);
}
