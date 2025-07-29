package com.ssafy.carline.domain.periodstat.dto;

import lombok.Getter;

@Getter
public class PeriodStatRequestDto {
    private String locType;
    private String location;
    private String status;
    private String startDate;
    private String endDate;
}
