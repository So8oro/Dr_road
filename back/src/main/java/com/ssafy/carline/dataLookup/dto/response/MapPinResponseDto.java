package com.ssafy.carline.dataLookup.dto.response;

import java.util.List;

public record MapPinResponseDto(
        Long sectionId,
        List<CoordinateDto> coordinates
) {}
