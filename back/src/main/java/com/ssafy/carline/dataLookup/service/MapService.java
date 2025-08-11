package com.ssafy.carline.dataLookup.service;

import com.ssafy.carline.dataLookup.dto.response.*;
import com.ssafy.carline.dataLookup.repository.MapRepository;
import com.ssafy.carline.embedded.service.KakaoApi;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Slf4j(topic = "MapService")
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MapService {
    private final double LAT_UNIT = 111320.0;

    private final MapRepository mapRepository;
    private final KakaoApi kakaoApi;

    public List<MapPinResponseDto> getPinsWithinRadius(Double centerLat, Double centerLng, Integer radius) {
        double latDiff = radius / LAT_UNIT;
        double lngDiff = radius / (LAT_UNIT * Math.cos(Math.toRadians(centerLat)));

        double minLat = centerLat - latDiff;
        double maxLat = centerLat + latDiff;
        double minLng = centerLng - lngDiff;
        double maxLng = centerLng + lngDiff;
        List<MapPinDto> pins = mapRepository.findPinsWithinRadius(
                centerLat, centerLng, radius, minLat, maxLat, minLng, maxLng);

        Map<Long, List<CoordinateDto>> grouped = pins.stream()
                .collect(Collectors.groupingBy(
                        MapPinDto::getSectionId,
                        Collectors.mapping(p -> new CoordinateDto(
                                p.getCarlineId(),
                                p.getLatitude(),
                                p.getLongitude()
                        ), Collectors.toList())
                ));

        return grouped.entrySet().stream()
                .map(e -> new MapPinResponseDto(e.getKey(), e.getValue()))
                .toList();
    }

    public List<MapBubbleResponseDto> getBubblesWithinRadius(Double centerLat, Double centerLng, Integer radius) {
        double latDiff = radius / LAT_UNIT;
        double lngDiff = radius / (LAT_UNIT * Math.cos(Math.toRadians(centerLat)));

        double minLat = centerLat - latDiff;
        double maxLat = centerLat + latDiff;
        double minLng = centerLng - lngDiff;
        double maxLng = centerLng + lngDiff;

        List<MapBubbleDto> list = mapRepository.countCarlineByCity(
                centerLat, centerLng, radius, minLat, maxLat, minLng, maxLng
        );
        List<MapBubbleResponseDto> result = new ArrayList<>();
        for (MapBubbleDto mapBubbleDto : list) {
            LocationDto locationDto = kakaoApi.getCoordinatesByCity(mapBubbleDto.getCity());

            MapBubbleResponseDto mapBubbleResponseDto = new MapBubbleResponseDto(
                    mapBubbleDto.getCity(),
                    locationDto.latitude(),
                    locationDto.longitude(),
                    mapBubbleDto.getCount()
            );
            result.add(mapBubbleResponseDto);
        }
        return result;
    }

    public DetailResponseDto getDetail(Long carlineId) {
        return mapRepository.findCarlineById(carlineId);
    }
}
