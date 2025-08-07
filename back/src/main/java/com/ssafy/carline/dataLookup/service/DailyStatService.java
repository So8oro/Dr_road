package com.ssafy.carline.dataLookup.service;

import com.ssafy.carline.dataLookup.dto.request.DailyStatRequestDto;
import com.ssafy.carline.dataLookup.dto.response.DailyStatResponseDto;
import com.ssafy.carline.dataLookup.repository.DailyStatRepository;
import com.ssafy.carline.global.exception.CustomException;
import com.ssafy.carline.global.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j(topic = "DailyStatService")
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DailyStatService {

	private final DailyStatRepository dailyStatRepository;

	public List<DailyStatResponseDto> getDailyStat(DailyStatRequestDto dailyStatRequestDto) {
		List<DailyStatResponseDto> result = dailyStatRepository.findStat(
				dailyStatRequestDto.locType(),
				dailyStatRequestDto.location(),
				dailyStatRequestDto.startDate(),
				dailyStatRequestDto.endDate()
		);
		if (result == null || result.isEmpty()) {
			log.warn("[DailyStat] 조회 실패");
			throw new CustomException(ErrorCode.NOT_FOUND_EXCEPTION,
					"locType : " + dailyStatRequestDto.locType() +
					"location : " + dailyStatRequestDto.location() +
					"startDate : " + dailyStatRequestDto.startDate() +
					"endDate : " + dailyStatRequestDto.endDate()
			);
		}
		return result;
	}

}
