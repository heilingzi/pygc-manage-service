package com.pygc.manage.domain;

import com.pygc.manage.entity.City;

public class CityResponse {

    private final Long id;
    private final String code;
    private final String name;
    private final String coverUrl;
    private final String summary;
    private final Boolean published;

    public CityResponse(Long id, String code, String name, String coverUrl, String summary, Boolean published) {
        this.id = id;
        this.code = code;
        this.name = name;
        this.coverUrl = coverUrl;
        this.summary = summary;
        this.published = published;
    }

    public static CityResponse from(City city) {
        return new CityResponse(
                city.getId(),
                city.getCode(),
                city.getName(),
                city.getCoverUrl(),
                city.getSummary(),
                city.getPublished()
        );
    }

    public Long getId() {
        return id;
    }

    public String getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    public String getCoverUrl() {
        return coverUrl;
    }

    public String getSummary() {
        return summary;
    }

    public Boolean getPublished() {
        return published;
    }
}
