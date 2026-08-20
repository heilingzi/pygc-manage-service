package com.pygc.manage.controller;

import com.pygc.manage.common.ApiResponse;
import com.pygc.manage.domain.ScenicSpotManageRequest;
import com.pygc.manage.domain.ScenicSpotResponse;
import com.pygc.manage.service.ScenicSpotService;
import javax.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/admin/scenic-spots")
public class AdminScenicSpotController {

    private final ScenicSpotService scenicSpotService;

    public AdminScenicSpotController(ScenicSpotService scenicSpotService) {
        this.scenicSpotService = scenicSpotService;
    }

    @PostMapping
    public ApiResponse<ScenicSpotResponse> create(@Valid @RequestBody ScenicSpotManageRequest request) {
        return ApiResponse.ok(scenicSpotService.create(request));
    }

    @PutMapping("/{id}")
    public ApiResponse<ScenicSpotResponse> update(@PathVariable Long id,
                                                  @Valid @RequestBody ScenicSpotManageRequest request) {
        return ApiResponse.ok(scenicSpotService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Boolean> delete(@PathVariable Long id) {
        scenicSpotService.delete(id);
        return ApiResponse.ok(true);
    }

}
