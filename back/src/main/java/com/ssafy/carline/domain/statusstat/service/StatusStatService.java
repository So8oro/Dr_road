package com.ssafy.carline.domain.statusstat.service;

import org.springframework.stereotype.Service;

import com.ssafy.carline.domain.statusstat.dto.StatusStatRequestDto;
import com.ssafy.carline.domain.statusstat.dto.StatusStatResponseDto;

@Service
public class StatusStatService {
	public StatusStatResponseDto getStatusStat(StatusStatRequestDto statusStatRequestDto) {
		StatusStatResponseDto statusStatResponseDto = new StatusStatResponseDto();
		return statusStatResponseDto;
	}
}
