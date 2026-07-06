package com.traveler.service.feedback.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.traveler.service.feedback.entity.UserFeedback;
import com.traveler.service.feedback.vo.FeedbackVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.traveler.service.feedback.dto.FeedbackQueryDTO;

/**
 * 反馈Mapper接口
 */
@Mapper
public interface UserFeedbackMapper extends BaseMapper<UserFeedback> {

    /**
     * 分页查询反馈
     */
    IPage<FeedbackVO> selectPageVo(Page<UserFeedback> page, @Param("query") FeedbackQueryDTO query);
}
