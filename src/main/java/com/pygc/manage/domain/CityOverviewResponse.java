package com.pygc.manage.domain;

public class CityOverviewResponse {

    private final CityResponse city;
    private final long spotCount;
    private final long routeCount;
    private final long guideCount;

    public CityOverviewResponse(CityResponse city, long spotCount, long routeCount, long guideCount) {
        this.city = city;
        this.spotCount = spotCount;
        this.routeCount = routeCount;
        this.guideCount = guideCount;
    }

    public CityResponse getCity() {
        return city;
    }

    public long getSpotCount() {
        return spotCount;
    }

    public long getRouteCount() {
        return routeCount;
    }

    public long getGuideCount() {
        return guideCount;
    }
}
