package com.traveler.service.social.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.traveler.service.social.entity.UserLike;
import org.apache.ibatis.annotations.Mapper;

/**
 * 点赞Mapper接口
 */
@Mapper
public interface UserLikeMapper extends BaseMapper<UserLike> {
}
