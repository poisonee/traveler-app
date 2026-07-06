package com.traveler.service.user.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.traveler.common.core.Result;
import com.traveler.service.user.dto.*;
import com.traveler.service.user.vo.UserVO;

/**
 * 用户服务接口
 */
public interface UserService {

    /**
     * 用户注册
     */
    Result<Long> register(UserRegisterDTO dto);

    /**
     * 用户登录
     */
    Result<String> login(UserLoginDTO dto);

    /**
     * 根据ID获取用户信息
     */
    Result<UserVO> getUserById(Long id);

    /**
     * 根据手机号获取用户信息
     */
    Result<UserVO> getUserByPhone(String phone);

    /**
     * 分页查询用户
     */
    Result<Page<UserVO>> getUsers(UserQueryDTO query);

    /**
     * 更新用户信息
     */
    Result<Void> updateUser(Long id, UserUpdateDTO dto);

    /**
     * 禁用用户
     */
    Result<Void> disableUser(Long id);

    /**
     * 启用用户
     */
    Result<Void> enableUser(Long id);

    /**
     * 修改密码
     */
    Result<Void> updatePassword(Long id, String oldPassword, String newPassword);

    /**
     * 上传头像
     */
    Result<String> uploadAvatar(Long id, String avatarUrl);
}