package com.ssafy.carline.domain.localstat.controller;

import com.ssafy.carline.domain.localstat.dto.LocalStatRequestDto;
import com.ssafy.carline.domain.localstat.dto.LocalStatResponseDto;
import com.ssafy.carline.domain.localstat.service.LocalStatService;
import com.ssafy.carline.global.common.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/local")
public class LocalStatController {

    private final LocalStatService localStatService;

    @GetMapping
    public ApiResponse<LocalStatResponseDto> get(@ModelAttribute LocalStatRequestDto localStatRequestDto) {
        return ApiResponse.success(HttpStatus.OK, "지역 당일 통계 요청 성공",
                localStatService.getLocalStat(localStatRequestDto));
    }
}
