package com.ssafy.carline.service;

import com.ssafy.carline.dto.request.CategoryDto;
import com.ssafy.carline.dto.response.RegionalStatDto;
import com.ssafy.carline.dto.request.RegionalStatRequestDto;
import com.ssafy.carline.dto.response.RegionalStatResponseDto;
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
		List<RegionalStatDto> result = regionalStatRepository.findStat(
				regionalStatRequestDto.locType(),
				regionalStatRequestDto.location(),
				regionalStatRequestDto.status(),
				regionalStatRequestDto.startDate(),
				regionalStatRequestDto.endDate()
		);
		for (RegionalStatDto dto : result) {
			System.out.println(dto.getLocation() + " / " + dto.getCategory() + " / " + dto.getCount());
		}
		return regionalStatRepository.findStat(
				regionalStatRequestDto.locType(),
				regionalStatRequestDto.location(),
				regionalStatRequestDto.status(),
				regionalStatRequestDto.startDate(),
				regionalStatRequestDto.endDate()
				).stream()
				.collect(Collectors.groupingBy(RegionalStatDto::getLocation))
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
