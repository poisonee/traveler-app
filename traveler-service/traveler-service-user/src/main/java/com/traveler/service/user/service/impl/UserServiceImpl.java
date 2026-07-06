package com.traveler.service.user.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.traveler.common.core.BizException;
import com.traveler.common.core.ErrorCode;
import com.traveler.common.core.Result;
import com.traveler.common.security.JwtUtil;
import com.traveler.service.service.UserPasswordEncoder;
import com.traveler.service.user.dto.*;
import com.traveler.service.user.entity.User;
import com.traveler.service.user.mapper.UserMapper;
import com.traveler.service.user.service.UserService;
import com.traveler.service.user.vo.UserVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 用户服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserMapper userMapper;
    private final UserPasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    @Override
    @Transactional
    public Result<Long> register(UserRegisterDTO dto) {
        // 检查手机号是否已注册
        User existUser = userMapper.selectByPhone(dto.getPhone());
        if (existUser != null) {
            throw new BizException(ErrorCode.PHONE_ALREADY_BIND);
        }

        // 检查用户名是否已存在
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, dto.getUsername());
        if (userMapper.selectCount(wrapper) > 0) {
            throw new BizException(ErrorCode.USERNAME_EXISTS);
        }

        User user = new User();
        user.setUsername(dto.getUsername());
        user.setPhone(dto.getPhone());
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setStatus(0);
        user.setRole("USER");

        userMapper.insert(user);
        log.info("用户注册成功: {}", user.getId());
        return Result.success(user.getId());
    }

    @Override
    public Result<String> login(UserLoginDTO dto) {
        User user = userMapper.selectByPhone(dto.getPhone());
        if (user == null) {
            throw new BizException(ErrorCode.USER_NOT_FOUND);
        }

        if (user.getStatus() == 1) {
            throw new BizException(ErrorCode.ACCOUNT_DISABLED);
        }

        if (!passwordEncoder.matches(dto.getPassword(), user.getPassword())) {
            throw new BizException(ErrorCode.PASSWORD_ERROR);
        }

        String token = jwtUtil.generateToken(user.getUsername());
        log.info("用户登录成功: {}", user.getId());
        return Result.success(token);
    }

    @Override
    public Result<UserVO> getUserById(Long id) {
        User user = userMapper.selectById(id);
        if (user == null) {
            throw new BizException(ErrorCode.USER_NOT_FOUND);
        }
        UserVO vo = new UserVO();
        BeanUtils.copyProperties(user, vo);
        return Result.success(vo);
    }

    @Override
    public Result<UserVO> getUserByPhone(String phone) {
        User user = userMapper.selectByPhone(phone);
        if (user == null) {
            throw new BizException(ErrorCode.USER_NOT_FOUND);
        }
        UserVO vo = new UserVO();
        BeanUtils.copyProperties(user, vo);
        return Result.success(vo);
    }

    @Override
    @SuppressWarnings("unchecked")
    public Result<Page<UserVO>> getUsers(UserQueryDTO query) {
        Page<User> page = new Page<>(query.getPageNum(), query.getPageSize());
        IPage<UserVO> iPage = userMapper.selectPageVo(page, query);
        Page<UserVO> result = (Page<UserVO>) iPage;
        return Result.success(result);
    }

    @Override
    @Transactional
    public Result<Void> updateUser(Long id, UserUpdateDTO dto) {
        User user = userMapper.selectById(id);
        if (user == null) {
            throw new BizException(ErrorCode.USER_NOT_FOUND);
        }

        LambdaUpdateWrapper<User> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(User::getId, id);
        if (dto.getUsername() != null) {
            wrapper.set(User::getUsername, dto.getUsername());
        }
        if (dto.getAvatar() != null) {
            wrapper.set(User::getAvatar, dto.getAvatar());
        }
        userMapper.update(null, wrapper);
        return Result.success();
    }

    @Override
    @Transactional
    public Result<Void> disableUser(Long id) {
        User user = userMapper.selectById(id);
        if (user == null) {
            throw new BizException(ErrorCode.USER_NOT_FOUND);
        }

        LambdaUpdateWrapper<User> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(User::getId, id).set(User::getStatus, 1);
        userMapper.update(null, wrapper);
        return Result.success();
    }

    @Override
    @Transactional
    public Result<Void> enableUser(Long id) {
        User user = userMapper.selectById(id);
        if (user == null) {
            throw new BizException(ErrorCode.USER_NOT_FOUND);
        }

        LambdaUpdateWrapper<User> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(User::getId, id).set(User::getStatus, 0);
        userMapper.update(null, wrapper);
        return Result.success();
    }

    @Override
    @Transactional
    public Result<Void> updatePassword(Long id, String oldPassword, String newPassword) {
        User user = userMapper.selectById(id);
        if (user == null) {
            throw new BizException(ErrorCode.USER_NOT_FOUND);
        }

        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            throw new BizException(ErrorCode.PASSWORD_ERROR);
        }

        LambdaUpdateWrapper<User> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(User::getId, id).set(User::getPassword, passwordEncoder.encode(newPassword));
        userMapper.update(null, wrapper);
        return Result.success();
    }

    @Override
    @Transactional
    public Result<String> uploadAvatar(Long id, String avatarUrl) {
        User user = userMapper.selectById(id);
        if (user == null) {
            throw new BizException(ErrorCode.USER_NOT_FOUND);
        }

        LambdaUpdateWrapper<User> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(User::getId, id).set(User::getAvatar, avatarUrl);
        userMapper.update(null, wrapper);
        return Result.success(avatarUrl);
    }
}
