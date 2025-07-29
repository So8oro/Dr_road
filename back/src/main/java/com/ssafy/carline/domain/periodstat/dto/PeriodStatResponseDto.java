package com.ssafy.carline.domain.periodstat.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PeriodStatResponseDto {
	private String date;
	private Integer completeCount;
	private Integer incompleteCount;
}
