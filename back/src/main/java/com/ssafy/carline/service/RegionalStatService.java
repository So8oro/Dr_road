package com.ssafy.carline.service;

import com.ssafy.carline.dto.CategoryDto;
import com.ssafy.carline.dto.RegionalStat;
import com.ssafy.carline.dto.RegionalStatRequestDto;
import com.ssafy.carline.dto.RegionalStatResponseDto;
import com.ssafy.carline.repository.RegionalStatRepository;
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
				regionalStatRequestDto.locType(),
				regionalStatRequestDto.location(),
				regionalStatRequestDto.status(),
				regionalStatRequestDto.startDate(),
				regionalStatRequestDto.endDate()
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
