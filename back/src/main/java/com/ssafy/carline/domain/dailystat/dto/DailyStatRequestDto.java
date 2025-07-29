package com.ssafy.carline.domain.dailystat.dto;

import lombok.Getter;

@Getter
public class DailyStatRequestDto {
    private String locType;
    private String location;
    private String startDate;
    private String endDate;
}
