package com.ssafy.carline.dataLookup.dto.request;

import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

public record DailyStatRequestDto(
        String locType,
        String location,
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
        LocalDate startDate,
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
        LocalDate endDate
) {
}
