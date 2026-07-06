package com.traveler.api.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.traveler.api.config.DeepSeekConfig;
import com.traveler.common.core.BizException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class DeepSeekService {

    private final DeepSeekConfig config;
    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper = new ObjectMapper();

    public Map<String, Object> generateRoute(Map<String, Object> request) {
        try {
            String destination = (String) request.getOrDefault("destination", "");
            int days = parseInt(request.get("days"), 3);
            int budget = parseInt(request.get("budget"), 3000);
            String style = (String) request.getOrDefault("style", "综合");

            String aiResponse = callDeepSeek(destination, days, budget, style);
            Map<String, Object> route = parseAndValidate(aiResponse, destination, days, budget, style);
            return route;
        } catch (BizException e) {
            throw e;
        } catch (Exception e) {
            log.error("DeepSeek路线生成失败", e);
            throw new BizException(500, "AI路线生成失败，请稍后重试");
        }
    }

    private String callDeepSeek(String destination, int days, int budget, String style) throws Exception {
        String systemPrompt = "你是一个经验丰富的旅行规划师。你必须严格按照用户要求的JSON格式输出，不能添加任何解释文字。确保景点名称是真实存在的。";

        String userPrompt = String.format("""
请为以下旅行需求规划%d天详细路线，严格按JSON格式返回：

目的地：%s
预算：%d元
风格：%s

要求：
- 每天3-4个节点，必须包含景区参观+餐饮+住宿
- 景点名称使用真实存在的知名景点
- 时间安排合理（景点开放时间内到访）
- 预算分解切合实际

必须返回此JSON格式（不要markdown代码块，只返回纯JSON）：
{"overview":"100字行程概述","dailyTips":["贴士1","贴士2"],"budgetBreakdown":{"交通":500,"住宿":800,"餐饮":600,"门票":400,"其他":300},"days":[{"day":1,"title":"Day1标题","nodes":[{"name":"景点名","type":"scenic","arriveTime":"09:00","leaveTime":"11:00","tip":"游览建议"}]}]}
""", days, destination, budget, style);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("Authorization", "Bearer " + config.getApiKey());

        ObjectNode body = objectMapper.createObjectNode();
        body.put("model", config.getModel());
        body.put("temperature", 0.5); // lower temp = more deterministic
        body.put("max_tokens", 3000);

        ArrayNode messages = body.putArray("messages");
        ObjectNode sysMsg = objectMapper.createObjectNode();
        sysMsg.put("role", "system");
        sysMsg.put("content", systemPrompt);
        messages.add(sysMsg);

        ObjectNode userMsg = objectMapper.createObjectNode();
        userMsg.put("role", "user");
        userMsg.put("content", userPrompt);
        messages.add(userMsg);

        String bodyJson = objectMapper.writeValueAsString(body);
        HttpEntity<String> entity = new HttpEntity<>(bodyJson, headers);
        ResponseEntity<String> resp = restTemplate.postForEntity(config.getApiUrl(), entity, String.class);
        String respBody = resp.getBody();
        if (respBody == null || respBody.isBlank()) throw new BizException(500, "AI返回为空");
        JsonNode root = objectMapper.readTree(respBody);
        String content = root.path("choices").get(0).path("message").path("content").asText();

        if (content == null || content.isBlank()) {
            throw new BizException(500, "AI返回为空");
        }
        log.debug("DeepSeek raw response: {}", content.substring(0, Math.min(200, content.length())));
        return content;
    }

    private Map<String, Object> parseAndValidate(String content, String destination, int days, int budget, String style) throws Exception {
        // 清理响应
        String json = content.trim();
        // 去除markdown代码块
        if (json.startsWith("```")) {
            int start = json.indexOf("\n");
            int end = json.lastIndexOf("```");
            if (start > 0) json = json.substring(start + 1);
            if (end > 0) json = json.substring(0, end);
            json = json.trim();
        }
        // 如果以非{开头，找到第一个{
        if (!json.startsWith("{")) {
            int braceIdx = json.indexOf("{");
            if (braceIdx >= 0) {
                int closeIdx = json.lastIndexOf("}");
                if (closeIdx > braceIdx) {
                    json = json.substring(braceIdx, closeIdx + 1);
                }
            }
        }

        try {
            JsonNode root = objectMapper.readTree(json);
            Map<String, Object> result = new LinkedHashMap<>();
            result.put("destination", destination);
            result.put("days", days);
            result.put("budget", budget);
            result.put("style", style);

            // overview
            String overview = root.has("overview") && !root.get("overview").isNull()
                ? root.get("overview").asText() : "";
            if (overview.length() > 300) overview = overview.substring(0, 300);
            result.put("overview", overview);

            // dailyTips
            List<String> tips = new ArrayList<>();
            if (root.has("dailyTips") && root.get("dailyTips").isArray()) {
                for (JsonNode t : root.get("dailyTips")) {
                    if (!t.isNull()) tips.add(t.asText());
                }
            }
            result.put("dailyTips", tips);

            // budgetBreakdown
            Map<String, Object> breakdown = new LinkedHashMap<>();
            if (root.has("budgetBreakdown") && root.get("budgetBreakdown").isObject()) {
                var bb = root.get("budgetBreakdown");
                bb.fieldNames().forEachRemaining(f -> breakdown.put(f, bb.get(f).asInt(0)));
            }
            result.put("budgetBreakdown", breakdown);

            // days
            List<Map<String, Object>> dayList = new ArrayList<>();
            if (root.has("days") && root.get("days").isArray()) {
                for (JsonNode d : root.get("days")) {
                    Map<String, Object> day = new LinkedHashMap<>();
                    day.put("day", d.has("day") ? d.get("day").asInt(0) : dayList.size() + 1);
                    day.put("title", d.has("title") && !d.get("title").isNull()
                        ? d.get("title").asText() : ("第" + (dayList.size() + 1) + "天"));

                    List<Map<String, Object>> nodes = new ArrayList<>();
                    if (d.has("nodes") && d.get("nodes").isArray()) {
                        for (JsonNode n : d.get("nodes")) {
                            Map<String, Object> node = new LinkedHashMap<>();
                            node.put("name", n.has("name") && !n.get("name").isNull()
                                ? n.get("name").asText() : "景点");
                            node.put("type", n.has("type") && !n.get("type").isNull()
                                ? n.get("type").asText() : "scenic");
                            node.put("arriveTime", n.has("arriveTime") && !n.get("arriveTime").isNull()
                                ? n.get("arriveTime").asText() : "09:00");
                            node.put("leaveTime", n.has("leaveTime") && !n.get("leaveTime").isNull()
                                ? n.get("leaveTime").asText() : "17:00");
                            node.put("tip", n.has("tip") && !n.get("tip").isNull()
                                ? n.get("tip").asText() : "");
                            nodes.add(node);
                        }
                    }
                    day.put("nodes", nodes);
                    dayList.add(day);
                }
            }

            // 确保至少有1天行程
            if (dayList.isEmpty()) {
                dayList.add(Map.of("day", 1, "title", "推荐行程",
                    "nodes", List.of(Map.of("name", destination, "type", "scenic",
                        "arriveTime", "09:00", "leaveTime", "17:00", "tip", "根据偏好自由探索"))));
            }
            result.put("days", dayList);

            log.info("AI路线解析成功: {} 天, {} 个节点", dayList.size(),
                dayList.stream().mapToInt(d -> ((List<?>) d.get("nodes")).size()).sum());
            return result;

        } catch (Exception e) {
            log.error("AI JSON解析失败, raw json: {}", json.substring(0, Math.min(500, json.length())), e);
            // 返回一个合理的fallback而不是原始垃圾数据
            Map<String, Object> fallback = new LinkedHashMap<>();
            fallback.put("destination", destination);
            fallback.put("days", days);
            fallback.put("budget", budget);
            fallback.put("style", style);
            fallback.put("overview", "AI暂时无法生成完整路线，以下是基于你的偏好配置的推荐框架。你可以参考热门路线或手动规划。");
            fallback.put("dailyTips", List.of(
                "提前查看目的地天气和开放时间",
                "建议提前预定热门景点门票",
                "合理安排交通和住宿"
            ));
            fallback.put("budgetBreakdown", Map.of("交通", (int)(budget*0.15), "住宿", (int)(budget*0.35),
                "餐饮", (int)(budget*0.25), "门票", (int)(budget*0.15), "其他", (int)(budget*0.1)));
            fallback.put("days", List.of(
                Map.of("day", 1, "title", "行程概览", "nodes", List.of(
                    Map.of("name", "搜索" + destination + "热门景点", "type", "scenic",
                        "arriveTime", "09:00", "leaveTime", "17:00",
                        "tip", "打开游缘首页搜索附近热门景点和美食")
                ))
            ));
            return fallback;
        }
    }

    private int parseInt(Object val, int defaultVal) {
        if (val instanceof Number) return ((Number) val).intValue();
        if (val instanceof String && !((String) val).isEmpty()) {
            try { return Integer.parseInt((String) val); } catch (NumberFormatException e) {}
        }
        return defaultVal;
    }
}
