package com.traveler.service.scenic.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.traveler.common.core.Result;
import com.traveler.service.scenic.dto.*;
import com.traveler.service.scenic.vo.ScenicSpotVO;

/**
 * 景区服务接口
 */
public interface ScenicSpotService {

    /**
     * 创建景区
     */
    Result<Long> createScenicSpot(ScenicSpotCreateDTO dto);

    /**
     * 获取景区详情
     */
    Result<ScenicSpotVO> getScenicSpotById(Long id);

    /**
     * 分页查询景区
     */
    Result<Page<ScenicSpotVO>> getScenicSpots(ScenicSpotQueryDTO query);

    /**
     * 更新景区
     */
    Result<Void> updateScenicSpot(Long id, ScenicSpotCreateDTO dto);

    /**
     * 删除景区
     */
    Result<Void> deleteScenicSpot(Long id);

    /**
     * 关闭景区
     */
    Result<Void> closeScenicSpot(Long id);

    /**
     * 开放景区
     */
    Result<Void> openScenicSpot(Long id);

    /**
     * 收藏景区
     */
    Result<Void> favoriteScenicSpot(Long userId, Long scenicId);

    /**
     * 取消收藏景区
     */
    Result<Void> cancelFavoriteScenicSpot(Long userId, Long scenicId);
}