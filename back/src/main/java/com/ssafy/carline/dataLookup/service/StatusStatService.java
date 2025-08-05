package com.ssafy.carline.dataLookup.service;

import com.ssafy.carline.dataLookup.dto.request.StatusStatRequestDto;
import com.ssafy.carline.dataLookup.dto.response.StatusStatResponseDto;
import com.ssafy.carline.dataLookup.repository.StatusStatRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class StatusStatService {

	private final StatusStatRepository statusStatRepository;

	public List<StatusStatResponseDto> getStatusStat(StatusStatRequestDto statusStatRequestDto) {
		return statusStatRepository.findStat(
				statusStatRequestDto.locType(),
				statusStatRequestDto.location(),
				statusStatRequestDto.status(),
				statusStatRequestDto.startDate(),
				statusStatRequestDto.endDate()
		);
	}
}
