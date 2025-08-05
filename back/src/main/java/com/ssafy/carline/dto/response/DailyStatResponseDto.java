package com.ssafy.carline.dto.response;

import java.time.LocalDate;

public interface DailyStatResponseDto {
	LocalDate getDate();
	Integer getNewCount();
	Integer getCompleteCount();
}
