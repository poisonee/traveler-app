package com.traveler.service.scenic.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.experimental.Accessors;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 景区实体类
 */
@Data
@Accessors(chain = true)
@TableName("scenic_spot")
public class ScenicSpot {

    /** 景区ID */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 景区名称 */
    private String name;

    /** 景区描述 */
    private String description;

    /** 景区图片 */
    private String imageUrl;

    /** 地址 */
    private String address;

    /** 经度 */
    private BigDecimal longitude;

    /** 纬度 */
    private BigDecimal latitude;

    /** 联系电话 */
    private String phone;

    /** 开放时间 */
    private String openTime;

    /** 门票价格 */
    private BigDecimal ticketPrice;

    /** 最大承载量 */
    private Integer maxCapacity;

    /** 当前客流 */
    private Integer currentVisitors;

    /** 景区状态（0-开放，1-关闭） */
    private Integer status;

    /** 创建者ID */
    private Long userId;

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