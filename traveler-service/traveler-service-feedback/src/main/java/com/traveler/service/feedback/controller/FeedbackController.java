package com.traveler.service.feedback.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.traveler.common.core.Result;
import com.traveler.service.feedback.dto.FeedbackCreateDTO;
import com.traveler.service.feedback.dto.FeedbackQueryDTO;
import com.traveler.service.feedback.dto.FeedbackReplyDTO;
import com.traveler.service.feedback.service.FeedbackService;
import com.traveler.service.feedback.vo.FeedbackVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

/**
 * 反馈控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/feedback")
@Tag(name = "反馈管理", description = "反馈相关接口")
public class FeedbackController {

    /** Demo: 硬编码用户ID */
    private static final Long DEMO_USER_ID = 1L;

    @Autowired
    private FeedbackService feedbackService;

    @PostMapping
    @Operation(summary = "创建反馈", description = "提交用户反馈")
    public Result<Long> createFeedback(@Valid @RequestBody FeedbackCreateDTO dto) {
        return feedbackService.createFeedback(dto, DEMO_USER_ID);
    }

    @GetMapping("/{id}")
    @Operation(summary = "获取反馈详情", description = "根据ID获取反馈信息")
    public Result<FeedbackVO> getFeedbackById(@PathVariable Long id) {
        return feedbackService.getFeedbackById(id);
    }

    @GetMapping("/page")
    @Operation(summary = "分页查询反馈", description = "分页查询反馈列表（管理员）")
    public Result<Page<FeedbackVO>> getFeedbacks(@ModelAttribute FeedbackQueryDTO query) {
        return feedbackService.getFeedbacks(query);
    }

    @GetMapping("/my")
    @Operation(summary = "查询我的反馈", description = "查询当前用户的反馈列表")
    public Result<Page<FeedbackVO>> getMyFeedbacks(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        return feedbackService.getMyFeedbacks(DEMO_USER_ID, pageNum, pageSize);
    }

    @PutMapping("/{id}/reply")
    @Operation(summary = "回复反馈", description = "管理员回复反馈")
    public Result<Void> replyFeedback(@PathVariable Long id,
                                       @Valid @RequestBody FeedbackReplyDTO dto) {
        return feedbackService.replyFeedback(id, dto.getReplyContent());
    }
}
