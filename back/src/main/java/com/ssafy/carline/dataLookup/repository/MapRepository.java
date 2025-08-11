package com.ssafy.carline.dataLookup.repository;

import com.ssafy.carline.dataLookup.dto.response.DetailResponseDto;
import com.ssafy.carline.dataLookup.dto.response.MapBubbleDto;
import com.ssafy.carline.dataLookup.dto.response.MapPinDto;
import com.ssafy.carline.embedded.entity.Carline;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface MapRepository extends JpaRepository<Carline, Long> {
    @Query(value = """
    SELECT c.section_id AS sectionId,
           c.carline_id AS carlineId,
           c.latitude AS latitude,
           c.longitude AS longitude
    FROM carline c
    WHERE latitude BETWEEN :minLat AND :maxLat
            AND longitude BETWEEN :minLng AND :maxLng
            AND (6371000 * acos(
            cos(radians(:centerLat)) * cos(radians(c.latitude)) *
            cos(radians(c.longitude) - radians(:centerLng)) +
            sin(radians(:centerLat)) * sin(radians(c.latitude))
    )) <= :radius
    """, nativeQuery = true)
    List<MapPinDto> findPinsWithinRadius(
            @Param("centerLat") Double centerLat,
            @Param("centerLng") Double centerLng,
            @Param("radius") Integer radius,
            @Param("minLat") Double minLat,
            @Param("maxLat") Double maxLat,
            @Param("minLng") Double minLng,
            @Param("maxLng") Double maxLng
    );

    @Query(value = """
    SELECT c.city, COUNT(*) AS count
    FROM carline c
    WHERE c.city IN (
        SELECT DISTINCT city
        FROM carline
        WHERE latitude BETWEEN :minLat AND :maxLat
        AND longitude BETWEEN :minLng AND :maxLng
        AND (6371000 * acos(
            cos(radians(:centerLat)) * cos(radians(latitude)) *
            cos(radians(longitude) - radians(:centerLng)) +
            sin(radians(:centerLat)) * sin(radians(latitude))
            )) <= :radius
    )
    GROUP BY c.city
    """, nativeQuery = true)
    List<MapBubbleDto> countCarlineByCity(
            @Param("centerLat") Double centerLat,
            @Param("centerLng") Double centerLng,
            @Param("radius") Integer radius,
            @Param("minLat") Double minLat,
            @Param("maxLat") Double maxLat,
            @Param("minLng") Double minLng,
            @Param("maxLng") Double maxLng
    );

    @Query(value = """
    SELECT c.carline_id AS carlineId,
           c.section_id AS sectionId,
           li.image_url AS imageUrl,
           c.latitude AS latitude,
           c.longitude AS longitude
    FROM carline c
    JOIN line_images li ON c.line_image_id = li.line_image_id
    WHERE c.carline_id = :carlineId
    """, nativeQuery = true)
    DetailResponseDto findCarlineById(
            @Param("carlineId") Long carlineId
    );
}
