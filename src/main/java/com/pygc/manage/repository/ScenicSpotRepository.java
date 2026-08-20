package com.pygc.manage.repository;

import com.pygc.manage.entity.City;
import com.pygc.manage.entity.ScenicSpot;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ScenicSpotRepository extends JpaRepository<ScenicSpot, Long> {

    long countByCity(City city);

    List<ScenicSpot> findByCityOrderBySortOrderAscIdAsc(City city);

    List<ScenicSpot> findByCityAndCategoryOrderBySortOrderAscIdAsc(City city, String category);
}
