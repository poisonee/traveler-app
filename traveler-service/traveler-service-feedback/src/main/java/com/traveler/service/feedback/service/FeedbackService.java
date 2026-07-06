package com.traveler.service.feedback.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.traveler.common.core.Result;
import com.traveler.service.feedback.dto.FeedbackCreateDTO;
import com.traveler.service.feedback.dto.FeedbackQueryDTO;
import com.traveler.service.feedback.vo.FeedbackVO;

/**
 * 反馈服务接口
 */
public interface FeedbackService {

    /**
     * 创建反馈
     */
    Result<Long> createFeedback(FeedbackCreateDTO dto, Long userId);

    /**
     * 根据ID获取反馈信息
     */
    Result<FeedbackVO> getFeedbackById(Long id);

    /**
     * 分页查询反馈（管理员）
     */
    Result<Page<FeedbackVO>> getFeedbacks(FeedbackQueryDTO query);

    /**
     * 查询我的反馈
     */
    Result<Page<FeedbackVO>> getMyFeedbacks(Long userId, Integer pageNum, Integer pageSize);

    /**
     * 回复反馈
     */
    Result<Void> replyFeedback(Long feedbackId, String replyContent);
}
