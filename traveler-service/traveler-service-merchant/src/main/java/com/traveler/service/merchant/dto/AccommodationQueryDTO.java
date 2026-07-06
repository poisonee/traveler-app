package com.traveler.service.merchant.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 住宿查询DTO
 */
@Data
@Schema(description = "住宿查询参数")
public class AccommodationQueryDTO {

    @Schema(description = "关键词搜索")
    private String keyword;

    @Schema(description = "城市")
    private String city;

    @Schema(description = "住宿类型")
    private String type;

    @Schema(description = "状态（0-正常，1-禁用）")
    private Integer status;

    @Schema(description = "关联商家ID")
    private Long merchantId;

    @Schema(description = "最低价格筛选")
    private BigDecimal priceMin;

    @Schema(description = "最高价格筛选")
    private BigDecimal priceMax;

    @Schema(description = "页码")
    private Integer pageNum = 1;

    @Schema(description = "每页大小")
    private Integer pageSize = 10;
}
