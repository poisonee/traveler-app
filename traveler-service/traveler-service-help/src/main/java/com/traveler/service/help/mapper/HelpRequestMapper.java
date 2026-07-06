package com.traveler.service.help.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.traveler.service.help.dto.HelpQueryDTO;
import com.traveler.service.help.entity.HelpRequest;
import com.traveler.service.help.vo.HelpVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 求助Mapper接口
 */
@Mapper
public interface HelpRequestMapper extends BaseMapper<HelpRequest> {

    /**
     * 分页查询求助
     */
    IPage<HelpVO> selectPageVo(Page<HelpRequest> page, @Param("query") HelpQueryDTO query);
}
