package com.traveler.service.social.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.traveler.common.core.*;
import com.traveler.service.social.dto.*;
import com.traveler.service.social.service.SocialService;
import com.traveler.service.social.vo.*;
import com.traveler.service.user.vo.UserVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

/**
 * 社交控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/social")
@Tag(name = "社交管理", description = "社交模块相关接口")
public class SocialController {

    /** 演示用硬编码用户ID（后续替换为认证上下文） */
    private static final Long DEMO_USER_ID = 1L;

    @Autowired
    private SocialService socialService;

    @PostMapping("/post")
    @Operation(summary = "创建动态", description = "发布一条新动态")
    @Idempotent(key = "social:post:create", expire = 5000, message = "重复发布，请稍后重试")
    public Result<Long> createPost(@Valid @RequestBody PostCreateDTO dto) {
        return socialService.createPost(dto, DEMO_USER_ID);
    }

    @GetMapping("/post/{id}")
    @Operation(summary = "获取动态详情", description = "根据ID获取动态详情")
    @Cache(key = "social:post:{id}", expire = 1800)
    public Result<PostVO> getPostById(@PathVariable Long id) {
        return socialService.getPostById(id);
    }

    @GetMapping("/post/page")
    @Operation(summary = "分页查询动态", description = "分页查询动态列表")
    @RateLimit(value = 100, window = 60)
    public Result<Page<PostVO>> getPosts(PostQueryDTO query) {
        return socialService.getPosts(query);
    }

    @DeleteMapping("/post/{id}")
    @Operation(summary = "删除动态", description = "删除指定动态（仅作者）")
    @CacheEvict(key = "social:post:{id}")
    public Result<Void> deletePost(@PathVariable Long id) {
        return socialService.deletePost(id, DEMO_USER_ID);
    }

    @PostMapping("/post/{id}/like")
    @Operation(summary = "点赞动态", description = "给指定动态点赞")
    @Idempotent(key = "social:like:{id}:{userId}", expire = 2000, message = "重复点赞，请稍后重试")
    public Result<Void> likePost(@PathVariable Long id) {
        return socialService.likePost(id, DEMO_USER_ID);
    }

    @DeleteMapping("/post/{id}/like")
    @Operation(summary = "取消点赞", description = "取消对指定动态的点赞")
    public Result<Void> unlikePost(@PathVariable Long id) {
        return socialService.unlikePost(id, DEMO_USER_ID);
    }

    @PostMapping("/comment")
    @Operation(summary = "创建评论", description = "发布一条评论")
    @Idempotent(key = "social:comment:create", expire = 5000, message = "重复评论，请稍后重试")
    public Result<Long> createComment(@Valid @RequestBody CommentCreateDTO dto) {
        return socialService.createComment(dto, DEMO_USER_ID);
    }

    @GetMapping("/comment/post/{postId}")
    @Operation(summary = "获取动态评论", description = "获取指定动态的评论列表")
    public Result<Page<CommentVO>> getComments(@PathVariable Long postId,
                                                @RequestParam(defaultValue = "1") Integer pageNum,
                                                @RequestParam(defaultValue = "10") Integer pageSize) {
        return socialService.getComments(postId, pageNum, pageSize);
    }

    @DeleteMapping("/comment/{id}")
    @Operation(summary = "删除评论", description = "删除指定评论（仅作者）")
    public Result<Void> deleteComment(@PathVariable Long id) {
        return socialService.deleteComment(id, DEMO_USER_ID);
    }

    @PostMapping("/follow/{followUserId}")
    @Operation(summary = "关注用户", description = "关注指定用户")
    @Idempotent(key = "social:follow:{followUserId}:{userId}", expire = 2000, message = "重复关注，请稍后重试")
    public Result<Void> followUser(@PathVariable Long followUserId) {
        return socialService.followUser(followUserId, DEMO_USER_ID);
    }

    @DeleteMapping("/follow/{followUserId}")
    @Operation(summary = "取消关注", description = "取消关注指定用户")
    public Result<Void> unfollowUser(@PathVariable Long followUserId) {
        return socialService.unfollowUser(followUserId, DEMO_USER_ID);
    }

    @GetMapping("/followers/{userId}")
    @Operation(summary = "获取粉丝列表", description = "获取指定用户的粉丝列表")
    public Result<Page<UserVO>> getFollowers(@PathVariable Long userId,
                                              @RequestParam(defaultValue = "1") Integer pageNum,
                                              @RequestParam(defaultValue = "10") Integer pageSize) {
        return socialService.getFollowers(userId, pageNum, pageSize);
    }

    @GetMapping("/following/{userId}")
    @Operation(summary = "获取关注列表", description = "获取指定用户的关注列表")
    public Result<Page<UserVO>> getFollowing(@PathVariable Long userId,
                                              @RequestParam(defaultValue = "1") Integer pageNum,
                                              @RequestParam(defaultValue = "10") Integer pageSize) {
        return socialService.getFollowing(userId, pageNum, pageSize);
    }
}
