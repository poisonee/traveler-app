package com.traveler.api.controller;

import com.traveler.common.core.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/notification")
@RequiredArgsConstructor
public class NotificationController {

    private final JdbcTemplate jdbc;

    @GetMapping("/list")
    public Result<List<Map<String, Object>>> list(@RequestParam(defaultValue = "1") Long userId,
                                                   @RequestParam(defaultValue = "1") int pageNum,
                                                   @RequestParam(defaultValue = "20") int pageSize) {
        int offset = (pageNum - 1) * pageSize;
        List<Map<String, Object>> list = jdbc.queryForList(
            "SELECT id, type, title, content, target_type, target_id, from_user_id, is_read, created_at " +
            "FROM notification WHERE user_id = ? ORDER BY created_at DESC LIMIT ? OFFSET ?",
            userId, pageSize, offset
        );
        return Result.success(list);
    }

    @PutMapping("/{id}/read")
    public Result<Void> markRead(@PathVariable Long id) {
        jdbc.update("UPDATE notification SET is_read = 1 WHERE id = ?", id);
        return Result.success();
    }
}
