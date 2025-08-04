package com.ssafy.carline.dto;

import java.util.List;

public record RegionalStatResponseDto(
		String location,
		List<CategoryDto> categories
) {}
