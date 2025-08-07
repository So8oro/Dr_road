package com.ssafy.carline.dataLookup.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record LocalStatRequestDto (
    @NotBlank(message = "지역 단위가 필요합니다.")
    String locType,
    @NotBlank(message = "지역 이름이 필요합니다.")
    String location
) {
}
