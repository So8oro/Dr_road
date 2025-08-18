package com.ssafy.carline.dataLookup.repository;

import com.ssafy.carline.dataLookup.dto.response.DailyStatResponseDto;
import com.ssafy.carline.embedded.entity.Carline;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface DailyStatRepository extends JpaRepository<Carline, Long> {
    @Query(value = """
    WITH RECURSIVE date_range AS (
        SELECT :startDate AS date
        UNION ALL
        SELECT DATE_ADD(date, INTERVAL 1 DAY)
        FROM date_range
        WHERE date < :endDate
    )
    SELECT 
        d.date AS date,
        (
            SELECT COUNT(*) FROM carline c1
            WHERE c1.found_at >= d.date AND c1.found_at < DATE_ADD(d.date, INTERVAL 1 DAY)
              AND (
                  (:locType = 'province' AND c1.province = :location) OR
                  (:locType = 'city' AND c1.city = :location) OR
                  (:locType = 'district' AND c1.district = :location)
              )
        ) AS newCount,
        (
            SELECT COUNT(*) FROM carline c2
            WHERE c2.is_repaired = true
              AND c2.repaired_at >= d.date
              AND c2.repaired_at < DATE_ADD(d.date, INTERVAL 1 DAY)
              AND (
                  (:locType = 'province' AND c2.province = :location) OR
                  (:locType = 'city' AND c2.city = :location) OR
                  (:locType = 'district' AND c2.district = :location)
              )
        ) AS completeCount
    FROM date_range d
    ORDER BY d.date
    """, nativeQuery = true)
    List<DailyStatResponseDto> findStat(
            @Param("locType") String locType,
            @Param("location") String location,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );
}
