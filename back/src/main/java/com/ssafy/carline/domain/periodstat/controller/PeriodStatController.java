package com.ssafy.carline.domain.periodstat.controller;

import com.ssafy.carline.domain.periodstat.dto.PeriodStatRequestDto;
import com.ssafy.carline.domain.periodstat.dto.PeriodStatResponseDto;
import com.ssafy.carline.domain.periodstat.service.PeriodStatService;
import com.ssafy.carline.global.common.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/period")
public class PeriodStatController {

    private final PeriodStatService periodStatService;

    @GetMapping
    public ApiResponse<PeriodStatResponseDto> get(@RequestBody PeriodStatRequestDto periodStatRequestDto) {
        return ApiResponse.success(HttpStatus.OK, "기간 누적 통계 요청 성공",
                periodStatService.getPeriodStat(periodStatRequestDto));
    }
}
