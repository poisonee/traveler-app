package com.traveler.service.social.dto;

import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 动态查询DTO
 */
@Data
@Schema(description = "动态查询参数")
public class PostQueryDTO {

    @Schema(description = "关键词搜索")
    private String keyword;

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "景区ID")
    private Long scenicId;

    @Schema(description = "页码")
    private Integer pageNum = 1;

    @Schema(description = "每页大小")
    private Integer pageSize = 10;
}
