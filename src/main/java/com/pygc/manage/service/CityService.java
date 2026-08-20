package com.pygc.manage.service;

import com.pygc.manage.common.BusinessException;
import com.pygc.manage.domain.CityOverviewResponse;
import com.pygc.manage.domain.CityResponse;
import com.pygc.manage.entity.City;
import com.pygc.manage.repository.CityRepository;
import com.pygc.manage.repository.TravelGuideRepository;
import com.pygc.manage.repository.TravelRouteRepository;
import com.pygc.manage.repository.ScenicSpotRepository;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CityService {

    private final CityRepository cityRepository;
    private final ScenicSpotRepository scenicSpotRepository;
    private final TravelRouteRepository travelRouteRepository;
    private final TravelGuideRepository travelGuideRepository;

    public CityService(CityRepository cityRepository,
                       ScenicSpotRepository scenicSpotRepository,
                       TravelRouteRepository travelRouteRepository,
                       TravelGuideRepository travelGuideRepository) {
        this.cityRepository = cityRepository;
        this.scenicSpotRepository = scenicSpotRepository;
        this.travelRouteRepository = travelRouteRepository;
        this.travelGuideRepository = travelGuideRepository;
    }

    @Transactional(readOnly = true)
    public List<CityResponse> listPublished() {
        return cityRepository.findByPublishedTrueOrderByIdAsc()
                .stream()
                .map(CityResponse::from)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public City getByCode(String code) {
        return cityRepository.findByCode(code)
                .orElseThrow(() -> new BusinessException("城市不存在：" + code));
    }

    @Transactional(readOnly = true)
    public CityOverviewResponse overview(String code) {
        City city = getByCode(code);
        return new CityOverviewResponse(
                CityResponse.from(city),
                scenicSpotRepository.countByCity(city),
                travelRouteRepository.countByCity(city),
                travelGuideRepository.countByCity(city)
        );
    }
}
