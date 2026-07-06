package com.traveler.service.route.vo;

import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 路线VO
 */
@Data
@Schema(description = "路线信息")
public class RouteVO {

    @Schema(description = "路线ID")
    private Long id;

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "路线名称")
    private String name;

    @Schema(description = "路线描述")
    private String description;

    @Schema(description = "路线天数")
    private Integer days;

    @Schema(description = "出行日期")
    private LocalDate travelDate;

    @Schema(description = "预算金额")
    private BigDecimal budget;

    @Schema(description = "路线类型")
    private String type;

    @Schema(description = "是否公开")
    private Integer isPublic;

    @Schema(description = "状态（0-规划中，1-进行中，2-已完成）")
    private Integer status;

    @Schema(description = "创建时间")
    private LocalDateTime createdAt;

    @Schema(description = "路线节点列表")
    private List<RouteNodeVO> nodes;
}
