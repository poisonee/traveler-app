package com.traveler.service.route.dto;

import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * 路线创建DTO
 */
@Data
@Schema(description = "路线创建入参")
public class RouteCreateDTO {

    @NotBlank(message = "路线名称不能为空")
    @Size(max = 100, message = "路线名称不能超过100个字符")
    @Schema(description = "路线名称")
    private String name;

    @Size(max = 500, message = "路线描述不能超过500个字符")
    @Schema(description = "路线描述")
    private String description;

    @NotNull(message = "路线天数不能为空")
    @Min(value = 1, message = "路线天数至少为1天")
    @Max(value = 30, message = "路线天数不能超过30天")
    @Schema(description = "路线天数")
    private Integer days;

    @Schema(description = "出行日期")
    private LocalDate travelDate;

    @Schema(description = "预算金额")
    private BigDecimal budget;

    @Schema(description = "是否公开（0-私有，1-公开）")
    private Integer isPublic = 0;

    @NotEmpty(message = "路线节点不能为空")
    @Schema(description = "路线节点列表")
    private List<RouteNodeDTO> nodes;

    @Schema(description = "时间戳（用于幂等）")
    private Long timestamp;
}
