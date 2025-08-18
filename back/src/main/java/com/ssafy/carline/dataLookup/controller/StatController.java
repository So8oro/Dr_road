package com.ssafy.carline.dataLookup.controller;

import com.ssafy.carline.dataLookup.dto.request.*;
import com.ssafy.carline.dataLookup.dto.response.*;
import com.ssafy.carline.dataLookup.service.*;
import com.ssafy.carline.global.common.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Stat", description = "통계 API 통합 컨트롤러")
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/stat")
public class StatController {

    private final StatService statService;

    @Operation(summary = "일별 통계 조회", description = "요청 파라미터로 일별 통계를 조회합니다.")
    @PostMapping("/daily")
    public ResponseEntity<ApiResponse<List<DailyStatResponseDto>>> getDailyStat(
            @Valid @RequestBody DailyStatRequestDto dto) {
        return ResponseEntity.ok(
                ApiResponse.success(HttpStatus.OK, "일별 통계 요청 성공", statService.getDailyStat(dto)));
    }

    @Operation(summary = "지역 당일 통계 조회", description = "검색 조건에 따른 지역의 당일 통계 정보를 반환합니다.")
    @PostMapping("/local")
    public ResponseEntity<ApiResponse<LocalStatResponseDto>> getLocalStat(
            @Valid @RequestBody LocalStatRequestDto dto) {
        return ResponseEntity.ok(
                ApiResponse.success(HttpStatus.OK, "지역 당일 통계 요청 성공", statService.getLocalStat(dto)));
    }

    @Operation(summary = "기간 누적 통계 조회", description = "검색 조건에 따른 기간 누적 통계 정보를 반환합니다.")
    @PostMapping("/period")
    public ResponseEntity<ApiResponse<List<PeriodStatResponseDto>>> getPeriodStat(
            @Valid @RequestBody PeriodStatRequestDto dto) {
        return ResponseEntity.ok(
                ApiResponse.success(HttpStatus.OK, "기간 누적 통계 요청 성공", statService.getPeriodStat(dto)));
    }

    @Operation(summary = "지역별 통계 조회", description = "검색 조건에 따른 지역별 통계 데이터를 조회합니다.")
    @PostMapping("/regional")
    public ResponseEntity<ApiResponse<List<RegionalStatResponseDto>>> getRegionalStat(
            @Valid @RequestBody RegionalStatRequestDto dto) {
        return ResponseEntity.ok(
                ApiResponse.success(HttpStatus.OK, "지역별 통계 요청 성공", statService.getRegionalStat(dto)));
    }

    @Operation(summary = "결함 통계 조회", description = "검색 조건에 따른 결함 통계 데이터를 조회합니다.")
    @PostMapping("/status")
    public ResponseEntity<ApiResponse<List<StatusStatResponseDto>>> getStatusStat(
            @Valid @RequestBody StatusStatRequestDto dto) {
        return ResponseEntity.ok(
                ApiResponse.success(HttpStatus.OK, "결함 통계 요청 성공", statService.getStatusStat(dto)));
    }
}