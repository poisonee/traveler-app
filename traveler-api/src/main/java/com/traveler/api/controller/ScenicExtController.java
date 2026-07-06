package com.traveler.api.controller;

import com.traveler.api.service.AmapService;
import com.traveler.common.core.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/scenic-ext")
@RequiredArgsConstructor
public class ScenicExtController {

    private final AmapService amapService;

    @GetMapping("/nearby")
    public Result nearby(@RequestParam double lng, @RequestParam double lat,
                         @RequestParam(defaultValue = "3000") int radius,
                         @RequestParam(required = false) String types) {
        return Result.success(amapService.searchNearbyScenic(lng, lat, radius, types));
    }

    @GetMapping("/search")
    public Result search(@RequestParam double lng, @RequestParam double lat,
                         @RequestParam String keyword,
                         @RequestParam(defaultValue = "50000") int radius,
                         @RequestParam(required = false) String types) {
        return Result.success(amapService.searchText(lng, lat, keyword, radius, types));
    }

    @GetMapping("/poi/{amapId}")
    public Result poiDetail(@PathVariable String amapId) {
        return Result.success(amapService.getPoiDetail(amapId));
    }
}
