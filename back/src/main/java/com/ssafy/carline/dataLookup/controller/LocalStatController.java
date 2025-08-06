package com.ssafy.carline.dataLookup.controller;

import com.ssafy.carline.dataLookup.dto.request.LocalStatRequestDto;
import com.ssafy.carline.dataLookup.dto.response.LocalStatResponseDto;
import com.ssafy.carline.dataLookup.service.LocalStatService;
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

@Tag(name = "LocalStat", description = "지역 당일 통계 API")
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/local")
public class LocalStatController {

    private final LocalStatService localStatService;

    @Operation(summary = "지역 당일 통계 조회", description = "검색 조건에 따른 지역의 당일 통계 정보를 반환합니다.")
    @PostMapping
    public ResponseEntity<ApiResponse<LocalStatResponseDto>> get(@Valid @RequestBody LocalStatRequestDto localStatRequestDto) {
        return ResponseEntity.status(HttpStatus.OK).
                body(ApiResponse.success(HttpStatus.OK, "지역 당일 통계 요청 성공",
                localStatService.getLocalStat(localStatRequestDto)));
    }
}
