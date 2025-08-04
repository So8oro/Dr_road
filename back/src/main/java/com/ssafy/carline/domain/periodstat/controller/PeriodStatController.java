package com.ssafy.carline.domain.periodstat.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ssafy.carline.domain.periodstat.dto.PeriodStatRequestDto;
import com.ssafy.carline.domain.periodstat.dto.PeriodStatResponseDto;
import com.ssafy.carline.domain.periodstat.service.PeriodStatService;
import com.ssafy.carline.global.common.ApiResponse;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

import java.util.List;


@Tag(name = "PeriodStat", description = "기간 통계 API")
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/period")
public class PeriodStatController {

    private final PeriodStatService periodStatService;

    @Operation(summary = "기간 누적 통계 조회", description = "검색 조건에 따른 기간 누적 통계 정보를 반환합니다.")
    @GetMapping
    public ResponseEntity<ApiResponse<List<PeriodStatResponseDto>>> get(@ModelAttribute PeriodStatRequestDto periodStatRequestDto) {
        return ResponseEntity.status(HttpStatus.OK).
                body(ApiResponse.success(HttpStatus.OK, "기간 누적 통계 요청 성공",
                periodStatService.getPeriodStat(periodStatRequestDto)));
    }
}
