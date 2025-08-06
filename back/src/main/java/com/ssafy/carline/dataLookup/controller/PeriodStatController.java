package com.ssafy.carline.dataLookup.controller;

import com.ssafy.carline.dataLookup.dto.request.PeriodStatRequestDto;
import com.ssafy.carline.dataLookup.dto.response.PeriodStatResponseDto;
import com.ssafy.carline.dataLookup.service.PeriodStatService;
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

@Tag(name = "PeriodStat", description = "기간 통계 API")
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/period")
public class PeriodStatController {

    private final PeriodStatService periodStatService;

    @Operation(summary = "기간 누적 통계 조회", description = "검색 조건에 따른 기간 누적 통계 정보를 반환합니다.")
    @PostMapping
    public ResponseEntity<ApiResponse<List<PeriodStatResponseDto>>> get(@Valid @RequestBody PeriodStatRequestDto periodStatRequestDto) {
        return ResponseEntity.status(HttpStatus.OK).
                body(ApiResponse.success(HttpStatus.OK, "기간 누적 통계 요청 성공",
                periodStatService.getPeriodStat(periodStatRequestDto)));
    }
}
