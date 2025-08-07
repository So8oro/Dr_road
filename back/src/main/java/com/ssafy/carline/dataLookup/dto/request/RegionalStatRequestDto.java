package com.ssafy.carline.dataLookup.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

public record RegionalStatRequestDto (
    @NotBlank(message = "지역 단위가 필요합니다.")
    String locType,
    @NotBlank(message = "지역 이름이 필요합니다.")
    String location,
    @NotBlank(message = "상태명이 필요합니다.")
    String status,
    @NotNull(message = "조회 시작일이 필요합니다.")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    LocalDate startDate,
    @NotNull(message = "조회 종료일이 필요합니다.")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    LocalDate endDate
) {
}

