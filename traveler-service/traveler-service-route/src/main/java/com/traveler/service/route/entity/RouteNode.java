package com.traveler.service.route.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.experimental.Accessors;

import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * 路线节点实体类
 */
@Data
@Accessors(chain = true)
@TableName("route_node")
public class RouteNode {

    /** 节点ID */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 路线ID */
    private Long routeId;

    /** 节点序号 */
    private Integer sequence;

    /** 景区ID */
    private Long scenicId;

    /** 节点名称 */
    private String name;

    /** 到达时间 */
    private LocalTime arriveTime;

    /** 离开时间 */
    private LocalTime leaveTime;

    /** 备注 */
    private String remark;

    /** 创建时间 */
    private LocalDateTime createdAt;

    /** 更新时间 */
    private LocalDateTime updatedAt;
}
