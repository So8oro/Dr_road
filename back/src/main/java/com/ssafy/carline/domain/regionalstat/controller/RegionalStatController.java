package com.ssafy.carline.domain.regionalstat.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ssafy.carline.domain.regionalstat.dto.RegionalStatRequestDto;
import com.ssafy.carline.domain.regionalstat.dto.RegionalStatResponseDto;
import com.ssafy.carline.domain.regionalstat.service.RegionalStatService;
import com.ssafy.carline.global.common.ApiResponse;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

import java.util.List;

@Tag(name = "RegionalStat", description = "지역 통계 API")
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/regional")
public class RegionalStatController {

    private final RegionalStatService regionalStatService;

    @Operation(summary = "지역별 통계 조회", description = "검색 조건에 따른 지역별 통계 데이터를 조회합니다.")
    @GetMapping
    public ResponseEntity<ApiResponse<List<RegionalStatResponseDto>>> getStatus(@ModelAttribute RegionalStatRequestDto regionalStatRequestDto) {
        return ResponseEntity.status(HttpStatus.OK).
                body(ApiResponse.success(HttpStatus.OK, "지역별 통계 요청 성공",
                regionalStatService.getRegionalStat(regionalStatRequestDto)));
    }
}

