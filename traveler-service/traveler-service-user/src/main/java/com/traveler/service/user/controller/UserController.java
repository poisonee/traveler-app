package com.traveler.service.user.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.traveler.common.core.*;
import com.traveler.service.user.dto.*;
import com.traveler.service.user.service.UserService;
import com.traveler.service.user.vo.UserVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

/**
 * 用户控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/user")
@Tag(name = "用户管理", description = "用户相关接口")
public class UserController {

    @Autowired
    private UserService userService;

    @PostMapping("/register")
    @Operation(summary = "用户注册", description = "手机号注册新用户")
    @Idempotent(key = "user:register", expire = 5000, message = "重复注册，请稍后重试")
    public Result<Long> register(@Valid @RequestBody UserRegisterDTO dto) {
        return userService.register(dto);
    }

    @PostMapping("/login")
    @Operation(summary = "用户登录", description = "手机号登录")
    public Result<String> login(@Valid @RequestBody UserLoginDTO dto) {
        return userService.login(dto);
    }

    @GetMapping("/{id}")
    @Operation(summary = "获取用户信息", description = "根据ID获取用户信息")
    @Cache(key = "user:{id}", expire = 300)
    public Result<UserVO> getUserById(@PathVariable Long id) {
        return userService.getUserById(id);
    }

    @GetMapping("/phone/{phone}")
    @Operation(summary = "根据手机号获取用户信息", description = "根据手机号获取用户信息")
    @Cache(key = "user:phone:{phone}", expire = 300)
    public Result<UserVO> getUserByPhone(@PathVariable String phone) {
        return userService.getUserByPhone(phone);
    }

    @GetMapping("/page")
    @Operation(summary = "分页查询用户", description = "分页查询用户列表")
    @RateLimit(value = 100, window = 60)
    public Result<Page<UserVO>> getUsers(UserQueryDTO query) {
        return userService.getUsers(query);
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新用户信息", description = "更新用户信息")
    @CacheEvict(key = "user:{id}")
    public Result<Void> updateUser(@PathVariable Long id, @Valid @RequestBody UserUpdateDTO dto) {
        return userService.updateUser(id, dto);
    }

    @PutMapping("/{id}/disable")
    @Operation(summary = "禁用用户", description = "禁用指定用户")
    @CacheEvict(key = "user:{id}")
    public Result<Void> disableUser(@PathVariable Long id) {
        return userService.disableUser(id);
    }

    @PutMapping("/{id}/enable")
    @Operation(summary = "启用用户", description = "启用指定用户")
    @CacheEvict(key = "user:{id}")
    public Result<Void> enableUser(@PathVariable Long id) {
        return userService.enableUser(id);
    }

    @PutMapping("/{id}/password")
    @Operation(summary = "修改密码", description = "修改用户密码")
    public Result<Void> updatePassword(@PathVariable Long id,
                                     @RequestParam String oldPassword,
                                     @RequestParam String newPassword) {
        return userService.updatePassword(id, oldPassword, newPassword);
    }

    @PutMapping("/{id}/avatar")
    @Operation(summary = "上传头像", description = "上传用户头像")
    @CacheEvict(key = "user:{id}")
    public Result<String> uploadAvatar(@PathVariable Long id,
                                     @RequestParam String avatarUrl) {
        return userService.uploadAvatar(id, avatarUrl);
    }
}