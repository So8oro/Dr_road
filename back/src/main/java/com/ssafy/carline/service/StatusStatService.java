package com.ssafy.carline.service;

import com.ssafy.carline.repository.StatusStatRepository;
import com.ssafy.carline.dto.request.StatusStatRequestDto;
import com.ssafy.carline.dto.response.StatusStatResponseDto;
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
