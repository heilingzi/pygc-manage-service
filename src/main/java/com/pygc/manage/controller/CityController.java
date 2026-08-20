package com.pygc.manage.controller;

import com.pygc.manage.common.ApiResponse;
import com.pygc.manage.domain.CityOverviewResponse;
import com.pygc.manage.domain.CityResponse;
import com.pygc.manage.service.CityService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/cities")
public class CityController {

    private final CityService cityService;

    public CityController(CityService cityService) {
        this.cityService = cityService;
    }

    @GetMapping
    public ApiResponse<List<CityResponse>> list() {
        return ApiResponse.ok(cityService.listPublished());
    }

    @GetMapping("/{code}/overview")
    public ApiResponse<CityOverviewResponse> overview(@PathVariable String code) {
        return ApiResponse.ok(cityService.overview(code));
    }
}
