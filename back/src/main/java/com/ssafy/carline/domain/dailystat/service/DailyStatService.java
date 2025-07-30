package com.ssafy.carline.domain.dailystat.service;

import com.ssafy.carline.domain.dailystat.dto.DailyStatRequestDto;
import com.ssafy.carline.domain.dailystat.dto.DailyStatResponseDto;
import com.ssafy.carline.domain.dailystat.repository.DailyStatRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DailyStatService {

	private final DailyStatRepository dailyStatRepository;

	public List<DailyStatResponseDto> getDailyStat(DailyStatRequestDto dailyStatRequestDto) {
		return dailyStatRepository.findStatByLocationAndDateRange(
				dailyStatRequestDto.getLocType(),
				dailyStatRequestDto.getLocation(),
				dailyStatRequestDto.getStartDate(),
				dailyStatRequestDto.getEndDate()
		);
	}

}
