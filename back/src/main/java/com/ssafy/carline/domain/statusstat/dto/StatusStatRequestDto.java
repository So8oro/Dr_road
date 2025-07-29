package com.ssafy.carline.domain.statusstat.dto;

import lombok.Getter;

@Getter
public class StatusStatRequestDto {
    private String locType;
    private String location;
    private String status;
    private String startDate;
    private String endDate;
}
