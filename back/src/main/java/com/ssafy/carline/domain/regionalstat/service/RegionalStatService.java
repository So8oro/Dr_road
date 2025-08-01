package com.ssafy.carline.domain.regionalstat.service;

import com.ssafy.carline.domain.regionalstat.dto.CategoryDto;
import com.ssafy.carline.domain.regionalstat.dto.RegionalStat;
import com.ssafy.carline.domain.regionalstat.dto.RegionalStatRequestDto;
import com.ssafy.carline.domain.regionalstat.dto.RegionalStatResponseDto;
import com.ssafy.carline.domain.regionalstat.repository.RegionalStatRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@RequiredArgsConstructor
@Service
public class RegionalStatService {

	private final RegionalStatRepository regionalStatRepository;

	public List<RegionalStatResponseDto> getRegionalStat(RegionalStatRequestDto regionalStatRequestDto) {
		return regionalStatRepository.findStat(
				regionalStatRequestDto.getLocType(),
				regionalStatRequestDto.getLocation(),
				regionalStatRequestDto.getStatus(),
				regionalStatRequestDto.getStartDate(),
				regionalStatRequestDto.getEndDate()
				).stream()
				.collect(Collectors.groupingBy(RegionalStat::getLocation))
				.entrySet().stream()
				.map(entry -> new RegionalStatResponseDto(
						entry.getKey(),
						entry.getValue().stream()
								.map(v -> new CategoryDto(v.getCategory(), v.getCount()))
								.toList()
				))
				.toList();
	}

}
