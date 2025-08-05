package com.ssafy.carline.service;

import com.ssafy.carline.dto.request.DailyStatRequestDto;
import com.ssafy.carline.dto.response.DailyStatResponseDto;
import com.ssafy.carline.repository.DailyStatRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DailyStatService {

	private final DailyStatRepository dailyStatRepository;

	public List<DailyStatResponseDto> getDailyStat(DailyStatRequestDto dailyStatRequestDto) {
		return dailyStatRepository.findStat(
				dailyStatRequestDto.locType(),
				dailyStatRequestDto.location(),
				dailyStatRequestDto.startDate(),
				dailyStatRequestDto.endDate()
		);
	}

}
