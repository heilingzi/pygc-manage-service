package com.pygc.manage.controller;

import com.pygc.manage.common.ApiResponse;
import com.pygc.manage.domain.TravelRouteResponse;
import com.pygc.manage.service.TravelRouteService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/routes")
public class TravelRouteController {

    private final TravelRouteService travelRouteService;

    public TravelRouteController(TravelRouteService travelRouteService) {
        this.travelRouteService = travelRouteService;
    }

    @GetMapping
    public ApiResponse<List<TravelRouteResponse>> list(@RequestParam(defaultValue = "pingyao") String cityCode,
                                                       @RequestParam(required = false) String keyword) {
        return ApiResponse.ok(travelRouteService.list(cityCode, keyword));
    }
}
