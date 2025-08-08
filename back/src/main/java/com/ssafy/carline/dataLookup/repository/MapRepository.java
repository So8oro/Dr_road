package com.ssafy.carline.dataLookup.repository;

import com.ssafy.carline.dataLookup.dto.response.MapPinDto;
import com.ssafy.carline.embedded.entity.Carline;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface MapRepository extends JpaRepository<Carline, Long> {
    @Query(value = """
    SELECT c.section_id AS sectionId,
           c.latitude AS latitude,
           c.longitude AS longitude
    FROM carline c
    WHERE (6371000 * acos(
            cos(radians(:centerLat)) * cos(radians(c.latitude)) *
            cos(radians(c.longitude) - radians(:centerLng)) +
            sin(radians(:centerLat)) * sin(radians(c.latitude))
    )) <= :radius
    """, nativeQuery = true)
    List<MapPinDto> findPinsWithinRadius(
            @Param("centerLat") Double centerLat,
            @Param("centerLng") Double centerLng,
            @Param("radius") Integer radius
    );
}
