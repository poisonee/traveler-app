package com.traveler.service.route.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.experimental.Accessors;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 旅游路线实体类
 */
@Data
@Accessors(chain = true)
@TableName("travel_route")
public class TravelRoute {

    /** 路线ID */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 用户ID */
    private Long userId;

    /** 路线名称 */
    private String name;

    /** 路线描述 */
    private String description;

    /** 路线天数 */
    private Integer days;

    /** 出行日期 */
    private LocalDate travelDate;

    /** 预算金额 */
    private BigDecimal budget;

    /** 路线类型 */
    private String type;

    /** 是否公开 */
    private Integer isPublic;

    /** 状态（0-规划中，1-进行中，2-已完成） */
    private Integer status;

    /** 创建时间 */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    /** 更新时间 */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;

    /** 逻辑删除标记（0-未删除，1-已删除） */
    @TableLogic
    private Integer deleted;

    /** 版本号（乐观锁） */
    @Version
    private Integer version;
}
