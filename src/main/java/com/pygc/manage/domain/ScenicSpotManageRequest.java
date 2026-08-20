package com.pygc.manage.domain;

import java.math.BigDecimal;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

public class ScenicSpotManageRequest {

    @NotBlank(message = "城市编码不能为空")
    private String cityCode;

    @NotBlank(message = "景点名称不能为空")
    private String name;

    @NotBlank(message = "景点分类不能为空")
    private String category;

    @NotBlank(message = "景点简介不能为空")
    private String intro;

    private String address;
    private BigDecimal longitude;
    private BigDecimal latitude;
    private String openTime;
    private String ticket;
    private String duration;
    private String bestFor;
    private String playTips;
    private String coverUrl;
    private String galleryUrls;
    private String trafficInfo;
    private String reservationNotice;
    private String officialPhone;
    private String parkingInfo;
    private String dataUpdatedAt;

    @NotNull(message = "排序不能为空")
    private Integer sortOrder = 0;

    public String getCityCode() { return cityCode; }
    public void setCityCode(String cityCode) { this.cityCode = cityCode; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getIntro() { return intro; }
    public void setIntro(String intro) { this.intro = intro; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public BigDecimal getLongitude() { return longitude; }
    public void setLongitude(BigDecimal longitude) { this.longitude = longitude; }
    public BigDecimal getLatitude() { return latitude; }
    public void setLatitude(BigDecimal latitude) { this.latitude = latitude; }
    public String getOpenTime() { return openTime; }
    public void setOpenTime(String openTime) { this.openTime = openTime; }
    public String getTicket() { return ticket; }
    public void setTicket(String ticket) { this.ticket = ticket; }
    public String getDuration() { return duration; }
    public void setDuration(String duration) { this.duration = duration; }
    public String getBestFor() { return bestFor; }
    public void setBestFor(String bestFor) { this.bestFor = bestFor; }
    public String getPlayTips() { return playTips; }
    public void setPlayTips(String playTips) { this.playTips = playTips; }
    public String getCoverUrl() { return coverUrl; }
    public void setCoverUrl(String coverUrl) { this.coverUrl = coverUrl; }
    public String getGalleryUrls() { return galleryUrls; }
    public void setGalleryUrls(String galleryUrls) { this.galleryUrls = galleryUrls; }
    public String getTrafficInfo() { return trafficInfo; }
    public void setTrafficInfo(String trafficInfo) { this.trafficInfo = trafficInfo; }
    public String getReservationNotice() { return reservationNotice; }
    public void setReservationNotice(String reservationNotice) { this.reservationNotice = reservationNotice; }
    public String getOfficialPhone() { return officialPhone; }
    public void setOfficialPhone(String officialPhone) { this.officialPhone = officialPhone; }
    public String getParkingInfo() { return parkingInfo; }
    public void setParkingInfo(String parkingInfo) { this.parkingInfo = parkingInfo; }
    public String getDataUpdatedAt() { return dataUpdatedAt; }
    public void setDataUpdatedAt(String dataUpdatedAt) { this.dataUpdatedAt = dataUpdatedAt; }
    public Integer getSortOrder() { return sortOrder; }
    public void setSortOrder(Integer sortOrder) { this.sortOrder = sortOrder; }
}
