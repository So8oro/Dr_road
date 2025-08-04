package com.ssafy.carline.domain.embedded.dto.request;

public record BoxDto(
        String category,
        double dmgPerc,
        int x,
        int y
) {

}
