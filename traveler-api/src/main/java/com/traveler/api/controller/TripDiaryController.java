package com.traveler.api.controller;

import com.traveler.common.core.Result;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.*;

@Slf4j
@RestController
@RequestMapping("/api/v1/trip-diary")
@RequiredArgsConstructor
public class TripDiaryController {

    private final JdbcTemplate jdbc;

    @PostMapping
    public Result<Long> create(@RequestBody Map<String, Object> body) {
        Long userId = Long.valueOf(body.getOrDefault("userId", "1").toString());
        jdbc.update(
            "INSERT INTO trip_diary (user_id, route_id, title, content, images, location, latitude, longitude, is_public, " +
            "expense_transport, expense_hotel, expense_food, expense_ticket, expense_shopping, expense_other, budget_remaining) " +
            "VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)",
            userId,
            body.get("routeId"),
            body.get("title"),
            body.get("content"),
            body.get("images"),
            body.get("location"),
            body.get("latitude"),
            body.get("longitude"),
            body.getOrDefault("isPublic", 0),
            toDecimal(body, "expenseTransport"),
            toDecimal(body, "expenseHotel"),
            toDecimal(body, "expenseFood"),
            toDecimal(body, "expenseTicket"),
            toDecimal(body, "expenseShopping"),
            toDecimal(body, "expenseOther"),
            toDecimal(body, "budgetRemaining")
        );
        Long id = jdbc.queryForObject("SELECT LAST_INSERT_ID()", Long.class);
        log.info("行程日记创建成功: {}", id);
        return Result.success(id);
    }

    @GetMapping("/list")
    public Result<List<Map<String, Object>>> list(@RequestParam(defaultValue = "1") Long userId,
                                                   @RequestParam(required = false) Long routeId,
                                                   @RequestParam(defaultValue = "1") int pageNum,
                                                   @RequestParam(defaultValue = "20") int pageSize) {
        int offset = (pageNum - 1) * pageSize;
        StringBuilder sql = new StringBuilder(
            "SELECT d.*, ui.username, ui.avatar FROM trip_diary d " +
            "LEFT JOIN user_info ui ON d.user_id = ui.id WHERE 1=1"
        );
        List<Object> params = new ArrayList<>();
        sql.append(" AND d.user_id = ?"); params.add(userId);
        if (routeId != null) { sql.append(" AND d.route_id = ?"); params.add(routeId); }
        sql.append(" ORDER BY d.created_at DESC LIMIT ? OFFSET ?");
        params.add(pageSize); params.add(offset);

        List<Map<String, Object>> list = jdbc.queryForList(sql.toString(), params.toArray());
        return Result.success(list);
    }

    @GetMapping("/public")
    public Result<List<Map<String, Object>>> publicList(@RequestParam(defaultValue = "1") int pageNum,
                                                         @RequestParam(defaultValue = "20") int pageSize) {
        int offset = (pageNum - 1) * pageSize;
        List<Map<String, Object>> list = jdbc.queryForList(
            "SELECT d.*, ui.username, ui.avatar FROM trip_diary d " +
            "LEFT JOIN user_info ui ON d.user_id = ui.id " +
            "WHERE d.is_public = 1 ORDER BY d.created_at DESC LIMIT ? OFFSET ?",
            pageSize, offset
        );
        return Result.success(list);
    }

    @GetMapping("/{id}")
    public Result<Map<String, Object>> detail(@PathVariable Long id) {
        Map<String, Object> diary = jdbc.queryForMap(
            "SELECT d.*, ui.username, ui.avatar FROM trip_diary d " +
            "LEFT JOIN user_info ui ON d.user_id = ui.id WHERE d.id = ?", id
        );
        return Result.success(diary);
    }

    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        StringBuilder sql = new StringBuilder("UPDATE trip_diary SET ");
        List<Object> params = new ArrayList<>();
        for (String f : List.of("title","content","images","location","latitude","longitude","isPublic","expenseTransport","expenseHotel","expenseFood","expenseTicket","expenseShopping","expenseOther","budgetRemaining")) {
            if (body.containsKey(f)) {
                String col = f.equals("isPublic") ? "is_public" : f.replaceAll("([A-Z])", "_$1").toLowerCase();
                if (!params.isEmpty()) sql.append(", ");
                sql.append(col).append(" = ?");
                Object val = body.get(f);
                if (f.startsWith("expense") || f.equals("budgetRemaining")) val = toDecimal(body, f);
                params.add(val);
            }
        }
        if (params.isEmpty()) return Result.success();
        sql.append(" WHERE id = ?"); params.add(id);
        jdbc.update(sql.toString(), params.toArray());
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        jdbc.update("DELETE FROM trip_diary WHERE id = ?", id);
        return Result.success();
    }

    /** 获取某条路线的日记汇总统计 */
    @GetMapping("/stats")
    public Result<Map<String, Object>> stats(@RequestParam Long routeId) {
        Map<String, Object> stats = jdbc.queryForMap(
            "SELECT COUNT(*) as diary_count, " +
            "COALESCE(SUM(expense_transport),0) as total_transport, " +
            "COALESCE(SUM(expense_hotel),0) as total_hotel, " +
            "COALESCE(SUM(expense_food),0) as total_food, " +
            "COALESCE(SUM(expense_ticket),0) as total_ticket, " +
            "COALESCE(SUM(expense_shopping),0) as total_shopping, " +
            "COALESCE(SUM(expense_other),0) as total_other, " +
            "COALESCE(SUM(expense_transport+expense_hotel+expense_food+expense_ticket+expense_shopping+expense_other),0) as total_all " +
            "FROM trip_diary WHERE route_id = ?", routeId
        );
        return Result.success(stats);
    }

    private BigDecimal toDecimal(Map<String, Object> body, String key) {
        Object v = body.get(key);
        if (v == null) return BigDecimal.ZERO;
        return new BigDecimal(v.toString());
    }
}
