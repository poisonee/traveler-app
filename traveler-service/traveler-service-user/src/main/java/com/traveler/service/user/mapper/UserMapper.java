package com.traveler.service.user.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.traveler.service.user.entity.User;
import com.traveler.service.user.vo.UserVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.traveler.service.user.dto.UserQueryDTO;
/**
 * 用户Mapper接口
 */
@Mapper
public interface UserMapper extends BaseMapper<User> {

    /**
     * 根据手机号查询用户
     */
    User selectByPhone(@Param("phone") String phone);

    /**
     * 分页查询用户
     */
    IPage<UserVO> selectPageVo(Page<User> page, @Param("query") UserQueryDTO query);

    /**
     * 查询用户总数
     */
    int selectCountByStatus(@Param("status") Integer status);
}