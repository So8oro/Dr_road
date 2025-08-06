package com.ssafy.carline.dataLookup.controller;

import com.ssafy.carline.dataLookup.dto.request.RegionalStatRequestDto;
import com.ssafy.carline.dataLookup.dto.response.RegionalStatResponseDto;
import com.ssafy.carline.dataLookup.service.RegionalStatService;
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

@Tag(name = "RegionalStat", description = "지역 통계 API")
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/regional")
public class RegionalStatController {

    private final RegionalStatService regionalStatService;

    @Operation(summary = "지역별 통계 조회", description = "검색 조건에 따른 지역별 통계 데이터를 조회합니다.")
    @PostMapping
    public ResponseEntity<ApiResponse<List<RegionalStatResponseDto>>> getStatus(@Valid @RequestBody RegionalStatRequestDto regionalStatRequestDto) {
        return ResponseEntity.status(HttpStatus.OK).
                body(ApiResponse.success(HttpStatus.OK, "지역별 통계 요청 성공",
                regionalStatService.getRegionalStat(regionalStatRequestDto)));
    }
}

