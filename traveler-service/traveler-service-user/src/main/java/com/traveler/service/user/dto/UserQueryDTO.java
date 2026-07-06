package com.traveler.service.user.dto;

import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 用户查询DTO
 */
@Data
@Schema(description = "用户查询参数")
public class UserQueryDTO {

    @Schema(description = "用户名")
    private String username;

    @Schema(description = "手机号")
    private String phone;

    @Schema(description = "状态（0-正常，1-禁用）")
    private Integer status;

    @Schema(description = "角色（USER-普通用户，ADMIN-管理员）")
    private String role;

    @Schema(description = "页码")
    private Integer pageNum = 1;

    @Schema(description = "每页大小")
    private Integer pageSize = 10;
}