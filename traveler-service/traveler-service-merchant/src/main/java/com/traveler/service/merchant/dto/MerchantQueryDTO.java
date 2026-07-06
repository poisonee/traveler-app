package com.traveler.service.merchant.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 商家查询DTO
 */
@Data
@Schema(description = "商家查询参数")
public class MerchantQueryDTO {

    @Schema(description = "关键词搜索")
    private String keyword;

    @Schema(description = "商家类型")
    private String type;

    @Schema(description = "状态（0-正常，1-禁用）")
    private Integer status;

    @Schema(description = "页码")
    private Integer pageNum = 1;

    @Schema(description = "每页大小")
    private Integer pageSize = 10;
}
