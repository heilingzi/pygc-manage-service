package com.pygc.manage.service;

import com.pygc.manage.entity.ScenicSpot;
import com.pygc.manage.domain.FavoriteRequest;
import com.pygc.manage.domain.FavoriteToggleResponse;
import com.pygc.manage.domain.ScenicSpotResponse;
import com.pygc.manage.entity.FavoriteSpot;
import com.pygc.manage.repository.FavoriteSpotRepository;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class FavoriteService {

    private final FavoriteSpotRepository favoriteSpotRepository;
    private final ScenicSpotService scenicSpotService;

    public FavoriteService(FavoriteSpotRepository favoriteSpotRepository, ScenicSpotService scenicSpotService) {
        this.favoriteSpotRepository = favoriteSpotRepository;
        this.scenicSpotService = scenicSpotService;
    }

    @Transactional(readOnly = true)
    public List<ScenicSpotResponse> list(String userKey) {
        String normalizedUserKey = normalizeUserKey(userKey);
        return favoriteSpotRepository.findByUserKeyOrderByCreatedAtDesc(normalizedUserKey)
                .stream()
                .map(FavoriteSpot::getSpot)
                .map(ScenicSpotResponse::from)
                .collect(Collectors.toList());
    }

    @Transactional
    public FavoriteToggleResponse toggle(FavoriteRequest request) {
        String normalizedUserKey = request.normalizedUserKey();
        ScenicSpot spot = scenicSpotService.getEntity(request.spotId());
        return favoriteSpotRepository.findByUserKeyAndSpot(normalizedUserKey, spot)
                .map(existing -> {
                    favoriteSpotRepository.delete(existing);
                    return new FavoriteToggleResponse(false, ScenicSpotResponse.from(spot));
                })
                .orElseGet(() -> {
                    FavoriteSpot favorite = new FavoriteSpot();
                    favorite.setUserKey(normalizedUserKey);
                    favorite.setSpot(spot);
                    favoriteSpotRepository.save(favorite);
                    return new FavoriteToggleResponse(true, ScenicSpotResponse.from(spot));
                });
    }

    private String normalizeUserKey(String userKey) {
        return userKey == null || userKey.isBlank() ? "guest" : userKey.trim();
    }
}
