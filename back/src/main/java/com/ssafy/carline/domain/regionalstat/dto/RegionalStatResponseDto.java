package com.ssafy.carline.domain.regionalstat.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;

@Getter
@AllArgsConstructor
public class RegionalStatResponseDto {
	String location;
	List<CategoryDto> list;
}
