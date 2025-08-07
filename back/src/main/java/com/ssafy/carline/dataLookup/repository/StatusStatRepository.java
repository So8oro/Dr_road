package com.ssafy.carline.dataLookup.repository;

import com.ssafy.carline.dataLookup.dto.response.StatusStatResponseDto;
import com.ssafy.carline.embedded.entity.Carline;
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
        (
            (:locType = 'province' AND c.province = :location) OR
            (:locType = 'city' AND c.city = :location) OR
            (:locType = 'district' AND c.district = :location)
        )
        AND (
            (:status = 'new' AND DATE(c.found_at) BETWEEN :startDate AND :endDate)
            OR
            (:status = 'complete' AND c.is_repaired = true AND DATE(c.repaired_at) BETWEEN :startDate AND :endDate)
            OR
            (:status = 'incomplete' AND DATE(c.found_at) <= :endDate AND DATE(c.repaired_at) NOT BETWEEN :startDate AND :endDate)
        )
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
