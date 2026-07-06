package com.traveler.service.help.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Schema(description = "求助信息")
public class HelpVO {
    @Schema(description = "求助ID")
    private Long id;
    @Schema(description = "用户ID")
    private Long userId;
    @Schema(description = "景区ID")
    private Long scenicId;
    @Schema(description = "求助标题")
    private String title;
    @Schema(description = "求助内容")
    private String content;
    @Schema(description = "状态（0-求助中，1-已解决）")
    private Integer status;
    @Schema(description = "解决者用户ID")
    private Long solvedUserId;
    @Schema(description = "解决时间")
    private LocalDateTime solvedTime;
    @Schema(description = "创建时间")
    private LocalDateTime createdAt;
}
