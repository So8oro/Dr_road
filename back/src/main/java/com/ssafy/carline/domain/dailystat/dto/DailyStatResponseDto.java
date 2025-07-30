package com.ssafy.carline.domain.dailystat.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class DailyStatResponseDto {
	private LocalDate date;
	private Integer newCount;
	private Integer incompleteCount;
}
