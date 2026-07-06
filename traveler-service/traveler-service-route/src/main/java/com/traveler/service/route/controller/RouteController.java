package com.traveler.service.route.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.traveler.common.core.*;
import com.traveler.service.route.dto.*;
import com.traveler.service.route.service.RouteService;
import com.traveler.service.route.vo.RouteVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

/**
 * 路线控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/route")
@Tag(name = "路线管理", description = "路线相关接口")
public class RouteController {

    @Autowired
    private RouteService routeService;

    @PostMapping
    @Operation(summary = "创建路线", description = "创建新路线")
    @Idempotent(key = "route:create", expire = 5000, message = "重复创建，请稍后重试")
    public Result<Long> createRoute(@Valid @RequestBody RouteCreateDTO dto) {
        // Demo: 使用 admin 用户
        Long userId = 1L;
        return routeService.createRoute(dto, userId);
    }

    @GetMapping("/{id}")
    @Operation(summary = "获取路线详情", description = "根据ID获取路线详情")
    @Cache(key = "route:{id}", expire = 3600)
    public Result<RouteVO> getRouteById(@PathVariable Long id) {
        return routeService.getRouteById(id);
    }

    @GetMapping("/page")
    @Operation(summary = "分页查询路线", description = "分页查询我的路线列表")
    @RateLimit(value = 100, window = 60)
    public Result<Page<RouteVO>> getRoutes(RouteQueryDTO query) {
        return routeService.getRoutes(query);
    }

    @GetMapping("/public")
    @Operation(summary = "查询公开路线", description = "分页查询公开路线列表")
    @RateLimit(value = 100, window = 60)
    public Result<Page<RouteVO>> getPublicRoutes(RouteQueryDTO query) {
        return routeService.getPublicRoutes(query);
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新路线", description = "更新路线信息（支持部分更新）")
    @CacheEvict(key = "route:{id}")
    public Result<Void> updateRoute(@PathVariable Long id, @RequestBody RouteCreateDTO dto) {
        return routeService.updateRoute(id, dto);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除路线", description = "删除指定路线")
    @CacheEvict(key = "route:{id}")
    public Result<Void> deleteRoute(@PathVariable Long id) {
        return routeService.deleteRoute(id);
    }

    @PutMapping("/{id}/publish")
    @Operation(summary = "发布路线", description = "将路线设为公开")
    @CacheEvict(key = "route:{id}")
    public Result<Void> publishRoute(@PathVariable Long id) {
        return routeService.publishRoute(id);
    }

    @PutMapping("/{id}/unpublish")
    @Operation(summary = "取消发布路线", description = "将路线取消公开")
    @CacheEvict(key = "route:{id}")
    public Result<Void> unpublishRoute(@PathVariable Long id) {
        return routeService.unpublishRoute(id);
    }

    @PutMapping("/{id}/start")
    @Operation(summary = "开始路线", description = "将路线设为进行中")
    @CacheEvict(key = "route:{id}")
    public Result<Void> startRoute(@PathVariable Long id) {
        return routeService.startRoute(id);
    }

    @PutMapping("/{id}/complete")
    @Operation(summary = "完成路线", description = "将路线设为已完成")
    @CacheEvict(key = "route:{id}")
    public Result<Void> completeRoute(@PathVariable Long id) {
        return routeService.completeRoute(id);
    }
}
