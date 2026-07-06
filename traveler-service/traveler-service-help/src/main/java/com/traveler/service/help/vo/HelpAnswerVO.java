package com.traveler.service.help.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Schema(description = "回答信息")
public class HelpAnswerVO {
    @Schema(description = "回答ID")
    private Long id;
    @Schema(description = "求助ID")
    private Long helpId;
    @Schema(description = "用户ID")
    private Long userId;
    @Schema(description = "回答内容")
    private String content;
    @Schema(description = "创建时间")
    private LocalDateTime createdAt;
}
