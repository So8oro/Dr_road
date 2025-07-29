package com.ssafy.carline.domain.dailystat.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class DailyStatResponseDto {
	private String date;
	private Integer newCount;
	private Integer incompleteCount;
}
