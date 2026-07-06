package com.traveler.service.social.dto;

import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

import jakarta.validation.constraints.*;

/**
 * 动态创建DTO
 */
@Data
@Schema(description = "动态创建入参")
public class PostCreateDTO {

    @NotBlank(message = "标题不能为空")
    @Size(max = 100, message = "标题不能超过100个字符")
    @Schema(description = "动态标题")
    private String title;

    @NotBlank(message = "内容不能为空")
    @Size(max = 2000, message = "内容不能超过2000个字符")
    @Schema(description = "动态内容")
    private String content;

    @Schema(description = "图片URL列表（JSON格式）")
    private String imageUrls;

    @Schema(description = "景区ID")
    private Long scenicId;

    @Schema(description = "时间戳（用于防重复）")
    private Long timestamp;
}
