package com.traveler.service.merchant.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

/**
 * 餐饮创建DTO
 */
@Data
@Schema(description = "餐饮创建入参")
public class RestaurantCreateDTO {

    @NotBlank(message = "餐饮名称不能为空")
    @Schema(description = "餐饮名称")
    private String name;

    @NotBlank(message = "餐饮类型不能为空")
    @Schema(description = "餐饮类型")
    private String type;

    @NotBlank(message = "地址不能为空")
    @Schema(description = "地址")
    private String address;

    @NotBlank(message = "城市不能为空")
    @Schema(description = "城市")
    private String city;

    @Schema(description = "经度")
    private BigDecimal longitude;

    @Schema(description = "纬度")
    private BigDecimal latitude;

    @Schema(description = "图片（JSON字符串）")
    private String images;

    @Schema(description = "描述")
    private String description;

    @DecimalMin(value = "0", message = "人均价格不能为负数")
    @Schema(description = "人均价格")
    private BigDecimal avgPrice;

    @Schema(description = "联系电话")
    private String phone;

    @Schema(description = "营业时间")
    private String openTime;

    @Schema(description = "特色菜品")
    private String specialDishes;

    @NotNull(message = "商家ID不能为空")
    @Schema(description = "关联商家ID")
    private Long merchantId;
}
