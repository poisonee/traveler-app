package com.traveler.service.merchant.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.traveler.common.core.*;
import com.traveler.service.merchant.dto.*;
import com.traveler.service.merchant.service.MerchantService;
import com.traveler.service.merchant.vo.AccommodationVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

/**
 * 住宿控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/accommodation")
@Tag(name = "住宿管理")
public class AccommodationController {

    @Autowired
    private MerchantService merchantService;

    @PostMapping
    @Operation(summary = "创建住宿", description = "创建新住宿")
    @Idempotent(key = "accommodation:create", expire = 5000, message = "重复创建，请稍后重试")
    public Result<Long> createAccommodation(@Valid @RequestBody AccommodationCreateDTO dto) {
        return merchantService.createAccommodation(dto);
    }

    @GetMapping("/{id}")
    @Operation(summary = "获取住宿详情", description = "根据ID获取住宿详情")
    @Cache(key = "accommodation:{id}", expire = 3600)
    public Result<AccommodationVO> getById(@PathVariable Long id) {
        return merchantService.getAccommodationById(id);
    }

    @GetMapping("/page")
    @Operation(summary = "分页查询住宿", description = "公开接口，分页查询住宿列表")
    @RateLimit(value = 100, window = 60)
    public Result<Page<AccommodationVO>> getAccommodations(AccommodationQueryDTO query) {
        return merchantService.getAccommodations(query);
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新住宿", description = "更新住宿信息（支持部分更新）")
    @CacheEvict(key = "accommodation:{id}")
    public Result<Void> updateAccommodation(@PathVariable Long id, @RequestBody AccommodationCreateDTO dto) {
        return merchantService.updateAccommodation(id, dto);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除住宿", description = "删除指定住宿")
    @CacheEvict(key = "accommodation:{id}")
    public Result<Void> deleteAccommodation(@PathVariable Long id) {
        return merchantService.deleteAccommodation(id);
    }
}
