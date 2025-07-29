package com.ssafy.carline.domain.localstat.controller;

import com.ssafy.carline.domain.localstat.dto.LocalStatRequestDto;
import com.ssafy.carline.domain.localstat.dto.LocalStatResponseDto;
import com.ssafy.carline.domain.localstat.service.LocalStatService;
import com.ssafy.carline.global.common.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/local")
public class LocalStatController {

    private final LocalStatService localStatService;

    @GetMapping
    public ApiResponse<LocalStatResponseDto> get(@RequestBody LocalStatRequestDto localStatRequestDto) {
        return ApiResponse.success(HttpStatus.OK, "지역 당일 통계 요청 성공",
                localStatService.getLocalStat(localStatRequestDto));
    }
}
