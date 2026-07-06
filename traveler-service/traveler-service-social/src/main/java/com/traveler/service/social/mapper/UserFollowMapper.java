package com.traveler.service.social.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.traveler.service.social.entity.UserFollow;
import org.apache.ibatis.annotations.Mapper;

/**
 * 关注Mapper接口
 */
@Mapper
public interface UserFollowMapper extends BaseMapper<UserFollow> {
}
