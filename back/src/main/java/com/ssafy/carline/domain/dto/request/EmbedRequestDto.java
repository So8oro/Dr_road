package com.ssafy.carline.domain.dto.request;

import java.util.List;

public record EmbedRequestDto(
        double dmgPerc,
        double latitude,
        double longitude,
        int azimuth,
        List<BoxDto> box
) {
}
