package com.traveler.service.merchant.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.traveler.common.core.Result;
import com.traveler.service.merchant.dto.*;
import com.traveler.service.merchant.vo.AccommodationVO;
import com.traveler.service.merchant.vo.MerchantVO;
import com.traveler.service.merchant.vo.RestaurantVO;

/**
 * 商家服务接口
 */
public interface MerchantService {

    // ========== 商家管理 ==========

    /**
     * 商家入驻申请
     */
    Result<Long> apply(MerchantApplyDTO dto, Long userId);

    /**
     * 根据ID获取商家信息
     */
    Result<MerchantVO> getById(Long id);

    /**
     * 根据用户ID获取商家信息
     */
    Result<MerchantVO> getByUserId(Long userId);

    /**
     * 分页查询商家
     */
    Result<Page<MerchantVO>> getMerchants(MerchantQueryDTO query);

    /**
     * 更新商家信息
     */
    Result<Void> updateMerchant(Long id, MerchantApplyDTO dto);

    /**
     * 禁用商家
     */
    Result<Void> disableMerchant(Long id);

    /**
     * 启用商家
     */
    Result<Void> enableMerchant(Long id);

    // ========== 住宿管理 ==========

    /**
     * 创建住宿
     */
    Result<Long> createAccommodation(AccommodationCreateDTO dto);

    /**
     * 根据ID获取住宿详情
     */
    Result<AccommodationVO> getAccommodationById(Long id);

    /**
     * 分页查询住宿
     */
    Result<Page<AccommodationVO>> getAccommodations(AccommodationQueryDTO query);

    /**
     * 更新住宿信息
     */
    Result<Void> updateAccommodation(Long id, AccommodationCreateDTO dto);

    /**
     * 删除住宿
     */
    Result<Void> deleteAccommodation(Long id);

    // ========== 餐饮管理 ==========

    /**
     * 创建餐饮
     */
    Result<Long> createRestaurant(RestaurantCreateDTO dto);

    /**
     * 根据ID获取餐饮详情
     */
    Result<RestaurantVO> getRestaurantById(Long id);

    /**
     * 分页查询餐饮
     */
    Result<Page<RestaurantVO>> getRestaurants(RestaurantQueryDTO query);

    /**
     * 更新餐饮信息
     */
    Result<Void> updateRestaurant(Long id, RestaurantCreateDTO dto);

    /**
     * 删除餐饮
     */
    Result<Void> deleteRestaurant(Long id);
}
