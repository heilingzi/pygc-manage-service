package com.pygc.manage.domain;

import com.pygc.manage.entity.ScenicSpot;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class ScenicSpotResponse {

    private final Long id;
    private final String cityCode;
    private final String cityName;
    private final String name;
    private final String category;
    private final String intro;
    private final String address;
    private final BigDecimal longitude;
    private final BigDecimal latitude;
    private final String openTime;
    private final String ticket;
    private final String duration;
    private final String bestFor;
    private final String playTips;
    private final String coverUrl;
    private final List<String> galleryUrls;
    private final String trafficInfo;
    private final String reservationNotice;
    private final String officialPhone;
    private final String parkingInfo;
    private final String dataUpdatedAt;

    public ScenicSpotResponse(Long id, String cityCode, String cityName, String name, String category,
                              String intro, String address, BigDecimal longitude, BigDecimal latitude,
                              String openTime, String ticket, String duration, String bestFor,
                              String playTips, String coverUrl, List<String> galleryUrls,
                              String trafficInfo, String reservationNotice, String officialPhone,
                              String parkingInfo, String dataUpdatedAt) {
        this.id = id;
        this.cityCode = cityCode;
        this.cityName = cityName;
        this.name = name;
        this.category = category;
        this.intro = intro;
        this.address = address;
        this.longitude = longitude;
        this.latitude = latitude;
        this.openTime = openTime;
        this.ticket = ticket;
        this.duration = duration;
        this.bestFor = bestFor;
        this.playTips = playTips;
        this.coverUrl = coverUrl;
        this.galleryUrls = galleryUrls;
        this.trafficInfo = trafficInfo;
        this.reservationNotice = reservationNotice;
        this.officialPhone = officialPhone;
        this.parkingInfo = parkingInfo;
        this.dataUpdatedAt = dataUpdatedAt;
    }

    public static ScenicSpotResponse from(ScenicSpot spot) {
        List<String> galleryUrls = splitUrls(spot.getGalleryUrls());
        if (galleryUrls.isEmpty() && spot.getCoverUrl() != null && !spot.getCoverUrl().isBlank()) {
            galleryUrls = List.of(spot.getCoverUrl());
        }
        return new ScenicSpotResponse(
                spot.getId(),
                spot.getCity().getCode(),
                spot.getCity().getName(),
                spot.getName(),
                spot.getCategory(),
                spot.getIntro(),
                spot.getAddress(),
                spot.getLongitude(),
                spot.getLatitude(),
                spot.getOpenTime(),
                spot.getTicket(),
                spot.getDuration(),
                spot.getBestFor(),
                spot.getPlayTips(),
                spot.getCoverUrl(),
                galleryUrls,
                spot.getTrafficInfo(),
                spot.getReservationNotice(),
                spot.getOfficialPhone(),
                spot.getParkingInfo(),
                spot.getDataUpdatedAt()
        );
    }

    private static List<String> splitUrls(String urls) {
        return urls == null || urls.isBlank()
                ? List.of()
                : Arrays.stream(urls.split(","))
                .map(String::trim)
                .filter(url -> !url.isBlank())
                .collect(Collectors.toList());
    }

    public Long getId() { return id; }
    public String getCityCode() { return cityCode; }
    public String getCityName() { return cityName; }
    public String getName() { return name; }
    public String getCategory() { return category; }
    public String getIntro() { return intro; }
    public String getAddress() { return address; }
    public BigDecimal getLongitude() { return longitude; }
    public BigDecimal getLatitude() { return latitude; }
    public String getOpenTime() { return openTime; }
    public String getTicket() { return ticket; }
    public String getDuration() { return duration; }
    public String getBestFor() { return bestFor; }
    public String getPlayTips() { return playTips; }
    public String getCoverUrl() { return coverUrl; }
    public List<String> getGalleryUrls() { return galleryUrls; }
    public String getTrafficInfo() { return trafficInfo; }
    public String getReservationNotice() { return reservationNotice; }
    public String getOfficialPhone() { return officialPhone; }
    public String getParkingInfo() { return parkingInfo; }
    public String getDataUpdatedAt() { return dataUpdatedAt; }
}
