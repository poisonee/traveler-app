package com.traveler.service.route.vo;

import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalTime;

/**
 * 路线节点VO
 */
@Data
@Schema(description = "路线节点信息")
public class RouteNodeVO {

    @Schema(description = "节点ID")
    private Long id;

    @Schema(description = "路线ID")
    private Long routeId;

    @Schema(description = "节点序号")
    private Integer sequence;

    @Schema(description = "景区ID")
    private Long scenicId;

    @Schema(description = "节点名称")
    private String name;

    @Schema(description = "到达时间")
    private LocalTime arriveTime;

    @Schema(description = "离开时间")
    private LocalTime leaveTime;

    @Schema(description = "备注")
    private String remark;
}
