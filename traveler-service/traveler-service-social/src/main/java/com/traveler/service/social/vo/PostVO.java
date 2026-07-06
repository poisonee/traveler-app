package com.traveler.service.social.vo;

import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

/**
 * 动态VO
 */
@Data
@Schema(description = "动态信息")
public class PostVO {

    @Schema(description = "动态ID")
    private Long id;

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "景区ID")
    private Long scenicId;

    @Schema(description = "动态标题")
    private String title;

    @Schema(description = "动态内容")
    private String content;

    @Schema(description = "图片URL列表（JSON格式）")
    private String imageUrls;

    @Schema(description = "点赞数")
    private Integer likeCount;

    @Schema(description = "评论数")
    private Integer commentCount;

    @Schema(description = "状态（0-公开，1-删除）")
    private Integer status;

    @Schema(description = "创建时间")
    private LocalDateTime createdAt;
}
