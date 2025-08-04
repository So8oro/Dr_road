package com.ssafy.carline.domain.periodstat.dto;

import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

public record PeriodStatRequestDto (
    String locType,
    String location,
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    LocalDate startDate,
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    LocalDate endDate
) {
}
