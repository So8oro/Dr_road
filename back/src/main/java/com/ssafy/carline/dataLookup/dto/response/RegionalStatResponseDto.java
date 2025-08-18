package com.ssafy.carline.dataLookup.dto.response;

import java.util.List;

public record RegionalStatResponseDto(
		String location,
		List<CategoryDto> categories
) {}
