package com.traveler.service.route.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.traveler.service.route.entity.RouteNode;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 路线节点Mapper接口
 */
@Mapper
public interface RouteNodeMapper extends BaseMapper<RouteNode> {

    /**
     * 根据路线ID查询节点列表
     */
    List<RouteNode> selectByRouteId(@Param("routeId") Long routeId);

    /**
     * 根据路线ID删除所有节点
     */
    int deleteByRouteId(@Param("routeId") Long routeId);
}
