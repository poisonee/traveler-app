package com.traveler.api.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.traveler.api.config.AmapConfig;
import com.traveler.common.core.BizException;
import com.traveler.common.core.ErrorCode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class AmapService {

    private final AmapConfig amapConfig;
    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper = new ObjectMapper();

    /** 周边搜索（支持分类筛选） */
    public List<Map<String, Object>> searchNearbyScenic(double lng, double lat, int radius, String types) {
        try {
            String typeParam = (types != null && !types.isEmpty()) ? types.replace(",", "|") : "050000|060000|080000|110000|120000|140000|170000";
            String url = String.format(
                "https://restapi.amap.com/v3/place/around?key=%s&location=%s,%s&radius=%d&types=%s&extensions=all&offset=25",
                amapConfig.getServiceKey(), lng, lat, radius, typeParam
            );
            String response = restTemplate.getForObject(url, String.class);
            JsonNode root = objectMapper.readTree(response);
            List<Map<String, Object>> list = new ArrayList<>();
            if ("1".equals(root.path("status").asText())) {
                for (JsonNode poi : root.path("pois")) {
                    Map<String, Object> item = new LinkedHashMap<>();
                    item.put("amapId", poi.path("id").asText());
                    item.put("name", poi.path("name").asText());
                    item.put("address", poi.path("address").asText());
                    item.put("type", poi.path("type").asText());
                    String[] loc = poi.path("location").asText().split(",");
                    item.put("longitude", loc.length > 0 ? loc[0] : "");
                    item.put("latitude", loc.length > 1 ? loc[1] : "");
                    item.put("tel", poi.path("tel").asText());
                    item.put("rating", poi.path("biz_ext").path("rating").asText());
                    item.put("cost", poi.path("biz_ext").path("cost").asText());
                    item.put("photos", extractPhotos(poi));
                    item.put("distance", poi.path("distance").asText());
                    item.put("deepInfo", poi.path("deep_info").toString());
                    list.add(item);
                }
            }
            return list;
        } catch (Exception e) {
            log.error("高德POI搜索失败", e);
            throw new BizException(ErrorCode.INTERNAL_ERROR.getCode(), "景区搜索失败");
        }
    }

    /** 关键词搜索（高德POI文本搜索，支持分类） */
    public List<Map<String, Object>> searchText(double lng, double lat, String keyword, int radius, String types) {
        try {
            String typeParam = (types != null && !types.isEmpty()) ? "&types=" + types.replace(",", "|") : "";
            String url = String.format(
                "https://restapi.amap.com/v3/place/text?key=%s&keywords=%s&location=%s,%s&radius=%d&offset=25&extensions=all%s",
                amapConfig.getServiceKey(), keyword, lng, lat, radius, typeParam
            );
            String response = restTemplate.getForObject(url, String.class);
            JsonNode root = objectMapper.readTree(response);
            List<Map<String, Object>> list = new ArrayList<>();
            if ("1".equals(root.path("status").asText())) {
                for (JsonNode poi : root.path("pois")) {
                    Map<String, Object> item = new LinkedHashMap<>();
                    item.put("amapId", poi.path("id").asText());
                    item.put("name", poi.path("name").asText());
                    item.put("address", poi.path("address").asText());
                    item.put("type", poi.path("type").asText());
                    String[] loc = poi.path("location").asText().split(",");
                    item.put("longitude", loc.length > 0 ? loc[0] : "");
                    item.put("latitude", loc.length > 1 ? loc[1] : "");
                    item.put("tel", poi.path("tel").asText());
                    item.put("rating", poi.path("biz_ext").path("rating").asText());
                    item.put("cost", poi.path("biz_ext").path("cost").asText());
                    item.put("photos", extractPhotos(poi));
                    item.put("distance", poi.path("distance").asText());
                    list.add(item);
                }
            }
            return list;
        } catch (Exception e) {
            log.error("高德POI文本搜索失败", e);
            throw new BizException(ErrorCode.INTERNAL_ERROR.getCode(), "搜索失败");
        }
    }

    /** POI 详情 */
    public Map<String, Object> getPoiDetail(String amapId) {
        try {
            String url = String.format(
                "https://restapi.amap.com/v3/place/detail?key=%s&id=%s&extensions=all",
                amapConfig.getServiceKey(), amapId
            );
            String response = restTemplate.getForObject(url, String.class);
            JsonNode root = objectMapper.readTree(response);
            if ("1".equals(root.path("status").asText()) && root.path("pois").size() > 0) {
                JsonNode poi = root.path("pois").get(0);
                Map<String, Object> item = new LinkedHashMap<>();
                item.put("amapId", poi.path("id").asText());
                item.put("name", poi.path("name").asText());
                item.put("address", poi.path("address").asText());
                item.put("type", poi.path("type").asText());
                item.put("tel", poi.path("tel").asText());
                item.put("photos", extractPhotos(poi));
                item.put("rating", poi.path("biz_ext").path("rating").asText());
                item.put("cost", poi.path("biz_ext").path("cost").asText());
                item.put("openTime", poi.path("biz_ext").path("opentime").asText());
                String[] loc = poi.path("location").asText().split(",");
                item.put("longitude", loc.length > 0 ? loc[0] : "");
                item.put("latitude", loc.length > 1 ? loc[1] : "");
                return item;
            }
        } catch (Exception e) {
            log.error("高德POI详情失败", e);
        }
        return Map.of();
    }

    /** 路线规划 */
    public Map<String, Object> planRoute(double fromLng, double fromLat, double toLng, double toLat, int type) {
        try {
            String typeStr = switch (type) {
                case 1 -> "1";  // 公交换乘
                case 2 -> "3";  // 步行
                default -> "0"; // 驾车
            };
            Map<String, Object> params = new LinkedHashMap<>();
            params.put("key", amapConfig.getServiceKey());
            params.put("origin", fromLng + "," + fromLat);
            params.put("destination", toLng + "," + toLat);
            params.put("extensions", "all");
            params.put("type", typeStr);

            String url = buildUrl("https://restapi.amap.com/v3/direction/" +
                (type == 0 ? "driving" : type == 1 ? "transit/integrated" : "walking"), params);
            String response = restTemplate.getForObject(url, String.class);
            JsonNode root = objectMapper.readTree(response);
            if ("1".equals(root.path("status").asText())) {
                JsonNode route = root.path("route");
                Map<String, Object> result = new LinkedHashMap<>();
                result.put("distance", route.path("paths").get(0).path("distance").asText());
                result.put("duration", route.path("paths").get(0).path("duration").asText());
                result.put("origin", root.path("route").path("origin").asText());
                result.put("destination", root.path("route").path("destination").asText());

                List<Map<String, Object>> steps = new ArrayList<>();
                var path = route.path("paths").get(0);
                for (JsonNode step : path.path("steps")) {
                    Map<String, Object> s = new LinkedHashMap<>();
                    s.put("instruction", step.path("instruction").asText());
                    s.put("road", step.path("road").asText());
                    s.put("distance", step.path("distance").asText());
                    s.put("duration", step.path("duration").asText());
                    if (!step.path("polyline").asText().isEmpty()) {
                        s.put("polyline", step.path("polyline").asText());
                    }
                    steps.add(s);
                }
                result.put("steps", steps);
                return result;
            }
        } catch (Exception e) {
            log.error("高德路线规划失败", e);
        }
        return Map.of("error", "路线规划失败");
    }

    private List<String> extractPhotos(JsonNode poi) {
        List<String> photos = new ArrayList<>();
        JsonNode imgs = poi.path("photos");
        if (imgs.isArray()) {
            for (JsonNode img : imgs) {
                String url = img.path("url").asText();
                if (!url.isEmpty()) {
                    photos.add("https" + url.substring(4)); // fix amap http -> https
                }
            }
        }
        return photos;
    }

    private String buildUrl(String base, Map<String, Object> params) {
        StringBuilder sb = new StringBuilder(base).append("?");
        for (var entry : params.entrySet()) {
            if (sb.length() > base.length() + 1) sb.append("&");
            sb.append(entry.getKey()).append("=").append(entry.getValue());
        }
        return sb.toString();
    }
}
