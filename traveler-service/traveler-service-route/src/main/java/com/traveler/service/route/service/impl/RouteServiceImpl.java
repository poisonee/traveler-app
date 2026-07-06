package com.traveler.service.route.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.traveler.common.core.BizException;
import com.traveler.common.core.ErrorCode;
import com.traveler.common.core.Result;
import com.traveler.service.route.dto.RouteCreateDTO;
import com.traveler.service.route.dto.RouteNodeDTO;
import com.traveler.service.route.dto.RouteQueryDTO;
import com.traveler.service.route.entity.RouteNode;
import com.traveler.service.route.entity.TravelRoute;
import com.traveler.service.route.mapper.RouteNodeMapper;
import com.traveler.service.route.mapper.TravelRouteMapper;
import com.traveler.service.route.service.RouteService;
import com.traveler.service.route.vo.RouteNodeVO;
import com.traveler.service.route.vo.RouteVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class RouteServiceImpl implements RouteService {

    private final TravelRouteMapper travelRouteMapper;
    private final RouteNodeMapper routeNodeMapper;

    @Override
    @Transactional
    public Result<Long> createRoute(RouteCreateDTO dto, Long userId) {
        TravelRoute route = new TravelRoute();
        BeanUtils.copyProperties(dto, route);
        route.setUserId(userId);
        route.setType("SELF");
        route.setStatus(0);
        travelRouteMapper.insert(route);
        log.info("路线创建成功: {}", route.getId());

        if (dto.getNodes() != null && !dto.getNodes().isEmpty()) {
            for (RouteNodeDTO nodeDto : dto.getNodes()) {
                RouteNode node = new RouteNode();
                BeanUtils.copyProperties(nodeDto, node);
                node.setRouteId(route.getId());
                routeNodeMapper.insert(node);
            }
        }
        return Result.success(route.getId());
    }

    @Override
    public Result<RouteVO> getRouteById(Long id) {
        TravelRoute route = travelRouteMapper.selectById(id);
        if (route == null) {
            throw new BizException(ErrorCode.ROUTE_NOT_FOUND);
        }

        RouteVO vo = new RouteVO();
        BeanUtils.copyProperties(route, vo);

        List<RouteNode> nodes = routeNodeMapper.selectByRouteId(id);
        if (nodes != null && !nodes.isEmpty()) {
            vo.setNodes(nodes.stream().map(node -> {
                RouteNodeVO nodeVO = new RouteNodeVO();
                BeanUtils.copyProperties(node, nodeVO);
                return nodeVO;
            }).collect(Collectors.toList()));
        }
        return Result.success(vo);
    }

    @Override
    @SuppressWarnings("unchecked")
    public Result<Page<RouteVO>> getRoutes(RouteQueryDTO query) {
        Page<TravelRoute> page = new Page<>(query.getPageNum(), query.getPageSize());
        IPage<RouteVO> iPage = travelRouteMapper.selectPageVo(page, query);
        return Result.success((Page<RouteVO>) iPage);
    }

    @Override
    @SuppressWarnings("unchecked")
    public Result<Page<RouteVO>> getPublicRoutes(RouteQueryDTO query) {
        Page<TravelRoute> page = new Page<>(query.getPageNum(), query.getPageSize());
        query.setIsPublic(1);
        IPage<RouteVO> iPage = travelRouteMapper.selectPublicRoutes(page, query);
        return Result.success((Page<RouteVO>) iPage);
    }

    @Override
    @Transactional
    public Result<Void> updateRoute(Long id, RouteCreateDTO dto) {
        TravelRoute route = travelRouteMapper.selectById(id);
        if (route == null) {
            throw new BizException(ErrorCode.ROUTE_NOT_FOUND);
        }

        LambdaUpdateWrapper<TravelRoute> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(TravelRoute::getId, id);
        if (dto.getName() != null) wrapper.set(TravelRoute::getName, dto.getName());
        if (dto.getDescription() != null) wrapper.set(TravelRoute::getDescription, dto.getDescription());
        if (dto.getDays() != null) wrapper.set(TravelRoute::getDays, dto.getDays());
        if (dto.getTravelDate() != null) wrapper.set(TravelRoute::getTravelDate, dto.getTravelDate());
        if (dto.getBudget() != null) wrapper.set(TravelRoute::getBudget, dto.getBudget());
        if (dto.getIsPublic() != null) wrapper.set(TravelRoute::getIsPublic, dto.getIsPublic());
        travelRouteMapper.update(null, wrapper);

        if (dto.getNodes() != null && !dto.getNodes().isEmpty()) {
            routeNodeMapper.deleteByRouteId(id);
            for (RouteNodeDTO nodeDto : dto.getNodes()) {
                RouteNode node = new RouteNode();
                BeanUtils.copyProperties(nodeDto, node);
                node.setRouteId(id);
                routeNodeMapper.insert(node);
            }
        }
        return Result.success();
    }

    @Override
    @Transactional
    public Result<Void> deleteRoute(Long id) {
        TravelRoute route = travelRouteMapper.selectById(id);
        if (route == null) {
            throw new BizException(ErrorCode.ROUTE_NOT_FOUND);
        }
        routeNodeMapper.deleteByRouteId(id);
        travelRouteMapper.deleteById(id);
        return Result.success();
    }

    @Override
    @Transactional
    public Result<Void> publishRoute(Long id) {
        TravelRoute route = travelRouteMapper.selectById(id);
        if (route == null) {
            throw new BizException(ErrorCode.ROUTE_NOT_FOUND);
        }
        LambdaUpdateWrapper<TravelRoute> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(TravelRoute::getId, id).set(TravelRoute::getIsPublic, 1);
        travelRouteMapper.update(null, wrapper);
        return Result.success();
    }

    @Override
    @Transactional
    public Result<Void> unpublishRoute(Long id) {
        TravelRoute route = travelRouteMapper.selectById(id);
        if (route == null) {
            throw new BizException(ErrorCode.ROUTE_NOT_FOUND);
        }
        LambdaUpdateWrapper<TravelRoute> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(TravelRoute::getId, id).set(TravelRoute::getIsPublic, 0);
        travelRouteMapper.update(null, wrapper);
        return Result.success();
    }

    @Override
    @Transactional
    public Result<Void> startRoute(Long id) {
        TravelRoute route = travelRouteMapper.selectById(id);
        if (route == null) {
            throw new BizException(ErrorCode.ROUTE_NOT_FOUND);
        }
        LambdaUpdateWrapper<TravelRoute> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(TravelRoute::getId, id).set(TravelRoute::getStatus, 1);
        travelRouteMapper.update(null, wrapper);
        return Result.success();
    }

    @Override
    @Transactional
    public Result<Void> completeRoute(Long id) {
        TravelRoute route = travelRouteMapper.selectById(id);
        if (route == null) {
            throw new BizException(ErrorCode.ROUTE_NOT_FOUND);
        }
        LambdaUpdateWrapper<TravelRoute> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(TravelRoute::getId, id).set(TravelRoute::getStatus, 2);
        travelRouteMapper.update(null, wrapper);
        return Result.success();
    }
}
