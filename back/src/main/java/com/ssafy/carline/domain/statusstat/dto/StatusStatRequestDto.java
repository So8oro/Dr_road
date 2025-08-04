package com.ssafy.carline.domain.statusstat.dto;

import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

public record StatusStatRequestDto (
    String locType,
    String location,
    String status,
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    LocalDate startDate,
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    LocalDate endDate
) {
}
