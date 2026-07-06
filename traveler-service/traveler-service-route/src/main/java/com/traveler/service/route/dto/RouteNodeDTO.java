package com.traveler.service.route.dto;

import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalTime;

/**
 * 路线节点DTO
 */
@Data
@Schema(description = "路线节点入参")
public class RouteNodeDTO {

    @NotNull(message = "节点序号不能为空")
    @Schema(description = "节点序号")
    private Integer sequence;

    @Schema(description = "景区ID")
    private Long scenicId;

    @NotBlank(message = "节点名称不能为空")
    @Schema(description = "节点名称")
    private String name;

    @Schema(description = "到达时间")
    private LocalTime arriveTime;

    @Schema(description = "离开时间")
    private LocalTime leaveTime;

    @Schema(description = "备注")
    private String remark;
}
