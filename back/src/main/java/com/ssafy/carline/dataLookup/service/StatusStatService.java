package com.ssafy.carline.dataLookup.service;

import com.ssafy.carline.dataLookup.dto.request.StatusStatRequestDto;
import com.ssafy.carline.dataLookup.dto.response.StatusStatResponseDto;
import com.ssafy.carline.dataLookup.repository.StatusStatRepository;
import com.ssafy.carline.global.exception.CustomException;
import com.ssafy.carline.global.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j(topic = "StatusStatService")
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class StatusStatService {

	private final StatusStatRepository statusStatRepository;

	public List<StatusStatResponseDto> getStatusStat(StatusStatRequestDto statusStatRequestDto) {
		List<StatusStatResponseDto> result = statusStatRepository.findStat(
				statusStatRequestDto.locType(),
				statusStatRequestDto.location(),
				statusStatRequestDto.status(),
				statusStatRequestDto.startDate(),
				statusStatRequestDto.endDate()
		);
		if (result == null) {
			log.warn("[StatusStat] 조회 실패");
			throw new CustomException(ErrorCode.NOT_FOUND_EXCEPTION,
					"locType : " + statusStatRequestDto.locType() +
					"location : " + statusStatRequestDto.location() +
					"status : " + statusStatRequestDto.status() +
					"startDate : " + statusStatRequestDto.startDate() +
					"endDate : " + statusStatRequestDto.endDate());
		}
		return result;
	}
}
