package com.traveler.api.controller;

import com.traveler.common.core.BizException;
import com.traveler.common.core.ErrorCode;
import com.traveler.common.core.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/travel-note")
@RequiredArgsConstructor
public class TravelNoteController {

    private final JdbcTemplate jdbc;

    @PostMapping
    public Result<Long> create(@RequestBody Map<String, Object> body) {
        Long userId = Long.valueOf(body.getOrDefault("userId", "1").toString());
        jdbc.update(
            "INSERT INTO travel_note (user_id, route_id, title, content, images, cover_url, status) VALUES (?,?,?,?,?,?,?)",
            userId,
            body.get("routeId"),
            body.get("title"),
            body.get("content"),
            body.get("images"),
            body.get("coverUrl"),
            body.getOrDefault("status", 0)
        );
        Long id = jdbc.queryForObject("SELECT LAST_INSERT_ID()", Long.class);
        return Result.success(id);
    }

    @GetMapping("/list")
    public Result<List<Map<String, Object>>> list(@RequestParam(defaultValue = "1") int pageNum,
                                                   @RequestParam(defaultValue = "10") int pageSize) {
        int offset = (pageNum - 1) * pageSize;
        List<Map<String, Object>> list = jdbc.queryForList(
            "SELECT tn.*, ui.username, ui.avatar FROM travel_note tn " +
            "LEFT JOIN user_info ui ON tn.user_id = ui.id " +
            "WHERE tn.status = 0 ORDER BY tn.created_at DESC LIMIT ? OFFSET ?",
            pageSize, offset
        );
        return Result.success(list);
    }

    @GetMapping("/{id}")
    public Result<Map<String, Object>> detail(@PathVariable Long id) {
        jdbc.update("UPDATE travel_note SET view_count = view_count + 1 WHERE id = ?", id);
        Map<String, Object> note = jdbc.queryForMap(
            "SELECT tn.*, ui.username, ui.avatar FROM travel_note tn " +
            "LEFT JOIN user_info ui ON tn.user_id = ui.id WHERE tn.id = ?", id
        );
        if (note == null || note.isEmpty()) {
            throw new BizException(ErrorCode.NOT_FOUND);
        }
        return Result.success(note);
    }
}
