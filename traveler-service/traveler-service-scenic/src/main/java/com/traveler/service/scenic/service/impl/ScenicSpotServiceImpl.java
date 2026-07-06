package com.traveler.service.scenic.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.traveler.common.core.BizException;
import com.traveler.common.core.ErrorCode;
import com.traveler.common.core.Result;
import com.traveler.service.scenic.dto.ScenicSpotCreateDTO;
import com.traveler.service.scenic.dto.ScenicSpotQueryDTO;
import com.traveler.service.scenic.entity.ScenicSpot;
import com.traveler.service.scenic.mapper.ScenicSpotMapper;
import com.traveler.service.scenic.service.ScenicSpotService;
import com.traveler.service.scenic.vo.ScenicSpotVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 景区服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ScenicSpotServiceImpl implements ScenicSpotService {

    private final ScenicSpotMapper scenicSpotMapper;

    private static final Long DEMO_USER_ID = 1L;

    @Override
    @Transactional
    public Result<Long> createScenicSpot(ScenicSpotCreateDTO dto) {
        ScenicSpot scenicSpot = new ScenicSpot();
        BeanUtils.copyProperties(dto, scenicSpot);
        scenicSpot.setUserId(DEMO_USER_ID);
        scenicSpot.setStatus(0);
        scenicSpot.setCurrentVisitors(0);

        scenicSpotMapper.insert(scenicSpot);
        log.info("景区创建成功: {}", scenicSpot.getId());
        return Result.success(scenicSpot.getId());
    }

    @Override
    public Result<com.traveler.service.scenic.vo.ScenicSpotVO> getScenicSpotById(Long id) {
        ScenicSpot scenicSpot = scenicSpotMapper.selectById(id);
        if (scenicSpot == null) {
            throw new BizException(ErrorCode.SCENIC_NOT_FOUND);
        }
        com.traveler.service.scenic.vo.ScenicSpotVO vo = new com.traveler.service.scenic.vo.ScenicSpotVO();
        BeanUtils.copyProperties(scenicSpot, vo);
        return Result.success(vo);
    }

    @Override
    @SuppressWarnings("unchecked")
    public Result<Page<com.traveler.service.scenic.vo.ScenicSpotVO>> getScenicSpots(ScenicSpotQueryDTO query) {
        Page<ScenicSpot> page = new Page<>(query.getPageNum(), query.getPageSize());
        IPage<com.traveler.service.scenic.vo.ScenicSpotVO> iPage;
        if (query.getKeyword() != null && !query.getKeyword().isEmpty()) {
            iPage = scenicSpotMapper.searchScenicSpots(page, query.getKeyword());
        } else if (query.getStatus() != null) {
            iPage = scenicSpotMapper.selectPageByStatus(page, query.getStatus());
        } else {
            // 默认查询所有
            LambdaQueryWrapper<ScenicSpot> wrapper = new LambdaQueryWrapper<>();
            scenicSpotMapper.selectPage(page, wrapper);
            // 转换
            Page<com.traveler.service.scenic.vo.ScenicSpotVO> result = new Page<>(query.getPageNum(), query.getPageSize());
            // fallback: 简单查询
            iPage = scenicSpotMapper.selectPageByStatus(page, null);
        }
        return Result.success((Page<com.traveler.service.scenic.vo.ScenicSpotVO>) iPage);
    }

    @Override
    @Transactional
    public Result<Void> updateScenicSpot(Long id, ScenicSpotCreateDTO dto) {
        ScenicSpot scenicSpot = scenicSpotMapper.selectById(id);
        if (scenicSpot == null) {
            throw new BizException(ErrorCode.SCENIC_NOT_FOUND);
        }

        LambdaUpdateWrapper<ScenicSpot> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(ScenicSpot::getId, id);
        if (dto.getName() != null) {
            wrapper.set(ScenicSpot::getName, dto.getName());
        }
        if (dto.getDescription() != null) {
            wrapper.set(ScenicSpot::getDescription, dto.getDescription());
        }
        if (dto.getImageUrl() != null) {
            wrapper.set(ScenicSpot::getImageUrl, dto.getImageUrl());
        }
        if (dto.getAddress() != null) {
            wrapper.set(ScenicSpot::getAddress, dto.getAddress());
        }
        if (dto.getTicketPrice() != null) {
            wrapper.set(ScenicSpot::getTicketPrice, dto.getTicketPrice());
        }
        if (dto.getMaxCapacity() != null) {
            wrapper.set(ScenicSpot::getMaxCapacity, dto.getMaxCapacity());
        }
        scenicSpotMapper.update(null, wrapper);
        return Result.success();
    }

    @Override
    @Transactional
    public Result<Void> deleteScenicSpot(Long id) {
        ScenicSpot scenicSpot = scenicSpotMapper.selectById(id);
        if (scenicSpot == null) {
            throw new BizException(ErrorCode.SCENIC_NOT_FOUND);
        }
        scenicSpotMapper.deleteById(id);
        return Result.success();
    }

    @Override
    @Transactional
    public Result<Void> closeScenicSpot(Long id) {
        ScenicSpot scenicSpot = scenicSpotMapper.selectById(id);
        if (scenicSpot == null) {
            throw new BizException(ErrorCode.SCENIC_NOT_FOUND);
        }

        LambdaUpdateWrapper<ScenicSpot> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(ScenicSpot::getId, id).set(ScenicSpot::getStatus, 1);
        scenicSpotMapper.update(null, wrapper);
        return Result.success();
    }

    @Override
    @Transactional
    public Result<Void> openScenicSpot(Long id) {
        ScenicSpot scenicSpot = scenicSpotMapper.selectById(id);
        if (scenicSpot == null) {
            throw new BizException(ErrorCode.SCENIC_NOT_FOUND);
        }

        LambdaUpdateWrapper<ScenicSpot> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(ScenicSpot::getId, id).set(ScenicSpot::getStatus, 0);
        scenicSpotMapper.update(null, wrapper);
        return Result.success();
    }

    @Override
    @Transactional
    public Result<Void> favoriteScenicSpot(Long userId, Long scenicId) {
        // TODO: 实现收藏逻辑，需要创建收藏记录表
        log.info("用户 {} 收藏景区 {}", userId, scenicId);
        return Result.success();
    }

    @Override
    @Transactional
    public Result<Void> cancelFavoriteScenicSpot(Long userId, Long scenicId) {
        // TODO: 实现取消收藏逻辑
        log.info("用户 {} 取消收藏景区 {}", userId, scenicId);
        return Result.success();
    }
}
