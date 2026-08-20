package com.pygc.manage.repository;

import com.pygc.manage.entity.City;
import com.pygc.manage.entity.TravelGuide;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TravelGuideRepository extends JpaRepository<TravelGuide, Long> {

    long countByCity(City city);

    List<TravelGuide> findByCityOrderBySortOrderAscIdAsc(City city);
}
