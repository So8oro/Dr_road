package com.ssafy.carline.dataLookup.service;

import com.ssafy.carline.dataLookup.dto.response.CoordinateDto;
import com.ssafy.carline.dataLookup.dto.response.MapPinDto;
import com.ssafy.carline.dataLookup.dto.response.MapPinResponseDto;
import com.ssafy.carline.dataLookup.repository.MapRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j(topic = "MapService")
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MapService {

    private final MapRepository mapRepository;

    public List<MapPinResponseDto> getPinsWithinRadius(Double centerLat, Double centerLng, Integer radius) {
        List<MapPinDto> pins = mapRepository.findPinsWithinRadius(centerLat, centerLng, radius);

        Map<Long, List<CoordinateDto>> grouped = pins.stream()
                .collect(Collectors.groupingBy(
                        MapPinDto::getSectionId,
                        Collectors.mapping(p -> new CoordinateDto(
                                p.getLatitude(),
                                p.getLongitude()
                        ), Collectors.toList())
                ));

        return grouped.entrySet().stream()
                .map(e -> new MapPinResponseDto(e.getKey(), e.getValue()))
                .toList();
    }
}
