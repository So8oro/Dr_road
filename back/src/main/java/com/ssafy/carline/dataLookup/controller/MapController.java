package com.ssafy.carline.dataLookup.controller;

import com.ssafy.carline.dataLookup.dto.response.DetailResponseDto;
import com.ssafy.carline.dataLookup.dto.response.MapBubbleResponseDto;
import com.ssafy.carline.dataLookup.dto.response.MapPinResponseDto;
import com.ssafy.carline.dataLookup.service.MapService;
import com.ssafy.carline.global.common.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Map", description = "지도 위치 표시 API 컨트롤러")
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/map")
public class MapController {

    private final MapService mapService;

    @Operation(summary = "범위 맵핀 조회", description = "중심으로부터 특정 거리 내의 맵 핀들의 목록을 조회합니다.")
    @GetMapping("/pin")
    public ResponseEntity<ApiResponse<List<MapPinResponseDto>>> getPin(
            @RequestParam Double centerLat, @RequestParam Double centerLng, @RequestParam Integer radius) {
        return ResponseEntity.ok(
                ApiResponse.success(HttpStatus.OK, "조회 성공", mapService.getPinsWithinRadius(centerLat, centerLng, radius))
        );
    }

    @Operation(summary = "범위 버블 조회", description = "중심으로부터 특정 거리 내 도시들의 맵 핀 정보를 조회합니다.")
    @GetMapping("/bubble")
    public ResponseEntity<ApiResponse<List<MapBubbleResponseDto>>> getBubble(
            @RequestParam Double centerLat, @RequestParam Double centerLng, @RequestParam Integer radius) {
        return ResponseEntity.ok(
                ApiResponse.success(HttpStatus.OK, "조회 성공", mapService.getBubblesWithinRadius(centerLat, centerLng, radius))
        );
    }

    @Operation(summary = "맵핀 상세 조회", description = "맵 핀으로 표시된 곳의 상세 정보를 조회합니다.")
    @GetMapping("/{carlineId}")
    public ResponseEntity<ApiResponse<DetailResponseDto>> getCarlineById(@PathVariable Long carlineId) {
        return ResponseEntity.ok(
                ApiResponse.success(HttpStatus.OK, "조회 성공", mapService.getDetail(carlineId))
        );
    }
}

