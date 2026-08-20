package com.pygc.manage.domain;

import javax.validation.constraints.NotNull;

public class FavoriteRequest {

    private String userKey;

    @NotNull
    private Long spotId;

    public String getUserKey() {
        return userKey;
    }

    public void setUserKey(String userKey) {
        this.userKey = userKey;
    }

    public Long getSpotId() {
        return spotId;
    }

    public void setSpotId(Long spotId) {
        this.spotId = spotId;
    }

    public Long spotId() {
        return spotId;
    }

    public String normalizedUserKey() {
        return userKey == null || userKey.isBlank() ? "guest" : userKey.trim();
    }
}
