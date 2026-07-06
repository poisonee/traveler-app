package com.traveler.service.help.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "求助查询参数")
public class HelpQueryDTO {

    @Schema(description = "搜索关键词")
    private String keyword;

    @Schema(description = "状态（0-求助中，1-已解决）")
    private Integer status;

    @Schema(description = "页码")
    private Integer pageNum = 1;

    @Schema(description = "每页大小")
    private Integer pageSize = 10;
}
