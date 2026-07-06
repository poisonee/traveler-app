package com.traveler.service.social.dto;

import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

import jakarta.validation.constraints.*;

/**
 * 评论创建DTO
 */
@Data
@Schema(description = "评论创建入参")
public class CommentCreateDTO {

    @NotNull(message = "动态ID不能为空")
    @Schema(description = "动态ID")
    private Long postId;

    @NotBlank(message = "评论内容不能为空")
    @Size(max = 500, message = "评论内容不能超过500个字符")
    @Schema(description = "评论内容")
    private String content;

    @Schema(description = "父评论ID（回复评论时使用）")
    private Long parentId;
}
