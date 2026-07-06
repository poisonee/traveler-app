package com.traveler.service.help.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.traveler.service.help.entity.HelpAnswer;
import com.traveler.service.help.vo.HelpAnswerVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 互助回答Mapper接口
 */
@Mapper
public interface HelpAnswerMapper extends BaseMapper<HelpAnswer> {

    /**
     * 根据求助ID分页查询回答
     */
    IPage<HelpAnswerVO> selectByHelpId(Page<HelpAnswer> page, @Param("helpId") Long helpId);
}
