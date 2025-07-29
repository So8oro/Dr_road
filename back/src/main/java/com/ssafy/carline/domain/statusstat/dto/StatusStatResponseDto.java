package com.ssafy.carline.domain.statusstat.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class StatusStatResponseDto {
	private String category;
	private Double portion;
}
