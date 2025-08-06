package com.ssafy.carline.dataLookup.controller;

import com.ssafy.carline.dataLookup.dto.request.DailyStatRequestDto;
import com.ssafy.carline.dataLookup.dto.response.DailyStatResponseDto;
import com.ssafy.carline.dataLookup.service.DailyStatService;
import com.ssafy.carline.global.common.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "DailyStat", description = "일별 통계 API")
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/daily")
public class DailyStatController {

    private final DailyStatService dailyStatService;

    @Operation(summary = "일별 통계 조회", description = "요청 파라미터로 일별 통계를 조회합니다.")
    @PostMapping
    public ResponseEntity<ApiResponse<List<DailyStatResponseDto>>> get(@Valid @RequestBody DailyStatRequestDto dailyStatRequestDto) {
        return ResponseEntity.status(HttpStatus.OK)
                .body(ApiResponse.success(HttpStatus.OK, "일별 통계 요청 성공",
                dailyStatService.getDailyStat(dailyStatRequestDto)));
    }
}

