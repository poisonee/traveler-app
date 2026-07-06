package com.traveler.service.merchant.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import jakarta.validation.constraints.NotBlank;

@Data
@Schema(description = "商家入驻申请入参")
public class MerchantApplyDTO {

    @NotBlank(message = "商家名称不能为空")
    @Schema(description = "商家名称")
    private String name;

    @Schema(description = "商家描述")
    private String description;

    @Schema(description = "商家地址")
    private String address;

    @Schema(description = "联系电话")
    private String phone;
}
