package com.ssafy.carline.embedded.dto.request;

import jakarta.validation.constraints.*;

import java.util.List;

public record EmbedRequestDto(
        @DecimalMin(value = "37.43", message = "latitude 값이 너무 작습니다.")
        @DecimalMax(value = "37.83", message = "latitude 값이 너무 큽니다.")
        double latitude,
        @DecimalMin(value = "126.83", message = "longitude 값이 너무 작습니다.")
        @DecimalMax(value = "127.33", message = "longitude 값이 너무 큽니다.")
        double longitude,

        @Min(value = 0, message = "azimuth 값은 0 이상이어야 합니다.")
        int azimuth,
        @NotNull(message = "box 정보가 필요합니다.")
        @Size(min = 1)
        List<BoxDto> box
) {
}
