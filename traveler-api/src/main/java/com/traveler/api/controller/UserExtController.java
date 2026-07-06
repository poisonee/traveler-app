package com.traveler.api.controller;

import com.traveler.common.core.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/v1/user")
@RequiredArgsConstructor
public class UserExtController {

    private final JdbcTemplate jdbc;

    @PutMapping("/{id}/profile")
    public Result<Void> updateProfile(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        StringBuilder sql = new StringBuilder("UPDATE user_info SET ");
        List<Object> params = new ArrayList<>();
        for (String field : List.of("username", "avatar", "bio", "gender", "birthday", "cover_url")) {
            if (body.containsKey(field)) {
                if (!params.isEmpty()) sql.append(", ");
                sql.append(field).append(" = ?");
                params.add(body.get(field));
            }
        }
        if (params.isEmpty()) return Result.success();
        sql.append(" WHERE id = ?");
        params.add(id);
        jdbc.update(sql.toString(), params.toArray());
        return Result.success();
    }

    @GetMapping("/{id}/profile")
    public Result<Map<String, Object>> profile(@PathVariable Long id) {
        Map<String, Object> user = jdbc.queryForMap(
            "SELECT id, username, phone, avatar, bio, gender, birthday, cover_url, role, status, created_at FROM user_info WHERE id = ?", id
        );
        // 统计数据
        int followers = jdbc.queryForObject("SELECT COUNT(*) FROM user_follow WHERE follow_user_id = ?", Integer.class, id);
        int following = jdbc.queryForObject("SELECT COUNT(*) FROM user_follow WHERE user_id = ?", Integer.class, id);
        int postCount = jdbc.queryForObject("SELECT COUNT(*) FROM post WHERE user_id = ? AND status = 0", Integer.class, id);
        int scenicCount = jdbc.queryForObject("SELECT COUNT(*) FROM user_favorite WHERE user_id = ?", Integer.class, id);
        int routeCount = jdbc.queryForObject("SELECT COUNT(*) FROM travel_route WHERE user_id = ?", Integer.class, id);

        Map<String, Object> result = new LinkedHashMap<>(user);
        result.put("followers", followers);
        result.put("following", following);
        result.put("postCount", postCount);
        result.put("scenicCount", scenicCount);
        result.put("routeCount", routeCount);
        return Result.success(result);
    }

    @GetMapping("/history")
    public Result<List<Map<String, Object>>> history(@RequestParam(defaultValue = "1") Long userId,
                                                      @RequestParam(defaultValue = "20") int size) {
        List<Map<String, Object>> list = jdbc.queryForList(
            "SELECT target_type, target_id, created_at FROM browse_history WHERE user_id = ? ORDER BY created_at DESC LIMIT ?", userId, size
        );
        return Result.success(list);
    }

    @PostMapping("/history")
    public Result<Void> recordHistory(@RequestBody Map<String, Object> body) {
        jdbc.update("INSERT INTO browse_history (user_id, target_type, target_id) VALUES (?,?,?)",
            body.get("userId"), body.get("targetType"), body.get("targetId"));
        return Result.success();
    }

    @GetMapping("/{id}/posts")
    public Result<List<Map<String, Object>>> userPosts(@PathVariable Long id, @RequestParam(defaultValue = "10") int size) {
        List<Map<String, Object>> list = jdbc.queryForList(
            "SELECT id, title, content, image_urls, like_count, comment_count, created_at FROM post WHERE user_id = ? AND status = 0 ORDER BY created_at DESC LIMIT ?", id, size
        );
        return Result.success(list);
    }
}
