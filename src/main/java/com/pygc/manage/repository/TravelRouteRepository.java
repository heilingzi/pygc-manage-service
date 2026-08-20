package com.pygc.manage.repository;

import com.pygc.manage.entity.City;
import com.pygc.manage.entity.TravelRoute;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TravelRouteRepository extends JpaRepository<TravelRoute, Long> {

    long countByCity(City city);

    List<TravelRoute> findByCityOrderBySortOrderAscIdAsc(City city);
}
