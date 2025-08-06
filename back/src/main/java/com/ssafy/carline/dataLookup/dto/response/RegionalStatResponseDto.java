package com.ssafy.carline.dataLookup.dto.response;

import com.ssafy.carline.dataLookup.dto.request.CategoryDto;

import java.util.List;

public record RegionalStatResponseDto(
		String location,
		List<CategoryDto> categories
) {}
