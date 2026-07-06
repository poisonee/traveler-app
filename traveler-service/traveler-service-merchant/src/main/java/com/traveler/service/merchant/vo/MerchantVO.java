package com.traveler.service.merchant.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Schema(description = "商家信息")
public class MerchantVO {
    @Schema(description = "商家ID")
    private Long id;
    @Schema(description = "商家名称")
    private String name;
    @Schema(description = "商家描述")
    private String description;
    @Schema(description = "商家地址")
    private String address;
    @Schema(description = "联系电话")
    private String phone;
    @Schema(description = "状态")
    private Integer status;
    @Schema(description = "关联用户ID")
    private Long userId;
    @Schema(description = "创建时间")
    private LocalDateTime createdAt;
}
