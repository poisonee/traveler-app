package com.traveler.api.controller;

import com.traveler.api.service.AmapService;
import com.traveler.api.service.DeepSeekService;
import com.traveler.common.core.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/route-ext")
@RequiredArgsConstructor
public class AiRouteController {

    private final DeepSeekService deepSeekService;
    private final AmapService amapService;

    @PostMapping("/ai/generate")
    public Result generateAiRoute(@RequestBody Map<String, Object> request) {
        return Result.success(deepSeekService.generateRoute(request));
    }

    @GetMapping("/navigate")
    public Result navigate(
            @RequestParam double fromLng, @RequestParam double fromLat,
            @RequestParam double toLng, @RequestParam double toLat,
            @RequestParam(defaultValue = "0") int type) {
        return Result.success(amapService.planRoute(fromLng, fromLat, toLng, toLat, type));
    }
}
