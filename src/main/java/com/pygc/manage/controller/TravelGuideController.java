package com.pygc.manage.controller;

import com.pygc.manage.common.ApiResponse;
import com.pygc.manage.domain.TravelGuideResponse;
import com.pygc.manage.service.TravelGuideService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/guides")
public class TravelGuideController {

    private final TravelGuideService travelGuideService;

    public TravelGuideController(TravelGuideService travelGuideService) {
        this.travelGuideService = travelGuideService;
    }

    @GetMapping
    public ApiResponse<List<TravelGuideResponse>> list(@RequestParam(defaultValue = "pingyao") String cityCode,
                                                       @RequestParam(required = false) String keyword) {
        return ApiResponse.ok(travelGuideService.list(cityCode, keyword));
    }
}
