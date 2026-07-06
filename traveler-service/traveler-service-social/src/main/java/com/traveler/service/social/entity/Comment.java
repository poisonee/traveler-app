package com.traveler.service.social.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.experimental.Accessors;

import java.time.LocalDateTime;

/**
 * 评论实体类
 */
@Data
@Accessors(chain = true)
@TableName("comment")
public class Comment {

    /** 评论ID */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 动态ID */
    private Long postId;

    /** 用户ID */
    private Long userId;

    /** 评论内容 */
    private String content;

    /** 父评论ID */
    private Long parentId;

    /** 点赞数 */
    private Integer likeCount;

    /** 创建时间 */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    /** 更新时间 */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
}
