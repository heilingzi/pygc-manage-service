package com.pygc.manage.domain;

import com.pygc.manage.entity.TravelGuide;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class TravelGuideResponse {

    private final Long id;
    private final String cityCode;
    private final String cityName;
    private final String title;
    private final String summary;
    private final String type;
    private final List<String> tags;

    public TravelGuideResponse(Long id, String cityCode, String cityName, String title,
                               String summary, String type, List<String> tags) {
        this.id = id;
        this.cityCode = cityCode;
        this.cityName = cityName;
        this.title = title;
        this.summary = summary;
        this.type = type;
        this.tags = tags;
    }

    public static TravelGuideResponse from(TravelGuide guide) {
        List<String> tagList = guide.getTags() == null || guide.getTags().isBlank()
                ? List.of()
                : Arrays.stream(guide.getTags().split(","))
                .map(String::trim)
                .filter(tag -> !tag.isBlank())
                .collect(Collectors.toList());
        return new TravelGuideResponse(
                guide.getId(),
                guide.getCity().getCode(),
                guide.getCity().getName(),
                guide.getTitle(),
                guide.getSummary(),
                guide.getType(),
                tagList
        );
    }

    public Long getId() { return id; }
    public String getCityCode() { return cityCode; }
    public String getCityName() { return cityName; }
    public String getTitle() { return title; }
    public String getSummary() { return summary; }
    public String getType() { return type; }
    public List<String> getTags() { return tags; }
}
