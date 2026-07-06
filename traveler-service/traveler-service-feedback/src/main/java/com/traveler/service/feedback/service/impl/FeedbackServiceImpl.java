package com.traveler.service.feedback.service.impl;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.traveler.common.core.BizException;
import com.traveler.common.core.ErrorCode;
import com.traveler.common.core.Result;
import com.traveler.service.feedback.dto.FeedbackCreateDTO;
import com.traveler.service.feedback.dto.FeedbackQueryDTO;
import com.traveler.service.feedback.entity.UserFeedback;
import com.traveler.service.feedback.mapper.UserFeedbackMapper;
import com.traveler.service.feedback.service.FeedbackService;
import com.traveler.service.feedback.vo.FeedbackVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 反馈服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class FeedbackServiceImpl implements FeedbackService {

    private final UserFeedbackMapper userFeedbackMapper;

    @Override
    @Transactional
    public Result<Long> createFeedback(FeedbackCreateDTO dto, Long userId) {
        UserFeedback feedback = new UserFeedback();
        feedback.setUserId(userId);
        feedback.setType(dto.getType());
        feedback.setTitle(dto.getTitle());
        feedback.setContent(dto.getContent());
        feedback.setStatus(0);

        userFeedbackMapper.insert(feedback);
        log.info("反馈创建成功: {}", feedback.getId());
        return Result.success(feedback.getId());
    }

    @Override
    public Result<FeedbackVO> getFeedbackById(Long id) {
        UserFeedback feedback = userFeedbackMapper.selectById(id);
        if (feedback == null) {
            throw new BizException(ErrorCode.NOT_FOUND);
        }
        FeedbackVO vo = new FeedbackVO();
        BeanUtils.copyProperties(feedback, vo);
        return Result.success(vo);
    }

    @Override
    @SuppressWarnings("unchecked")
    public Result<Page<FeedbackVO>> getFeedbacks(FeedbackQueryDTO query) {
        Page<UserFeedback> page = new Page<>(query.getPageNum(), query.getPageSize());
        IPage<FeedbackVO> iPage = userFeedbackMapper.selectPageVo(page, query);
        Page<FeedbackVO> result = (Page<FeedbackVO>) iPage;
        return Result.success(result);
    }

    @Override
    @SuppressWarnings("unchecked")
    public Result<Page<FeedbackVO>> getMyFeedbacks(Long userId, Integer pageNum, Integer pageSize) {
        FeedbackQueryDTO query = new FeedbackQueryDTO();
        query.setUserId(userId);
        query.setPageNum(pageNum);
        query.setPageSize(pageSize);

        Page<UserFeedback> page = new Page<>(pageNum, pageSize);
        IPage<FeedbackVO> iPage = userFeedbackMapper.selectPageVo(page, query);
        Page<FeedbackVO> result = (Page<FeedbackVO>) iPage;
        return Result.success(result);
    }

    @Override
    @Transactional
    public Result<Void> replyFeedback(Long feedbackId, String replyContent) {
        UserFeedback feedback = userFeedbackMapper.selectById(feedbackId);
        if (feedback == null) {
            throw new BizException(ErrorCode.NOT_FOUND);
        }

        LambdaUpdateWrapper<UserFeedback> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(UserFeedback::getId, feedbackId)
                .set(UserFeedback::getStatus, 2)
                .set(UserFeedback::getReplyContent, replyContent);
        userFeedbackMapper.update(null, wrapper);
        log.info("反馈回复成功: {}", feedbackId);
        return Result.success();
    }
}
