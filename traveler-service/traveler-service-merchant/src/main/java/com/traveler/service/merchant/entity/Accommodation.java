package com.traveler.service.merchant.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.experimental.Accessors;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 住宿实体类
 */
@Data
@Accessors(chain = true)
@TableName("accommodation")
public class Accommodation {

    /** 住宿ID */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 住宿名称 */
    private String name;

    /** 住宿类型 */
    private String type;

    /** 地址 */
    private String address;

    /** 城市 */
    private String city;

    /** 经度 */
    private BigDecimal longitude;

    /** 纬度 */
    private BigDecimal latitude;

    /** 图片（JSON字符串） */
    private String images;

    /** 描述 */
    private String description;

    /** 最低价格 */
    private BigDecimal minPrice;

    /** 最高价格 */
    private BigDecimal maxPrice;

    /** 评分 */
    private BigDecimal rating;

    /** 评分数量 */
    private Integer ratingCount;

    /** 联系电话 */
    private String phone;

    /** 设施（JSON字符串） */
    private String facilities;

    /** 关联商家ID */
    private Long merchantId;

    /** 状态（0-正常，1-禁用） */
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
}
