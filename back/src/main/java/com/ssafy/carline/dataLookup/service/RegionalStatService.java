package com.ssafy.carline.dataLookup.service;

import com.ssafy.carline.dataLookup.dto.request.CategoryDto;
import com.ssafy.carline.dataLookup.dto.request.RegionalStatRequestDto;
import com.ssafy.carline.dataLookup.dto.response.RegionalStatDto;
import com.ssafy.carline.dataLookup.dto.response.RegionalStatResponseDto;
import com.ssafy.carline.dataLookup.repository.RegionalStatRepository;
import com.ssafy.carline.global.exception.CustomException;
import com.ssafy.carline.global.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j(topic = "RegionalStatService")
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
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
		if (result == null) {
			log.warn("[RegionalStat] 조회 실패");
			throw new CustomException(ErrorCode.NOT_FOUND_EXCEPTION,
					"locType : " + regionalStatRequestDto.locType() +
					"location : " + regionalStatRequestDto.location() +
					"status : " + regionalStatRequestDto.status() +
					"startDate : " + regionalStatRequestDto.startDate() +
					"endDate : " + regionalStatRequestDto.endDate());
		}
		return result.stream()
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
