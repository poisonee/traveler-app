package com.traveler.service.social.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.experimental.Accessors;

import java.time.LocalDateTime;

/**
 * 社交动态实体类
 */
@Data
@Accessors(chain = true)
@TableName("post")
public class SocialPost {

    /** 动态ID */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 用户ID */
    private Long userId;

    /** 景区ID */
    private Long scenicId;

    /** 动态标题 */
    private String title;

    /** 动态内容 */
    private String content;

    /** 图片URL列表（JSON格式） */
    private String imageUrls;

    /** 点赞数 */
    private Integer likeCount;

    /** 评论数 */
    private Integer commentCount;

    /** 状态（0-公开，1-删除） */
    private Integer status;

    /** 创建时间 */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    /** 更新时间 */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
}
