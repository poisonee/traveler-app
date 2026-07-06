package com.traveler.service.scenic.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.traveler.service.scenic.entity.ScenicSpot;
import com.traveler.service.scenic.vo.ScenicSpotVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 景区Mapper接口
 */
@Mapper
public interface ScenicSpotMapper extends BaseMapper<ScenicSpot> {

    /**
     * 根据状态分页查询景区
     */
    IPage<ScenicSpotVO> selectPageByStatus(Page<ScenicSpot> page, @Param("status") Integer status);

    /**
     * 根据用户ID查询景区
     */
    IPage<ScenicSpotVO> selectPageByUserId(Page<ScenicSpot> page, @Param("userId") Long userId);

    /**
     * 搜索景区
     */
    IPage<ScenicSpotVO> searchScenicSpots(Page<ScenicSpot> page, @Param("keyword") String keyword);
}