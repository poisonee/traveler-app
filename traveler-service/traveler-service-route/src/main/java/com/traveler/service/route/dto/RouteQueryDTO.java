package com.traveler.service.route.dto;

import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 路线查询DTO
 */
@Data
@Schema(description = "路线查询参数")
public class RouteQueryDTO {

    @Schema(description = "关键词搜索")
    private String keyword;

    @Schema(description = "状态（0-规划中，1-进行中，2-已完成）")
    private Integer status;

    @Schema(description = "是否公开（0-私有，1-公开）")
    private Integer isPublic;

    @Schema(description = "页码")
    private Integer pageNum = 1;

    @Schema(description = "每页大小")
    private Integer pageSize = 10;
}
