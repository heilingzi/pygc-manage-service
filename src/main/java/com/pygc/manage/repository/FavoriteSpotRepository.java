package com.pygc.manage.repository;

import com.pygc.manage.entity.FavoriteSpot;
import com.pygc.manage.entity.ScenicSpot;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FavoriteSpotRepository extends JpaRepository<FavoriteSpot, Long> {

    List<FavoriteSpot> findByUserKeyOrderByCreatedAtDesc(String userKey);

    Optional<FavoriteSpot> findByUserKeyAndSpot(String userKey, ScenicSpot spot);

    void deleteBySpot(ScenicSpot spot);
}
