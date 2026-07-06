package com.traveler.api.service;

import com.traveler.common.core.BizException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Base64;
import java.util.Map;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class FileUploadService {

    private final JdbcTemplate jdbcTemplate;

    @Transactional
    public Map<String, String> uploadBase64(String userId, String base64Data, String originalName) {
        try {
            // 解析 base64: data:image/png;base64,xxxxxxxx
            String contentType = "image/png";
            String data = base64Data;
            if (base64Data.startsWith("data:")) {
                int commaIdx = base64Data.indexOf(",");
                String header = base64Data.substring(0, commaIdx);
                contentType = header.substring(header.indexOf(":") + 1, header.indexOf(";"));
                data = base64Data.substring(commaIdx + 1);
            }

            // 限制大小 5MB
            byte[] decoded = Base64.getDecoder().decode(data);
            if (decoded.length > 5 * 1024 * 1024) {
                throw new BizException(500, "图片大小不能超过5MB");
            }

            String filename = UUID.randomUUID().toString().substring(0, 8) +
                (originalName != null ? "_" + originalName.replaceAll("[^a-zA-Z0-9._-]", "") : ".png");
            String urlPath = "/api/v1/image/" + filename;

            jdbcTemplate.update(
                "INSERT INTO uploaded_image (user_id, original_name, content_type, data, url_path) VALUES (?,?,?,?,?)",
                Long.parseLong(userId), originalName, contentType, base64Data, urlPath
            );

            return Map.of("url", urlPath, "originalName", originalName != null ? originalName : filename);
        } catch (BizException e) {
            throw e;
        } catch (Exception e) {
            log.error("文件上传失败", e);
            throw new BizException(500, "文件上传失败");
        }
    }

    public Map<String, Object> getImage(String filename) {
        var row = jdbcTemplate.queryForMap(
            "SELECT content_type, data FROM uploaded_image WHERE url_path = ? LIMIT 1",
            "/api/v1/image/" + filename
        );
        return Map.of("contentType", row.get("content_type"), "data", row.get("data"));
    }
}
