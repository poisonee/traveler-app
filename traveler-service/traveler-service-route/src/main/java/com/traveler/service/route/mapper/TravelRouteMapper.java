package com.traveler.service.route.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.traveler.service.route.entity.TravelRoute;
import com.traveler.service.route.vo.RouteVO;
import com.traveler.service.route.dto.RouteQueryDTO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 旅游路线Mapper接口
 */
@Mapper
public interface TravelRouteMapper extends BaseMapper<TravelRoute> {

    /**
     * 分页查询路线（含动态过滤）
     */
    IPage<RouteVO> selectPageVo(Page<TravelRoute> page, @Param("query") RouteQueryDTO query);

    /**
     * 分页查询公开路线
     */
    IPage<RouteVO> selectPublicRoutes(Page<TravelRoute> page, @Param("query") RouteQueryDTO query);
}
