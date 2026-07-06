package com.traveler.service.feedback.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 反馈VO
 */
@Data
@Schema(description = "反馈信息")
public class FeedbackVO {

    @Schema(description = "反馈ID")
    private Long id;

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "反馈类型")
    private String type;

    @Schema(description = "反馈标题")
    private String title;

    @Schema(description = "反馈内容")
    private String content;

    @Schema(description = "反馈状态（0-待处理，1-处理中，2-已完成）")
    private Integer status;

    @Schema(description = "回复内容")
    private String replyContent;

    @Schema(description = "创建时间")
    private LocalDateTime createdAt;
}
