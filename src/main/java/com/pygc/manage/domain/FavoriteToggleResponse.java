package com.pygc.manage.domain;

import com.pygc.manage.domain.ScenicSpotResponse;

public class FavoriteToggleResponse {

    private final boolean favorited;
    private final ScenicSpotResponse spot;

    public FavoriteToggleResponse(boolean favorited, ScenicSpotResponse spot) {
        this.favorited = favorited;
        this.spot = spot;
    }

    public boolean isFavorited() {
        return favorited;
    }

    public ScenicSpotResponse getSpot() {
        return spot;
    }
}
