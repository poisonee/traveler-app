package com.traveler.service.help.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
@Schema(description = "求助创建入参")
public class HelpCreateDTO {

    @NotBlank(message = "求助标题不能为空")
    @Size(max = 100, message = "求助标题不能超过100个字符")
    @Schema(description = "求助标题")
    private String title;

    @NotBlank(message = "求助内容不能为空")
    @Size(max = 2000, message = "求助内容不能超过2000个字符")
    @Schema(description = "求助内容")
    private String content;

    @Schema(description = "景区ID")
    private Long scenicId;
}
