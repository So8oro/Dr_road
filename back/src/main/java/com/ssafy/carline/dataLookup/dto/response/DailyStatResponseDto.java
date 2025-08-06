package com.ssafy.carline.dataLookup.dto.response;

import java.time.LocalDate;

public interface DailyStatResponseDto {
	LocalDate getDate();
	Integer getNewCount();
	Integer getCompleteCount();
}
