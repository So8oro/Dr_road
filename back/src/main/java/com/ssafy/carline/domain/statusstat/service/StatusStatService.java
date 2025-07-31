package com.ssafy.carline.domain.statusstat.service;

import com.ssafy.carline.domain.statusstat.repository.StatusStatRepository;
import com.ssafy.carline.domain.statusstat.dto.StatusStatRequestDto;
import com.ssafy.carline.domain.statusstat.dto.StatusStatResponseDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;


@Service
@RequiredArgsConstructor
public class StatusStatService {

	private final StatusStatRepository statusStatRepository;

	public List<StatusStatResponseDto> getStatusStat(StatusStatRequestDto statusStatRequestDto) {
		return statusStatRepository.findStat(
				statusStatRequestDto.getLocType(),
				statusStatRequestDto.getLocation(),
				statusStatRequestDto.getStatus(),
				statusStatRequestDto.getStartDate(),
				statusStatRequestDto.getEndDate()
		);
	}
}
