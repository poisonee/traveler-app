package com.traveler.api.controller;

import com.traveler.api.service.FileUploadService;
import com.traveler.common.core.Result;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.Base64;
import java.util.Map;

@RestController
@RequiredArgsConstructor
public class UploadController {

    private final FileUploadService fileUploadService;

    @PostMapping("/api/v1/upload/image")
    public Result upload(@RequestBody Map<String, String> body) {
        String userId = body.getOrDefault("userId", "1");
        return Result.success(fileUploadService.uploadBase64(userId, body.get("data"), body.get("originalName")));
    }

    @GetMapping("/api/v1/image/{filename}")
    public void getImage(@PathVariable String filename, HttpServletResponse response) throws IOException {
        Map<String, Object> img = fileUploadService.getImage(filename);
        response.setContentType((String) img.get("contentType"));
        String data = (String) img.get("data");
        if (data.startsWith("data:")) {
            data = data.substring(data.indexOf(",") + 1);
        }
        response.getOutputStream().write(Base64.getDecoder().decode(data));
    }
}
