package com.traveler.service.user.dto;

import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

import jakarta.validation.constraints.Pattern;

/**
 * 用户更新DTO
 */
@Data
@Schema(description = "用户更新入参")
public class UserUpdateDTO {

    @Pattern(regexp = "^[a-zA-Z0-9_]{2,20}$", message = "用户名长度2-20位，只能包含字母、数字、下划线")
    @Schema(description = "用户名")
    private String username;

    @Pattern(regexp = "^https?://.*\\.(jpg|jpeg|png|gif)$", message = "头像URL格式错误")
    @Schema(description = "头像URL")
    private String avatar;
}