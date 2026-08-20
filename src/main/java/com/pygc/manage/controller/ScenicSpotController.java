package com.pygc.manage.controller;

import com.pygc.manage.common.ApiResponse;
import com.pygc.manage.domain.ScenicSpotResponse;
import com.pygc.manage.service.ScenicSpotService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/scenic-spots")
public class ScenicSpotController {

    private final ScenicSpotService scenicSpotService;

    public ScenicSpotController(ScenicSpotService scenicSpotService) {
        this.scenicSpotService = scenicSpotService;
    }

    @GetMapping
    public ApiResponse<List<ScenicSpotResponse>> list(@RequestParam(defaultValue = "pingyao") String cityCode,
                                                      @RequestParam(required = false) String category,
                                                      @RequestParam(required = false) String keyword) {
        return ApiResponse.ok(scenicSpotService.list(cityCode, category, keyword));
    }

    @GetMapping("/{id}")
    public ApiResponse<ScenicSpotResponse> detail(@PathVariable Long id) {
        return ApiResponse.ok(scenicSpotService.detail(id));
    }
}
