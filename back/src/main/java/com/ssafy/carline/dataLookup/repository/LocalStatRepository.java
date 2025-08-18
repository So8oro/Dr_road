package com.ssafy.carline.dataLookup.repository;

import com.ssafy.carline.dataLookup.dto.response.LocalStatResponseDto;
import com.ssafy.carline.embedded.entity.Carline;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface LocalStatRepository extends JpaRepository<Carline, Long> {
    @Query(value = """
    SELECT
        COALESCE(SUM(CASE WHEN found_at >= CURDATE() THEN 1 ELSE 0 END), 0) AS newCount,
        COALESCE(SUM(CASE WHEN repaired_at >= CURDATE() THEN 1 ELSE 0 END), 0) AS completeCount,
        COALESCE(SUM(CASE WHEN is_repaired = false THEN 1 ELSE 0 END), 0) AS incompleteCount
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
