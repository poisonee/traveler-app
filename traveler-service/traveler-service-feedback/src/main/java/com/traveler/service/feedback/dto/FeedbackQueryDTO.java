package com.traveler.service.feedback.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 反馈查询DTO
 */
@Data
@Schema(description = "反馈查询参数")
public class FeedbackQueryDTO {

    @Schema(description = "反馈类型")
    private String type;

    @Schema(description = "反馈状态（0-待处理，1-处理中，2-已完成）")
    private Integer status;

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "页码")
    private Integer pageNum = 1;

    @Schema(description = "每页大小")
    private Integer pageSize = 10;
}
