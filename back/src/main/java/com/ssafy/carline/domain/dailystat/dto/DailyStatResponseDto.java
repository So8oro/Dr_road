package com.ssafy.carline.domain.dailystat.dto;

import java.time.LocalDate;

public interface DailyStatResponseDto {
	LocalDate getDate();
	Integer getNewCount();
	Integer getCompleteCount();
}
