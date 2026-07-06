package com.traveler.service.merchant.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.traveler.common.core.*;
import com.traveler.service.merchant.dto.*;
import com.traveler.service.merchant.service.MerchantService;
import com.traveler.service.merchant.vo.MerchantVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

/**
 * 商家控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/merchant")
@Tag(name = "商家管理")
public class MerchantController {

    @Autowired
    private MerchantService merchantService;

    @PostMapping("/apply")
    @Operation(summary = "商家入驻申请", description = "提交商家入驻申请")
    @Idempotent(key = "merchant:apply", expire = 5000, message = "重复申请，请稍后重试")
    public Result<Long> apply(@Valid @RequestBody MerchantApplyDTO dto) {
        // 演示用硬编码 userId
        Long userId = 1L;
        return merchantService.apply(dto, userId);
    }

    @GetMapping("/{id}")
    @Operation(summary = "获取商家详情", description = "根据ID获取商家信息")
    @Cache(key = "merchant:{id}", expire = 3600)
    public Result<MerchantVO> getById(@PathVariable Long id) {
        return merchantService.getById(id);
    }

    @GetMapping("/my")
    @Operation(summary = "获取当前用户商家信息", description = "获取当前登录用户的商家信息")
    @Cache(key = "merchant:my", expire = 3600)
    public Result<MerchantVO> getByUserId() {
        // 演示用硬编码 userId
        Long userId = 1L;
        return merchantService.getByUserId(userId);
    }

    @GetMapping("/page")
    @Operation(summary = "分页查询商家", description = "分页查询商家列表")
    @RateLimit(value = 100, window = 60)
    public Result<Page<MerchantVO>> getMerchants(MerchantQueryDTO query) {
        return merchantService.getMerchants(query);
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新商家信息", description = "更新商家信息")
    @CacheEvict(key = "merchant:{id}")
    public Result<Void> updateMerchant(@PathVariable Long id, @Valid @RequestBody MerchantApplyDTO dto) {
        return merchantService.updateMerchant(id, dto);
    }

    @PutMapping("/{id}/disable")
    @Operation(summary = "禁用商家", description = "禁用指定商家")
    @CacheEvict(key = "merchant:{id}")
    public Result<Void> disableMerchant(@PathVariable Long id) {
        return merchantService.disableMerchant(id);
    }

    @PutMapping("/{id}/enable")
    @Operation(summary = "启用商家", description = "启用指定商家")
    @CacheEvict(key = "merchant:{id}")
    public Result<Void> enableMerchant(@PathVariable Long id) {
        return merchantService.enableMerchant(id);
    }
}
