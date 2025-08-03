package com.ssafy.carline.domain.regionalstat.repository;

import com.ssafy.carline.domain.embedded.entity.Carline;
import com.ssafy.carline.domain.regionalstat.dto.RegionalStat;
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
                OR (:status = 'incomplete' AND c.is_repaired = false AND DATE(c.found_at) BETWEEN :startDate AND :endDate)
            )
            AND (
                (:locType = 'province' AND c.province = :location)
                OR (:locType = 'city' AND c.city = :location)
                OR (:locType = 'district' AND c.district = :location)
            )
        GROUP BY location, c.category
        """, nativeQuery = true)
    List<RegionalStat> findStat(
            @Param("status") String status,
            @Param("locType") String locType,
            @Param("location") String location,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );
}
