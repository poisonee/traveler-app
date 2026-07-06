package com.traveler.service.help.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.experimental.Accessors;

import java.time.LocalDateTime;

@Data
@Accessors(chain = true)
@TableName("help")
public class HelpRequest {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;

    private Long scenicId;

    private String title;

    private String content;

    /** 状态（0-求助中，1-已解决） */
    private Integer status;

    /** 解决者用户ID */
    private Long solvedUserId;

    /** 解决时间 */
    private LocalDateTime solvedTime;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
}
