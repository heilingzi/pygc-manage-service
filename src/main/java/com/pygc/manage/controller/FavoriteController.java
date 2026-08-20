package com.pygc.manage.controller;

import com.pygc.manage.common.ApiResponse;
import com.pygc.manage.domain.FavoriteRequest;
import com.pygc.manage.domain.FavoriteToggleResponse;
import com.pygc.manage.domain.ScenicSpotResponse;
import com.pygc.manage.service.FavoriteService;
import javax.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/favorites")
public class FavoriteController {

    private final FavoriteService favoriteService;

    public FavoriteController(FavoriteService favoriteService) {
        this.favoriteService = favoriteService;
    }

    @GetMapping
    public ApiResponse<List<ScenicSpotResponse>> list(@RequestParam(defaultValue = "guest") String userKey) {
        return ApiResponse.ok(favoriteService.list(userKey));
    }

    @PostMapping("/toggle")
    public ApiResponse<FavoriteToggleResponse> toggle(@Valid @RequestBody FavoriteRequest request) {
        return ApiResponse.ok(favoriteService.toggle(request));
    }
}
