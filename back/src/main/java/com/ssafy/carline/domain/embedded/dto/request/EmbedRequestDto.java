package com.ssafy.carline.domain.embedded.dto.request;

import java.util.List;

public record EmbedRequestDto(
        double latitude,
        double longitude,
        int azimuth,
        List<BoxDto> box
) {
}
