package com.traveler.service.feedback.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * 反馈创建DTO
 */
@Data
@Schema(description = "反馈创建入参")
public class FeedbackCreateDTO {

    @NotBlank(message = "反馈类型不能为空")
    @Schema(description = "反馈类型", example = "功能建议")
    private String type;

    @NotBlank(message = "反馈标题不能为空")
    @Size(max = 100, message = "标题长度不能超过100字")
    @Schema(description = "反馈标题", example = "希望增加离线地图功能")
    private String title;

    @NotBlank(message = "反馈内容不能为空")
    @Size(max = 2000, message = "内容长度不能超过2000字")
    @Schema(description = "反馈内容", example = "建议在APP中添加离线地图功能，方便无网络环境下使用...")
    private String content;

    @Schema(description = "联系方式", example = "13800138000")
    private String contact;
}
