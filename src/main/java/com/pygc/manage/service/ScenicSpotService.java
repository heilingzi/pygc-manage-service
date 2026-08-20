package com.pygc.manage.service;

import com.pygc.manage.entity.City;
import com.pygc.manage.common.BusinessException;
import com.pygc.manage.domain.ScenicSpotManageRequest;
import com.pygc.manage.domain.ScenicSpotResponse;
import com.pygc.manage.entity.ScenicSpot;
import com.pygc.manage.repository.FavoriteSpotRepository;
import com.pygc.manage.repository.ScenicSpotRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class ScenicSpotService {

    private final ScenicSpotRepository scenicSpotRepository;
    private final FavoriteSpotRepository favoriteSpotRepository;
    private final CityService cityService;

    public ScenicSpotService(ScenicSpotRepository scenicSpotRepository,
                             FavoriteSpotRepository favoriteSpotRepository,
                             CityService cityService) {
        this.scenicSpotRepository = scenicSpotRepository;
        this.favoriteSpotRepository = favoriteSpotRepository;
        this.cityService = cityService;
    }

    @Transactional(readOnly = true)
    public List<ScenicSpotResponse> list(String cityCode, String category, String keyword) {
        City city = cityService.getByCode(cityCode);
        List<ScenicSpot> spots = StringUtils.hasText(category)
                ? scenicSpotRepository.findByCityAndCategoryOrderBySortOrderAscIdAsc(city, category)
                : scenicSpotRepository.findByCityOrderBySortOrderAscIdAsc(city);
        return spots.stream()
                .filter(spot -> !StringUtils.hasText(keyword)
                        || spot.getName().contains(keyword)
                        || spot.getIntro().contains(keyword)
                        || spot.getCategory().contains(keyword))
                .map(ScenicSpotResponse::from)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public ScenicSpot getEntity(Long id) {
        return scenicSpotRepository.findById(id)
                .orElseThrow(() -> new BusinessException("景点不存在：" + id));
    }

    @Transactional(readOnly = true)
    public ScenicSpotResponse detail(Long id) {
        return ScenicSpotResponse.from(getEntity(id));
    }

    @Transactional
    public ScenicSpotResponse create(ScenicSpotManageRequest request) {
        ScenicSpot spot = new ScenicSpot();
        applyRequest(spot, request);
        return ScenicSpotResponse.from(scenicSpotRepository.save(spot));
    }

    @Transactional
    public ScenicSpotResponse update(Long id, ScenicSpotManageRequest request) {
        ScenicSpot spot = getEntity(id);
        applyRequest(spot, request);
        return ScenicSpotResponse.from(scenicSpotRepository.save(spot));
    }

    @Transactional
    public void delete(Long id) {
        ScenicSpot spot = getEntity(id);
        favoriteSpotRepository.deleteBySpot(spot);
        scenicSpotRepository.delete(spot);
    }

    private void applyRequest(ScenicSpot spot, ScenicSpotManageRequest request) {
        City city = cityService.getByCode(request.getCityCode());
        spot.setCity(city);
        spot.setName(request.getName());
        spot.setCategory(request.getCategory());
        spot.setIntro(request.getIntro());
        spot.setAddress(request.getAddress());
        spot.setLongitude(request.getLongitude());
        spot.setLatitude(request.getLatitude());
        spot.setOpenTime(request.getOpenTime());
        spot.setTicket(request.getTicket());
        spot.setDuration(request.getDuration());
        spot.setBestFor(request.getBestFor());
        spot.setPlayTips(request.getPlayTips());
        spot.setCoverUrl(request.getCoverUrl());
        spot.setGalleryUrls(request.getGalleryUrls());
        spot.setTrafficInfo(request.getTrafficInfo());
        spot.setReservationNotice(request.getReservationNotice());
        spot.setOfficialPhone(request.getOfficialPhone());
        spot.setParkingInfo(request.getParkingInfo());
        spot.setDataUpdatedAt(StringUtils.hasText(request.getDataUpdatedAt())
                ? request.getDataUpdatedAt()
                : LocalDate.now().toString());
        spot.setSortOrder(request.getSortOrder() == null ? 0 : request.getSortOrder());
    }
}
