package com.traveler.service.user.vo;

import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

/**
 * 用户VO
 */
@Data
@Schema(description = "用户信息")
public class UserVO {

    @Schema(description = "用户ID")
    private Long id;

    @Schema(description = "用户名")
    private String username;

    @Schema(description = "手机号")
    private String phone;

    @Schema(description = "头像URL")
    private String avatar;

    @Schema(description = "状态（0-正常，1-禁用）")
    private Integer status;

    @Schema(description = "角色")
    private String role;

    @Schema(description = "注册时间")
    private LocalDateTime createdAt;
}