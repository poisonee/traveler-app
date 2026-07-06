package com.traveler.service.merchant.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.traveler.common.core.BizException;
import com.traveler.common.core.ErrorCode;
import com.traveler.common.core.Result;
import com.traveler.service.merchant.dto.*;
import com.traveler.service.merchant.entity.Accommodation;
import com.traveler.service.merchant.entity.Merchant;
import com.traveler.service.merchant.entity.Restaurant;
import com.traveler.service.merchant.mapper.AccommodationMapper;
import com.traveler.service.merchant.mapper.MerchantMapper;
import com.traveler.service.merchant.mapper.RestaurantMapper;
import com.traveler.service.merchant.service.MerchantService;
import com.traveler.service.merchant.vo.AccommodationVO;
import com.traveler.service.merchant.vo.MerchantVO;
import com.traveler.service.merchant.vo.RestaurantVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 商家服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MerchantServiceImpl implements MerchantService {

    private final MerchantMapper merchantMapper;
    private final AccommodationMapper accommodationMapper;
    private final RestaurantMapper restaurantMapper;

    // ========== 商家管理 ==========

    @Override
    @Transactional
    public Result<Long> apply(MerchantApplyDTO dto, Long userId) {
        // 检查用户是否已入驻
        LambdaQueryWrapper<Merchant> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Merchant::getUserId, userId);
        if (merchantMapper.selectCount(wrapper) > 0) {
            throw new BizException(ErrorCode.MERCHANT_ALREADY_EXISTS);
        }

        Merchant merchant = new Merchant();
        BeanUtils.copyProperties(dto, merchant);
        merchant.setUserId(userId);
        merchant.setStatus(0);

        merchantMapper.insert(merchant);
        log.info("商家入驻申请成功: {}, userId: {}", merchant.getId(), userId);
        return Result.success(merchant.getId());
    }

    @Override
    public Result<MerchantVO> getById(Long id) {
        Merchant merchant = merchantMapper.selectById(id);
        if (merchant == null) {
            throw new BizException(ErrorCode.MERCHANT_NOT_FOUND);
        }
        MerchantVO vo = new MerchantVO();
        BeanUtils.copyProperties(merchant, vo);
        return Result.success(vo);
    }

    @Override
    public Result<MerchantVO> getByUserId(Long userId) {
        LambdaQueryWrapper<Merchant> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Merchant::getUserId, userId)
               .orderByAsc(Merchant::getId)
               .last("LIMIT 1");
        Merchant merchant = merchantMapper.selectOne(wrapper);
        if (merchant == null) {
            throw new BizException(ErrorCode.MERCHANT_NOT_FOUND);
        }
        MerchantVO vo = new MerchantVO();
        BeanUtils.copyProperties(merchant, vo);
        return Result.success(vo);
    }

    @Override
    @SuppressWarnings("unchecked")
    public Result<Page<MerchantVO>> getMerchants(MerchantQueryDTO query) {
        Page<Merchant> page = new Page<>(query.getPageNum(), query.getPageSize());
        IPage<MerchantVO> iPage = merchantMapper.selectPageVo(page, query);
        Page<MerchantVO> result = (Page<MerchantVO>) iPage;
        return Result.success(result);
    }

    @Override
    @Transactional
    public Result<Void> updateMerchant(Long id, MerchantApplyDTO dto) {
        Merchant merchant = merchantMapper.selectById(id);
        if (merchant == null) {
            throw new BizException(ErrorCode.MERCHANT_NOT_FOUND);
        }

        LambdaUpdateWrapper<Merchant> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(Merchant::getId, id);
        if (dto.getName() != null) wrapper.set(Merchant::getName, dto.getName());
        if (dto.getPhone() != null) wrapper.set(Merchant::getPhone, dto.getPhone());
        if (dto.getDescription() != null) wrapper.set(Merchant::getDescription, dto.getDescription());
        if (dto.getAddress() != null) wrapper.set(Merchant::getAddress, dto.getAddress());
        merchantMapper.update(null, wrapper);
        log.info("商家更新成功: {}", id);
        return Result.success();
    }

    @Override
    @Transactional
    public Result<Void> disableMerchant(Long id) {
        Merchant merchant = merchantMapper.selectById(id);
        if (merchant == null) {
            throw new BizException(ErrorCode.MERCHANT_NOT_FOUND);
        }

        LambdaUpdateWrapper<Merchant> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(Merchant::getId, id).set(Merchant::getStatus, 1);
        merchantMapper.update(null, wrapper);
        log.info("商家已禁用: {}", id);
        return Result.success();
    }

    @Override
    @Transactional
    public Result<Void> enableMerchant(Long id) {
        Merchant merchant = merchantMapper.selectById(id);
        if (merchant == null) {
            throw new BizException(ErrorCode.MERCHANT_NOT_FOUND);
        }

        LambdaUpdateWrapper<Merchant> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(Merchant::getId, id).set(Merchant::getStatus, 0);
        merchantMapper.update(null, wrapper);
        log.info("商家已启用: {}", id);
        return Result.success();
    }

    // ========== 住宿管理 ==========

    @Override
    @Transactional
    public Result<Long> createAccommodation(AccommodationCreateDTO dto) {
        // 验证商家是否存在
        Merchant merchant = merchantMapper.selectById(dto.getMerchantId());
        if (merchant == null) {
            throw new BizException(ErrorCode.MERCHANT_NOT_FOUND);
        }

        Accommodation accommodation = new Accommodation();
        BeanUtils.copyProperties(dto, accommodation);
        accommodation.setStatus(0);
        accommodation.setRating(java.math.BigDecimal.ZERO);
        accommodation.setRatingCount(0);

        accommodationMapper.insert(accommodation);
        log.info("住宿创建成功: {}, merchantId: {}", accommodation.getId(), dto.getMerchantId());
        return Result.success(accommodation.getId());
    }

    @Override
    public Result<AccommodationVO> getAccommodationById(Long id) {
        Accommodation accommodation = accommodationMapper.selectById(id);
        if (accommodation == null) {
            throw new BizException(ErrorCode.PRODUCT_NOT_FOUND);
        }
        AccommodationVO vo = new AccommodationVO();
        BeanUtils.copyProperties(accommodation, vo);
        return Result.success(vo);
    }

    @Override
    @SuppressWarnings("unchecked")
    public Result<Page<AccommodationVO>> getAccommodations(AccommodationQueryDTO query) {
        Page<Accommodation> page = new Page<>(query.getPageNum(), query.getPageSize());
        IPage<AccommodationVO> iPage = accommodationMapper.selectPageVo(page, query);
        Page<AccommodationVO> result = (Page<AccommodationVO>) iPage;
        return Result.success(result);
    }

    @Override
    @Transactional
    public Result<Void> updateAccommodation(Long id, AccommodationCreateDTO dto) {
        Accommodation accommodation = accommodationMapper.selectById(id);
        if (accommodation == null) {
            throw new BizException(ErrorCode.PRODUCT_NOT_FOUND);
        }

        LambdaUpdateWrapper<Accommodation> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(Accommodation::getId, id);
        if (dto.getName() != null) {
            wrapper.set(Accommodation::getName, dto.getName());
        }
        if (dto.getType() != null) {
            wrapper.set(Accommodation::getType, dto.getType());
        }
        if (dto.getAddress() != null) {
            wrapper.set(Accommodation::getAddress, dto.getAddress());
        }
        if (dto.getCity() != null) {
            wrapper.set(Accommodation::getCity, dto.getCity());
        }
        if (dto.getLongitude() != null) {
            wrapper.set(Accommodation::getLongitude, dto.getLongitude());
        }
        if (dto.getLatitude() != null) {
            wrapper.set(Accommodation::getLatitude, dto.getLatitude());
        }
        if (dto.getImages() != null) {
            wrapper.set(Accommodation::getImages, dto.getImages());
        }
        if (dto.getDescription() != null) {
            wrapper.set(Accommodation::getDescription, dto.getDescription());
        }
        if (dto.getMinPrice() != null) {
            wrapper.set(Accommodation::getMinPrice, dto.getMinPrice());
        }
        if (dto.getMaxPrice() != null) {
            wrapper.set(Accommodation::getMaxPrice, dto.getMaxPrice());
        }
        if (dto.getPhone() != null) {
            wrapper.set(Accommodation::getPhone, dto.getPhone());
        }
        if (dto.getFacilities() != null) {
            wrapper.set(Accommodation::getFacilities, dto.getFacilities());
        }
        accommodationMapper.update(null, wrapper);
        log.info("住宿更新成功: {}", id);
        return Result.success();
    }

    @Override
    @Transactional
    public Result<Void> deleteAccommodation(Long id) {
        Accommodation accommodation = accommodationMapper.selectById(id);
        if (accommodation == null) {
            throw new BizException(ErrorCode.PRODUCT_NOT_FOUND);
        }
        accommodationMapper.deleteById(id);
        log.info("住宿删除成功: {}", id);
        return Result.success();
    }

    // ========== 餐饮管理 ==========

    @Override
    @Transactional
    public Result<Long> createRestaurant(RestaurantCreateDTO dto) {
        // 验证商家是否存在
        Merchant merchant = merchantMapper.selectById(dto.getMerchantId());
        if (merchant == null) {
            throw new BizException(ErrorCode.MERCHANT_NOT_FOUND);
        }

        Restaurant restaurant = new Restaurant();
        BeanUtils.copyProperties(dto, restaurant);
        restaurant.setStatus(0);
        restaurant.setRating(java.math.BigDecimal.ZERO);
        restaurant.setRatingCount(0);

        restaurantMapper.insert(restaurant);
        log.info("餐饮创建成功: {}, merchantId: {}", restaurant.getId(), dto.getMerchantId());
        return Result.success(restaurant.getId());
    }

    @Override
    public Result<RestaurantVO> getRestaurantById(Long id) {
        Restaurant restaurant = restaurantMapper.selectById(id);
        if (restaurant == null) {
            throw new BizException(ErrorCode.PRODUCT_NOT_FOUND);
        }
        RestaurantVO vo = new RestaurantVO();
        BeanUtils.copyProperties(restaurant, vo);
        return Result.success(vo);
    }

    @Override
    @SuppressWarnings("unchecked")
    public Result<Page<RestaurantVO>> getRestaurants(RestaurantQueryDTO query) {
        Page<Restaurant> page = new Page<>(query.getPageNum(), query.getPageSize());
        IPage<RestaurantVO> iPage = restaurantMapper.selectPageVo(page, query);
        Page<RestaurantVO> result = (Page<RestaurantVO>) iPage;
        return Result.success(result);
    }

    @Override
    @Transactional
    public Result<Void> updateRestaurant(Long id, RestaurantCreateDTO dto) {
        Restaurant restaurant = restaurantMapper.selectById(id);
        if (restaurant == null) {
            throw new BizException(ErrorCode.PRODUCT_NOT_FOUND);
        }

        LambdaUpdateWrapper<Restaurant> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(Restaurant::getId, id);
        if (dto.getName() != null) {
            wrapper.set(Restaurant::getName, dto.getName());
        }
        if (dto.getType() != null) {
            wrapper.set(Restaurant::getType, dto.getType());
        }
        if (dto.getAddress() != null) {
            wrapper.set(Restaurant::getAddress, dto.getAddress());
        }
        if (dto.getCity() != null) {
            wrapper.set(Restaurant::getCity, dto.getCity());
        }
        if (dto.getLongitude() != null) {
            wrapper.set(Restaurant::getLongitude, dto.getLongitude());
        }
        if (dto.getLatitude() != null) {
            wrapper.set(Restaurant::getLatitude, dto.getLatitude());
        }
        if (dto.getImages() != null) {
            wrapper.set(Restaurant::getImages, dto.getImages());
        }
        if (dto.getDescription() != null) {
            wrapper.set(Restaurant::getDescription, dto.getDescription());
        }
        if (dto.getAvgPrice() != null) {
            wrapper.set(Restaurant::getAvgPrice, dto.getAvgPrice());
        }
        if (dto.getPhone() != null) {
            wrapper.set(Restaurant::getPhone, dto.getPhone());
        }
        if (dto.getOpenTime() != null) {
            wrapper.set(Restaurant::getOpenTime, dto.getOpenTime());
        }
        if (dto.getSpecialDishes() != null) {
            wrapper.set(Restaurant::getSpecialDishes, dto.getSpecialDishes());
        }
        restaurantMapper.update(null, wrapper);
        log.info("餐饮更新成功: {}", id);
        return Result.success();
    }

    @Override
    @Transactional
    public Result<Void> deleteRestaurant(Long id) {
        Restaurant restaurant = restaurantMapper.selectById(id);
        if (restaurant == null) {
            throw new BizException(ErrorCode.PRODUCT_NOT_FOUND);
        }
        restaurantMapper.deleteById(id);
        log.info("餐饮删除成功: {}", id);
        return Result.success();
    }
}
