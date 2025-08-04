package com.ssafy.carline.domain.statusstat.controller;

import com.ssafy.carline.domain.statusstat.dto.StatusStatRequestDto;
import com.ssafy.carline.domain.statusstat.dto.StatusStatResponseDto;
import com.ssafy.carline.domain.statusstat.service.StatusStatService;
import com.ssafy.carline.global.common.ApiResponse;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "StatusStat", description = "결함 통계 API")
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/status")
public class StatusStatController {

    private final StatusStatService statusStatService;

    @Operation(summary = "결함 통계 조회", description = "검색 조건에 따른 결함 통계 데이터를 조회합니다.")
    @GetMapping
    public ResponseEntity<ApiResponse<List<StatusStatResponseDto>>> getStatus(@RequestBody StatusStatRequestDto statusStatRequestDto) {
        return ResponseEntity.status(HttpStatus.OK).
                body(ApiResponse.success(HttpStatus.OK, "결함 통계 요청 성공",
                statusStatService.getStatusStat(statusStatRequestDto)));
    }
}

