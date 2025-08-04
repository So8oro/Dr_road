package com.ssafy.carline.domain.regionalstat.dto;

import java.util.List;

public record RegionalStatResponseDto(
		String location,
		List<CategoryDto> categories
) {}
