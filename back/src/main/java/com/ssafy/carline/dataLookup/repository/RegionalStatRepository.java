package com.ssafy.carline.dataLookup.repository;

import com.ssafy.carline.dataLookup.dto.response.RegionalStatDto;
import com.ssafy.carline.embedded.entity.Carline;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface RegionalStatRepository extends JpaRepository<Carline, Long> {
    @Query(value = """
        SELECT 
            CASE 
                WHEN :locType = 'province' THEN c.province
                WHEN :locType = 'city' THEN c.city
                WHEN :locType = 'district' THEN c.district
            END AS location,
            c.category AS category,
            COUNT(*) AS count
        FROM carline c
        WHERE 
            (
                (:status = 'complete' AND c.is_repaired = true
                AND c.repaired_at >= :startDate AND c.repaired_at < DATE_ADD(:endDate, INTERVAL 1 DAY))
                OR (:status = 'incomplete' AND c.found_at < DATE_ADD(:endDate, INTERVAL 1 DAY)
                AND (c.is_repaired = false OR c.repaired_at >= DATE_ADD(:endDate, INTERVAL 1 DAY)))
                OR (:status = 'new' AND c.found_at >= :startDate AND c.found_at < DATE_ADD(:endDate, INTERVAL 1 DAY))
            )
            AND (
                (:locType = 'province' AND c.province = :location)
                OR (:locType = 'city' AND c.city = :location)
                OR (:locType = 'district' AND c.district = :location)
            )
        GROUP BY location, c.category
        """, nativeQuery = true)
    List<RegionalStatDto> findStat(
            @Param("locType") String locType,
            @Param("location") String location,
            @Param("status") String status,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );
}
