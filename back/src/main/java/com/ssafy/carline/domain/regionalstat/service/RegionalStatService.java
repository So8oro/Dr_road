package com.ssafy.carline.domain.regionalstat.service;

import com.ssafy.carline.domain.regionalstat.dto.RegionalStatRequestDto;
import com.ssafy.carline.domain.regionalstat.dto.RegionalStatResponseDto;
import org.springframework.stereotype.Service;

@Service
public class RegionalStatService {

	public RegionalStatResponseDto getRegionalStat(RegionalStatRequestDto regionalStatRequestDto) {
		RegionalStatResponseDto regionalStatResponseDto = new RegionalStatResponseDto();
		return regionalStatResponseDto;
	}

}
