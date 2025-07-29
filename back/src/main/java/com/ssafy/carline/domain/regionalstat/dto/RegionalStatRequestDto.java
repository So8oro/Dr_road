package com.ssafy.carline.domain.regionalstat.dto;

import lombok.Getter;

@Getter
public class RegionalStatRequestDto {
    private String locType;
    private String location;
    private String status;
    private String startDate;
    private String endDate;
}
