package com.traveler.service.route.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.traveler.common.core.Result;
import com.traveler.service.route.dto.*;
import com.traveler.service.route.vo.RouteVO;

/**
 * 路线服务接口
 */
public interface RouteService {

    Result<Long> createRoute(RouteCreateDTO dto, Long userId);

    Result<RouteVO> getRouteById(Long id);

    Result<Page<RouteVO>> getRoutes(RouteQueryDTO query);

    Result<Page<RouteVO>> getPublicRoutes(RouteQueryDTO query);

    Result<Void> updateRoute(Long id, RouteCreateDTO dto);

    Result<Void> deleteRoute(Long id);

    Result<Void> publishRoute(Long id);

    Result<Void> unpublishRoute(Long id);

    Result<Void> startRoute(Long id);

    Result<Void> completeRoute(Long id);
}
