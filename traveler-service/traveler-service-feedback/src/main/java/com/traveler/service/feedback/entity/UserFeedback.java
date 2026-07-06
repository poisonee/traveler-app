package com.traveler.service.feedback.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.experimental.Accessors;

import java.time.LocalDateTime;

/**
 * 用户反馈实体类
 */
@Data
@Accessors(chain = true)
@TableName("feedback")
public class UserFeedback {

    /** 反馈ID */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 用户ID */
    private Long userId;

    /** 反馈类型 */
    private String type;

    /** 反馈标题 */
    private String title;

    /** 反馈内容 */
    private String content;

    /** 反馈状态（0-待处理，1-处理中，2-已完成） */
    private Integer status;

    /** 回复内容 */
    private String replyContent;

    /** 创建时间 */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    /** 更新时间 */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
}
