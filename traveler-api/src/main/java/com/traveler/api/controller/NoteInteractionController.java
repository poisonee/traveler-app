package com.traveler.api.controller;

import com.traveler.common.core.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/v1/travel-note")
@RequiredArgsConstructor
public class NoteInteractionController {

    private final JdbcTemplate jdbc;

    /** 点赞游记 */
    @PostMapping("/{id}/like")
    public Result<Void> like(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        Long userId = Long.valueOf(body.getOrDefault("userId", "1").toString());
        // 检查是否已赞
        Integer count = jdbc.queryForObject(
            "SELECT COUNT(*) FROM note_like WHERE user_id = ? AND note_id = ?", Integer.class, userId, id
        );
        if (count > 0) return Result.success(); // 已赞，幂等
        jdbc.update("INSERT INTO note_like (user_id, note_id) VALUES (?,?)", userId, id);
        jdbc.update("UPDATE travel_note SET like_count = like_count + 1 WHERE id = ?", id);
        return Result.success();
    }

    /** 取消点赞 */
    @DeleteMapping("/{id}/like")
    public Result<Void> unlike(@PathVariable Long id, @RequestParam(defaultValue = "1") Long userId) {
        jdbc.update("DELETE FROM note_like WHERE user_id = ? AND note_id = ?", userId, id);
        jdbc.update("UPDATE travel_note SET like_count = GREATEST(like_count - 1, 0) WHERE id = ?", id);
        return Result.success();
    }

    /** 获取游记评论列表 */
    @GetMapping("/{id}/comments")
    public Result<List<Map<String, Object>>> comments(@PathVariable Long id,
                                                       @RequestParam(defaultValue = "20") int size) {
        List<Map<String, Object>> list = jdbc.queryForList(
            "SELECT nc.*, ui.username, ui.avatar FROM note_comment nc " +
            "LEFT JOIN user_info ui ON nc.user_id = ui.id " +
            "WHERE nc.note_id = ? ORDER BY nc.created_at ASC LIMIT ?", id, size
        );
        return Result.success(list);
    }

    /** 发表评论 */
    @PostMapping("/{id}/comment")
    public Result<Long> comment(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        Long userId = Long.valueOf(body.getOrDefault("userId", "1").toString());
        String content = (String) body.get("content");
        if (content == null || content.isBlank()) throw new IllegalArgumentException("评论内容不能为空");
        jdbc.update("INSERT INTO note_comment (user_id, note_id, content) VALUES (?,?,?)", userId, id, content);
        jdbc.update("UPDATE travel_note SET comment_count = comment_count + 1 WHERE id = ?", id);
        Long cid = jdbc.queryForObject("SELECT LAST_INSERT_ID()", Long.class);
        return Result.success(cid);
    }

    /** 检查当前用户是否已点赞 */
    @GetMapping("/{id}/liked")
    public Result<Map<String, Boolean>> isLiked(@PathVariable Long id,
                                                 @RequestParam(defaultValue = "1") Long userId) {
        int count = jdbc.queryForObject("SELECT COUNT(*) FROM note_like WHERE user_id = ? AND note_id = ?", Integer.class, userId, id);
        return Result.success(Map.of("liked", count > 0));
    }
}
