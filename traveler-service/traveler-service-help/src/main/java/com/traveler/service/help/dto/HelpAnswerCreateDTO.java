package com.traveler.service.help.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
@Schema(description = "回答创建入参")
public class HelpAnswerCreateDTO {

    @NotNull(message = "求助ID不能为空")
    @Schema(description = "求助ID")
    private Long helpId;

    @NotBlank(message = "回答内容不能为空")
    @Size(max = 2000, message = "回答内容不能超过2000个字符")
    @Schema(description = "回答内容")
    private String content;
}
