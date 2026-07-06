package com.traveler.service.scenic.dto;

import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import jakarta.validation.constraints.*;

/**
 * 景区创建DTO
 */
@Data
@Schema(description = "景区创建入参")
public class ScenicSpotCreateDTO {

    @NotBlank(message = "景区名称不能为空")
    @Size(max = 100, message = "景区名称不能超过100个字符")
    @Schema(description = "景区名称")
    private String name;

    @NotBlank(message = "景区描述不能为空")
    @Size(max = 1000, message = "景区描述不能超过1000个字符")
    @Schema(description = "景区描述")
    private String description;

    @NotBlank(message = "景区图片不能为空")
    @Pattern(regexp = "^https?://.*\\.(jpg|jpeg|png|gif)$", message = "图片格式错误")
    @Schema(description = "景区图片")
    private String imageUrl;

    @NotBlank(message = "地址不能为空")
    @Size(max = 200, message = "地址不能超过200个字符")
    @Schema(description = "地址")
    private String address;

    @Schema(description = "经度")
    private BigDecimal longitude;

    @Schema(description = "纬度")
    private BigDecimal latitude;

    @Pattern(regexp = "^1[3-9]\\d{8,10}$", message = "联系电话格式错误")
    @Schema(description = "联系电话")
    private String phone;

    @Schema(description = "开放时间")
    private String openTime;

    @DecimalMin(value = "0.00", message = "门票价格不能为负数")
    @DecimalMax(value = "999999.99", message = "门票价格不能超过999999.99")
    @Schema(description = "门票价格")
    private BigDecimal ticketPrice;

    @Min(value = 1, message = "最大承载量必须大于0")
    @Schema(description = "最大承载量")
    private Integer maxCapacity;
}