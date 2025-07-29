package com.ssafy.carline.domain.statusstat.controller;

import com.ssafy.carline.global.common.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
/*
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/status")
public class StatusStatController {

    private final StatusStatService statusStatService;

    @GetMapping("/status")
    public ApiResponse<StatusStatResponseDto> getStatus(@RequestBody StatusStatRequestDto statusStatRequestDto) {
        return ApiResponse.success(HttpStatus.OK, "결함 통계 요청 성공",
                statusStatServiceService.getStatusStat(statusStatRequestDto));
    }
}
*/
