package com.ssafy.carline.dto.response;

import com.ssafy.carline.dto.request.CategoryDto;

import java.util.List;

public record RegionalStatResponseDto(
		String location,
		List<CategoryDto> categories
) {}
