package com.traveler.service.scenic.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.traveler.common.core.*;
import com.traveler.service.scenic.dto.*;
import com.traveler.service.scenic.service.ScenicSpotService;
import com.traveler.service.scenic.vo.ScenicSpotVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

/**
 * 景区控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/scenic")
@Tag(name = "景区管理", description = "景区相关接口")
public class ScenicSpotController {

    @Autowired
    private ScenicSpotService scenicSpotService;

    @PostMapping
    @Operation(summary = "创建景区", description = "创建新景区")
    @Idempotent(key = "scenic:create", expire = 5000, message = "重复创建，请稍后重试")
    public Result<Long> createScenicSpot(@Valid @RequestBody ScenicSpotCreateDTO dto) {
        return scenicSpotService.createScenicSpot(dto);
    }

    @GetMapping("/{id}")
    @Operation(summary = "获取景区详情", description = "根据ID获取景区详情")
    @Cache(key = "scenic:{id}", expire = 3600)
    public Result<ScenicSpotVO> getScenicSpotById(@PathVariable Long id) {
        return scenicSpotService.getScenicSpotById(id);
    }

    @GetMapping("/page")
    @Operation(summary = "分页查询景区", description = "分页查询景区列表")
    @RateLimit(value = 100, window = 60)
    public Result<Page<ScenicSpotVO>> getScenicSpots(ScenicSpotQueryDTO query) {
        return scenicSpotService.getScenicSpots(query);
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新景区", description = "更新景区信息（支持部分更新）")
    @CacheEvict(key = "scenic:{id}")
    public Result<Void> updateScenicSpot(@PathVariable Long id, @RequestBody ScenicSpotCreateDTO dto) {
        return scenicSpotService.updateScenicSpot(id, dto);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除景区", description = "删除指定景区")
    @CacheEvict(key = "scenic:{id}")
    public Result<Void> deleteScenicSpot(@PathVariable Long id) {
        return scenicSpotService.deleteScenicSpot(id);
    }

    @PutMapping("/{id}/close")
    @Operation(summary = "关闭景区", description = "关闭指定景区")
    @CacheEvict(key = "scenic:{id}")
    public Result<Void> closeScenicSpot(@PathVariable Long id) {
        return scenicSpotService.closeScenicSpot(id);
    }

    @PutMapping("/{id}/open")
    @Operation(summary = "开放景区", description = "开放指定景区")
    @CacheEvict(key = "scenic:{id}")
    public Result<Void> openScenicSpot(@PathVariable Long id) {
        return scenicSpotService.openScenicSpot(id);
    }

    @PostMapping("/{id}/favorite")
    @Operation(summary = "收藏景区", description = "收藏指定景区")
    @Idempotent(key = "favorite:scenic:{id}:{userId}", expire = 2000, message = "重复收藏，请稍后重试")
    public Result<Void> favoriteScenicSpot(@PathVariable Long id) {
        // 需要从上下文中获取用户ID
        // Long userId = SecurityContextUtils.getCurrentUserId();
        // return scenicSpotService.favoriteScenicSpot(userId, id);
        return Result.success();
    }

    @DeleteMapping("/{id}/favorite")
    @Operation(summary = "取消收藏", description = "取消收藏指定景区")
    public Result<Void> cancelFavoriteScenicSpot(@PathVariable Long id) {
        // Long userId = SecurityContextUtils.getCurrentUserId();
        // return scenicSpotService.cancelFavoriteScenicSpot(userId, id);
        return Result.success();
    }
}