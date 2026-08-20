package com.pygc.manage.domain;

import com.pygc.manage.entity.TravelRoute;
import java.util.List;

public class TravelRouteResponse {

    private final Long id;
    private final String cityCode;
    private final String cityName;
    private final String title;
    private final String summary;
    private final String duration;
    private final String mode;
    private final String difficulty;
    private final Integer coverCount;
    private final List<RouteStep> steps;

    public TravelRouteResponse(Long id, String cityCode, String cityName, String title, String summary,
                               String duration, String mode, String difficulty, Integer coverCount,
                               List<RouteStep> steps) {
        this.id = id;
        this.cityCode = cityCode;
        this.cityName = cityName;
        this.title = title;
        this.summary = summary;
        this.duration = duration;
        this.mode = mode;
        this.difficulty = difficulty;
        this.coverCount = coverCount;
        this.steps = steps;
    }

    public static TravelRouteResponse from(TravelRoute route, List<RouteStep> steps) {
        return new TravelRouteResponse(
                route.getId(),
                route.getCity().getCode(),
                route.getCity().getName(),
                route.getTitle(),
                route.getSummary(),
                route.getDuration(),
                route.getMode(),
                route.getDifficulty(),
                route.getCoverCount(),
                steps
        );
    }

    public Long getId() { return id; }
    public String getCityCode() { return cityCode; }
    public String getCityName() { return cityName; }
    public String getTitle() { return title; }
    public String getSummary() { return summary; }
    public String getDuration() { return duration; }
    public String getMode() { return mode; }
    public String getDifficulty() { return difficulty; }
    public Integer getCoverCount() { return coverCount; }
    public List<RouteStep> getSteps() { return steps; }
}
