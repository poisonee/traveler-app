package com.traveler.service.social.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.traveler.service.social.entity.SocialPost;
import com.traveler.service.social.vo.PostVO;
import com.traveler.service.social.dto.PostQueryDTO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 动态Mapper接口
 */
@Mapper
public interface SocialPostMapper extends BaseMapper<SocialPost> {

    /**
     * 分页查询动态
     */
    IPage<PostVO> selectPageVo(Page<SocialPost> page, @Param("query") PostQueryDTO query);
}
