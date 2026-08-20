package com.pygc.manage.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.pygc.manage.domain.RouteStep;
import com.pygc.manage.domain.TravelRouteResponse;
import com.pygc.manage.entity.City;
import com.pygc.manage.repository.TravelRouteRepository;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class TravelRouteService {

    private static final TypeReference<List<RouteStep>> STEP_LIST_TYPE = new TypeReference<>() {
    };

    private final TravelRouteRepository travelRouteRepository;
    private final CityService cityService;
    private final ObjectMapper objectMapper;

    public TravelRouteService(TravelRouteRepository travelRouteRepository,
                              CityService cityService,
                              ObjectMapper objectMapper) {
        this.travelRouteRepository = travelRouteRepository;
        this.cityService = cityService;
        this.objectMapper = objectMapper;
    }

    @Transactional(readOnly = true)
    public List<TravelRouteResponse> list(String cityCode, String keyword) {
        City city = cityService.getByCode(cityCode);
        return travelRouteRepository.findByCityOrderBySortOrderAscIdAsc(city)
                .stream()
                .filter(route -> !StringUtils.hasText(keyword)
                        || route.getTitle().contains(keyword)
                        || route.getSummary().contains(keyword)
                        || contains(route.getMode(), keyword)
                        || contains(route.getDifficulty(), keyword))
                .map(route -> TravelRouteResponse.from(route, readSteps(route.getStepsJson())))
                .collect(Collectors.toList());
    }

    private boolean contains(String value, String keyword) {
        return value != null && value.contains(keyword);
    }

    private List<RouteStep> readSteps(String stepsJson) {
        try {
            return objectMapper.readValue(stepsJson, STEP_LIST_TYPE);
        } catch (Exception exception) {
            return List.of();
        }
    }
}
