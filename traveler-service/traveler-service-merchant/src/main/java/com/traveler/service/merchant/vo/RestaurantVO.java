package com.traveler.service.merchant.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 餐饮VO
 */
@Data
@Schema(description = "餐饮信息")
public class RestaurantVO {

    @Schema(description = "餐饮ID")
    private Long id;

    @Schema(description = "餐饮名称")
    private String name;

    @Schema(description = "餐饮类型")
    private String type;

    @Schema(description = "地址")
    private String address;

    @Schema(description = "城市")
    private String city;

    @Schema(description = "经度")
    private BigDecimal longitude;

    @Schema(description = "纬度")
    private BigDecimal latitude;

    @Schema(description = "图片")
    private String images;

    @Schema(description = "描述")
    private String description;

    @Schema(description = "人均价格")
    private BigDecimal avgPrice;

    @Schema(description = "评分")
    private BigDecimal rating;

    @Schema(description = "评分数量")
    private Integer ratingCount;

    @Schema(description = "联系电话")
    private String phone;

    @Schema(description = "营业时间")
    private String openTime;

    @Schema(description = "特色菜品")
    private String specialDishes;

    @Schema(description = "关联商家ID")
    private Long merchantId;

    @Schema(description = "状态（0-正常，1-禁用）")
    private Integer status;

    @Schema(description = "创建时间")
    private LocalDateTime createdAt;
}
