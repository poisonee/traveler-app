package com.traveler.service.feedback.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * 反馈回复DTO
 */
@Data
@Schema(description = "反馈回复入参")
public class FeedbackReplyDTO {

    @NotNull(message = "反馈ID不能为空")
    @Schema(description = "反馈ID", example = "1")
    private Long feedbackId;

    @NotBlank(message = "回复内容不能为空")
    @Schema(description = "回复内容", example = "感谢您的反馈，我们已记录该需求。")
    private String replyContent;
}
