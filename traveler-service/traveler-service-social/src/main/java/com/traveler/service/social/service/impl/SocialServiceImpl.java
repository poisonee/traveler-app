package com.traveler.service.social.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.traveler.common.core.BizException;
import com.traveler.common.core.ErrorCode;
import com.traveler.common.core.Result;
import com.traveler.service.social.dto.*;
import com.traveler.service.social.entity.*;
import com.traveler.service.social.mapper.*;
import com.traveler.service.social.service.SocialService;
import com.traveler.service.social.vo.*;
import com.traveler.service.user.vo.UserVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

/**
 * 社交服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SocialServiceImpl implements SocialService {

    private final SocialPostMapper socialPostMapper;
    private final CommentMapper commentMapper;
    private final UserLikeMapper userLikeMapper;
    private final UserFollowMapper userFollowMapper;

    @Override
    @Transactional
    public Result<Long> createPost(PostCreateDTO dto, Long userId) {
        SocialPost post = new SocialPost();
        post.setUserId(userId);
        post.setTitle(dto.getTitle());
        post.setContent(dto.getContent());
        post.setImageUrls(dto.getImageUrls());
        post.setScenicId(dto.getScenicId());
        post.setLikeCount(0);
        post.setCommentCount(0);
        post.setStatus(0);

        socialPostMapper.insert(post);
        log.info("动态创建成功: {}", post.getId());
        return Result.success(post.getId());
    }

    @Override
    public Result<PostVO> getPostById(Long id) {
        SocialPost post = socialPostMapper.selectById(id);
        if (post == null || post.getStatus() == 1) {
            throw new BizException(ErrorCode.POST_NOT_FOUND);
        }
        PostVO vo = new PostVO();
        BeanUtils.copyProperties(post, vo);
        return Result.success(vo);
    }

    @Override
    @SuppressWarnings("unchecked")
    public Result<Page<PostVO>> getPosts(PostQueryDTO query) {
        Page<SocialPost> page = new Page<>(query.getPageNum(), query.getPageSize());
        IPage<PostVO> iPage = socialPostMapper.selectPageVo(page, query);
        Page<PostVO> result = (Page<PostVO>) iPage;
        return Result.success(result);
    }

    @Override
    @Transactional
    public Result<Void> deletePost(Long id, Long userId) {
        SocialPost post = socialPostMapper.selectById(id);
        if (post == null) {
            throw new BizException(ErrorCode.POST_NOT_FOUND);
        }

        // 验证是否为作者本人
        if (!post.getUserId().equals(userId)) {
            throw new BizException(ErrorCode.FORBIDDEN);
        }

        LambdaUpdateWrapper<SocialPost> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(SocialPost::getId, id).set(SocialPost::getStatus, 1);
        socialPostMapper.update(null, wrapper);
        log.info("动态删除成功: {}", id);
        return Result.success();
    }

    @Override
    @Transactional
    public Result<Void> likePost(Long postId, Long userId) {
        // 检查动态是否存在
        SocialPost post = socialPostMapper.selectById(postId);
        if (post == null || post.getStatus() == 1) {
            throw new BizException(ErrorCode.POST_NOT_FOUND);
        }

        // 幂等：已点赞则直接返回成功
        LambdaQueryWrapper<UserLike> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(UserLike::getUserId, userId).eq(UserLike::getPostId, postId);
        if (userLikeMapper.selectCount(queryWrapper) > 0) {
            return Result.success();
        }

        UserLike userLike = new UserLike();
        userLike.setUserId(userId);
        userLike.setPostId(postId);
        userLikeMapper.insert(userLike);

        LambdaUpdateWrapper<SocialPost> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(SocialPost::getId, postId)
                .setSql("like_count = like_count + 1");
        socialPostMapper.update(null, updateWrapper);

        log.info("用户 {} 点赞动态 {}", userId, postId);
        return Result.success();
    }

    @Override
    @Transactional
    public Result<Void> unlikePost(Long postId, Long userId) {
        // 检查动态是否存在
        SocialPost post = socialPostMapper.selectById(postId);
        if (post == null || post.getStatus() == 1) {
            throw new BizException(ErrorCode.POST_NOT_FOUND);
        }

        // 幂等：未点赞则直接返回成功
        LambdaQueryWrapper<UserLike> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(UserLike::getUserId, userId).eq(UserLike::getPostId, postId);
        if (userLikeMapper.selectCount(queryWrapper) == 0) {
            return Result.success();
        }

        userLikeMapper.delete(queryWrapper);

        // 更新动态点赞数
        LambdaUpdateWrapper<SocialPost> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(SocialPost::getId, postId)
                .setSql("like_count = like_count - 1");
        socialPostMapper.update(null, updateWrapper);

        log.info("用户 {} 取消点赞动态 {}", userId, postId);
        return Result.success();
    }

    @Override
    @Transactional
    public Result<Long> createComment(CommentCreateDTO dto, Long userId) {
        // 检查动态是否存在
        SocialPost post = socialPostMapper.selectById(dto.getPostId());
        if (post == null || post.getStatus() == 1) {
            throw new BizException(ErrorCode.POST_NOT_FOUND);
        }

        // 如果是回复评论，检查父评论是否存在
        if (dto.getParentId() != null) {
            Comment parentComment = commentMapper.selectById(dto.getParentId());
            if (parentComment == null) {
                throw new BizException(ErrorCode.COMMENT_NOT_FOUND);
            }
        }

        Comment comment = new Comment();
        comment.setPostId(dto.getPostId());
        comment.setUserId(userId);
        comment.setContent(dto.getContent());
        comment.setParentId(dto.getParentId());
        comment.setLikeCount(0);

        commentMapper.insert(comment);

        // 更新动态评论数
        LambdaUpdateWrapper<SocialPost> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(SocialPost::getId, dto.getPostId())
                .setSql("comment_count = comment_count + 1");
        socialPostMapper.update(null, updateWrapper);

        log.info("用户 {} 评论动态 {}: {}", userId, dto.getPostId(), comment.getId());
        return Result.success(comment.getId());
    }

    @Override
    @SuppressWarnings("unchecked")
    public Result<Page<CommentVO>> getComments(Long postId, Integer pageNum, Integer pageSize) {
        Page<Comment> page = new Page<>(pageNum, pageSize);
        IPage<CommentVO> iPage = commentMapper.selectByPostId(page, postId);
        Page<CommentVO> result = (Page<CommentVO>) iPage;
        return Result.success(result);
    }

    @Override
    @Transactional
    public Result<Void> deleteComment(Long id, Long userId) {
        Comment comment = commentMapper.selectById(id);
        if (comment == null) {
            throw new BizException(ErrorCode.COMMENT_NOT_FOUND);
        }

        // 验证是否为作者本人
        if (!comment.getUserId().equals(userId)) {
            throw new BizException(ErrorCode.FORBIDDEN);
        }

        commentMapper.deleteById(id);

        // 更新动态评论数
        LambdaUpdateWrapper<SocialPost> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(SocialPost::getId, comment.getPostId())
                .setSql("comment_count = comment_count - 1");
        socialPostMapper.update(null, updateWrapper);

        log.info("用户 {} 删除评论 {}，动态 {}", userId, id, comment.getPostId());
        return Result.success();
    }

    @Override
    @Transactional
    public Result<Void> followUser(Long followUserId, Long userId) {
        // 不能关注自己
        if (followUserId.equals(userId)) {
            throw new BizException(ErrorCode.BAD_REQUEST.getCode(), "不能关注自己");
        }

        // 检查是否已关注
        LambdaQueryWrapper<UserFollow> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(UserFollow::getUserId, userId).eq(UserFollow::getFollowUserId, followUserId);
        if (userFollowMapper.selectCount(queryWrapper) > 0) {
            throw new BizException(ErrorCode.BAD_REQUEST.getCode(), "已关注该用户");
        }

        UserFollow userFollow = new UserFollow();
        userFollow.setUserId(userId);
        userFollow.setFollowUserId(followUserId);
        userFollowMapper.insert(userFollow);

        log.info("用户 {} 关注用户 {}", userId, followUserId);
        return Result.success();
    }

    @Override
    @Transactional
    public Result<Void> unfollowUser(Long followUserId, Long userId) {
        // 检查是否已关注
        LambdaQueryWrapper<UserFollow> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(UserFollow::getUserId, userId).eq(UserFollow::getFollowUserId, followUserId);
        if (userFollowMapper.selectCount(queryWrapper) == 0) {
            throw new BizException(ErrorCode.BAD_REQUEST.getCode(), "未关注该用户");
        }

        userFollowMapper.delete(queryWrapper);

        log.info("用户 {} 取消关注用户 {}", userId, followUserId);
        return Result.success();
    }

    @Override
    public Result<Page<UserVO>> getFollowers(Long userId, Integer pageNum, Integer pageSize) {
        // 查询关注了userId的用户列表（粉丝）
        Page<UserFollow> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<UserFollow> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserFollow::getFollowUserId, userId).orderByDesc(UserFollow::getCreatedAt);
        IPage<UserFollow> followPage = userFollowMapper.selectPage(page, wrapper);

        // 转换为简单UserVO（无UserMapper调用，使用模拟数据）
        Page<UserVO> result = new Page<>(pageNum, pageSize);
        result.setTotal(followPage.getTotal());
        List<UserVO> voList = new ArrayList<>();
        for (UserFollow follow : followPage.getRecords()) {
            UserVO vo = new UserVO();
            vo.setId(follow.getUserId());
            vo.setUsername("user_" + follow.getUserId());
            voList.add(vo);
        }
        result.setRecords(voList);
        return Result.success(result);
    }

    @Override
    public Result<Page<UserVO>> getFollowing(Long userId, Integer pageNum, Integer pageSize) {
        // 查询userId关注的用户列表（关注）
        Page<UserFollow> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<UserFollow> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserFollow::getUserId, userId).orderByDesc(UserFollow::getCreatedAt);
        IPage<UserFollow> followPage = userFollowMapper.selectPage(page, wrapper);

        // 转换为简单UserVO（无UserMapper调用，使用模拟数据）
        Page<UserVO> result = new Page<>(pageNum, pageSize);
        result.setTotal(followPage.getTotal());
        List<UserVO> voList = new ArrayList<>();
        for (UserFollow follow : followPage.getRecords()) {
            UserVO vo = new UserVO();
            vo.setId(follow.getFollowUserId());
            vo.setUsername("user_" + follow.getFollowUserId());
            voList.add(vo);
        }
        result.setRecords(voList);
        return Result.success(result);
    }
}
