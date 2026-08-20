package com.pygc.manage.service;

import com.pygc.manage.domain.TravelGuideResponse;
import com.pygc.manage.entity.City;
import com.pygc.manage.repository.TravelGuideRepository;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class TravelGuideService {

    private final TravelGuideRepository travelGuideRepository;
    private final CityService cityService;

    public TravelGuideService(TravelGuideRepository travelGuideRepository, CityService cityService) {
        this.travelGuideRepository = travelGuideRepository;
        this.cityService = cityService;
    }

    @Transactional(readOnly = true)
    public List<TravelGuideResponse> list(String cityCode, String keyword) {
        City city = cityService.getByCode(cityCode);
        return travelGuideRepository.findByCityOrderBySortOrderAscIdAsc(city)
                .stream()
                .filter(guide -> !StringUtils.hasText(keyword)
                        || guide.getTitle().contains(keyword)
                        || guide.getSummary().contains(keyword)
                        || guide.getType().contains(keyword)
                        || (guide.getTags() != null && guide.getTags().contains(keyword)))
                .map(TravelGuideResponse::from)
                .collect(Collectors.toList());
    }
}
