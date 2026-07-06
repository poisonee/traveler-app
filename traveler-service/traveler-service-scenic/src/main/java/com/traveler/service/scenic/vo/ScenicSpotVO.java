package com.traveler.service.scenic.vo;

import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 景区VO
 */
@Data
@Schema(description = "景区信息")
public class ScenicSpotVO {

    @Schema(description = "景区ID")
    private Long id;

    @Schema(description = "景区名称")
    private String name;

    @Schema(description = "景区描述")
    private String description;

    @Schema(description = "景区图片")
    private String imageUrl;

    @Schema(description = "地址")
    private String address;

    @Schema(description = "经度")
    private BigDecimal longitude;

    @Schema(description = "纬度")
    private BigDecimal latitude;

    @Schema(description = "联系电话")
    private String phone;

    @Schema(description = "开放时间")
    private String openTime;

    @Schema(description = "门票价格")
    private BigDecimal ticketPrice;

    @Schema(description = "最大承载量")
    private Integer maxCapacity;

    @Schema(description = "当前客流")
    private Integer currentVisitors;

    @Schema(description = "状态（0-开放，1-关闭）")
    private Integer status;

    @Schema(description = "创建者ID")
    private Long userId;

    @Schema(description = "创建时间")
    private LocalDateTime createdAt;
}