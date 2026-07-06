package com.traveler.service.scenic.dto;

import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 景区查询DTO
 */
@Data
@Schema(description = "景区查询参数")
public class ScenicSpotQueryDTO {

    @Schema(description = "关键词搜索")
    private String keyword;

    @Schema(description = "状态（0-开放，1-关闭）")
    private Integer status;

    @Schema(description = "页码")
    private Integer pageNum = 1;

    @Schema(description = "每页大小")
    private Integer pageSize = 10;
}