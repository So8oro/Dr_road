package com.ssafy.carline.dataLookup.dto.response;

public record MapBubbleResponseDto(
    String city,
    Double latitude,
    Double longitude,
    Integer count
) {}
