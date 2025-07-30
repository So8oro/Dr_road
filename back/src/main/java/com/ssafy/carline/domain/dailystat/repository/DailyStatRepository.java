package com.ssafy.carline.domain.dailystat.repository;

import com.ssafy.carline.domain.dailystat.dto.DailyStatResponseDto;
import com.ssafy.carline.domain.entity.Carline;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface DailyStatRepository extends JpaRepository<Carline, Long> {
    @Query(value = """
    SELECT 
        DATE(c.found_at) AS date,
        COUNT(*) AS newCount,
        SUM(CASE WHEN c.is_repaired = false THEN 1 ELSE 0 END) AS incompleteCount
    FROM carline c
    WHERE (
        (:locType = 'province' AND c.province = :location) OR
        (:locType = 'city' AND c.city = :location) OR
        (:locType = 'district' AND c.district = :location)
    )
    AND DATE(c.found_at) BETWEEN :startDate AND :endDate
    GROUP BY DATE(c.found_at)
    ORDER BY DATE(c.found_at)
    """, nativeQuery = true)
    List<DailyStatResponseDto> findStatByLocationAndDateRange(
            @Param("locType") String locType,
            @Param("location") String location,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );
}
