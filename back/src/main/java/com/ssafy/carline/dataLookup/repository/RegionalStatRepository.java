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
                (:status = 'complete' AND c.is_repaired = true AND DATE(c.repaired_at) BETWEEN :startDate AND :endDate)
                OR (:status = 'new' AND DATE(c.found_at) BETWEEN :startDate AND :endDate)
                OR (:status = 'incomplete' AND DATE(c.found_at) <= :endDate AND DATE(c.repaired_at) NOT BETWEEN :startDate AND :endDate)
            )
            AND (
                (:locType = 'province' AND c.province = :location)
                OR (:locType = 'city' AND c.city = :location)
                OR (:locType = 'district' AND c.district = :location)
            )
        GROUP BY location, c.category
        """, nativeQuery = true)
    List<RegionalStatDto> findStat(
            @Param("status") String status,
            @Param("locType") String locType,
            @Param("location") String location,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );
}
