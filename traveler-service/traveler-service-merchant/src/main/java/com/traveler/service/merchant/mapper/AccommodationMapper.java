package com.traveler.service.merchant.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.traveler.service.merchant.entity.Accommodation;
import com.traveler.service.merchant.dto.AccommodationQueryDTO;
import com.traveler.service.merchant.vo.AccommodationVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 住宿Mapper接口
 */
@Mapper
public interface AccommodationMapper extends BaseMapper<Accommodation> {

    /**
     * 分页查询住宿
     */
    IPage<AccommodationVO> selectPageVo(Page<Accommodation> page, @Param("query") AccommodationQueryDTO query);
}
