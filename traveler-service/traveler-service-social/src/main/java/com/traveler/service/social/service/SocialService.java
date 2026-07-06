package com.traveler.service.social.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.traveler.common.core.Result;
import com.traveler.service.social.dto.*;
import com.traveler.service.social.vo.*;
import com.traveler.service.user.vo.UserVO;

/**
 * 社交服务接口
 */
public interface SocialService {

    /**
     * 创建动态
     */
    Result<Long> createPost(PostCreateDTO dto, Long userId);

    /**
     * 获取动态详情
     */
    Result<PostVO> getPostById(Long id);

    /**
     * 分页查询动态
     */
    Result<Page<PostVO>> getPosts(PostQueryDTO query);

    /**
     * 删除动态
     */
    Result<Void> deletePost(Long id, Long userId);

    /**
     * 点赞动态
     */
    Result<Void> likePost(Long postId, Long userId);

    /**
     * 取消点赞动态
     */
    Result<Void> unlikePost(Long postId, Long userId);

    /**
     * 创建评论
     */
    Result<Long> createComment(CommentCreateDTO dto, Long userId);

    /**
     * 获取动态评论列表
     */
    Result<Page<CommentVO>> getComments(Long postId, Integer pageNum, Integer pageSize);

    /**
     * 删除评论
     */
    Result<Void> deleteComment(Long id, Long userId);

    /**
     * 关注用户
     */
    Result<Void> followUser(Long followUserId, Long userId);

    /**
     * 取消关注用户
     */
    Result<Void> unfollowUser(Long followUserId, Long userId);

    /**
     * 获取粉丝列表
     */
    Result<Page<UserVO>> getFollowers(Long userId, Integer pageNum, Integer pageSize);

    /**
     * 获取关注列表
     */
    Result<Page<UserVO>> getFollowing(Long userId, Integer pageNum, Integer pageSize);
}
