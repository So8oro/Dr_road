package com.ssafy.carline.domain.statusstat.repository;

import com.ssafy.carline.domain.embedded.entity.Carline;
import com.ssafy.carline.domain.statusstat.dto.StatusStatResponseDto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface StatusStatRepository extends JpaRepository<Carline, Long> {
    @Query(value = """
    SELECT 
        c.category AS category,
        ROUND(COUNT(*) * 100.0 / SUM(COUNT(*)) OVER(), 1) AS portion
    FROM carline c
    WHERE 
        (:locType = 'province' AND c.province = :location) OR
        (:locType = 'city' AND c.city = :location) OR
        (:locType = 'district' AND c.district = :location)
        AND c.status = :status
        AND c.found_at BETWEEN :startDate AND :endDate
    GROUP BY c.category
    """, nativeQuery = true)
    List<StatusStatResponseDto> findStat(
            @Param("locType") String locType,
            @Param("location") String location,
            @Param("status") String status,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );
}
