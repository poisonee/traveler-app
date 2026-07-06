package com.traveler.service.merchant.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

/**
 * 住宿创建DTO
 */
@Data
@Schema(description = "住宿创建入参")
public class AccommodationCreateDTO {

    @NotBlank(message = "住宿名称不能为空")
    @Size(max = 100, message = "住宿名称不能超过100个字符")
    @Schema(description = "住宿名称")
    private String name;

    @NotBlank(message = "住宿类型不能为空")
    @Schema(description = "住宿类型")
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

    @DecimalMin(value = "0", message = "最低价格不能为负数")
    @Schema(description = "最低价格")
    private BigDecimal minPrice;

    @DecimalMin(value = "0", message = "最高价格不能为负数")
    @Schema(description = "最高价格")
    private BigDecimal maxPrice;

    @Schema(description = "联系电话")
    private String phone;

    @Schema(description = "设施（JSON字符串）")
    private String facilities;

    @NotNull(message = "商家ID不能为空")
    @Schema(description = "关联商家ID")
    private Long merchantId;
}
