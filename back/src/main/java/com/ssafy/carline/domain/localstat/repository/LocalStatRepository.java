package com.ssafy.carline.domain.localstat.repository;

import com.ssafy.carline.domain.embedded.entity.Carline;
import com.ssafy.carline.domain.localstat.dto.LocalStatResponseDto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface LocalStatRepository extends JpaRepository<Carline, Long> {
    @Query(value = """
    SELECT
        SUM(CASE WHEN DATE(found_at) = CURDATE() THEN 1 ELSE 0 END) AS newCount,
        SUM(CASE WHEN DATE(repaired_at) = CURDATE() THEN 1 ELSE 0 END) AS completeCount,
        SUM(CASE WHEN is_repaired = false THEN 1 ELSE 0 END) AS incompleteCount
    FROM carline
    WHERE
        (:locType = 'province' AND province = :location) OR
        (:locType = 'city' AND city = :location) OR
        (:locType = 'district' AND district = :location)
    """, nativeQuery = true)
    LocalStatResponseDto findStat(
            @Param("locType") String locType,
            @Param("location") String location
    );
}
