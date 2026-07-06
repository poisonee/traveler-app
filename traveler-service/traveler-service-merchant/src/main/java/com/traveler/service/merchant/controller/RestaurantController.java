package com.traveler.service.merchant.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.traveler.common.core.*;
import com.traveler.service.merchant.dto.*;
import com.traveler.service.merchant.service.MerchantService;
import com.traveler.service.merchant.vo.RestaurantVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

/**
 * 餐饮控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/restaurant")
@Tag(name = "餐饮管理")
public class RestaurantController {

    @Autowired
    private MerchantService merchantService;

    @PostMapping
    @Operation(summary = "创建餐饮", description = "创建新餐饮")
    @Idempotent(key = "restaurant:create", expire = 5000, message = "重复创建，请稍后重试")
    public Result<Long> createRestaurant(@Valid @RequestBody RestaurantCreateDTO dto) {
        return merchantService.createRestaurant(dto);
    }

    @GetMapping("/{id}")
    @Operation(summary = "获取餐饮详情", description = "根据ID获取餐饮详情")
    @Cache(key = "restaurant:{id}", expire = 3600)
    public Result<RestaurantVO> getById(@PathVariable Long id) {
        return merchantService.getRestaurantById(id);
    }

    @GetMapping("/page")
    @Operation(summary = "分页查询餐饮", description = "公开接口，分页查询餐饮列表")
    @RateLimit(value = 100, window = 60)
    public Result<Page<RestaurantVO>> getRestaurants(RestaurantQueryDTO query) {
        return merchantService.getRestaurants(query);
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新餐饮", description = "更新餐饮信息（支持部分更新）")
    @CacheEvict(key = "restaurant:{id}")
    public Result<Void> updateRestaurant(@PathVariable Long id, @RequestBody RestaurantCreateDTO dto) {
        return merchantService.updateRestaurant(id, dto);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除餐饮", description = "删除指定餐饮")
    @CacheEvict(key = "restaurant:{id}")
    public Result<Void> deleteRestaurant(@PathVariable Long id) {
        return merchantService.deleteRestaurant(id);
    }
}
